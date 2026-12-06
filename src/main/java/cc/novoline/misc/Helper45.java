package cc.novoline.misc;

import net.minecraft.util.BlockPos;

public class Helper45 {
   public int intValue;
   public int intValue2;
   public int intValue3;
   public int intValue4;
   public int intValue5;

   public int getNumber3() {
      return this.intValue2;
   }

   public Helper45(int intValue2, int intValue5, int intValue3, int intValue) {
      this.intValue2 = intValue2;
      this.intValue5 = intValue5;
      this.intValue3 = intValue3;
      this.intValue = intValue;
   }

   public BlockPos computeBlockPos(int n) {
      return new BlockPos(this.intValue2, n, this.intValue5);
   }

   public int getNumber2() {
      return this.intValue5;
   }

   public int getNumber() {
      return this.intValue3 + this.intValue;
   }
}
