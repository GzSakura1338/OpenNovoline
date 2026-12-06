package net.minecraft.world.chunk.storage;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.chunk.NibbleArray;
import net.optifine.reflect.Reflector;

public class ExtendedBlockStorage {
   private int lightRefCount;
   private char[] data;
   private NibbleArray skylightArray;
   private NibbleArray blocklightArray;
   private int blockRefCount;
   private int tickRefCount;

   public void setBlocklightArray(NibbleArray nibbleArray) {
      this.blocklightArray = nibbleArray;
   }

   public void setExtSkylightValue(int n, int n2, int n3, int n4) {
      this.skylightArray.set(n, n2, n3, n4);
   }

   public Block getBlockByExtId(int n, int n2, int n3) {
      return this.get(n, n2, n3).getBlock();
   }

   public IBlockState get(int n, int n2, int n3) {
      IBlockState iBlockState = (IBlockState)Block.BLOCK_STATE_IDS.getByValue(this.data[n2 << 8 | n3 << 4 | n]);
      return iBlockState != null ? iBlockState : Blocks.air.getDefaultState();
   }

   public NibbleArray getBlocklightArray() {
      return this.blocklightArray;
   }

   public void set(int n, int n2, int n3, IBlockState iBlockState) {
      if (Reflector.reflectorClass322.checkObject(iBlockState)) {
         iBlockState = (IBlockState)Reflector.createObject4(iBlockState, Reflector.reflectorMethod93);
      }

      IBlockState iBlockState2 = this.get(n, n2, n3);
      Block block = iBlockState2.getBlock();
      Block block2 = iBlockState.getBlock();
      if (block != Blocks.air) {
         this.blockRefCount--;
         if (block.getTickRandomly()) {
            this.tickRefCount--;
         }
      }

      if (block2 != Blocks.air) {
         this.blockRefCount++;
         if (block2.getTickRandomly()) {
            this.tickRefCount++;
         }
      }

      this.data[n2 << 8 | n3 << 4 | n] = (char)Block.BLOCK_STATE_IDS.get(iBlockState);
   }

   public boolean getNeedsRandomTick() {
      return this.tickRefCount > 0;
   }

   public void setExtBlocklightValue(int n, int n2, int n3, int n4) {
      this.blocklightArray.set(n, n2, n3, n4);
   }

   public int getYLocation() {
      return this.lightRefCount;
   }

   public void setData(char[] cArray) {
      this.data = cArray;
   }

   public NibbleArray getSkylightArray() {
      return this.skylightArray;
   }

   public int getExtBlockMetadata(int n, int n2, int n3) {
      IBlockState iBlockState = this.get(n, n2, n3);
      return iBlockState.getBlock().getMetaFromState(iBlockState);
   }

   public boolean isEmpty() {
      return this.blockRefCount == 0;
   }

   public int getExtBlocklightValue(int n, int n2, int n3) {
      return this.blocklightArray.get(n, n2, n3);
   }

   public ExtendedBlockStorage(int lightRefCount, boolean flag) {
      this.lightRefCount = lightRefCount;
      this.data = new char[4096];
      this.blocklightArray = new NibbleArray();
      if (flag) {
         this.skylightArray = new NibbleArray();
      }
   }

   public void setSkylightArray(NibbleArray nibbleArray) {
      this.skylightArray = nibbleArray;
   }

   public int getExtSkylightValue(int n, int n2, int n3) {
      return this.skylightArray.get(n, n2, n3);
   }

   public void removeInvalidBlocks() {
      List objectList = Block.BLOCK_STATE_IDS.getObjectList();
      int n = objectList.size();
      int n2 = 0;
      int n3 = 0;

      for (int i = 0; i < 16; i++) {
         int n4 = i << 8;

         for (int j = 0; j < 16; j++) {
            int n5 = n4 | j << 4;

            for (int k = 0; k < 16; k++) {
               char c = this.data[n5 | k];
               if (c > 0) {
                  n2++;
                  if (c < n) {
                     IBlockState iBlockState = (IBlockState)objectList.get(c);
                     if (iBlockState != null) {
                        Block block = iBlockState.getBlock();
                        if (block.getTickRandomly()) {
                           n3++;
                        }
                     }
                  }
               }
            }
         }
      }

      this.blockRefCount = n2;
      this.tickRefCount = n3;
   }

   public char[] getData() {
      return this.data;
   }
}
