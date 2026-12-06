package net.optifine;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;

public class DynamicLight {
   private double lastPosX;
   private Set<BlockPos> setLitChunkPos;
   private long timeCheckMs;
   private boolean underwater;
   private double lastPosZ;
   private double lastPosY;
   private double offsetY;
   private int lastLightLevel;
   private Entity entity = null;
   private BlockPos.MutableBlockPos blockPosMutable;

   public double getOffsetY() {
      return this.offsetY;
   }

   public double getLastPosZ() {
      return this.lastPosZ;
   }

   public double getLastPosX() {
      return this.lastPosX;
   }

   public int getLastLightLevel() {
      return this.lastLightLevel;
   }

   public DynamicLight(Entity entity) {
      this.offsetY = 0.0;
      this.lastPosX = -2.1474836E9F;
      this.lastPosY = -2.1474836E9F;
      this.lastPosZ = -2.1474836E9F;
      this.lastLightLevel = 0;
      this.underwater = false;
      this.timeCheckMs = 0L;
      this.setLitChunkPos = new HashSet();
      this.blockPosMutable = new BlockPos.MutableBlockPos();
      this.entity = entity;
      this.offsetY = entity.getEyeHeight();
   }

   private void updateChunkLight(RenderChunk renderChunk, Set<BlockPos> set, Set<BlockPos> set2) {
      if (renderChunk != null) {
         CompiledChunk compiledChunk = renderChunk.getCompiledChunk();
         if (compiledChunk != null && !compiledChunk.isEmpty()) {
            renderChunk.setNeedsUpdate(true);
         }

         BlockPos position = renderChunk.getPosition();
         if (set != null) {
            set.remove(position);
         }

         if (set2 != null) {
            set2.add(position);
         }
      }
   }

   public boolean isUnderwater() {
      return this.underwater;
   }

   public void update(RenderGlobal renderGlobal) {
      if (Config.isDynamicLightsFast()) {
         long l = System.currentTimeMillis();
         if (l < this.timeCheckMs + 500L) {
            return;
         }

         this.timeCheckMs = l;
      }

      double d = this.entity.posX - 0.5;
      double d2 = this.entity.posY - 0.5 + this.offsetY;
      double d3 = this.entity.posZ - 0.5;
      int n = DynamicLights.getLightLevel(this.entity);
      double d4 = d - this.lastPosX;
      double d5 = d2 - this.lastPosY;
      double d6 = d3 - this.lastPosZ;
      double d7 = 0.1;
      if (Math.abs(d4) > d7 || Math.abs(d5) > d7 || Math.abs(d6) > d7 || this.lastLightLevel != n) {
         this.lastPosX = d;
         this.lastPosY = d2;
         this.lastPosZ = d3;
         this.lastLightLevel = n;
         this.underwater = false;
         WorldClient world = renderGlobal.getWorld();
         if (world != null) {
            this.blockPosMutable.set(MathHelper.floor_double(d), MathHelper.floor_double(d2), MathHelper.floor_double(d3));
            IBlockState iBlockState = world.getBlockState(this.blockPosMutable);
            Block block = iBlockState.getBlock();
            this.underwater = block == Blocks.water;
         }

         HashSet hashSet = new HashSet();
         if (n > 0) {
            EnumFacing enumFacing = (MathHelper.floor_double(d) & 15) >= 8 ? EnumFacing.EAST : EnumFacing.WEST;
            EnumFacing enumFacing2 = (MathHelper.floor_double(d2) & 15) >= 8 ? EnumFacing.UP : EnumFacing.DOWN;
            EnumFacing enumFacing3 = (MathHelper.floor_double(d3) & 15) >= 8 ? EnumFacing.SOUTH : EnumFacing.NORTH;
            BlockPos blockPos = new BlockPos(d, d2, d3);
            RenderChunk renderChunk = renderGlobal.getRenderChunk(blockPos);
            RenderChunk renderChunk2 = renderGlobal.computeRenderChunk(renderChunk, enumFacing);
            RenderChunk renderChunk3 = renderGlobal.computeRenderChunk(renderChunk, enumFacing3);
            RenderChunk renderChunk4 = renderGlobal.computeRenderChunk(renderChunk2, enumFacing3);
            RenderChunk renderChunk5 = renderGlobal.computeRenderChunk(renderChunk, enumFacing2);
            RenderChunk renderChunk6 = renderGlobal.computeRenderChunk(renderChunk5, enumFacing);
            RenderChunk renderChunk7 = renderGlobal.computeRenderChunk(renderChunk5, enumFacing3);
            RenderChunk renderChunk8 = renderGlobal.computeRenderChunk(renderChunk6, enumFacing3);
            this.updateChunkLight(renderChunk, this.setLitChunkPos, hashSet);
            this.updateChunkLight(renderChunk2, this.setLitChunkPos, hashSet);
            this.updateChunkLight(renderChunk3, this.setLitChunkPos, hashSet);
            this.updateChunkLight(renderChunk4, this.setLitChunkPos, hashSet);
            this.updateChunkLight(renderChunk5, this.setLitChunkPos, hashSet);
            this.updateChunkLight(renderChunk6, this.setLitChunkPos, hashSet);
            this.updateChunkLight(renderChunk7, this.setLitChunkPos, hashSet);
            this.updateChunkLight(renderChunk8, this.setLitChunkPos, hashSet);
         }

         this.updateLitChunks(renderGlobal);
         this.setLitChunkPos = hashSet;
      }
   }

   public double getLastPosY() {
      return this.lastPosY;
   }

   public String toString() {
      return "Entity: " + this.entity + ", offsetY: " + this.offsetY;
   }

   public void updateLitChunks(RenderGlobal renderGlobal) {
      for (BlockPos blockPos : this.setLitChunkPos) {
         RenderChunk renderChunk = renderGlobal.getRenderChunk(blockPos);
         this.updateChunkLight(renderChunk, (Set<BlockPos>)null, (Set<BlockPos>)null);
      }
   }

   public Entity getEntity() {
      return this.entity;
   }
}
