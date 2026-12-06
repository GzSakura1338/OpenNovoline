package net.minecraft.client.renderer.tileentity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ReportedException;
import net.minecraft.world.World;

public class TileEntityRendererDispatcher {
   public static TileEntityRendererDispatcher instance = new TileEntityRendererDispatcher();
   public Entity entity;
   public TextureManager renderEngine;
   private FontRenderer fontRenderer;
   public float entityYaw;
   public float entityPitch;
   public World worldObj;
   public double entityY;
   public static double staticPlayerZ;
   private Map<Class<? extends TileEntity>, TileEntitySpecialRenderer<? extends TileEntity>> mapSpecialRenderers = Maps.<Class<? extends TileEntity>, TileEntitySpecialRenderer<? extends TileEntity>>newHashMap();
   public static double staticPlayerY;
   public double entityX;
   public static double staticPlayerX;
   public double entityZ;

   public <T extends TileEntity> TileEntitySpecialRenderer<T> getSpecialRenderer(TileEntity tileEntity) {
      return tileEntity == null ? null : this.getSpecialRendererByClass(tileEntity.getClass());
   }

   public void cacheActiveRenderInfo(World world, TextureManager textureManager, FontRenderer fontRenderer, Entity entity, float f) {
      if (this.worldObj != world) {
         this.setWorld(world);
      }

      this.renderEngine = textureManager;
      this.entity = entity;
      this.fontRenderer = fontRenderer;
      this.entityYaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * f;
      this.entityPitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * f;
      this.entityX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * f;
      this.entityY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * f;
      this.entityZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * f;
   }

   public <T extends TileEntity> TileEntitySpecialRenderer<T> getSpecialRendererByClass(Class<? extends TileEntity> clazz) {
      TileEntitySpecialRenderer tileEntitySpecialRenderer = (TileEntitySpecialRenderer)this.mapSpecialRenderers.get(clazz);
      if (tileEntitySpecialRenderer == null && clazz != TileEntity.class) {
         tileEntitySpecialRenderer = this.getSpecialRendererByClass((Class<? extends TileEntity>)clazz.getSuperclass());
         this.mapSpecialRenderers.put(clazz, tileEntitySpecialRenderer);
      }

      return tileEntitySpecialRenderer;
   }

   private TileEntityRendererDispatcher() {
      this.mapSpecialRenderers.put(TileEntitySign.class, new TileEntitySignRenderer());
      this.mapSpecialRenderers.put(TileEntityMobSpawner.class, new TileEntityMobSpawnerRenderer());
      this.mapSpecialRenderers.put(TileEntityPiston.class, new TileEntityPistonRenderer());
      this.mapSpecialRenderers.put(TileEntityChest.class, new TileEntityChestRenderer());
      this.mapSpecialRenderers.put(TileEntityEnderChest.class, new TileEntityEnderChestRenderer());
      this.mapSpecialRenderers.put(TileEntityEnchantmentTable.class, new TileEntityEnchantmentTableRenderer());
      this.mapSpecialRenderers.put(TileEntityEndPortal.class, new TileEntityEndPortalRenderer());
      this.mapSpecialRenderers.put(TileEntityBeacon.class, new TileEntityBeaconRenderer());
      this.mapSpecialRenderers.put(TileEntitySkull.class, new TileEntitySkullRenderer());
      this.mapSpecialRenderers.put(TileEntityBanner.class, new TileEntityBannerRenderer());

      for (TileEntitySpecialRenderer tileEntitySpecialRenderer : this.mapSpecialRenderers.values()) {
         tileEntitySpecialRenderer.setRendererDispatcher(this);
      }
   }

   public void setWorld(World world) {
      this.worldObj = world;
   }

   public void renderTileEntity(TileEntity tileEntity, float f, int n) {
      if (tileEntity.getDistanceSq(this.entityX, this.entityY, this.entityZ) < tileEntity.getMaxRenderDistanceSquared()) {
         int n2 = this.worldObj.getCombinedLight(tileEntity.getPos(), 0);
         int n3 = n2 % 65536;
         int n4 = n2 / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n3, n4);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         BlockPos pos = tileEntity.getPos();
         this.renderTileEntityAt(tileEntity, pos.getX() - staticPlayerX, pos.getY() - staticPlayerY, pos.getZ() - staticPlayerZ, f, n);
      }
   }

   public void renderTileEntityAt(TileEntity tileEntity, double d, double d2, double d3, float f) {
      this.renderTileEntityAt(tileEntity, d, d2, d3, f, -1);
   }

   public FontRenderer getFontRenderer() {
      return this.fontRenderer;
   }

   public void renderTileEntityAt(TileEntity tileEntity, double d, double d2, double d3, float f, int n) {
      TileEntitySpecialRenderer tileEntitySpecialRenderer = this.getSpecialRenderer(tileEntity);
      if (tileEntitySpecialRenderer != null) {
         try {
            tileEntitySpecialRenderer.renderTileEntityAt(tileEntity, d, d2, d3, f, n);
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Rendering Block Entity");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Block Entity Details");
            tileEntity.addInfoToCrashReport(crashReportCategory);
            throw new ReportedException(crashReport);
         }
      }
   }
}
