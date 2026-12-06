package net.optifine.shaders;

import net.optifine.config.MatchBlock;

public class BlockAlias {
   private int blockAliasId;
   private MatchBlock[] matchBlocks;

   public int[] getMatchBlockIds() {
      int[] nArray = new int[this.matchBlocks.length];
      int n = 0;

      for (boolean flag = true; n < nArray.length; n++) {
         nArray[n] = this.matchBlocks[n].getBlockId();
      }

      return nArray;
   }

   public BlockAlias(int blockAliasId, MatchBlock[] matchBlocks) {
      this.blockAliasId = blockAliasId;
      this.matchBlocks = matchBlocks;
   }

   public int getBlockAliasId() {
      return this.blockAliasId;
   }

   public boolean matches(int n, int n2) {
      MatchBlock[] matchBlockArray = this.matchBlocks;
      int n3 = matchBlockArray.length;
      int n4 = 0;

      for (boolean flag = false; n4 < n3; n4++) {
         MatchBlock matchBlock = matchBlockArray[n4];
         if (matchBlock.matches(n, n2)) {
            return true;
         }
      }

      return false;
   }
}
