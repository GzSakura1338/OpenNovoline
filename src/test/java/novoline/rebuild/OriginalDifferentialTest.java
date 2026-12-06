package novoline.rebuild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;

/**
 * 同一组输入分别喂给原始 JAR（独立类加载器、混淆名）和重建实现，比较返回值与异常。
 * 方法对应关系来自 mappings/names-classes.tsv 和 names-methods.tsv；只比较形参全是基本类型 / String 的静态方法。
 * 不在 build 生命周期里：需要 -PoriginalJar 和 -PnameMapDir，由 scripts/verify.sh 调用 {@code gradlew differentialTest}。
 */
@Tag("differential")
class OriginalDifferentialTest {
    private static final String[] TARGET_CLASSES = {
        "net/minecraft/util/MathHelper",
        "net/minecraft/util/ChatAllowedCharacters",
        "net/minecraft/util/EnumChatFormatting",
        "net/optifine/util/MathUtils",
        "net/optifine/util/StrUtils",
    };

    private static final Pattern SIMPLE_DESC = Pattern.compile("^\\((\\[*(?:[ZBCSIJFD]|Ljava/lang/String;))*\\)(?:\\[*(?:[ZBCSIJFD]|Ljava/lang/String;)|V)$");
    private static final Pattern METHOD_KEY = Pattern.compile("^([^.]+)\\.([^(]+)(\\(.*)$");

