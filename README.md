<p align="center">
  <img src="docs/logo.png" alt="Novoline" width="160">
</p>

<h1 align="center">OpenNovoline</h1>

A readable source reconstruction of the Novoline client as shipped in `Novoline-lol.jar`: a Minecraft 1.8.x utility client that runs on the vanilla 1.8.9 client code, with its own modules, ClickGUI, scripting, config and rendering code.

The sources were recovered from the obfuscated `Novoline-lol.jar` by bytecode deobfuscation and decompilation, so they are a reconstruction, not the original repository. Most class, field and method names are inferred from what the code does and are not the original names; roughly 115 classes, 1,500 fields and 1,600 methods still have generated placeholder names. The Minecraft and OptiFine classes were renamed after the MCP names where they could be matched. Behaviour was checked by launching the client in a development environment and enabling and disabling all 93 modules in a singleplayer world, and by differential tests that run the original jar and this reconstruction side by side on static and instance methods that do not need a running game; it was not compared against the original jar as a whole application. The login / verification layer was removed, so the client starts straight into the main menu. The recovery pipeline, the remaining gaps and the evidence live in the parent workspace (`ACCEPTANCE.md`, `SCOPE.md`).

## Build and run

Requires JDK 21 or newer (JDK 25 is what the project is built with). All dependencies are checked in under `libs/` and verified against `libs/SHA256SUMS.txt` before compilation; only the test dependencies (JUnit) come from Maven Central.

```
./gradlew build                # build/libs/OpenNovoline-1.0.0.jar (client classes only), build/libs/OpenNovoline-1.0.0-all.jar (with the bundled third-party classes)
./gradlew test
./gradlew extractNatives       # checks the Windows natives in libs/natives and unpacks them to run/natives
```

On Windows use `gradlew.bat`. The bytecode target is Java 8 (`--release 8`, change it with `-PjavaRelease=N`); running the client needs JDK 21 or newer because OpenJFX 21 and Nashorn come from the local jars in `libs/`.

IntelliJ IDEA: `File > Open` and select this directory, import it as a Gradle project and set the Gradle JVM and the project SDK to JDK 21 or newer. The shared run configuration **Novoline** (`.idea/runConfigurations/Novoline.xml`) runs `novoline0.Bootstrap` with the working directory `run/`, the JVM arguments the client needs (natives path, `--add-opens`, `--add-exports=jdk.naming.dns/com.sun.jndi.dns=ALL-UNNAMED`) and the Minecraft 1.8 program arguments, and calls `extractNatives` first. `--assetsDir` points to `%APPDATA%\.minecraft\assets`; without `indexes/1.8.json` in there the client still reaches the main menu and a world, with one logged error and a few "unknown soundEvent" warnings.

`./gradlew differentialTest -PoriginalJar=<Novoline-lol.jar> -PnameMapDir=<mappings directory>` runs the differential tests against the original jar; it needs the original jar and the name mappings from the parent workspace, so it is not part of `build`.

[![QQ Group 1078719379](https://img.shields.io/badge/QQ%20Group-1078719379-12B7F5?logo=tencentqq&logoColor=white)](https://qm.qq.com/q/OnrCkjX7Y4)
