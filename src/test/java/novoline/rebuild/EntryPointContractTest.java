package novoline.rebuild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;

class EntryPointContractTest {
    @Test
    void mainClassKeepsItsOriginalNameAndSignature() throws Exception {
        Class<?> main = Class.forName("novoline0.Bootstrap", false, getClass().getClassLoader());
        Method method = main.getMethod("main", String[].class);
        assertTrue(Modifier.isStatic(method.getModifiers()), "main must be static");
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void applicationResourcesAreReachableThroughTheClassLoader() {
        ClassLoader loader = getClass().getClassLoader();
        assertNotNull(loader.getResource("Custom.txt"), "Custom.txt");
        assertNotNull(loader.getResource("META-INF/client.kotlin_module"), "META-INF/client.kotlin_module");
        assertNotNull(loader.getResource("assets/minecraft/lang/en_US.lang"), "assets/minecraft/lang/en_US.lang");
    }

    @Test
    void externalNamesUsedByReflectionAreStillThere() throws Exception {
        String[] classes = {
            "net.minecraft.client.Minecraft",
            "net.minecraft.util.MathHelper",
            "net.minecraft.nbt.NBTTagCompound",
            "net.minecraft.world.World",
        };
        for (String name : classes) {
            assertNotNull(Class.forName(name, false, getClass().getClassLoader()), name);
        }
    }
}
