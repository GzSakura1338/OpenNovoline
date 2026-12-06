package net.minecraft.client.renderer.chunk;

import java.util.BitSet;
import java.util.Set;
import net.minecraft.util.EnumFacing;

public class SetVisibility {
   private static final int COUNT_FACES = EnumFacing.values().length;
   private final BitSet bitSet = new BitSet(COUNT_FACES * COUNT_FACES);

   public void setVisible(EnumFacing enumFacing, EnumFacing enumFacing2, boolean flag) {
      this.bitSet.set(enumFacing.ordinal() + enumFacing2.ordinal() * COUNT_FACES, flag);
      this.bitSet.set(enumFacing2.ordinal() + enumFacing.ordinal() * COUNT_FACES, flag);
   }

   public void setManyVisible(Set<EnumFacing> set) {
      for (EnumFacing enumFacing : set) {
         for (EnumFacing enumFacing2 : set) {
            this.setVisible(enumFacing, enumFacing2, true);
         }
      }
   }

   public void setAllVisible(boolean flag) {
      this.bitSet.set(0, this.bitSet.size(), flag);
   }

   public String toString() {
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append(' ');

      for (EnumFacing enumFacing : EnumFacing.values()) {
         stringBuilder.append(' ').append(enumFacing.toString().toUpperCase().charAt(0));
      }

      stringBuilder.append('\n');

      for (EnumFacing enumFacing2 : EnumFacing.values()) {
         stringBuilder.append(enumFacing2.toString().toUpperCase().charAt(0));

         for (EnumFacing enumFacing3 : EnumFacing.values()) {
            if (enumFacing2 == enumFacing3) {
               stringBuilder.append("  ");
            } else {
               boolean flag = this.isVisible(enumFacing2, enumFacing3);
               stringBuilder.append(' ').append((char)(flag ? 'Y' : 'n'));
            }
         }

         stringBuilder.append('\n');
      }

      return stringBuilder.toString();
   }

   public boolean isVisible(EnumFacing enumFacing, EnumFacing enumFacing2) {
      return this.bitSet.get(enumFacing.ordinal() + enumFacing2.ordinal() * COUNT_FACES);
   }
}
