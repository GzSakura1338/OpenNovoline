package net.minecraft.client.particle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.optifine.reflect.Reflector;

public class EffectRenderer {
   private static final ResourceLocation particleTextures = new ResourceLocation("textures/particle/particles.png");
   private TextureManager renderer;
   private Map particleTypes;
   public World worldObj;
   private List<EntityParticleEmitter> particleEmitters;
   private List[][] fxLayers = new CopyOnWriteArrayList[4][];
   private Random rand;

   public void moveToAlphaLayer(EntityFX entityFX) {
      this.moveToLayer(entityFX, 1, 0);
   }

   private void updateEffectAlphaLayer(List list) {
      CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();

      for (int i = 0; i < list.size(); i++) {
         EntityFX entityFX = (EntityFX)list.get(i);
         this.tickParticle(entityFX);
         if (entityFX.isDead) {
            copyOnWriteArrayList.add(entityFX);
         }
      }

      list.removeAll(copyOnWriteArrayList);
   }

   public void registerParticle(int n, IParticleFactory iParticleFactory) {
      this.particleTypes.put(n, iParticleFactory);
   }

   public void clearEffects(World world) {
      this.worldObj = world;

      for (int i = 0; i < 4; i++) {
         for (int j = 0; j < 2; j++) {
            this.fxLayers[i][j].clear();
         }
      }

      this.particleEmitters.clear();
   }

   public void addEffect(EntityFX entityFX) {
      if (entityFX != null && (!(entityFX instanceof EntityFirework$SparkFX) || Config.isFireworkParticles())) {
         int fxLayer = entityFX.getFXLayer();
         int n = entityFX.getAlpha() != 1.0F ? 0 : 1;
         if (this.fxLayers[fxLayer][n].size() >= 4000) {
            this.fxLayers[fxLayer][n].remove(0);
         }

         if (!(entityFX instanceof Barrier) || !this.checkEntityFX(entityFX, this.fxLayers[fxLayer][n])) {
            this.fxLayers[fxLayer][n].add(entityFX);
         }
      }
   }

   public void renderLitParticles(Entity entity, float f) {
      float f2 = MathHelper.cos(entity.rotationYaw * (float) (Math.PI / 180.0));
      float f3 = MathHelper.sin(entity.rotationYaw * (float) (Math.PI / 180.0));
      float f4 = -f3 * MathHelper.sin(entity.rotationPitch * (float) (Math.PI / 180.0));
      float f5 = f2 * MathHelper.sin(entity.rotationPitch * (float) (Math.PI / 180.0));
      float f6 = MathHelper.cos(entity.rotationPitch * (float) (Math.PI / 180.0));

      for (int i = 0; i < 2; i++) {
         List list = this.fxLayers[3][i];
         if (!list.isEmpty()) {
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();

            for (int j = 0; j < list.size(); j++) {
               EntityFX entityFX = (EntityFX)list.get(j);
               entityFX.renderParticle(worldRenderer, entity, f, f2, f6, f3, f4, f5);
            }
         }
      }
   }

   public EffectRenderer(World worldObj, TextureManager renderer) {
      this.particleEmitters = new CopyOnWriteArrayList();
      this.rand = new Random();
      this.particleTypes = new HashMap();
      this.worldObj = worldObj;
      this.renderer = renderer;

      for (int i = 0; i < 4; i++) {
         this.fxLayers[i] = new CopyOnWriteArrayList[2];

         for (int j = 0; j < 2; j++) {
            this.fxLayers[i][j] = new CopyOnWriteArrayList();
         }
      }

      this.registerVanillaParticles();
   }

   private void moveToLayer(EntityFX entityFX, int n, int n2) {
      for (int i = 0; i < 4; i++) {
         if (this.fxLayers[i][n].contains(entityFX)) {
            this.fxLayers[i][n].remove(entityFX);
            this.fxLayers[i][n2].add(entityFX);
         }
      }
   }

   public void updateEffects() {
      for (int i = 0; i < 4; i++) {
         this.updateEffectLayer(i);
      }

      CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();

      for (EntityParticleEmitter entityParticleEmitter : this.particleEmitters) {
         entityParticleEmitter.onUpdate();
         if (entityParticleEmitter.isDead) {
            copyOnWriteArrayList.add(entityParticleEmitter);
         }
      }

      this.particleEmitters.removeAll(copyOnWriteArrayList);
   }

