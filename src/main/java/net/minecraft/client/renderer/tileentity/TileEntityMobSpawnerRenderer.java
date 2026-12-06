package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntityMobSpawner;
import org.lwjgl.opengl.GL11;

public class TileEntityMobSpawnerRenderer extends TileEntitySpecialRenderer<TileEntityMobSpawner> {
   public static void renderMob(MobSpawnerBaseLogic mobSpawnerBaseLogic, double d, double d2, double d3, float f) {
      Entity entity = mobSpawnerBaseLogic.getCachedEntity(mobSpawnerBaseLogic.getSpawnerWorld());
      if (entity != null) {
         float f2 = 0.4375F;
         GL11.glTranslatef(0.0F, 0.4F, 0.0F);
         GL11.glRotatef((float)(mobSpawnerBaseLogic.getPrevMobRotation() + (mobSpawnerBaseLogic.getMobRotation() - mobSpawnerBaseLogic.getPrevMobRotation()) * f) * 10.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -0.4F, 0.0F);
         GL11.glScalef(f2, f2, f2);
         entity.setLocationAndAngles(d, d2, d3, 0.0F, 0.0F);
         Minecraft.getMinecraft().getRenderManager().handleEntity(entity, 0.0, 0.0, 0.0, 0.0F, f);
      }
   }

   public void renderTileEntityAt(TileEntityMobSpawner tileEntityMobSpawner, double d, double d2, double d3, float f, int n) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d + 0.5F, (float)d2, (float)d3 + 0.5F);
      renderMob(tileEntityMobSpawner.getSpawnerBaseLogic(), d, d2, d3, f);
      GL11.glPopMatrix();
   }
}
