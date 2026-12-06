package net.minecraft.client.renderer.entity;

import wtf.novoline.utils.Vec3d;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.model.ModelHorse;
import net.minecraft.client.model.ModelOcelot;
import net.minecraft.client.model.ModelPig;
import net.minecraft.client.model.ModelRabbit;
import net.minecraft.client.model.ModelSheep2;
import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.tileentity.RenderEnderCrystal;
import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.client.renderer.tileentity.RenderWitherSkull;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ReportedException;
import net.minecraft.world.World;
import net.optifine.player.PlayerItemsLayer;
import net.optifine.reflect.Reflector;

public class RenderManager {
   public TextureManager renderEngine;
   public World worldObj;
   public double renderPosY;
   public GameSettings options;
   public float playerViewX;
   public Entity pointedEntity;
   public RenderPlayer playerRenderer;
   public double viewerPosY;
   public float playerViewY;
   private boolean debugBoundingBox;
   public Map entityRenderMap = Maps.newHashMap();
   private Map skinMap = Maps.newHashMap();
   public double renderPosX;
   private boolean renderOutlines = false;
   private FontRenderer textRenderer;
   public Entity livingPlayer;
   public double renderPosZ;
   public double viewerPosZ;
   public double viewerPosX;
   private boolean renderShadow = true;

   public Map getEntityRenderMap() {
      return this.entityRenderMap;
   }

   public void handleEntity(Entity entity, float f) {
      this.handleEntity(entity, f, false);
   }

   public boolean isRenderShadow() {
      return this.renderShadow;
   }

   public void setPlayerViewY(float f) {
      this.playerViewY = f;
   }

   public Map<String, RenderPlayer> getSkinMap() {
      return Collections.unmodifiableMap(this.skinMap);
   }

   public void setEntityRenderMap(Map map) {
      this.entityRenderMap = map;
   }

   public Render getEntityClassRenderObject(Class clazz) {
      Render render = (Render)this.entityRenderMap.get(clazz);
      if (render == null && clazz != Entity.class) {
         render = this.getEntityClassRenderObject(clazz.getSuperclass());
         this.entityRenderMap.put(clazz, render);
      }

      return render;
   }

   public void setDebugBoundingBox(boolean flag) {
      this.debugBoundingBox = flag;
   }

   public void setRenderPosition(double d, double d2, double d3) {
      this.renderPosX = d;
      this.renderPosY = d2;
      this.renderPosZ = d3;
   }

   public void handleEntity(Entity entity, double d, double d2, double d3, float f, float f2) {
      this.handleEntity(entity, d, d2, d3, f, f2, false);
   }

   public void setRenderOutlines(boolean flag) {
      this.renderOutlines = flag;
   }

   public void setRenderShadow(boolean flag) {
      this.renderShadow = flag;
   }