   public void addBlockDestroyEffects(BlockPos blockPos, IBlockState iBlockState) {
      boolean flag;
      if (Reflector.reflectorMethod12.isActive() && Reflector.reflectorMethod29.isActive()) {
         Block block = iBlockState.getBlock();
         Reflector.checkObject(block, Reflector.reflectorMethod29, this.worldObj, blockPos);
         flag = !Reflector.checkObject(block, Reflector.reflectorMethod29, this.worldObj, blockPos)
            && !Reflector.checkObject(block, Reflector.reflectorMethod12, this.worldObj, blockPos, this);
      } else {
         flag = iBlockState.getBlock().getMaterial() != Material.air;
      }

      if (flag) {
         iBlockState = iBlockState.getBlock().getActualState(iBlockState, this.worldObj, blockPos);
         int n = 4;

         for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
               for (int k = 0; k < n; k++) {
                  double d = blockPos.getX() + (i + 0.5) / n;
                  double d2 = blockPos.getY() + (j + 0.5) / n;
                  double d3 = blockPos.getZ() + (k + 0.5) / n;
                  this.addEffect(
                     new EntityDiggingFX(
                           this.worldObj, d, d2, d3, d - blockPos.getX() - 0.5, d2 - blockPos.getY() - 0.5, d3 - blockPos.getZ() - 0.5, iBlockState
                        )
                        .setBlockPos(blockPos)
                  );
               }
            }
         }
      }
   }

   public void addBlockHitEffects(BlockPos blockPos, EnumFacing enumFacing) {
      IBlockState iBlockState = this.worldObj.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      if (block.getRenderType() != -1) {
         int n = blockPos.getX();
         int n2 = blockPos.getY();
         int n3 = blockPos.getZ();
         float f = 0.1F;
         double d = n + this.rand.nextDouble() * (block.getBlockBoundsMaxX() - block.getBlockBoundsMinX() - f * 2.0F) + f + block.getBlockBoundsMinX();
         double d2 = n2
            + this.rand.nextDouble() * (block.getBlockBoundsMaxY() - block.getBlockBoundsMinY() - f * 2.0F)
            + f
            + block.getBlockBoundsMinY();
         double d3 = n3
            + this.rand.nextDouble() * (block.getBlockBoundsMaxZ() - block.getBlockBoundsMinZ() - f * 2.0F)
            + f
            + block.getBlockBoundsMinZ();
         if (enumFacing == EnumFacing.DOWN) {
            d2 = n2 + block.getBlockBoundsMinY() - f;
         }

         if (enumFacing == EnumFacing.UP) {
            d2 = n2 + block.getBlockBoundsMaxY() + f;
         }

         if (enumFacing == EnumFacing.NORTH) {
            d3 = n3 + block.getBlockBoundsMinZ() - f;
         }

         if (enumFacing == EnumFacing.SOUTH) {
            d3 = n3 + block.getBlockBoundsMaxZ() + f;
         }

         if (enumFacing == EnumFacing.WEST) {
            d = n + block.getBlockBoundsMinX() - f;
         }

         if (enumFacing == EnumFacing.EAST) {
            d = n + block.getBlockBoundsMaxX() + f;
         }

         this.addEffect(
            new EntityDiggingFX(this.worldObj, d, d2, d3, 0.0, 0.0, 0.0, iBlockState).setBlockPos(blockPos).multiplyVelocity(0.2F).multipleParticleScaleBy(0.6F)
         );
      }
   }

   private void registerVanillaParticles() {
      this.registerParticle(EnumParticleTypes.EXPLOSION_NORMAL.getParticleID(), new EntityExplodeFX.Factory());
      this.registerParticle(EnumParticleTypes.WATER_BUBBLE.getParticleID(), new EntityBubbleFX.Factory());
      this.registerParticle(EnumParticleTypes.WATER_SPLASH.getParticleID(), new EntitySplashFX.Factory());
      this.registerParticle(EnumParticleTypes.WATER_WAKE.getParticleID(), new EntityFishWakeFX.Factory());
      this.registerParticle(EnumParticleTypes.WATER_DROP.getParticleID(), new EntityRainFX.Factory());
      this.registerParticle(EnumParticleTypes.SUSPENDED.getParticleID(), new EntitySuspendFX.Factory());
      this.registerParticle(EnumParticleTypes.SUSPENDED_DEPTH.getParticleID(), new EntityAuraFX.Factory());
      this.registerParticle(EnumParticleTypes.CRIT.getParticleID(), new EntityCrit2FX.Factory());
      this.registerParticle(EnumParticleTypes.CRIT_MAGIC.getParticleID(), new EntityCrit2FX.MagicFactory());
      this.registerParticle(EnumParticleTypes.SMOKE_NORMAL.getParticleID(), new EntitySmokeFX.Factory());
      this.registerParticle(EnumParticleTypes.SMOKE_LARGE.getParticleID(), new EntityCritFX$Factory());
      this.registerParticle(EnumParticleTypes.SPELL.getParticleID(), new EntitySpellParticleFX.Factory());
      this.registerParticle(EnumParticleTypes.SPELL_INSTANT.getParticleID(), new EntitySpellParticleFX.InstantFactory());
      this.registerParticle(EnumParticleTypes.SPELL_MOB.getParticleID(), new EntitySpellParticleFX.MobFactory());
      this.registerParticle(EnumParticleTypes.SPELL_MOB_AMBIENT.getParticleID(), new EntitySpellParticleFX.AmbientMobFactory());
      this.registerParticle(EnumParticleTypes.SPELL_WITCH.getParticleID(), new EntitySpellParticleFX.WitchFactory());
      this.registerParticle(EnumParticleTypes.DRIP_WATER.getParticleID(), new EntityDropParticleFX.WaterFactory());
      this.registerParticle(EnumParticleTypes.DRIP_LAVA.getParticleID(), new EntityDropParticleFX.LavaFactory());
      this.registerParticle(EnumParticleTypes.VILLAGER_ANGRY.getParticleID(), new EntityHeartFX.AngryVillagerFactory());
      this.registerParticle(EnumParticleTypes.VILLAGER_HAPPY.getParticleID(), new EntityAuraFX.HappyVillagerFactory());
      this.registerParticle(EnumParticleTypes.TOWN_AURA.getParticleID(), new EntityAuraFX.Factory());
      this.registerParticle(EnumParticleTypes.NOTE.getParticleID(), new EntityNoteFX.Factory());
      this.registerParticle(EnumParticleTypes.PORTAL.getParticleID(), new EntityPortalFX.Factory());
      this.registerParticle(EnumParticleTypes.ENCHANTMENT_TABLE.getParticleID(), new EntityEnchantmentTableParticleFX.EnchantmentTable());
      this.registerParticle(EnumParticleTypes.FLAME.getParticleID(), new EntityFlameFX.Factory());
      this.registerParticle(EnumParticleTypes.LAVA.getParticleID(), new EntityLavaFX.Factory());
      this.registerParticle(EnumParticleTypes.FOOTSTEP.getParticleID(), new EntityFootStepFX.Factory());
      this.registerParticle(EnumParticleTypes.CLOUD.getParticleID(), new EntityCloudFX.Factory());
      this.registerParticle(EnumParticleTypes.REDSTONE.getParticleID(), new EntityReddustFX.Factory());
      this.registerParticle(EnumParticleTypes.SNOWBALL.getParticleID(), new EntityBreakingFX.SnowballFactory());
      this.registerParticle(EnumParticleTypes.SNOW_SHOVEL.getParticleID(), new EntitySnowShovelFX.Factory());
      this.registerParticle(EnumParticleTypes.SLIME.getParticleID(), new EntityBreakingFX.SlimeFactory());
      this.registerParticle(EnumParticleTypes.HEART.getParticleID(), new EntityHeartFX.Factory());
      this.registerParticle(EnumParticleTypes.BARRIER.getParticleID(), new Barrier.Factory());
      this.registerParticle(EnumParticleTypes.ITEM_CRACK.getParticleID(), new EntityBreakingFX.Factory());
      this.registerParticle(EnumParticleTypes.BLOCK_CRACK.getParticleID(), new EntityDiggingFX.Factory());
      this.registerParticle(EnumParticleTypes.BLOCK_DUST.getParticleID(), new EntityBlockDustFX.Factory());
      this.registerParticle(EnumParticleTypes.EXPLOSION_HUGE.getParticleID(), new EntityHugeExplodeFX.Factory());
      this.registerParticle(EnumParticleTypes.EXPLOSION_LARGE.getParticleID(), new EntityLargeExplodeFX.Factory());
      this.registerParticle(EnumParticleTypes.FIREWORKS_SPARK.getParticleID(), new EntityFirework$Factory());
      this.registerParticle(EnumParticleTypes.MOB_APPEARANCE.getParticleID(), new MobAppearance.Factory());
   }

   private void updateEffectLayer(int n) {
      for (int i = 0; i < 2; i++) {
         this.updateEffectAlphaLayer(this.fxLayers[n][i]);
      }
   }

   public String getStatistics() {
      int n = 0;

      for (int i = 0; i < 4; i++) {
         for (int j = 0; j < 2; j++) {
            n += this.fxLayers[i][j].size();
         }
      }

      return "" + n;
   }

   private boolean checkEntityFX(EntityFX entityFX, List<EntityFX> list) {
      for (EntityFX entityFX2 : list) {
         if (entityFX2 instanceof Barrier && entityFX.posX == entityFX2.posX && entityFX.posY == entityFX2.posY && entityFX.posZ == entityFX2.posZ) {
            entityFX2.particleAge = 0;
            return true;
         }
      }

      return false;
   }

   public EntityFX spawnEffectParticle(int n, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      IParticleFactory iParticleFactory = (IParticleFactory)this.particleTypes.get(n);
      if (iParticleFactory != null) {
         EntityFX entityFX = iParticleFactory.getEntityFX(n, this.worldObj, d, d2, d3, d4, d5, d6, nArray);
         if (entityFX != null) {
            this.addEffect(entityFX);
            return entityFX;
         }
      }

      return null;
   }

   public void renderParticles(Entity entity, float f) {
      float rotationX = ActiveRenderInfo.getRotationX();
      float rotationZ = ActiveRenderInfo.getRotationZ();
      float rotationYZ = ActiveRenderInfo.getRotationYZ();
      float rotationXY = ActiveRenderInfo.getRotationXY();
      float rotationXZ = ActiveRenderInfo.getRotationXZ();
      EntityFX.interpPosX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * f;
      EntityFX.interpPosY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * f;
      EntityFX.interpPosZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * f;
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GlStateManager.alphaFunc(516, 0.003921569F);

      for (int i = 0; i < 3; i++) {
         int n = i;

         for (int j = 0; j < 2; j++) {
            if (!this.fxLayers[n][j].isEmpty()) {
               switch (j) {
                  case 0:
                     GlStateManager.depthMask(false);
                     break;
                  case 1:
                     GlStateManager.depthMask(true);
               }

               switch (n) {
                  case 0:
                  default:
                     this.renderer.bindTexture(particleTextures);
                     break;
                  case 1:
                     this.renderer.bindTexture(TextureMap.locationBlocksTexture);
               }

               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               Tessellator tessellator = Tessellator.getInstance();
               WorldRenderer worldRenderer = tessellator.getWorldRenderer();
               worldRenderer.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);

               for (int k = 0; k < this.fxLayers[n][j].size(); k++) {
                  EntityFX entityFX = (EntityFX)this.fxLayers[n][j].get(k);

                  try {
                     entityFX.renderParticle(worldRenderer, entity, f, rotationX, rotationXZ, rotationZ, rotationYZ, rotationXY);
                  } catch (Throwable throwable) {
                     CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Rendering Particle");
                     CrashReportCategory crashReportCategory = crashReport.makeCategory("Particle being rendered");
                     crashReportCategory.addCrashSectionCallable("Particle", entityFX::toString);
                     crashReportCategory.addCrashSectionCallable(
                        "Particle Type",
                        () -> n == 0 ? "MISC_TEXTURE" : (n == 1 ? "TERRAIN_TEXTURE" : (n == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + n))
                     );
                     throw new ReportedException(crashReport);
                  }
               }

               tessellator.draw();
            }
         }
      }

      GlStateManager.depthMask(true);
      GlStateManager.disableBlend();
      GlStateManager.alphaFunc(516, 0.1F);
   }

   public void addBlockHitEffects(BlockPos blockPos, MovingObjectPosition movingObjectPosition) {
      Block block = this.worldObj.getBlockState(blockPos).getBlock();
      boolean flag = Reflector.checkObject(block, Reflector.reflectorMethod19, this.worldObj, movingObjectPosition, this);
      if (block != null && !flag) {
         this.addBlockHitEffects(blockPos, movingObjectPosition.sideHit);
      }
   }

   public void emitParticleAtEntity(Entity entity, EnumParticleTypes enumParticleTypes) {
      this.particleEmitters.add(new EntityParticleEmitter(this.worldObj, entity, enumParticleTypes));
   }

   public void moveToNoAlphaLayer(EntityFX entityFX) {
      this.moveToLayer(entityFX, 0, 1);
   }

   private void tickParticle(EntityFX entityFX) {
      try {
         entityFX.onUpdate();
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Ticking Particle");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Particle being ticked");
         int fxLayer = entityFX.getFXLayer();
         crashReportCategory.addCrashSectionCallable("Particle", entityFX::toString);
         crashReportCategory.addCrashSectionCallable(
            "Particle Type", () -> fxLayer == 0 ? "MISC_TEXTURE" : (fxLayer == 1 ? "TERRAIN_TEXTURE" : (fxLayer == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + fxLayer))
         );
         throw new ReportedException(crashReport);
      }
   }
}
