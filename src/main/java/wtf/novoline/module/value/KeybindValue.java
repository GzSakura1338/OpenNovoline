package wtf.novoline.module.value;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.input.Keyboard;

public final class KeybindValue extends Value<Keybind> {
   public KeybindValue(@Nullable Keybind object) {
      super(object);
   }

   public boolean isKeyDown() {
      Keybind keybind = this.value;
      int key = keybind.getKey();
      boolean flag = false;
      if (keybind instanceof KeyboardKeybind) {
         return Keyboard.isKeyDown(key);
      } else {
         throw new UnsupportedOperationException();
      }
   }
}
