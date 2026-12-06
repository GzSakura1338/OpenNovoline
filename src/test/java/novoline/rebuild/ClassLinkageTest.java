package novoline.rebuild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ClassLinkageTest {
    private static List<String> businessClassNames() throws IOException {
        String dirs = System.getProperty("novoline.classesDir");
        assertTrue(dirs != null && !dirs.isEmpty(), "system property novoline.classesDir is not set");
        List<String> names = new ArrayList<>();
        for (String dir : dirs.split(File.pathSeparator)) {
            Path root = Paths.get(dir);
            try (Stream<Path> walk = Files.walk(root)) {
                names.addAll(walk.filter(p -> p.toString().endsWith(".class"))
                        .map(p -> root.relativize(p).toString().replace(File.separatorChar, '.'))
                        .map(n -> n.substring(0, n.length() - ".class".length()))
                        .collect(Collectors.toList()));
            }
        }
        return names;
    }

    @Test
    void everyBusinessClassLoadsAndItsMemberSignaturesResolve() throws IOException {
        List<String> names = businessClassNames();
        assertTrue(names.size() > 3000, "expected more than 3000 business classes, found " + names.size());
        ClassLoader loader = ClassLinkageTest.class.getClassLoader();
        List<String> failures = new ArrayList<>();
        for (String name : names) {
            try {
                Class<?> type = Class.forName(name, false, loader);
                type.getDeclaredFields();
                type.getDeclaredMethods();
                type.getDeclaredConstructors();
            } catch (LinkageError | ReflectiveOperationException e) {
                failures.add(name + ": " + e);
            }
        }
        assertEquals(0, failures.size(), "classes that fail to load or resolve their signatures (" + failures.size() + " of " + names.size() + "):\n" + String.join("\n", failures));
    }

    @Test
    void obfuscationResidueIsGone() {
        String[] forbidden = {"cc.novoline.misc.Util65", "cc.novoline.misc.HasState2", "cc.novoline.misc.HasState2Impl", "cc.novoline.misc.HasState2Impl2"};
        for (String name : forbidden) {
            boolean present;
            try {
                Class.forName(name, false, ClassLinkageTest.class.getClassLoader());
                present = true;
            } catch (ClassNotFoundException e) {
                present = false;
            }
            assertTrue(!present, name + " is original obfuscation infrastructure and must not be on the runtime classpath");
        }
    }
}
