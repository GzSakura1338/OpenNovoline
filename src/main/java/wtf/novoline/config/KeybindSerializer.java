package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;
import wtf.novoline.module.value.Keybind;
import wtf.novoline.module.value.KeyboardKeybind;
import wtf.novoline.module.value.MouseKeybind;

public final class KeybindSerializer implements TypeSerializer<Keybind> {
   public @Nullable Keybind deserialize(@NonNull TypeToken<?> typeToken, ConfigurationNode configurationNode) {
      if (configurationNode.getValue2() == null) {
         return null;
      } else {
         String string = configurationNode.getNode("type").getString();
         if (string == null) {
            return null;
         } else {
            int n = configurationNode.getNode("key").getInt();
            String string2 = string.toLowerCase();
            switch (string2) {
               case "keyboard":
                  return KeyboardKeybind.of(n);
               case "mouse":
                  return MouseKeybind.createMouseKeybind(n);
               default:
                  return null;
            }
         }
      }
   }

   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Keybind keybind, @NonNull ConfigurationNode configurationNode) {
      if (keybind == null) {
         configurationNode.setValue((java.lang.Object) null);
      } else if (keybind.getKey() != 0) {
         String string;
         if (keybind instanceof KeyboardKeybind) {
            string = "keyboard";
         } else {
            if (!(keybind instanceof MouseKeybind)) {
               configurationNode.setValue((java.lang.Object) null);
               return;
            }

            string = "mouse";
         }

         configurationNode.getNode("type").setValue(string);
         configurationNode.getNode("key").setValue(keybind.getKey());
      }
   }
}