    private static final Object[] INT_VALUES = {0, 1, -1, 2, 7, 15, 16, 255, 256, -256, 1000, 65535, Integer.MAX_VALUE, Integer.MIN_VALUE};
    private static final Object[] LONG_VALUES = {0L, 1L, -1L, 1L << 40, Long.MAX_VALUE, Long.MIN_VALUE};
    private static final Object[] FLOAT_VALUES = {0f, -0f, 0.5f, 1f, -1f, 3.14159f, 90f, -180f, 360f, 1e10f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.MIN_VALUE};
    private static final Object[] DOUBLE_VALUES = {0d, -0d, 0.5d, 1d, -1d, 2.5d, -2.5d, 3.141592653589793d, 90d, -180d, 360d, 1e15d, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
    private static final Object[] STRING_VALUES = {"", "a", "abc", "§ahello§r", "12", "-7", "3.5", "1e3", "x y", "§", "§k§l§mtext", "line\nbreak", "%s", null};
    private static final Object[] BOOLEAN_VALUES = {Boolean.TRUE, Boolean.FALSE};
    private static final Object[] CHAR_VALUES = {'a', 'Z', '0', '§', '\n', ' ', '\u0000', '￿'};
    private static final Object[] BYTE_VALUES = {(byte) 0, (byte) 1, (byte) -1, Byte.MAX_VALUE, Byte.MIN_VALUE};
    private static final Object[] SHORT_VALUES = {(short) 0, (short) 1, (short) -1, Short.MAX_VALUE, Short.MIN_VALUE};

    @TestFactory
    Stream<DynamicTest> everyComparableStaticMethodBehavesLikeTheOriginal() throws Exception {
        String originalJar = System.getProperty("novoline.originalJar", "");
        String mapDir = System.getProperty("novoline.nameMapDir", "");
        assumeTrue(!originalJar.isEmpty() && !mapDir.isEmpty(), "pass -PoriginalJar and -PnameMapDir to run the differential tests");
        Map<String, String> originalClassOf = readClassMap(Paths.get(mapDir, "names-classes.tsv"));
        Map<String, List<String[]>> originalMethodsOf = readMethodMap(Paths.get(mapDir, "names-methods.tsv"));
        List<URL> urls = new ArrayList<>();
        urls.add(Paths.get(originalJar).toUri().toURL());
        try (Stream<Path> libs = Files.list(Paths.get(System.getProperty("novoline.libsDir")))) {
            for (Path lib : (Iterable<Path>) libs.filter(p -> p.toString().endsWith(".jar") && !p.getFileName().toString().equals("bundled-third-party.jar")).sorted()::iterator) urls.add(lib.toUri().toURL());
        }
        URLClassLoader original = new URLClassLoader(urls.toArray(new URL[0]), platformLoader());
        List<DynamicTest> tests = new ArrayList<>();
        for (String target : TARGET_CLASSES) {
            String originalName = originalClassOf.get(target);
            assertTrue(originalName != null, "no original name for " + target);
            Class<?> original0 = Class.forName(originalName.replace('/', '.'), true, original);
            Class<?> rebuilt = Class.forName(target.replace('/', '.'), true, OriginalDifferentialTest.class.getClassLoader());
            for (String[] row : originalMethodsOf.getOrDefault(originalName, new ArrayList<>())) {
                String name = row[0];
                String desc = row[1];
                String newName = row[2];
                if (!SIMPLE_DESC.matcher(desc).matches()) continue;
                Method before = find(original0, name, desc);
                if (before == null || !Modifier.isStatic(before.getModifiers())) continue;
                Method after = findRebuilt(rebuilt, newName, before);
                if (after == null) {
                    tests.add(DynamicTest.dynamicTest(target + "." + newName + desc + " (missing in rebuilt)", () -> assertTrue(false, "no rebuilt method " + newName + " matching " + desc)));
                    continue;
                }
                tests.add(DynamicTest.dynamicTest(target + "." + newName + desc, () -> compare(before, after)));
            }
        }
        assertTrue(tests.size() >= 40, "expected at least 40 comparable methods, found " + tests.size());
        return tests.stream();
    }

    /** 只让原始 JAR 看到 JDK（JDK 9+ 的平台类加载器；JDK 8 用启动类加载器），看不到重建实现。 */
    private static ClassLoader platformLoader() throws ReflectiveOperationException {
        try {
            return (ClassLoader) ClassLoader.class.getMethod("getPlatformClassLoader").invoke(null);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static void compare(Method before, Method after) {
        before.setAccessible(true);
        after.setAccessible(true);
        Class<?>[] types = before.getParameterTypes();
        List<Object[]> argSets = grid(types);
        assertTrue(!argSets.isEmpty(), "no inputs generated");
        for (Object[] args : argSets) {
            String expected = outcome(before, args);
            for (int repeat = 0; repeat < (expected.equals(TIMEOUT) ? 1 : REPEATS); repeat++) {
                assumeTrue(expected.equals(outcome(before, args)), before.getName() + " is not deterministic (random numbers, time); not comparable");
            }
            String actual = outcome(after, args);
            assertEquals(expected, actual, before.getName() + " with " + Arrays.deepToString(args));
            if (expected.equals(TIMEOUT)) return;
        }
    }

    private static final String TIMEOUT = "timeout";

    /** 原实现重复调用这么多次结果都相同才算确定性；只调用两次时，结果只有两种取值的随机方法（Math.random 取整）会漏判。 */
    private static final int REPEATS = 24;

    /** 输入太大时原实现本身会循环很久（例如按长度填充字符串）：每次调用限时，两边都超时算一致，之后不再喂这个方法。 */
    private static String outcome(Method method, Object[] args) {
        ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "differential-call");
            thread.setDaemon(true);
            return thread;
        });
        try {
            Future<String> future = executor.submit(() -> invoke(method, args));
            try {
                return future.get(5, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                return TIMEOUT;
            } catch (InterruptedException | ExecutionException e) {
                return "harness-error:" + e;
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private static String invoke(Method method, Object[] args) {
        try {
            return "value:" + render(method.invoke(null, args));
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            // NullPointerException 的消息是 JVM 按有无局部变量名生成的（"<parameter1>" 对 "var0"），只比较类型
            boolean messageIsDebugInfo = cause instanceof NullPointerException;
            return "throws:" + cause.getClass().getName() + (messageIsDebugInfo ? "" : ":" + cause.getMessage());
        } catch (IllegalAccessException e) {
            return "illegal-access";
        }
    }

    private static String render(Object value) {
        if (value == null) return "null";
        if (value instanceof Float) return "F" + Float.floatToIntBits((Float) value);
        if (value instanceof Double) return "D" + Double.doubleToLongBits((Double) value);
        if (value.getClass().isArray()) {
            int length = java.lang.reflect.Array.getLength(value);
            StringBuilder out = new StringBuilder("[");
            for (int i = 0; i < length; i++) out.append(render(java.lang.reflect.Array.get(value, i))).append(',');
            return out.append(']').toString();
        }
        return value.getClass().getSimpleName() + ":" + value;
    }

    private static List<Object[]> grid(Class<?>[] types) {
        List<Object[]> result = new ArrayList<>();
        result.add(new Object[0]);
        for (Class<?> type : types) {
            Object[] values = valuesFor(type);
            List<Object[]> next = new ArrayList<>();
            int stride = Math.max(1, (result.size() * values.length) / 400);
            int counter = 0;
            for (Object[] prefix : result) {
                for (Object value : values) {
                    if (counter++ % stride != 0) continue;
                    Object[] extended = Arrays.copyOf(prefix, prefix.length + 1);
                    extended[prefix.length] = value;
                    next.add(extended);
                }
            }
            result = next;
        }
        return result;
    }

    private static Object[] valuesFor(Class<?> type) {
        if (type == int.class) return INT_VALUES;
        if (type == long.class) return LONG_VALUES;
        if (type == float.class) return FLOAT_VALUES;
        if (type == double.class) return DOUBLE_VALUES;
        if (type == boolean.class) return BOOLEAN_VALUES;
        if (type == char.class) return CHAR_VALUES;
        if (type == byte.class) return BYTE_VALUES;
        if (type == short.class) return SHORT_VALUES;
        if (type == String.class) return STRING_VALUES;
        if (type == int[].class) return new Object[] {new int[0], new int[] {1, 2, 3}, new int[] {-1, 0, 255}};
        if (type == long[].class) return new Object[] {new long[0], new long[] {1L, 2L, 3L}};
        if (type == float[].class) return new Object[] {new float[0], new float[] {0.5f, 1.5f}};
        if (type == double[].class) return new Object[] {new double[0], new double[] {0.5, 1.5}};
        if (type == byte[].class) return new Object[] {new byte[0], new byte[] {1, 2, 3}};
        if (type == String[].class) return new Object[] {new String[0], new String[] {"a", "b"}};
        throw new IllegalArgumentException("unsupported parameter type " + type);
    }

    private static Method find(Class<?> type, String name, String desc) {
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && descriptor(method).equals(desc)) return method;
        }
        return null;
    }

    private static Method findRebuilt(Class<?> type, String newName, Method before) {
        Class<?>[] params = before.getParameterTypes();
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(newName) && Modifier.isStatic(method.getModifiers()) && Arrays.equals(method.getParameterTypes(), params) && method.getReturnType() == before.getReturnType()) return method;
        }
        return null;
    }

