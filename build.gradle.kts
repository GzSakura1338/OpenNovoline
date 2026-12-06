import java.security.MessageDigest

plugins {
    java
}

group = "cc.novoline"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(files("libs/bundled-third-party.jar"))
    implementation(fileTree("libs") {
        include("*.jar")
        exclude("bundled-third-party.jar")
    })
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

val testJavaVersion = (findProperty("testJavaVersion") as String?)?.toInt()

tasks.withType<Test>().configureEach {
    if (testJavaVersion != null) {
        javaLauncher = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(testJavaVersion) }
    }
}

tasks.test {
    useJUnitPlatform {
        excludeTags("differential")
    }
    maxHeapSize = "2g"
    systemProperty("novoline.classesDir", sourceSets.main.get().output.classesDirs.asPath)
    testLogging {
        events("passed", "skipped", "failed")
    }
}

val differentialTest by tasks.registering(Test::class) {
    group = "verification"
    description = "原始 JAR 与重建实现的差分测试。需要 -PoriginalJar=<原始 jar> -PnameMapDir=<mappings 目录>；不在 build 生命周期里，由 scripts/verify.sh 显式调用"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("differential")
    }
    maxHeapSize = "4g"
    systemProperty("novoline.libsDir", layout.projectDirectory.dir("libs").asFile.absolutePath)
    systemProperty("novoline.originalJar", (findProperty("originalJar") as String?) ?: "")
    systemProperty("novoline.nameMapDir", (findProperty("nameMapDir") as String?) ?: "")
    testLogging {
        events("passed", "skipped", "failed")
    }
}

val javaRelease = (findProperty("javaRelease") as String?)?.toInt() ?: 21

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaRelease
    options.isFailOnError = true
    options.compilerArgs.addAll(listOf("-Xlint:none", "-proc:none", "-Xmaxerrs", "100000"))
}

val verifyLibs by tasks.registering {
    group = "verification"
    description = "libs/ 里每个 jar 的 SHA-256 必须与 libs/SHA256SUMS.txt 一致，且目录里没有未登记的 jar"
    val sums = layout.projectDirectory.file("libs/SHA256SUMS.txt")
    val jars = fileTree("libs") { include("*.jar") }
    inputs.file(sums)
    inputs.files(jars)
    doLast {
        val expected = sums.asFile.readLines().filter { it.isNotBlank() }.associate {
            val parts = it.trim().split(Regex("\\s+"))
            parts[1] to parts[0]
        }
        val actual = jars.files.associate { file ->
            val digest = MessageDigest.getInstance("SHA-256").digest(file.readBytes())
            file.name to digest.joinToString("") { "%02x".format(it) }
        }
        val problems = mutableListOf<String>()
        for ((name, hash) in actual) {
            when (expected[name]) {
                null -> problems.add("未登记: $name")
                hash -> {}
                else -> problems.add("SHA-256 不符: $name")
            }
        }
        for (name in expected.keys - actual.keys) problems.add("缺少: $name")
        if (problems.isNotEmpty()) throw GradleException("libs 校验失败:\n" + problems.joinToString("\n"))
    }
}

tasks.named("compileJava") {
    dependsOn(verifyLibs)
}

tasks.jar {
    manifest {
        attributes(
            "Main-Class" to "novoline0.Bootstrap",
            "Implementation-Title" to "OpenNovoline",
            "Implementation-Version" to project.version,
        )
    }
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

val bundledJar by tasks.registering(Jar::class) {
    group = "build"
    description = "与原始 JAR 形态一致的单文件：业务类 + 资源 + libs 里的第三方类"
    archiveClassifier = "all"
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    manifest {
        attributes("Main-Class" to "novoline0.Bootstrap", "Multi-Release" to "true", "Add-Exports" to "jdk.naming.dns/com.sun.jndi.dns")
    }
    from(sourceSets.main.get().output)
    from({
        configurations.runtimeClasspath.get().filter { it.name == "bundled-third-party.jar" }.map { zipTree(it) }
    }) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "META-INF/MANIFEST.MF")
    }
}

tasks.build {
    dependsOn(bundledJar)
}

val writeRuntimeClasspath by tasks.registering {
    group = "run"
    description = "把运行时类路径（含 Gradle 依赖，例如 Nashorn）写到 build/runtime-classpath.txt，给不经 IDEA 启动游戏的脚本用"
    val output = layout.buildDirectory.file("runtime-classpath.txt")
    val classpath = sourceSets.main.get().runtimeClasspath
    inputs.files(classpath)
    outputs.file(output)
    doLast {
        output.get().asFile.writeText(classpath.files.joinToString(File.pathSeparator) { it.absolutePath })
    }
}

val extractNatives by tasks.registering(Copy::class) {
    group = "run"
    description = "校验 libs/natives 里的 Windows 原生库（LWJGL / jinput / Twitch）并解压到 run/natives，IDEA 启动配置在启动前调用"
    val sums = layout.projectDirectory.file("libs/natives/SHA256SUMS.txt")
    val jars = fileTree("libs/natives") { include("*.jar") }
    inputs.file(sums)
    inputs.files(jars)
    doFirst {
        val expected = sums.asFile.readLines().filter { it.isNotBlank() }.associate {
            val parts = it.trim().split(Regex("\\s+"))
            parts[1] to parts[0]
        }
        for (file in jars.files) {
            val actual = MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it) }
            if (expected[file.name] != actual) throw GradleException("SHA-256 不符或未登记: ${file.name}")
        }
    }
    from({ jars.files.map { zipTree(it) } }) {
        exclude("META-INF/**")
    }
    into(layout.projectDirectory.dir("run/natives"))
}
