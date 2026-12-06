package wtf.novoline.module.value;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class KeyboardKeybind implements Keybind {
   private int key;

   public int hashCode() {
      return Objects.hash(new Object[]{this.key});
   }

   @Override
   public int getKey() {
      return this.key;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         KeyboardKeybind keyboardKeybind = (KeyboardKeybind)object;
         return this.key == keyboardKeybind.key;
      } else {
         return false;
      }
   }

   public String toString() {
      return "KeyboardKeybind{key=" + this.key + '}';
   }

   public void setKey(int n) {
      this.key = n;
   }

   private KeyboardKeybind(int key) {
      this.key = key;
   }

   public static @NonNull KeyboardKeybind of(int n) {
      return new KeyboardKeybind(n);
   }
}