   public RenderManager(TextureManager renderEngine, RenderItem renderItem) {
      this.debugBoundingBox = false;
      this.renderEngine = renderEngine;
      this.entityRenderMap.put(EntityCaveSpider.class, new RenderCaveSpider(this));
      this.entityRenderMap.put(EntitySpider.class, new RenderSpider(this));
      this.entityRenderMap.put(EntityPig.class, new RenderPig(this, new ModelPig(), 0.7F));
      this.entityRenderMap.put(EntitySheep.class, new RenderSheep(this, new ModelSheep2(), 0.7F));
      this.entityRenderMap.put(EntityCow.class, new RenderCow(this, new ModelCow(), 0.7F));
      this.entityRenderMap.put(EntityMooshroom.class, new RenderMooshroom(this, new ModelCow(), 0.7F));
      this.entityRenderMap.put(EntityWolf.class, new RenderWolf(this, new ModelWolf(), 0.5F));
      this.entityRenderMap.put(EntityChicken.class, new RenderChicken(this, new ModelChicken(), 0.3F));
      this.entityRenderMap.put(EntityOcelot.class, new RenderOcelot(this, new ModelOcelot(), 0.4F));
      this.entityRenderMap.put(EntityRabbit.class, new RenderRabbit(this, new ModelRabbit(), 0.3F));
      this.entityRenderMap.put(EntitySilverfish.class, new RenderSilverfish(this));
      this.entityRenderMap.put(EntityEndermite.class, new RenderEndermite(this));
      this.entityRenderMap.put(EntityCreeper.class, new RenderCreeper(this));
      this.entityRenderMap.put(EntityEnderman.class, new RenderEnderman(this));
      this.entityRenderMap.put(EntitySnowman.class, new RenderSnowMan(this));
      this.entityRenderMap.put(EntitySkeleton.class, new RenderSkeleton(this));
      this.entityRenderMap.put(EntityWitch.class, new RenderWitch(this));
      this.entityRenderMap.put(EntityBlaze.class, new RenderBlaze(this));
      this.entityRenderMap.put(EntityPigZombie.class, new RenderPigZombie(this));
      this.entityRenderMap.put(EntityZombie.class, new RenderZombie(this));
      this.entityRenderMap.put(EntitySlime.class, new RenderSlime(this, new ModelSlime(16), 0.25F));
      this.entityRenderMap.put(EntityMagmaCube.class, new RenderMagmaCube(this));
      this.entityRenderMap.put(EntityGiantZombie.class, new RenderGiantZombie(this, new ModelZombie(), 0.5F, 6.0F));
      this.entityRenderMap.put(EntityGhast.class, new RenderGhast(this));
      this.entityRenderMap.put(EntitySquid.class, new RenderSquid(this, new ModelSquid(), 0.7F));
      this.entityRenderMap.put(EntityVillager.class, new RenderVillager(this));
      this.entityRenderMap.put(EntityIronGolem.class, new RenderIronGolem(this));
      this.entityRenderMap.put(EntityBat.class, new RenderBat(this));
      this.entityRenderMap.put(EntityGuardian.class, new RenderGuardian(this));
      this.entityRenderMap.put(EntityDragon.class, new RenderDragon(this));
      this.entityRenderMap.put(EntityEnderCrystal.class, new RenderEnderCrystal(this));
      this.entityRenderMap.put(EntityWither.class, new RenderWither(this));
      this.entityRenderMap.put(Entity.class, new RenderEntity(this));
      this.entityRenderMap.put(EntityPainting.class, new RenderPainting(this));
      this.entityRenderMap.put(EntityItemFrame.class, new RenderItemFrame(this, renderItem));
      this.entityRenderMap.put(EntityLeashKnot.class, new RenderLeashKnot(this));
      this.entityRenderMap.put(EntityArrow.class, new RenderArrow(this));
      this.entityRenderMap.put(EntitySnowball.class, new RenderSnowball(this, Items.snowball, renderItem));
      this.entityRenderMap.put(EntityEnderPearl.class, new RenderSnowball(this, Items.ender_pearl, renderItem));
      this.entityRenderMap.put(EntityEnderEye.class, new RenderSnowball(this, Items.ender_eye, renderItem));
      this.entityRenderMap.put(EntityEgg.class, new RenderSnowball(this, Items.egg, renderItem));
      this.entityRenderMap.put(EntityPotion.class, new RenderPotion(this, renderItem));
      this.entityRenderMap.put(EntityExpBottle.class, new RenderSnowball(this, Items.experience_bottle, renderItem));
      this.entityRenderMap.put(EntityFireworkRocket.class, new RenderSnowball(this, Items.fireworks, renderItem));
      this.entityRenderMap.put(EntityLargeFireball.class, new RenderFireball(this, 2.0F));
      this.entityRenderMap.put(EntitySmallFireball.class, new RenderFireball(this, 0.5F));
      this.entityRenderMap.put(EntityWitherSkull.class, new RenderWitherSkull(this));
      this.entityRenderMap.put(EntityItem.class, new RenderEntityItem(this, renderItem));
      this.entityRenderMap.put(EntityXPOrb.class, new RenderXPOrb(this));
      this.entityRenderMap.put(EntityTNTPrimed.class, new RenderTNTPrimed(this));
      this.entityRenderMap.put(EntityFallingBlock.class, new RenderFallingBlock(this));
      this.entityRenderMap.put(EntityArmorStand.class, new ArmorStandRenderer(this));
      this.entityRenderMap.put(EntityMinecartTNT.class, new RenderTntMinecart(this));
      this.entityRenderMap.put(EntityMinecartMobSpawner.class, new RenderMinecartMobSpawner(this));
      this.entityRenderMap.put(EntityMinecart.class, new RenderMinecart(this));
      this.entityRenderMap.put(EntityBoat.class, new RenderBoat(this));
      this.entityRenderMap.put(EntityFishHook.class, new RenderFish(this));
      this.entityRenderMap.put(EntityHorse.class, new RenderHorse(this, new ModelHorse(), 0.75F));
      this.entityRenderMap.put(EntityLightningBolt.class, new RenderLightningBolt(this));
      this.playerRenderer = new RenderPlayer(this);
      this.skinMap.put("default", this.playerRenderer);
      this.skinMap.put("slim", new RenderPlayer(this, true));
      PlayerItemsLayer.register(this.skinMap);
      if (Reflector.reflectorMethod106.isActive()) {
         Reflector.createObject2(Reflector.reflectorMethod106, this.entityRenderMap);
      }
   }

