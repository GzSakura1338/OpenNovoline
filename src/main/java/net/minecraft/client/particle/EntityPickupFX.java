package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class EntityPickupFX extends EntityFX {
   private Entity entityToPickUp;
   private int maxAge;
   private int age;
   private float yOffset;
   private Entity entityPickingUp;
   private RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();

   public EntityPickupFX(World world, Entity entity, Entity entityPickingUp, float yOffset) {
      super(world, entity.posX, entity.posY, entity.posZ, entity.motionX, entity.motionY, entity.motionZ);
      this.entityToPickUp = entity;
      this.entityPickingUp = entityPickingUp;
      this.maxAge = 3;
      this.yOffset = yOffset;
   }

   @Override
   public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      float f7 = (this.age + f) / this.maxAge;
      f7 *= f7;
      double d = this.entityToPickUp.posX;
      double d2 = this.entityToPickUp.posY;
      double d3 = this.entityToPickUp.posZ;
      double d4 = this.entityPickingUp.lastTickPosX + (this.entityPickingUp.posX - this.entityPickingUp.lastTickPosX) * f;
      double d5 = this.entityPickingUp.lastTickPosY + (this.entityPickingUp.posY - this.entityPickingUp.lastTickPosY) * f + this.yOffset;
      double d6 = this.entityPickingUp.lastTickPosZ + (this.entityPickingUp.posZ - this.entityPickingUp.lastTickPosZ) * f;
      double d7 = d + (d4 - d) * f7;
      double d8 = d2 + (d5 - d2) * f7;
      double d9 = d3 + (d6 - d3) * f7;
      int n = this.getBrightnessForRender(f);
      int n2 = n % 65536;
      int n3 = n / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n2 / 1.0F, n3 / 1.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      d7 -= EntityFX.interpPosX;
      d8 -= EntityFX.interpPosY;
      d9 -= EntityFX.interpPosZ;
      this.renderManager.handleEntity(this.entityToPickUp, (float)d7, (float)d8, (float)d9, this.entityToPickUp.rotationYaw, f);
   }

   @Override
   public int getFXLayer() {
      return 3;
   }

   @Override
   public void onUpdate() {
      this.age++;
      if (this.age == this.maxAge) {
         this.setDead();
      }
   }
}
