package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureNetherBridgePieces;

public class StructureNetherBridgePiecesCorridor extends StructureNetherBridgePieces.Piece {
   private boolean hasChest;

   public StructureNetherBridgePiecesCorridor() {
   }

   @Override
   public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
      this.getNextComponentZ((StructureNetherBridgePieces.Start)structureComponent, list, random, 0, 1, true);
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 4, 1, 4, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 2, 0, 4, 5, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 2, 0, 0, 5, 4, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 3, 1, 0, 4, 1, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 3, 3, 0, 4, 3, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 4, 2, 0, 4, 5, 0, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 2, 4, 4, 5, 4, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 3, 4, 1, 4, 4, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 3, 3, 4, 3, 4, 4, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      if (this.hasChest && structureBoundingBox.isVecInside(new BlockPos(this.getXWithOffset(1, 3), this.getYWithOffset(2), this.getZWithOffset(1, 3)))) {
         this.hasChest = false;
         this.generateChestContents(world, structureBoundingBox, random, 1, 2, 3, StructureNetherBridgePieces.Piece.fortressChestContents, 2 + random.nextInt(4));
      }

      this.fillWithBlocks(world, structureBoundingBox, 0, 6, 0, 4, 6, 4, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);

      for (int i = 0; i <= 4; i++) {
         for (int j = 0; j <= 4; j++) {
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), i, -1, j, structureBoundingBox);
         }
      }

      return true;
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
      super.readStructureFromNBT(nbtTagCompound);
      this.hasChest = nbtTagCompound.getBoolean("Chest");
   }

   public static StructureNetherBridgePiecesCorridor createPiece(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
      StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, 0, 0, 5, 7, 5, enumFacing);
      return StructureNetherBridgePieces.Piece.isAboveGround(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
         ? new StructureNetherBridgePiecesCorridor(n4, random, structureBoundingBox, enumFacing)
         : null;
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
      super.writeStructureToNBT(nbtTagCompound);
      nbtTagCompound.setBoolean("Chest", this.hasChest);
   }

   public StructureNetherBridgePiecesCorridor(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
      super(componentType);
      this.coordBaseMode = coordBaseMode;
      this.boundingBox = boundingBox;
      this.hasChest = random.nextInt(3) == 0;
   }
}