   public double getDistanceToCamera(double d, double d2, double d3) {
      double d4 = d - this.viewerPosX;
      double d5 = d2 - this.viewerPosY;
      double d6 = d3 - this.viewerPosZ;
      return d4 * d4 + d5 * d5 + d6 * d6;
   }

   public void handleEntity(Entity entity, double d, double d2, double d3, float f, float f2, boolean flag) {
      Render render = null;

      try {
         render = this.getEntityRenderObject(entity);
         if (render != null && this.renderEngine != null) {
            try {
               if (render instanceof RendererLivingEntity) {
                  ((RendererLivingEntity)render).setRenderOutlines(this.renderOutlines);
               }

               render.doRender(entity, d, d2, d3, f, f2);
            } catch (Throwable throwable) {
               throw new ReportedException(CrashReport.makeCrashReport(throwable, "Rendering entity in world"));
            }

            try {
               if (!this.renderOutlines) {
                  render.doRenderShadowAndFire(entity, d, d2, d3, f, f2);
               }
            } catch (Throwable throwable2) {
               throw new ReportedException(CrashReport.makeCrashReport(throwable2, "Post-rendering entity in world"));
            }

            if (this.debugBoundingBox && !entity.isInvisible() && !flag) {
               try {
                  this.renderDebugBoundingBox(entity, d, d2, d3, f, f2);
               } catch (Throwable throwable3) {
                  throw new ReportedException(CrashReport.makeCrashReport(throwable3, "Rendering entity hitbox in world"));
               }
            }
         }
      } catch (Throwable throwable4) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable4, "Rendering entity in world");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Entity being rendered");
         entity.addEntityCrashInfo(crashReportCategory);
         CrashReportCategory crashReportCategory2 = crashReport.makeCategory("Renderer details");
         crashReportCategory2.addCrashSection("Assigned renderer", render);
         crashReportCategory2.addCrashSection("Location", CrashReportCategory.getCoordinateInfo(d, d2, d3));
         crashReportCategory2.addCrashSection("Rotation", f);
         crashReportCategory2.addCrashSection("Delta", f2);
         throw new ReportedException(crashReport);
      }
   }

   public void set(World world) {
      this.worldObj = world;
   }

   public void cacheActiveRenderInfo(World world, FontRenderer fontRenderer, Entity entity, Entity entity2, GameSettings gameSettings, float f) {
      this.worldObj = world;
      this.options = gameSettings;
      this.livingPlayer = entity;
      this.pointedEntity = entity2;
      this.textRenderer = fontRenderer;
      if (entity instanceof EntityLivingBase && ((EntityLivingBase)entity).isPlayerSleeping()) {
         IBlockState iBlockState = world.getBlockState(new BlockPos(entity));
         Block block = iBlockState.getBlock();
         if (Reflector.checkReflectorMethod(Reflector.reflectorMethod18, world, new BlockPos(entity), entity)) {
            EnumFacing enumFacing = (EnumFacing)Reflector.createObject4(block, Reflector.reflectorMethod232, world, new BlockPos(entity));
            int n = enumFacing.getHorizontalIndex();
            this.playerViewY = n * 90 + 180;
            this.playerViewX = 0.0F;
         } else if (block == Blocks.bed) {
            int horizontalIndex = ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getHorizontalIndex();
            this.playerViewY = horizontalIndex * 90 + 180;
            this.playerViewX = 0.0F;
         }
      } else {
         this.playerViewY = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * f;
         this.playerViewX = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * f;
      }

      if (gameSettings.getNumber() == 2) {
         this.playerViewY += 180.0F;
      }

      this.viewerPosX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * f;
      this.viewerPosY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * f;
      this.viewerPosZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * f;
   }

   private void renderDebugBoundingBox(Entity entity, double d, double d2, double d3, float f, float f2) {
      GlStateManager.depthMask(false);
      GlStateManager.disableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.disableCull();
      GlStateManager.disableBlend();
      float f3 = entity.width / 2.0F;
      AxisAlignedBB entityBoundingBox = entity.getEntityBoundingBox();
      AxisAlignedBB axisAlignedBB = new AxisAlignedBB(
         entityBoundingBox.minX - entity.posX + d,
         entityBoundingBox.minY - entity.posY + d2,
         entityBoundingBox.minZ - entity.posZ + d3,
         entityBoundingBox.maxX - entity.posX + d,
         entityBoundingBox.maxY - entity.posY + d2,
         entityBoundingBox.maxZ - entity.posZ + d3
      );
      RenderGlobal.drawOutlinedBoundingBox(axisAlignedBB, 255, 255, 255, 255);
      if (entity instanceof EntityLivingBase) {
         RenderGlobal.drawOutlinedBoundingBox(
            new AxisAlignedBB(d - f3, d2 + entity.getEyeHeight() - 0.01F, d3 - f3, d + f3, d2 + entity.getEyeHeight() + 0.01F, d3 + f3),
            255,
            0,
            0,
            255
         );
      }

      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      Vec3d vec3d = entity.getLook(f2);
      worldRenderer.begin(3, DefaultVertexFormats.POSITION_COLOR);
      worldRenderer.pos(d, d2 + entity.getEyeHeight(), d3).color(0, 0, 255, 255).endVertex();
      worldRenderer.pos(d + vec3d.doubleValue * 2.0, d2 + entity.getEyeHeight() + vec3d.doubleValue3 * 2.0, d3 + vec3d.doubleValue2 * 2.0)
         .color(0, 0, 255, 255)
         .endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.enableLighting();
      GlStateManager.enableCull();
      GlStateManager.disableBlend();
      GlStateManager.depthMask(true);
   }

   public boolean isDebugBoundingBox() {
      return this.debugBoundingBox;
   }

   public FontRenderer getFontRenderer() {
      return this.textRenderer;
   }

   public Render<?> getEntityRenderObject(Entity entity) {
      if (entity instanceof AbstractClientPlayer) {
         String skinType = ((AbstractClientPlayer)entity).getSkinType();
         RenderPlayer renderPlayer = (RenderPlayer)this.skinMap.get(skinType);
         return renderPlayer != null ? renderPlayer : this.playerRenderer;
      } else {
         return this.getEntityClassRenderObject(entity.getClass());
      }
   }

   public void handleEntity(Entity entity, float f, boolean flag) {
      if (entity.ticksExisted == 0) {
         entity.lastTickPosX = entity.posX;
         entity.lastTickPosY = entity.posY;
         entity.lastTickPosZ = entity.posZ;
      }

      double d = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * f;
      double d2 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * f;
      double d3 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * f;
      float f2 = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * f;
      int n = entity.getBrightnessForRender(f);
      if (entity.isBurning()) {
         n = 15728880;
      }

      int n2 = n % 65536;
      int n3 = n / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n2, n3);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.handleEntity(entity, d - this.renderPosX, d2 - this.renderPosY, d3 - this.renderPosZ, f2, f, flag);
   }

   public void renderWitherSkull(Entity entity, float f) {
      double d = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * f;
      double d2 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * f;
      double d3 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * f;
      Render render = this.getEntityRenderObject(entity);
      if (render != null && this.renderEngine != null) {
         int n = entity.getBrightnessForRender(f);
         int n2 = n % 65536;
         int n3 = n / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n2, n3);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         render.renderName(entity, d - this.renderPosX, d2 - this.renderPosY, d3 - this.renderPosZ);
      }
   }

   public boolean shouldRender(Entity entity, ICamera iCamera, double d, double d2, double d3) {
      Render render = this.getEntityRenderObject(entity);
      return render != null && render.shouldRender(entity, iCamera, d, d2, d3);
   }
}
