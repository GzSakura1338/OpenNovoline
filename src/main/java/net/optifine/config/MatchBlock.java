package net.optifine.config;

import net.minecraft.block.state.BlockStateBase;
import net.minecraft.src.Config;

public class MatchBlock {
   private int[] metadatas;
   private int blockId = -1;

   public boolean matches(int n, int n2) {
      return n != this.blockId ? false : Matches.metadata(n2, this.metadatas);
   }

   public int[] getMetadatas() {
      return this.metadatas;
   }

   public String toString() {
      return "" + this.blockId + ":" + Config.arrayToString(this.metadatas);
   }

   public boolean matches(BlockStateBase blockStateBase) {
      return blockStateBase.getBlockId() != this.blockId ? false : Matches.metadata(blockStateBase.getMetadata(), this.metadatas);
   }

   public void addMetadata(int n) {
      if (this.metadatas != null && n >= 0 && n <= 15) {
         for (int i = 0; i < this.metadatas.length; i++) {
            if (this.metadatas[i] == n) {
               return;
            }
         }

         this.metadatas = Config.addIntToArray(this.metadatas, n);
      }
   }

   public MatchBlock(int blockId, int n) {
      this.metadatas = null;
      this.blockId = blockId;
      if (n >= 0 && n <= 15) {
         this.metadatas = new int[]{n};
      }
   }

   public int getBlockId() {
      return this.blockId;
   }

   public MatchBlock(int blockId, int[] metadatas) {
      this.metadatas = null;
      this.blockId = blockId;
      this.metadatas = metadatas;
   }

   public MatchBlock(int blockId) {
      this.metadatas = null;
      this.blockId = blockId;
   }
}
