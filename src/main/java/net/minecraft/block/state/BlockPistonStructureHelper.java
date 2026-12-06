package net.minecraft.block.state;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockPistonStructureHelper {
   private final BlockPos pistonPos;
   private final EnumFacing moveDirection;
   private final World world;
   private final List<BlockPos> toMove = Lists.<BlockPos>newArrayList();
   private final BlockPos blockToMove;
   private final List<BlockPos> toDestroy = Lists.<BlockPos>newArrayList();

   private void reorderBlocks(int n, int n2) {
      ArrayList arrayList = Lists.newArrayList();
      ArrayList arrayList2 = Lists.newArrayList();
      ArrayList arrayList3 = Lists.newArrayList();
      arrayList.addAll(this.toMove.subList(0, n2));
      arrayList2.addAll(this.toMove.subList(this.toMove.size() - n, this.toMove.size()));
      arrayList3.addAll(this.toMove.subList(n2, this.toMove.size() - n));
      this.toMove.clear();
      this.toMove.addAll(arrayList);
      this.toMove.addAll(arrayList2);
      this.toMove.addAll(arrayList3);
   }

   private boolean canMoveBlock(BlockPos blockPos) {
      Block block = this.world.getBlockState(blockPos).getBlock();
      if (block.getMaterial() == Material.air) {
         return true;
      } else if (!BlockPistonBase.canPush(block, this.world, blockPos, this.moveDirection, false)) {
         return true;
      } else if (blockPos.equals(this.pistonPos)) {
         return true;
      } else if (this.toMove.contains(blockPos)) {
         return true;
      } else {
         int n = 1;
         if (n + this.toMove.size() > 12) {
            return false;
         } else {
            while (block == Blocks.slime_block) {
               BlockPos blockPos2 = blockPos.offset(this.moveDirection.getOpposite(), n);
               block = this.world.getBlockState(blockPos2).getBlock();
               if (block.getMaterial() == Material.air
                  || !BlockPistonBase.canPush(block, this.world, blockPos2, this.moveDirection, false)
                  || blockPos2.equals(this.pistonPos)) {
                  break;
               }

               if (++n + this.toMove.size() > 12) {
                  return false;
               }
            }

            int n2 = 0;

            for (int i = n - 1; i >= 0; i--) {
               this.toMove.add(blockPos.offset(this.moveDirection.getOpposite(), i));
               n2++;
            }

            int n3 = 1;

            while (true) {
               BlockPos blockPos3 = blockPos.offset(this.moveDirection, n3);
               int n4 = this.toMove.indexOf(blockPos3);
               if (n4 > -1) {
                  this.reorderBlocks(n2, n4);

                  for (int j = 0; j <= n4 + n2; j++) {
                     BlockPos blockPos4 = (BlockPos)this.toMove.get(j);
                     if (this.world.getBlockState(blockPos4).getBlock() == Blocks.slime_block && !this.canMoveSlimeBlock(blockPos4)) {
                        return false;
                     }
                  }

                  return true;
               }

               block = this.world.getBlockState(blockPos3).getBlock();
               if (block.getMaterial() == Material.air) {
                  return true;
               }

               if (!BlockPistonBase.canPush(block, this.world, blockPos3, this.moveDirection, true) || blockPos3.equals(this.pistonPos)) {
                  return false;
               }

               if (block.getMobilityFlag() == 1) {
                  this.toDestroy.add(blockPos3);
                  return true;
               }

               if (this.toMove.size() >= 12) {
                  return false;
               }

               this.toMove.add(blockPos3);
               n2++;
               n3++;
            }
         }
      }
   }

   public BlockPistonStructureHelper(World world, BlockPos blockPos, EnumFacing enumFacing, boolean flag) {
      this.world = world;
      this.pistonPos = blockPos;
      if (flag) {
         this.moveDirection = enumFacing;
         this.blockToMove = blockPos.offset(enumFacing);
      } else {
         this.moveDirection = enumFacing.getOpposite();
         this.blockToMove = blockPos.offset(enumFacing, 2);
      }
   }

   public List<BlockPos> getBlocksToDestroy() {
      return this.toDestroy;
   }

   public List<BlockPos> getBlocksToMove() {
      return this.toMove;
   }

   private boolean canMoveSlimeBlock(BlockPos blockPos) {
      for (EnumFacing enumFacing : EnumFacing.values()) {
         if (enumFacing.getAxis() != this.moveDirection.getAxis() && !this.canMoveBlock(blockPos.offset(enumFacing))) {
            return false;
         }
      }

      return true;
   }

   public boolean canMove() {
      this.toMove.clear();
      this.toDestroy.clear();
      Block block = this.world.getBlockState(this.blockToMove).getBlock();
      if (!BlockPistonBase.canPush(block, this.world, this.blockToMove, this.moveDirection, false)) {
         if (block.getMobilityFlag() != 1) {
            return false;
         } else {
            this.toDestroy.add(this.blockToMove);
            return true;
         }
      } else if (!this.canMoveBlock(this.blockToMove)) {
         return false;
      } else {
         for (BlockPos blockPos : this.toMove) {
            if (this.world.getBlockState(blockPos).getBlock() == Blocks.slime_block && !this.canMoveSlimeBlock(blockPos)) {
               return false;
            }
         }

         return true;
      }
   }
}
