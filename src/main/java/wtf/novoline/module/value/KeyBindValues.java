package wtf.novoline.module.value;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.utils.Checks;

public final class KeyBindValues {
   @Contract(value = "_ -> new", pure = true)
   @NotNull
   public static KeybindValue of(@NotNull Keybind keybind) {
      Checks.notNull(keybind, "Key binding");
      return new KeybindValue(keybind);
   }
}
