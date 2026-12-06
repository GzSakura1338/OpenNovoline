package cc.novoline.misc;

import net.minecraft.item.EnumAction;

public final class Util30 {
   public static final int[] $SwitchMap$net$minecraft$item$EnumAction = new int[EnumAction.values().length];

   static {
      try {
         $SwitchMap$net$minecraft$item$EnumAction[EnumAction.NONE.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         $SwitchMap$net$minecraft$item$EnumAction[EnumAction.EAT.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError2) {
      }

      try {
         $SwitchMap$net$minecraft$item$EnumAction[EnumAction.DRINK.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError3) {
      }

      try {
         $SwitchMap$net$minecraft$item$EnumAction[EnumAction.BLOCK.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError4) {
      }

      try {
         $SwitchMap$net$minecraft$item$EnumAction[EnumAction.BOW.ordinal()] = 5;
      } catch (NoSuchFieldError noSuchFieldError5) {
      }
   }
}
