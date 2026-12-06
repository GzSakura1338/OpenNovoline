package wtf.novoline.module.value;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class MouseKeybind implements Keybind {
   private int key;
   private long lastTime;

   public long getLastTime() {
      return this.lastTime;
   }

   public boolean isEnabled() {
      if (System.currentTimeMillis() > this.lastTime + 200L) {
         this.lastTime = System.currentTimeMillis();
         return true;
      } else {
         return false;
      }
   }

   public String toString() {
      return "MouseKeybind{key=" + this.key + ", lastTime=" + this.lastTime + '}';
   }

   public void setLastTime(long l) {
      this.lastTime = l;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         MouseKeybind mouseKeybind = (MouseKeybind)object;
         return this.key == mouseKeybind.key;
      } else {
         return false;
      }
   }

   @Override
   public int getKey() {
      return this.key;
   }

   public static @NonNull MouseKeybind createMouseKeybind(int n) {
      return new MouseKeybind(n);
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.key});
   }

   private MouseKeybind(int key) {
      this.key = key;
   }

   public void setKey(int n) {
      this.key = n;
   }
}
