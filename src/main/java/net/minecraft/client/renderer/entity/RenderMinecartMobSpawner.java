package net.minecraft.client.renderer.entity;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.tileentity.TileEntityMobSpawnerRenderer;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.init.Blocks;

public class RenderMinecartMobSpawner extends RenderMinecart<EntityMinecartMobSpawner> {
   public RenderMinecartMobSpawner(RenderManager renderManager) {
      super(renderManager);
   }

   public void renderMinecartBlock(EntityMinecartMobSpawner entityMinecartMobSpawner, float f, IBlockState iBlockState) {
      super.renderMinecartBlock(entityMinecartMobSpawner, f, iBlockState);
      if (iBlockState.getBlock() == Blocks.mob_spawner) {
         TileEntityMobSpawnerRenderer.renderMob(entityMinecartMobSpawner.getMobSpawnerLogic(), entityMinecartMobSpawner.posX, entityMinecartMobSpawner.posY, entityMinecartMobSpawner.posZ, f);
      }
   }
}
