package cc.novoline.misc;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.jetbrains.annotations.NotNull;

public class Object2ObjectArrayMapHolder implements net.skidunion.HashFunction {
   private final Object2ObjectArrayMap<String, String> object2ObjectArrayMap;
   private final Helper59 helper59 = new Helper59(null);

   @NotNull
   @Override
   public String hash(@NotNull String string) {
      return (String)this.object2ObjectArrayMap.computeIfAbsent(string, string2 -> {
         String string3 = this.helper59.computeText(string2);
         this.object2ObjectArrayMap.put(string, string2);
         return string3;
      });
   }

   public Object2ObjectArrayMapHolder() {
      this.object2ObjectArrayMap = new Object2ObjectArrayMap<>();
   }
}