    private static String descriptor(Method method) {
        StringBuilder out = new StringBuilder("(");
        for (Class<?> p : method.getParameterTypes()) out.append(typeDescriptor(p));
        return out.append(')').append(typeDescriptor(method.getReturnType())).toString();
    }

    private static String typeDescriptor(Class<?> type) {
        if (type == void.class) return "V";
        if (type == int.class) return "I";
        if (type == long.class) return "J";
        if (type == float.class) return "F";
        if (type == double.class) return "D";
        if (type == boolean.class) return "Z";
        if (type == char.class) return "C";
        if (type == byte.class) return "B";
        if (type == short.class) return "S";
        if (type.isArray()) return "[" + typeDescriptor(type.getComponentType());
        return "L" + type.getName().replace('.', '/') + ";";
    }

    private static Map<String, String> readClassMap(Path file) throws IOException {
        Map<String, String> byNew = new HashMap<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String[] parts = line.split("\t");
            if (parts.length >= 2 && !parts[0].equals("original")) byNew.put(parts[1], parts[0]);
        }
        return byNew;
    }

    /** 原始类 -> [原始方法名, 原始描述符, 新方法名]。 */
    private static Map<String, List<String[]>> readMethodMap(Path file) throws IOException {
        Map<String, List<String[]>> byOwner = new HashMap<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String[] parts = line.split("\t");
            if (parts.length < 2 || parts[0].equals("original")) continue;
            Matcher m = METHOD_KEY.matcher(parts[0]);
            if (!m.matches()) continue;
            byOwner.computeIfAbsent(m.group(1), k -> new ArrayList<>()).add(new String[] {m.group(2), m.group(3), parts[1]});
        }
        return byOwner;
    }
}
