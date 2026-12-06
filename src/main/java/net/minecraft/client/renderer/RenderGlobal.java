package net.minecraft.client.renderer;

import net.minecraft.client.entity.EntityPlayerSP;
import net.optifine.render.RenderInfoLazy;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.module.Modules;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
import net.minecraft.client.renderer.chunk.ListChunkFactory;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.chunk.VboChunkFactory;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemRecord;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Matrix4f;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vector3d;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import net.optifine.CustomColors;
import net.optifine.CustomSky;
import net.optifine.DynamicLights;
import net.optifine.Lagometer;
import net.optifine.RandomEntities;
import net.optifine.reflect.Reflector;
import net.optifine.render.CloudRenderer;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersRender;
import net.optifine.shaders.ShadowUtils;
import net.optifine.util.ChunkUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;
import wtf.novoline.module.Module;
import wtf.novoline.module.player.Freecam;

public class RenderGlobal implements IWorldAccess, IResourceManagerReloadListener {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation locationMoonPhasesPng = new ResourceLocation("textures/environment/moon_phases.png");
   private static final ResourceLocation locationSunPng = new ResourceLocation("textures/environment/sun.png");
   private static final ResourceLocation locationCloudsPng = new ResourceLocation("textures/environment/clouds.png");
   private static final ResourceLocation locationEndSkyPng = new ResourceLocation("textures/environment/end_sky.png");
   private static final ResourceLocation locationForcefieldPng = new ResourceLocation("textures/misc/forcefield.png");
   public static String[] textArray = new String[2];
   private static final Set<EnumFacing> SET_ALL_FACINGS = Collections.unmodifiableSet(new HashSet(Arrays.asList(EnumFacing.VALUES)));
   private double doubleValue;
   private boolean debugFixTerrainFrustum;
   private final List<RenderGlobal.ContainerLocalRenderInformation> renderInfosShadow;
   private int frustumUpdatePosChunkZ;
   private double lastViewEntityYaw;
   private final ChunkRenderDispatcher renderDispatcher;
   private int countEntitiesRendered;
   private Framebuffer entityOutlineFramebuffer;
   private double lastViewEntityZ;
   private int renderEntitiesStartupCounter;
   private int renderDistance;
   private final Vector3d debugTerrainFrustumPosition;
   private double frustumUpdatePosX;
   public final Map<Integer, DestroyBlockProgress> damagedBlocks;
   private int glSkyList;
   private Set<RenderChunk> chunksToUpdate = Sets.<RenderChunk>newLinkedHashSet();
   private double doubleValue2;
   public boolean displayListEntitiesDirty;
   public Entity renderedEntity;
   private double lastViewEntityPitch;
   private final Deque<RenderGlobal.ContainerLocalRenderInformation> visibilityDeque;
   private final List<RenderGlobal.ContainerLocalRenderInformation> renderInfosTileEntitiesNormal;
   private ChunkRenderContainer renderContainer;
   private int frustumUpdatePosChunkX;
   private double frustumUpdatePosZ;
   private int renderDistanceChunks;
   private double lastViewEntityX;
   private final List<RenderGlobal.ContainerLocalRenderInformation> renderInfosEntitiesNormal;
   private final Set setTileEntities;
   public Set<RenderChunk> chunksToUpdateForced;
   private WorldClient theWorld;
   private VertexBuffer starVBO;
   public Set<RenderChunk> chunksToResortTransparency;
   private final Map<BlockPos, PositionedSoundRecord> mapSoundPositions;
   private double lastViewEntityY;
   private VertexBuffer skyVBO;
   private int renderDistanceSq;
   public IRenderChunkFactory renderChunkFactory;
   private int countEntitiesHidden;
   private int frustumUpdatePosChunkY;
   private int cloudTickCounter;
   private final List<RenderGlobal.ContainerLocalRenderInformation> renderInfosNormal;
   private VertexBuffer sky2VBO;
   private List<RenderGlobal.ContainerLocalRenderInformation> renderInfosEntities;
   private final List<RenderGlobal.ContainerLocalRenderInformation> renderInfosTileEntitiesShadow;
   public static boolean flag;
   public final Minecraft mc;
   private final TextureAtlasSprite[] destroyBlockIcons;
   private final VertexFormat vertexBufferFormat;
   private final CloudRenderer cloudRenderer;
   private int starGLCallList;
   private final TextureManager renderEngine;
   private int countEntitiesTotal;
   private ClippingHelper debugFixedClippingHelper;
   private double frustumUpdatePosY;
   private List<RenderGlobal.ContainerLocalRenderInformation> renderInfos = Lists.<RenderGlobal.ContainerLocalRenderInformation>newArrayListWithCapacity(69696);
   private List<RenderGlobal.ContainerLocalRenderInformation> renderInfosTileEntities;
   private int glSkyList2;
   private int countTileEntitiesRendered;
   private final RenderManager renderManager;
   private ShaderGroup entityOutlineShader;
   private boolean vboEnabled;
   private final Vector4f[] debugTerrainMatrix;
   public ViewFrustum viewFrustum;
   private final List<RenderGlobal.ContainerLocalRenderInformation> renderInfosEntitiesShadow;
   private double doubleValue3;

   public void renderWorldBorder(Entity entity, float f) {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      WorldBorder worldBorder = this.theWorld.getWorldBorder();
      double d = this.mc.gameSettings.renderDistanceChunks * 16;
      if (entity.posX >= worldBorder.maxX() - d || entity.posX <= worldBorder.minX() + d || entity.posZ >= worldBorder.maxZ() - d || entity.posZ <= worldBorder.minZ() + d) {
         double d2 = 1.0 - worldBorder.getClosestDistance(entity) / d;
         d2 = Math.pow(d2, 4.0);
         double d3 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * f;
         double d4 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * f;
         double d5 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * f;
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         this.renderEngine.bindTexture(locationForcefieldPng);
         GlStateManager.depthMask(false);
         GL11.glPushMatrix();
         int id = worldBorder.getStatus().getID();
         float f2 = (id >> 16 & 0xFF) / 255.0F;
         float f3 = (id >> 8 & 0xFF) / 255.0F;
         float f4 = (id & 0xFF) / 255.0F;
         GlStateManager.color(f2, f3, f4, (float)d2);
         GlStateManager.doPolygonOffset(-3.0F, -3.0F);
         GlStateManager.enablePolygonOffset();
         GlStateManager.alphaFunc(516, 0.1F);
         GlStateManager.enableAlpha();
         GlStateManager.disableCull();
         float f5 = (float)(Sys.getTime() * 1000L / Sys.getTimerResolution() % 3000L) / 3000.0F;
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
         worldRenderer.setTranslation(-d3, -d4, -d5);
         double d6 = Math.max(MathHelper.floor_double(d5 - d), worldBorder.minZ());
         double d7 = Math.min(MathHelper.ceiling_double_int(d5 + d), worldBorder.maxZ());
         if (d3 > worldBorder.maxX() - d) {
            float f6 = 0.0F;

            for (double d8 = d6; d8 < d7; f6 += 0.5F) {
               double d9 = Math.min(1.0, d7 - d8);
               float f7 = (float)d9 * 0.5F;
               worldRenderer.pos(worldBorder.maxX(), 256.0, d8).tex(f5 + f6, f5 + 0.0F).endVertex();
               worldRenderer.pos(worldBorder.maxX(), 256.0, d8 + d9).tex(f5 + f7 + f6, f5 + 0.0F).endVertex();
               worldRenderer.pos(worldBorder.maxX(), 0.0, d8 + d9).tex(f5 + f7 + f6, f5 + 128.0F).endVertex();
               worldRenderer.pos(worldBorder.maxX(), 0.0, d8).tex(f5 + f6, f5 + 128.0F).endVertex();
               d8++;
            }
         }

         if (d3 < worldBorder.minX() + d) {
            float f8 = 0.0F;

            for (double d10 = d6; d10 < d7; f8 += 0.5F) {
               double d11 = Math.min(1.0, d7 - d10);
               float f9 = (float)d11 * 0.5F;
               worldRenderer.pos(worldBorder.minX(), 256.0, d10).tex(f5 + f8, f5 + 0.0F).endVertex();
               worldRenderer.pos(worldBorder.minX(), 256.0, d10 + d11).tex(f5 + f9 + f8, f5 + 0.0F).endVertex();
               worldRenderer.pos(worldBorder.minX(), 0.0, d10 + d11).tex(f5 + f9 + f8, f5 + 128.0F).endVertex();
               worldRenderer.pos(worldBorder.minX(), 0.0, d10).tex(f5 + f8, f5 + 128.0F).endVertex();
               d10++;
            }
         }

         d6 = Math.max(MathHelper.floor_double(d3 - d), worldBorder.minX());
         d7 = Math.min(MathHelper.ceiling_double_int(d3 + d), worldBorder.maxX());
         if (d5 > worldBorder.maxZ() - d) {
            float f10 = 0.0F;

            for (double d12 = d6; d12 < d7; f10 += 0.5F) {
               double d13 = Math.min(1.0, d7 - d12);
               float f11 = (float)d13 * 0.5F;
               worldRenderer.pos(d12, 256.0, worldBorder.maxZ()).tex(f5 + f10, f5 + 0.0F).endVertex();
               worldRenderer.pos(d12 + d13, 256.0, worldBorder.maxZ()).tex(f5 + f11 + f10, f5 + 0.0F).endVertex();
               worldRenderer.pos(d12 + d13, 0.0, worldBorder.maxZ()).tex(f5 + f11 + f10, f5 + 128.0F).endVertex();
               worldRenderer.pos(d12, 0.0, worldBorder.maxZ()).tex(f5 + f10, f5 + 128.0F).endVertex();
               d12++;
            }
         }

         if (d5 < worldBorder.minZ() + d) {
            float f12 = 0.0F;

            for (double d14 = d6; d14 < d7; f12 += 0.5F) {
               double d15 = Math.min(1.0, d7 - d14);
               float f13 = (float)d15 * 0.5F;
               worldRenderer.pos(d14, 256.0, worldBorder.minZ()).tex(f5 + f12, f5 + 0.0F).endVertex();
               worldRenderer.pos(d14 + d15, 256.0, worldBorder.minZ()).tex(f5 + f13 + f12, f5 + 0.0F).endVertex();
               worldRenderer.pos(d14 + d15, 0.0, worldBorder.minZ()).tex(f5 + f13 + f12, f5 + 128.0F).endVertex();
               worldRenderer.pos(d14, 0.0, worldBorder.minZ()).tex(f5 + f12, f5 + 128.0F).endVertex();
               d14++;
            }
         }

         tessellator.draw();
         worldRenderer.setTranslation(0.0, 0.0, 0.0);
         GlStateManager.enableCull();
         GlStateManager.disableAlpha();
         GlStateManager.doPolygonOffset(0.0F, 0.0F);
         GlStateManager.disablePolygonOffset();
         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
         GL11.glPopMatrix();
         GlStateManager.depthMask(true);
      }
   }

   public int getCountTileEntitiesRendered() {
      return this.countTileEntitiesRendered;
   }

   @Override
   public void markBlockRangeForRenderUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
      this.markBlocksForUpdate(n - 1, n2 - 1, n3 - 1, n4 + 1, n5 + 1, n6 + 1);
   }

   @Override
   public void notifyLightSet(BlockPos blockPos) {
      int n = blockPos.getX();
      int n2 = blockPos.getY();
      int n3 = blockPos.getZ();
      this.markBlocksForUpdate(n - 1, n2 - 1, n3 - 1, n + 1, n2 + 1, n3 + 1);
   }

   @Override
   public void onEntityAdded(Entity entity) {
      RandomEntities.entityLoaded(entity, this.theWorld);
      if (Config.isDynamicLights()) {
         DynamicLights.entityAdded(entity, this);
      }
   }

   private void fixTerrainFrustum(double d, double d2, double d3) {
      this.debugFixedClippingHelper = new ClippingHelperImpl();
      ((ClippingHelperImpl)this.debugFixedClippingHelper).init();
      Matrix4f matrix4f = new Matrix4f(this.debugFixedClippingHelper.modelviewMatrix);
      matrix4f.transpose();
      Matrix4f matrix4f2 = new Matrix4f(this.debugFixedClippingHelper.projectionMatrix);
      matrix4f2.transpose();
      Matrix4f matrix4f3 = new Matrix4f();
      Matrix4f.mul(matrix4f2, matrix4f, matrix4f3);
      matrix4f3.invert();
      this.debugTerrainFrustumPosition.x = d;
      this.debugTerrainFrustumPosition.y = d2;
      this.debugTerrainFrustumPosition.z = d3;
      this.debugTerrainMatrix[0] = new Vector4f(-1.0F, -1.0F, -1.0F, 1.0F);
      this.debugTerrainMatrix[1] = new Vector4f(1.0F, -1.0F, -1.0F, 1.0F);
      this.debugTerrainMatrix[2] = new Vector4f(1.0F, 1.0F, -1.0F, 1.0F);
      this.debugTerrainMatrix[3] = new Vector4f(-1.0F, 1.0F, -1.0F, 1.0F);
      this.debugTerrainMatrix[4] = new Vector4f(-1.0F, -1.0F, 1.0F, 1.0F);
      this.debugTerrainMatrix[5] = new Vector4f(1.0F, -1.0F, 1.0F, 1.0F);
      this.debugTerrainMatrix[6] = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.debugTerrainMatrix[7] = new Vector4f(-1.0F, 1.0F, 1.0F, 1.0F);

      for (int i = 0; i < 8; i++) {
         Matrix4f.transform(matrix4f3, this.debugTerrainMatrix[i], this.debugTerrainMatrix[i]);
         this.debugTerrainMatrix[i].x = this.debugTerrainMatrix[i].x / this.debugTerrainMatrix[i].w;
         this.debugTerrainMatrix[i].y = this.debugTerrainMatrix[i].y / this.debugTerrainMatrix[i].w;
         this.debugTerrainMatrix[i].z = this.debugTerrainMatrix[i].z / this.debugTerrainMatrix[i].w;
         this.debugTerrainMatrix[i].w = 1.0F;
      }
   }

   @Override
   public void broadcastSound(int n, BlockPos blockPos, int n2) {
      switch (n) {
         case 1013:
         case 1018:
            if (this.mc.getRenderViewEntity() != null) {
               double d = blockPos.getX() - this.mc.getRenderViewEntity().posX;
               double d2 = blockPos.getY() - this.mc.getRenderViewEntity().posY;
               double d3 = blockPos.getZ() - this.mc.getRenderViewEntity().posZ;
               double d4 = Math.sqrt(d * d + d2 * d2 + d3 * d3);
               double d5 = this.mc.getRenderViewEntity().posX;
               double d6 = this.mc.getRenderViewEntity().posY;
               double d7 = this.mc.getRenderViewEntity().posZ;
               if (d4 > 0.0) {
                  d5 += d / d4 * 2.0;
                  d6 += d2 / d4 * 2.0;
                  d7 += d3 / d4 * 2.0;
               }

               if (n == 1013) {
                  this.theWorld.playSound(d5, d6, d7, "mob.wither.spawn", 1.0F, 1.0F, false);
               } else {
                  this.theWorld.playSound(d5, d6, d7, "mob.enderdragon.end", 5.0F, 1.0F, false);
               }
            }
      }
   }

   private void preRenderDamagedBlocks() {
      GlStateManager.tryBlendFuncSeparate(774, 768, 1, 0);
      GlStateManager.enableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.5F);
      GlStateManager.doPolygonOffset(-3.0F, -3.0F);
      GlStateManager.enablePolygonOffset();
      GlStateManager.alphaFunc(516, 0.1F);
      GlStateManager.enableAlpha();
      GL11.glPushMatrix();
      if (Shaders.shaderPackLoaded) {
         ShadersRender.beginBlockDamage();
      }
   }

   public void drawBlockDamageTexture(Tessellator tessellator, WorldRenderer worldRenderer, Entity entity, float f) {
      double d = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * f;
      double d2 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * f;
      double d3 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * f;
      if (!this.damagedBlocks.isEmpty()) {
         this.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
         this.preRenderDamagedBlocks();
         worldRenderer.begin(7, DefaultVertexFormats.BLOCK);
         worldRenderer.setTranslation(-d, -d2, -d3);
         worldRenderer.noColor();
         Iterator iterator = this.damagedBlocks.values().iterator();

         while (iterator.hasNext()) {
            DestroyBlockProgress destroyBlockProgress = (DestroyBlockProgress)iterator.next();
            BlockPos position = destroyBlockProgress.getPosition();
            double d4 = position.getX() - d;
            double d5 = position.getY() - d2;
            double d6 = position.getZ() - d3;
            Block block = this.theWorld.getBlockState(position).getBlock();
            boolean flag2;
            if (Reflector.reflectorMethod81.isActive()) {
               boolean flag = block instanceof BlockChest || block instanceof BlockEnderChest || block instanceof BlockSign || block instanceof BlockSkull;
               if (!flag) {
                  TileEntity tileEntity = this.theWorld.getTileEntity(position);
                  if (tileEntity != null) {
                     flag = Reflector.checkObject(tileEntity, Reflector.reflectorMethod81);
                  }
               }

               flag2 = !flag;
            } else {
               flag2 = !(block instanceof BlockChest) && !(block instanceof BlockEnderChest) && !(block instanceof BlockSign) && !(block instanceof BlockSkull);
            }

            if (flag2) {
               if (d4 * d4 + d5 * d5 + d6 * d6 > 1024.0) {
                  iterator.remove();
               } else {
                  IBlockState iBlockState = this.theWorld.getBlockState(position);
                  if (iBlockState.getBlock().getMaterial() != Material.air) {
                     int partialBlockDamage = destroyBlockProgress.getPartialBlockDamage();
                     TextureAtlasSprite textureAtlasSprite = this.destroyBlockIcons[partialBlockDamage];
                     BlockRendererDispatcher blockRendererDispatcher = this.mc.getBlockRendererDispatcher();
                     blockRendererDispatcher.renderBlockDamage(iBlockState, position, textureAtlasSprite, this.theWorld);
                  }
               }
            }
         }

         tessellator.draw();
         worldRenderer.setTranslation(0.0, 0.0, 0.0);
         this.postRenderDamagedBlocks();
      }
   }

   @Override
   public void playAuxSFX(EntityPlayer entityPlayer, int n, BlockPos blockPos, int n2) {
      Random random = this.theWorld.rand;
      switch (n) {
         case 1000:
            this.theWorld.playSoundAtPos(blockPos, "random.click", 1.0F, 1.0F, false);
            break;
         case 1001:
            this.theWorld.playSoundAtPos(blockPos, "random.click", 1.0F, 1.2F, false);
            break;
         case 1002:
            this.theWorld.playSoundAtPos(blockPos, "random.bow", 1.0F, 1.2F, false);
            break;
         case 1003:
            this.theWorld.playSoundAtPos(blockPos, "random.door_open", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1004:
            this.theWorld.playSoundAtPos(blockPos, "random.fizz", 0.5F, 2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F, false);
            break;
         case 1005:
            if (Item.getItemById(n2) instanceof ItemRecord) {
               this.theWorld.playRecord(blockPos, "records." + ((ItemRecord)Item.getItemById(n2)).recordName);
            } else {
               this.theWorld.playRecord(blockPos, null);
            }
            break;
         case 1006:
            this.theWorld.playSoundAtPos(blockPos, "random.door_close", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1007:
            this.theWorld.playSoundAtPos(blockPos, "mob.ghast.charge", 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1008:
            this.theWorld.playSoundAtPos(blockPos, "mob.ghast.fireball", 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1009:
            this.theWorld.playSoundAtPos(blockPos, "mob.ghast.fireball", 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1010:
            this.theWorld.playSoundAtPos(blockPos, "mob.zombie.wood", 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1011:
            this.theWorld.playSoundAtPos(blockPos, "mob.zombie.metal", 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1012:
            this.theWorld.playSoundAtPos(blockPos, "mob.zombie.woodbreak", 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1014:
            this.theWorld.playSoundAtPos(blockPos, "mob.wither.shoot", 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1015:
            this.theWorld.playSoundAtPos(blockPos, "mob.bat.takeoff", 0.05F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1016:
            this.theWorld.playSoundAtPos(blockPos, "mob.zombie.infect", 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1017:
            this.theWorld.playSoundAtPos(blockPos, "mob.zombie.unfect", 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1020:
            this.theWorld.playSoundAtPos(blockPos, "random.anvil_break", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1021:
            this.theWorld.playSoundAtPos(blockPos, "random.anvil_use", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1022:
            this.theWorld.playSoundAtPos(blockPos, "random.anvil_land", 0.3F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 2000:
            int n3 = n2 % 3 - 1;
            int n4 = n2 / 3 % 3 - 1;
            double d = blockPos.getX() + n3 * 0.6 + 0.5;
            double d2 = blockPos.getY() + 0.5;
            double d3 = blockPos.getZ() + n4 * 0.6 + 0.5;

            for (int i = 0; i < 10; i++) {
               double d4 = random.nextDouble() * 0.2 + 0.01;
               double d5 = d + n3 * 0.01 + (random.nextDouble() - 0.5) * n4 * 0.5;
               double d6 = d2 + (random.nextDouble() - 0.5) * 0.5;
               double d7 = d3 + n4 * 0.01 + (random.nextDouble() - 0.5) * n3 * 0.5;
               double d8 = n3 * d4 + random.nextGaussian() * 0.01;
               double d9 = -0.03 + random.nextGaussian() * 0.01;
               double d10 = n4 * d4 + random.nextGaussian() * 0.01;
               this.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d5, d6, d7, d8, d9, d10);
            }

            return;
         case 2001:
            Block block = Block.getBlockById(n2 & 4095);
            if (block.getMaterial() != Material.air) {
               this.mc
                  .getSoundHandler()
                  .playSound(
                     new PositionedSoundRecord(
                        new ResourceLocation(block.stepSound.getBreakSound()),
                        (block.stepSound.getVolume() + 1.0F) / 2.0F,
                        block.stepSound.getFrequency() * 0.8F,
                        blockPos.getX() + 0.5F,
                        blockPos.getY() + 0.5F,
                        blockPos.getZ() + 0.5F
                     )
                  );
            }

            this.mc.effectRenderer.addBlockDestroyEffects(blockPos, block.getStateFromMeta(n2 >> 12 & 0xFF));
            break;
         case 2002:
            double d11 = blockPos.getX();
            double d12 = blockPos.getY();
            double d13 = blockPos.getZ();

            for (int j = 0; j < 8; j++) {
               this.spawnParticle(
                  EnumParticleTypes.ITEM_CRACK,
                  d11,
                  d12,
                  d13,
                  random.nextGaussian() * 0.15,
                  random.nextDouble() * 0.2,
                  random.nextGaussian() * 0.15,
                  Item.getIdFromItem(Items.potionitem),
                  n2
               );
            }

            int n5 = Items.potionitem.getColorFromDamage(n2);
            float f = (n5 >> 16 & 0xFF) / 255.0F;
            float f2 = (n5 >> 8 & 0xFF) / 255.0F;
            float f3 = (n5 & 0xFF) / 255.0F;
            EnumParticleTypes enumParticleTypes = EnumParticleTypes.SPELL;
            if (Items.potionitem.isEffectInstant(n2)) {
               enumParticleTypes = EnumParticleTypes.SPELL_INSTANT;
            }

            for (int k = 0; k < 100; k++) {
               double d14 = random.nextDouble() * 4.0;
               double d15 = random.nextDouble() * Math.PI * 2.0;
               double d16 = MathHelper.calculateAmount2(d15) * d14;
               double d17 = 0.01 + random.nextDouble() * 0.5;
               double d18 = MathHelper.calculateAmount(d15) * d14;
               EntityFX entityFX = this.spawnEntityFX(
                  enumParticleTypes.getParticleID(), enumParticleTypes.getShouldIgnoreRange(), d11 + d16 * 0.1, d12 + 0.3, d13 + d18 * 0.1, d16, d17, d18
               );
               if (entityFX != null) {
                  float f4 = 0.75F + random.nextFloat() * 0.25F;
                  entityFX.setRBGColorF(f * f4, f2 * f4, f3 * f4);
                  entityFX.multiplyVelocity((float)d14);
               }
            }

            this.theWorld.playSoundAtPos(blockPos, "game.potion.smash", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 2003:
            double d19 = blockPos.getX() + 0.5;
            double d20 = blockPos.getY();
            double d21 = blockPos.getZ() + 0.5;

            for (int l = 0; l < 8; l++) {
               this.spawnParticle(
                  EnumParticleTypes.ITEM_CRACK,
                  d19,
                  d20,
                  d21,
                  random.nextGaussian() * 0.15,
                  random.nextDouble() * 0.2,
                  random.nextGaussian() * 0.15,
                  Item.getIdFromItem(Items.ender_eye)
               );
            }

            for (double d22 = 0.0; d22 < Math.PI * 2; d22 += Math.PI / 20) {
               this.spawnParticle(
                  EnumParticleTypes.PORTAL,
                  d19 + MathHelper.calculateAmount2(d22) * 5.0,
                  d20 - 0.4,
                  d21 + MathHelper.calculateAmount(d22) * 5.0,
                  MathHelper.calculateAmount2(d22) * -5.0,
                  0.0,
                  MathHelper.calculateAmount(d22) * -5.0
               );
               this.spawnParticle(
                  EnumParticleTypes.PORTAL,
                  d19 + MathHelper.calculateAmount2(d22) * 5.0,
                  d20 - 0.4,
                  d21 + MathHelper.calculateAmount(d22) * 5.0,
                  MathHelper.calculateAmount2(d22) * -7.0,
                  0.0,
                  MathHelper.calculateAmount(d22) * -7.0
               );
            }

            return;
         case 2004:
            for (int m = 0; m < 20; m++) {
               double d23 = blockPos.getX() + 0.5 + (this.theWorld.rand.nextFloat() - 0.5) * 2.0;
               double d24 = blockPos.getY() + 0.5 + (this.theWorld.rand.nextFloat() - 0.5) * 2.0;
               double d25 = blockPos.getZ() + 0.5 + (this.theWorld.rand.nextFloat() - 0.5) * 2.0;
               this.theWorld.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d23, d24, d25, 0.0, 0.0, 0.0);
               this.theWorld.spawnParticle(EnumParticleTypes.FLAME, d23, d24, d25, 0.0, 0.0, 0.0);
            }

            return;
         case 2005:
            ItemDye.spawnBonemealParticles(this.theWorld, blockPos, n2);
      }
   }

   public void resetClouds() {
      this.cloudRenderer.reset();
   }

   @Override
   public void onEntityRemoved(Entity entity) {
      if (Config.isDynamicLights()) {
         DynamicLights.entityRemoved(entity, this);
      }
   }

   private RenderChunk computeRenderChunk(BlockPos blockPos, RenderChunk renderChunk, EnumFacing enumFacing) {
      BlockPos blockPos2 = renderChunk.getPositionOffset16(enumFacing);
      if (blockPos2.getY() >= 0 && blockPos2.getY() < 256) {
         int n = MathHelper.abs_int(blockPos.getX() - blockPos2.getX());
         int n2 = MathHelper.abs_int(blockPos.getZ() - blockPos2.getZ());
         if (Config.isFogOff()) {
            if (n > this.renderDistance || n2 > this.renderDistance) {
               return null;
            }
         } else {
            int n3 = n * n + n2 * n2;
            if (n3 > this.renderDistanceSq) {
               return null;
            }
         }

         return this.viewFrustum.getRenderChunk(blockPos2);
      } else {
         return null;
      }
   }

   public void renderEntities(Entity entity, ICamera iCamera, float f) {
      int n = 0;
      if (Reflector.reflectorMethod100.isActive()) {
         n = Reflector.createInt2(Reflector.reflectorMethod100);
      }

      if (this.renderEntitiesStartupCounter > 0) {
         if (n > 0) {
            return;
         }

         this.renderEntitiesStartupCounter--;
      } else {
         double d = entity.prevPosX + (entity.posX - entity.prevPosX) * f;
         double d2 = entity.prevPosY + (entity.posY - entity.prevPosY) * f;
         double d3 = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * f;
         this.theWorld.theProfiler.startSection("prepare");
         TileEntityRendererDispatcher.instance
            .cacheActiveRenderInfo(this.theWorld, this.mc.getTextureManager(), this.mc.fontRendererObj, this.mc.getRenderViewEntity(), f);
         this.renderManager
            .cacheActiveRenderInfo(this.theWorld, this.mc.fontRendererObj, this.mc.getRenderViewEntity(), this.mc.pointedEntity, this.mc.gameSettings, f);
         if (n == 0) {
            this.countEntitiesTotal = 0;
            this.countEntitiesRendered = 0;
            this.countEntitiesHidden = 0;
            this.countTileEntitiesRendered = 0;
         }

         Entity renderViewEntity = this.mc.getRenderViewEntity();
         double d4 = renderViewEntity.lastTickPosX + (renderViewEntity.posX - renderViewEntity.lastTickPosX) * f;
         double d5 = renderViewEntity.lastTickPosY + (renderViewEntity.posY - renderViewEntity.lastTickPosY) * f;
         double d6 = renderViewEntity.lastTickPosZ + (renderViewEntity.posZ - renderViewEntity.lastTickPosZ) * f;
         TileEntityRendererDispatcher.staticPlayerX = d4;
         TileEntityRendererDispatcher.staticPlayerY = d5;
         TileEntityRendererDispatcher.staticPlayerZ = d6;
         this.renderManager.setRenderPosition(d4, d5, d6);
         this.mc.entityRenderer.enableLightmap();
         this.theWorld.theProfiler.endStartSection("global");
         List loadedEntityList = this.theWorld.getLoadedEntityList();
         if (n == 0) {
            this.countEntitiesTotal = loadedEntityList.size();
         }

         if (Config.isFogOff() && this.mc.entityRenderer.flag) {
            GlStateManager.disableFog();
         }

         boolean flag2 = Reflector.reflectorMethod35.isActive();
         boolean active = Reflector.reflectorMethod84.isActive();

         for (int i = 0; i < this.theWorld.getWeatherEffects().size(); i++) {
            Entity entity3 = (Entity)this.theWorld.getWeatherEffects().get(i);
            if (!flag2 || Reflector.checkObject(entity3, Reflector.reflectorMethod35, n)) {
               this.countEntitiesRendered++;
               if (entity3.isInRangeToRender3d(d, d2, d3)) {
                  this.renderManager.handleEntity(entity3, f);
               }
            }
         }

         if (this.isRenderEntityOutlines()) {
            GlStateManager.depthFunc(519);
            GlStateManager.disableFog();
            this.entityOutlineFramebuffer.framebufferClear();
            this.entityOutlineFramebuffer.bindFramebuffer(false);
            this.theWorld.theProfiler.endStartSection("entityOutlines");
            GlStateManager.disableLighting();
            GlStateManager.matrixMode(0);
            GlStateManager.matrixMode(1);
            GlStateManager.disableColorMaterial();
            this.renderManager.setRenderOutlines(true);

            for (Entity entity4 : (Iterable<Entity>) (loadedEntityList)) {
               if (!flag2 || Reflector.checkObject(entity4, Reflector.reflectorMethod35, n)) {
                  boolean flag4 = this.mc.getRenderViewEntity() instanceof EntityLivingBase
                     && ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping();
                  boolean flag5 = entity4.isInRangeToRender3d(d, d2, d3)
                     && (entity4.ignoreFrustumCheck || iCamera.isBoundingBoxInFrustum(entity4.getEntityBoundingBox()) || entity4.riddenByEntity == this.mc.thePlayer);
                  if ((entity4 != this.mc.getRenderViewEntity() || this.mc.gameSettings.getNumber() != 0 || flag4) && flag5) {
                     this.renderManager.handleEntity(entity4, f);
                  }
               }
            }

            this.renderManager.setRenderOutlines(false);
            RenderHelper.enableStandardItemLighting();
            GlStateManager.depthMask(false);
            this.entityOutlineShader.loadShaderGroup(f);
            GlStateManager.enableLighting();
            GlStateManager.depthMask(true);
            this.mc.getFramebuffer().bindFramebuffer(false);
            GlStateManager.enableFog();
            GlStateManager.enableBlend();
            GlStateManager.enableColorMaterial();
            GlStateManager.depthFunc(515);
            GlStateManager.enableDepth();
            GlStateManager.enableAlpha();
         }

         this.theWorld.theProfiler.endStartSection("entities");
         boolean flag6 = Shaders.shaderPackLoaded;
         if (flag6) {
            Shaders.resourcesReloaded();
         }

         Iterator iterator = this.renderInfosEntities.iterator();
         boolean flag7 = this.mc.gameSettings.fancyGraphics;
         this.mc.gameSettings.fancyGraphics = Config.isDroppedItemsFancy();

         while (iterator.hasNext()) {
            RenderGlobal.ContainerLocalRenderInformation containerLocalRenderInformation = (RenderGlobal.ContainerLocalRenderInformation)iterator.next();
            Chunk chunk = this.theWorld.getChunkFromBlockCoords(containerLocalRenderInformation.renderChunk.getPosition());
            ClassInheritanceMultiMap classInheritanceMultiMap = chunk.getEntityLists()[containerLocalRenderInformation.renderChunk.getPosition().getY() / 16];
            if (!classInheritanceMultiMap.isEmpty()) {
               for (Entity entity5 : (Iterable<Entity>) (classInheritanceMultiMap)) {
                  if (!flag2 || Reflector.checkObject(entity5, Reflector.reflectorMethod35, n)) {
                     boolean flag8 = this.renderManager.shouldRender(entity5, iCamera, d, d2, d3) || entity5.riddenByEntity == this.mc.thePlayer;
                     if (flag8) {
                        boolean flag = this.mc.getRenderViewEntity() instanceof EntityLivingBase
                           && ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping();
                        if (entity5 == this.mc.getRenderViewEntity() && this.mc.gameSettings.getNumber() == 0 && !flag
                           || !(entity5.posY < 0.0) && !(entity5.posY >= 256.0) && !this.theWorld.isBlockLoaded(new BlockPos(entity5))) {
                           continue;
                        }

                        this.countEntitiesRendered++;
                        if (entity5.getClass() == EntityItemFrame.class) {
                           entity5.renderDistanceWeight = 0.06;
                        }

                        this.renderedEntity = entity5;
                        if (flag6) {
                           Shaders.nextEntity(entity5);
                        }

                        this.renderManager.handleEntity(entity5, f);
                        this.renderedEntity = null;
                     }

                     if (!flag8 && entity5 instanceof EntityWitherSkull) {
                        if (flag6) {
                           Shaders.nextEntity(entity5);
                        }

                        this.mc.getRenderManager().renderWitherSkull(entity5, f);
                     }
                  }
               }
            }
         }

         this.mc.gameSettings.fancyGraphics = flag7;
         FontRenderer fontRenderer = TileEntityRendererDispatcher.instance.getFontRenderer();
         if (flag6) {
            Shaders.endEntities();
            Shaders.beginBlockEntities();
         }

         this.theWorld.theProfiler.endStartSection("blockentities");
         RenderHelper.enableStandardItemLighting();
         if (Reflector.reflectorMethod83.isActive()) {
            Reflector.createObject4(TileEntityRendererDispatcher.instance, Reflector.reflectorMethod83);
         }

         for (Object object : this.renderInfosTileEntities) {
            RenderGlobal.ContainerLocalRenderInformation containerLocalRenderInformation2 = (RenderGlobal.ContainerLocalRenderInformation)object;
            List tileEntities = containerLocalRenderInformation2.renderChunk.getCompiledChunk().getTileEntities();
            if (!tileEntities.isEmpty()) {
               for (TileEntity tileEntity : (Iterable<TileEntity>) (tileEntities)) {
                  if (active) {
                     if (!Reflector.checkObject(tileEntity, Reflector.reflectorMethod84, n)) {
                        continue;
                     }

                     AxisAlignedBB axisAlignedBB = (AxisAlignedBB)Reflector.createObject4(tileEntity, Reflector.reflectorMethod82);
                     if (axisAlignedBB != null && !iCamera.isBoundingBoxInFrustum(axisAlignedBB)) {
                        continue;
                     }
                  }

                  Class clazz = tileEntity.getClass();
                  if (clazz == TileEntitySign.class && !Config.zoomMode) {
                     EntityPlayerSP entityPlayerSP = this.mc.thePlayer;
                     double d7 = tileEntity.getDistanceSq(entityPlayerSP.posX, entityPlayerSP.posY, entityPlayerSP.posZ);
                     if (d7 > 256.0) {
                        fontRenderer.flag = false;
                     }
                  }

                  if (flag6) {
                     Shaders.nextBlockEntity(tileEntity);
                  }

                  TileEntityRendererDispatcher.instance.renderTileEntity(tileEntity, f, -1);
                  this.countTileEntitiesRendered++;
                  fontRenderer.flag = true;
               }
            }
         }

         synchronized (this.setTileEntities) {
            for (Object object2 : this.setTileEntities) {
               if (active) {
                  if (!Reflector.checkObject(object2, Reflector.reflectorMethod84, n)) {
                     continue;
                  }

                  AxisAlignedBB axisAlignedBB2 = (AxisAlignedBB)Reflector.createObject4(object2, Reflector.reflectorMethod82);
                  if (axisAlignedBB2 != null && !iCamera.isBoundingBoxInFrustum(axisAlignedBB2)) {
                     continue;
                  }
               }

               Class clazz2 = object2.getClass();
               if (clazz2 == TileEntitySign.class && !Config.zoomMode) {
                  EntityPlayerSP entityPlayerSP2 = this.mc.thePlayer;
                  double d8 = ((TileEntity)object2).getDistanceSq(entityPlayerSP2.posX, entityPlayerSP2.posY, entityPlayerSP2.posZ);
                  if (d8 > 256.0) {
                     fontRenderer.flag = false;
                  }
               }

               if (flag6) {
                  Shaders.nextBlockEntity((TileEntity)object2);
               }

               TileEntityRendererDispatcher.instance.renderTileEntity((TileEntity)object2, f, -1);
               fontRenderer.flag = true;
            }
         }

         if (Reflector.reflectorMethod8.isActive()) {
            Reflector.createObject4(TileEntityRendererDispatcher.instance, Reflector.reflectorMethod8, n);
         }

         this.preRenderDamagedBlocks();

         for (DestroyBlockProgress destroyBlockProgress : this.damagedBlocks.values()) {
            BlockPos position = destroyBlockProgress.getPosition();
            TileEntity tileEntity2 = this.theWorld.getTileEntity(position);
            if (tileEntity2 instanceof TileEntityChest) {
               TileEntityChest tileEntityChest = (TileEntityChest)tileEntity2;
               if (tileEntityChest.adjacentChestXNeg != null) {
                  position = position.offset(EnumFacing.WEST);
                  tileEntity2 = this.theWorld.getTileEntity(position);
               } else if (tileEntityChest.adjacentChestZNeg != null) {
                  position = position.offset(EnumFacing.NORTH);
                  tileEntity2 = this.theWorld.getTileEntity(position);
               }
            }

            Block block = this.theWorld.getBlockState(position).getBlock();
            boolean flag10;
            if (active) {
               flag10 = false;
               if (tileEntity2 != null
                  && Reflector.checkObject(tileEntity2, Reflector.reflectorMethod84, n)
                  && Reflector.checkObject(tileEntity2, Reflector.reflectorMethod81)) {
                  AxisAlignedBB axisAlignedBB3 = (AxisAlignedBB)Reflector.createObject4(tileEntity2, Reflector.reflectorMethod82);
                  if (axisAlignedBB3 != null) {
                     flag10 = iCamera.isBoundingBoxInFrustum(axisAlignedBB3);
                  }
               }
            } else {
               flag10 = tileEntity2 != null
                  && (block instanceof BlockChest || block instanceof BlockEnderChest || block instanceof BlockSign || block instanceof BlockSkull);
            }

            if (flag10) {
               if (flag6) {
                  Shaders.nextBlockEntity(tileEntity2);
               }

               TileEntityRendererDispatcher.instance.renderTileEntity(tileEntity2, f, destroyBlockProgress.getPartialBlockDamage());
            }
         }

         this.postRenderDamagedBlocks();
         this.mc.entityRenderer.disableLightmap();
         this.mc.mcProfiler.endSection();
      }
   }

   public Vector3f getViewVector(Entity entity, double d) {
      float f = (float)(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * d);
      float f2 = (float)(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * d);
      if (Minecraft.getMinecraft().gameSettings.getNumber() == 2) {
         f += 180.0F;
      }

      float f3 = MathHelper.cos(-f2 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f4 = MathHelper.sin(-f2 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = -MathHelper.cos(-f * (float) (Math.PI / 180.0));
      float f6 = MathHelper.sin(-f * (float) (Math.PI / 180.0));
      return new Vector3f(f4 * f5, f6, f3 * f5);
   }

   private Set getVisibleFacings(BlockPos blockPos) {
      VisGraph visGraph = new VisGraph();
      BlockPos blockPos2 = new BlockPos(blockPos.getX() >> 4 << 4, blockPos.getY() >> 4 << 4, blockPos.getZ() >> 4 << 4);
      Chunk chunk = this.theWorld.getChunkFromBlockCoords(blockPos2);

      for (BlockPos.MutableBlockPos mutableBlockPos : BlockPos.getAllInBoxMutable(blockPos2, blockPos2.add(15, 15, 15))) {
         if (chunk.getBlock(mutableBlockPos).isOpaqueCube() && !Modules.XRAY.<Module>getModule().isEnabled() && !Freecam.flag) {
            visGraph.setOpaqueCube(mutableBlockPos);
         }
      }

      return visGraph.getVisibleFacings(blockPos);
   }

   private void spawnParticle(EnumParticleTypes enumParticleTypes, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      this.spawnParticle(enumParticleTypes.getParticleID(), enumParticleTypes.getShouldIgnoreRange(), d, d2, d3, d4, d5, d6, nArray);
   }

   public void renderEntityOutlineFramebuffer() {
      if (this.isRenderEntityOutlines()) {
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
         this.entityOutlineFramebuffer.framebufferRenderExt(this.mc.displayWidth, this.mc.displayHeight, false);
         GlStateManager.disableBlend();
      }
   }

   public RenderChunk getRenderChunk(BlockPos blockPos) {
      return this.viewFrustum.getRenderChunk(blockPos);
   }

   private boolean isPositionInRenderChunk(BlockPos blockPos, RenderChunk renderChunk) {
      BlockPos position = renderChunk.getPosition();
      return MathHelper.abs_int(blockPos.getX() - position.getX()) <= 16
         && MathHelper.abs_int(blockPos.getY() - position.getY()) <= 16
         && MathHelper.abs_int(blockPos.getZ() - position.getZ()) <= 16;
   }

   public RenderGlobal(Minecraft minecraft) {
      this.setTileEntities = Sets.newHashSet();
      this.starGLCallList = -1;
      this.glSkyList = -1;
      this.glSkyList2 = -1;
      this.damagedBlocks = Maps.<Integer, DestroyBlockProgress>newHashMap();
      this.mapSoundPositions = Maps.<BlockPos, PositionedSoundRecord>newHashMap();
      this.destroyBlockIcons = new TextureAtlasSprite[10];
      this.frustumUpdatePosX = Double.MIN_VALUE;
      this.frustumUpdatePosY = Double.MIN_VALUE;
      this.frustumUpdatePosZ = Double.MIN_VALUE;
      this.frustumUpdatePosChunkX = Integer.MIN_VALUE;
      this.frustumUpdatePosChunkY = Integer.MIN_VALUE;
      this.frustumUpdatePosChunkZ = Integer.MIN_VALUE;
      this.lastViewEntityX = Double.MIN_VALUE;
      this.lastViewEntityY = Double.MIN_VALUE;
      this.lastViewEntityZ = Double.MIN_VALUE;
      this.lastViewEntityPitch = Double.MIN_VALUE;
      this.lastViewEntityYaw = Double.MIN_VALUE;
      this.renderDispatcher = new ChunkRenderDispatcher();
      this.renderDistanceChunks = -1;
      this.renderEntitiesStartupCounter = 2;
      this.debugFixTerrainFrustum = false;
      this.debugTerrainMatrix = new Vector4f[8];
      this.debugTerrainFrustumPosition = new Vector3d();
      this.displayListEntitiesDirty = true;
      this.chunksToResortTransparency = new LinkedHashSet();
      this.chunksToUpdateForced = new LinkedHashSet();
      this.visibilityDeque = new ArrayDeque();
      this.renderInfosEntities = new ArrayList(1024);
      this.renderInfosTileEntities = new ArrayList(1024);
      this.renderInfosNormal = new ArrayList(1024);
      this.renderInfosEntitiesNormal = new ArrayList(1024);
      this.renderInfosTileEntitiesNormal = new ArrayList(1024);
      this.renderInfosShadow = new ArrayList(1024);
      this.renderInfosEntitiesShadow = new ArrayList(1024);
      this.renderInfosTileEntitiesShadow = new ArrayList(1024);
      this.renderDistance = 0;
      this.renderDistanceSq = 0;
      this.cloudRenderer = new CloudRenderer(minecraft);
      this.mc = minecraft;
      this.renderManager = minecraft.getRenderManager();
      this.renderEngine = minecraft.getTextureManager();
      this.renderEngine.bindTexture(locationForcefieldPng);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GlStateManager.bindTexture(0);
      this.updateDestroyBlockIcons();
      this.vboEnabled = OpenGlHelper.useVbo();
      if (this.vboEnabled) {
         this.renderContainer = new VboRenderList();
         this.renderChunkFactory = new VboChunkFactory();
      } else {
         this.renderContainer = new RenderList();
         this.renderChunkFactory = new ListChunkFactory();
      }

      this.vertexBufferFormat = new VertexFormat();
      this.vertexBufferFormat.addElement(new VertexFormatElement(0, VertexFormatElement.EnumType.FLOAT, VertexFormatElement.EnumUsage.POSITION, 3));
      this.generateStars();
      this.generateSky();
      this.generateSky2();
   }

   private void renderSky(WorldRenderer worldRenderer, float f, boolean flag) {
      worldRenderer.begin(7, DefaultVertexFormats.POSITION);

      for (int i = -384; i <= 384; i += 64) {
         for (int j = -384; j <= 384; j += 64) {
            float f2 = i;
            float f3 = i + 64;
            if (flag) {
               f3 = i;
               f2 = i + 64;
            }

            worldRenderer.pos(f2, f, j).endVertex();
            worldRenderer.pos(f3, f, j).endVertex();
            worldRenderer.pos(f3, f, j + 64).endVertex();
            worldRenderer.pos(f2, f, j + 64).endVertex();
         }
      }
   }

   public int getCountActiveRenderers() {
      return this.renderInfos.size();
   }

   private void updateDestroyBlockIcons() {
      TextureMap textureMapBlocks = this.mc.getTextureMapBlocks();

      for (int i = 0; i < this.destroyBlockIcons.length; i++) {
         this.destroyBlockIcons[i] = textureMapBlocks.getAtlasSprite("minecraft:blocks/destroy_stage_" + i);
      }
   }

   public WorldClient getWorld() {
      return this.theWorld;
   }

   private void markBlocksForUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
      this.viewFrustum.markBlocksForUpdate(n, n2, n3, n4, n5, n6);
   }

   public void updateTileEntities(Collection collection, Collection collection2) {
      synchronized (this.setTileEntities) {
         this.setTileEntities.removeAll(collection);
         this.setTileEntities.addAll(collection2);
      }
   }

   public void deleteAllDisplayLists() {
   }

   @Override
   public void markBlockForUpdate(BlockPos blockPos) {
      int n = blockPos.getX();
      int n2 = blockPos.getY();
      int n3 = blockPos.getZ();
      this.markBlocksForUpdate(n - 1, n2 - 1, n3 - 1, n + 1, n2 + 1, n3 + 1);
   }

   private void generateSky2() {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      if (this.sky2VBO != null) {
         this.sky2VBO.deleteGlBuffers();
      }

      if (this.glSkyList2 >= 0) {
         GL11.glDeleteLists(this.glSkyList2, 1);
         this.glSkyList2 = -1;
      }

      if (this.vboEnabled) {
         this.sky2VBO = new VertexBuffer(this.vertexBufferFormat);
         this.renderSky(worldRenderer, -16.0F, true);
         worldRenderer.finishDrawing();
         worldRenderer.reset();
         this.sky2VBO.bufferData(worldRenderer.getByteBuffer());
      } else {
         this.glSkyList2 = GLAllocation.generateDisplayLists(1);
         GL11.glNewList(this.glSkyList2, 4864);
         this.renderSky(worldRenderer, -16.0F, true);
         tessellator.draw();
         GL11.glEndList();
      }
   }

   public void createBindEntityOutlineFbs(int n, int n2) {
      if (OpenGlHelper.shadersSupported && this.entityOutlineShader != null) {
         this.entityOutlineShader.createBindFramebuffers(n, n2);
      }
   }

   public int getCountRenderers() {
      return this.viewFrustum.renderChunks.length;
   }

   private void generateStars() {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      if (this.starVBO != null) {
         this.starVBO.deleteGlBuffers();
      }

      if (this.starGLCallList >= 0) {
         GL11.glDeleteLists(this.starGLCallList, 1);
         this.starGLCallList = -1;
      }

      if (this.vboEnabled) {
         this.starVBO = new VertexBuffer(this.vertexBufferFormat);
         this.renderStars(worldRenderer);
         worldRenderer.finishDrawing();
         worldRenderer.reset();
         this.starVBO.bufferData(worldRenderer.getByteBuffer());
      } else {
         this.starGLCallList = GLAllocation.generateDisplayLists(1);
         GL11.glPushMatrix();
         GL11.glNewList(this.starGLCallList, 4864);
         this.renderStars(worldRenderer);
         tessellator.draw();
         GL11.glEndList();
         GL11.glPopMatrix();
      }
   }

   public void drawSelectionBox(EntityPlayer entityPlayer, MovingObjectPosition movingObjectPosition, int n, float f) {
      if (n == 0 && movingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.color(0.0F, 0.0F, 0.0F, 0.4F);
         GL11.glLineWidth(2.0F);
         GlStateManager.disableTexture2D();
         if (Shaders.shaderPackLoaded) {
            Shaders.disableTexture2D();
         }

         GlStateManager.depthMask(false);
         BlockPos blockPos = movingObjectPosition.getBlockPos();
         Block block = this.theWorld.getBlockState(blockPos).getBlock();
         if (block.getMaterial() != Material.air && this.theWorld.getWorldBorder().contains(blockPos)) {
            block.setBlockBoundsBasedOnState(this.theWorld, blockPos);
            double d = entityPlayer.lastTickPosX + (entityPlayer.posX - entityPlayer.lastTickPosX) * f;
            double d2 = entityPlayer.lastTickPosY + (entityPlayer.posY - entityPlayer.lastTickPosY) * f;
            double d3 = entityPlayer.lastTickPosZ + (entityPlayer.posZ - entityPlayer.lastTickPosZ) * f;
            drawSelectionBoundingBox(block.getSelectedBoundingBox(this.theWorld, blockPos).expand(0.002F, 0.002F, 0.002F).offset(-d, -d2, -d3));
         }

         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         if (Shaders.shaderPackLoaded) {
            Shaders.enableTexture2D();
         }

         GlStateManager.disableBlend();
      }
   }

   public void loadRenderers() {
      if (this.theWorld != null) {
         this.displayListEntitiesDirty = true;
         Blocks.leaves.setGraphicsLevel(Config.isTreesFancy());
         Blocks.leaves2.setGraphicsLevel(Config.isTreesFancy());
         BlockModelRenderer.updateAoLightValue();
         if (Config.isDynamicLights()) {
            DynamicLights.clear();
         }

         this.renderDistanceChunks = this.mc.gameSettings.renderDistanceChunks;
         this.renderDistance = this.renderDistanceChunks * 16;
         this.renderDistanceSq = this.renderDistance * this.renderDistance;
         boolean flag = this.vboEnabled;
         this.vboEnabled = OpenGlHelper.useVbo();
         if (flag && !this.vboEnabled) {
            this.renderContainer = new RenderList();
            this.renderChunkFactory = new ListChunkFactory();
         } else if (!flag && this.vboEnabled) {
            this.renderContainer = new VboRenderList();
            this.renderChunkFactory = new VboChunkFactory();
         }

         if (flag != this.vboEnabled) {
            this.generateStars();
            this.generateSky();
            this.generateSky2();
         }

         if (this.viewFrustum != null) {
            this.viewFrustum.deleteGlResources();
         }

         this.stopChunkUpdates();
         synchronized (this.setTileEntities) {
            this.setTileEntities.clear();
         }

         this.viewFrustum = new ViewFrustum(this.theWorld, this.mc.gameSettings.renderDistanceChunks, this, this.renderChunkFactory);
         if (this.theWorld != null) {
            Entity renderViewEntity = this.mc.getRenderViewEntity();
            if (renderViewEntity != null) {
               this.viewFrustum.updateChunkPositions(renderViewEntity.posX, renderViewEntity.posZ);
            }
         }

         this.renderEntitiesStartupCounter = 2;
      }
   }

   public void setDisplayListEntitiesDirty() {
      this.displayListEntitiesDirty = true;
   }

   @Override
   public void onResourceManagerReload(IResourceManager iResourceManager) {
      this.updateDestroyBlockIcons();
   }

   public void updateClouds() {
      if (Shaders.shaderPackLoaded && Keyboard.isKeyDown(61) && Keyboard.isKeyDown(19)) {
         Shaders.uninit();
         Shaders.loadShaderPack();
      }

      this.cloudTickCounter++;
      if (this.cloudTickCounter % 20 == 0) {
         this.cleanupDamagedBlocks(this.damagedBlocks.values().iterator());
      }
   }

   public int getCountEntitiesRendered() {
      return this.countEntitiesRendered;
   }

   public void handleEnumWorldBlockLayer(EnumWorldBlockLayer enumWorldBlockLayer, double d, int n, Entity entity) {
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      if (enumWorldBlockLayer == EnumWorldBlockLayer.TRANSLUCENT) {
         this.mc.mcProfiler.startSection("translucent_sort");
         double d2 = entity.posX - this.doubleValue;
         double d3 = entity.posY - this.doubleValue3;
         double d4 = entity.posZ - this.doubleValue2;
         if (d2 * d2 + d3 * d3 + d4 * d4 > 1.0) {
            this.doubleValue = entity.posX;
            this.doubleValue3 = entity.posY;
            this.doubleValue2 = entity.posZ;
            int n2 = 0;
            Iterator iterator = this.renderInfos.iterator();
            this.chunksToResortTransparency.clear();

            while (iterator.hasNext()) {
               RenderGlobal.ContainerLocalRenderInformation containerLocalRenderInformation = (RenderGlobal.ContainerLocalRenderInformation)iterator.next();
               if (containerLocalRenderInformation.renderChunk.compiledChunk.isLayerStarted(enumWorldBlockLayer) && n2++ < 15) {
                  this.chunksToResortTransparency.add(containerLocalRenderInformation.renderChunk);
               }
            }
         }

         this.mc.mcProfiler.endSection();
      }

      this.mc.mcProfiler.startSection("filterempty");
      int n3 = 0;
      boolean flag = enumWorldBlockLayer == EnumWorldBlockLayer.TRANSLUCENT;
      int n4 = flag ? this.renderInfos.size() - 1 : 0;
      int n5 = flag ? -1 : this.renderInfos.size();
      int n6 = flag ? -1 : 1;

      for (int i = n4; i != n5; i += n6) {
         RenderChunk renderChunk = ((RenderGlobal.ContainerLocalRenderInformation)this.renderInfos.get(i)).renderChunk;
         if (!renderChunk.getCompiledChunk().isLayerEmpty(enumWorldBlockLayer)) {
            n3++;
            this.renderContainer.addRenderChunk(renderChunk, enumWorldBlockLayer);
         }
      }

      if (n3 != 0) {
         if (Config.isFogOff() && this.mc.entityRenderer.flag) {
            GlStateManager.disableFog();
         }

         this.mc.mcProfiler.endStartSection("render_" + enumWorldBlockLayer);
         this.renderBlockLayer(enumWorldBlockLayer);
      }

      this.mc.mcProfiler.endSection();
   }

   public RenderChunk computeRenderChunk(RenderChunk renderChunk, EnumFacing enumFacing) {
      if (renderChunk == null) {
         return null;
      } else {
         BlockPos blockPos = renderChunk.getBlockPosOffset16(enumFacing);
         return this.viewFrustum.getRenderChunk(blockPos);
      }
   }

   public static void drawSelectionBoundingBox(AxisAlignedBB axisAlignedBB) {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(3, DefaultVertexFormats.POSITION);
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
      tessellator.draw();
      worldRenderer.begin(3, DefaultVertexFormats.POSITION);
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
      tessellator.draw();
      worldRenderer.begin(1, DefaultVertexFormats.POSITION);
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
      tessellator.draw();
   }

   private void cleanupDamagedBlocks(Iterator<DestroyBlockProgress> iterator) {
      while (iterator.hasNext()) {
         DestroyBlockProgress destroyBlockProgress = (DestroyBlockProgress)iterator.next();
         int creationCloudUpdateTick = destroyBlockProgress.getCreationCloudUpdateTick();
         if (this.cloudTickCounter - creationCloudUpdateTick > 400) {
            iterator.remove();
         }
      }
   }

   @Override
   public void playSound(String string, double d, double d2, double d3, float f, float f2) {
   }

   public String getDebugInfoRenders() {
      int n = this.viewFrustum.renderChunks.length;
      int n2 = 0;

      for (Object object : this.renderInfos) {
         RenderGlobal.ContainerLocalRenderInformation containerLocalRenderInformation = (RenderGlobal.ContainerLocalRenderInformation)object;
         CompiledChunk compiledChunk = containerLocalRenderInformation.renderChunk.compiledChunk;
         if (compiledChunk != CompiledChunk.DUMMY && !compiledChunk.isEmpty()) {
            n2++;
         }
      }

      return String.format(
         "C: %d/%d %sD: %d, %s", n2, n, this.mc.renderChunksMany ? "(s) " : "", this.renderDistanceChunks, this.renderDispatcher.getDebugInfo()
      );
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void renderBlockLayer(EnumWorldBlockLayer enumWorldBlockLayer) {
      this.mc.entityRenderer.enableLightmap();
      if (OpenGlHelper.useVbo()) {
         GL11.glEnableClientState(32884);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
         GL11.glEnableClientState(32888);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
         GL11.glEnableClientState(32888);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
         GL11.glEnableClientState(32886);
      }

      if (Shaders.shaderPackLoaded) {
         ShadersRender.preRenderChunkLayer(enumWorldBlockLayer);
      }

      this.renderContainer.renderChunkLayer(enumWorldBlockLayer);
      if (Shaders.shaderPackLoaded) {
         ShadersRender.postRenderChunkLayer(enumWorldBlockLayer);
      }

      if (OpenGlHelper.useVbo()) {
         for (VertexFormatElement vertexFormatElement : DefaultVertexFormats.BLOCK.getElements()) {
            VertexFormatElement.EnumUsage usage = vertexFormatElement.getUsage();
            int index = vertexFormatElement.getIndex();
            switch (usage) {
               case POSITION:
                  GL11.glDisableClientState(32884);
                  break;
               case UV:
                  OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + index);
                  GL11.glDisableClientState(32888);
                  OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                  break;
               case COLOR:
                  GL11.glDisableClientState(32886);
                  GlStateManager.resetColor();
            }
         }
      }

      this.mc.entityRenderer.disableLightmap();
   }

   public void renderClouds(float f, int n) {
      if (!Config.isCloudsOff()) {
         if (Reflector.reflectorMethod89.isActive()) {
            WorldProvider worldProvider = this.mc.theWorld.provider;
            Object object = Reflector.createObject4(worldProvider, Reflector.reflectorMethod89);
            if (object != null) {
               Reflector.handleObject(object, Reflector.reflectorMethod95, f, this.theWorld, this.mc);
               return;
            }
         }

         if (this.mc.theWorld.provider.isSurfaceWorld()) {
            if (Shaders.shaderPackLoaded) {
               Shaders.fogEnabled = true;
               Shaders.pushEntity(-3, 0);
               Shaders.handleNumber(6);
            }

            if (Config.isCloudsFancy()) {
               this.renderCloudsFancy(f, n);
            } else {
               this.cloudRenderer.handleState(false, this.cloudTickCounter, f);
               f = 0.0F;
               GlStateManager.disableCull();
               float f2 = (float)(
                  this.mc.getRenderViewEntity().lastTickPosY + (this.mc.getRenderViewEntity().posY - this.mc.getRenderViewEntity().lastTickPosY) * f
               );
               Tessellator tessellator = Tessellator.getInstance();
               WorldRenderer worldRenderer = tessellator.getWorldRenderer();
               this.renderEngine.bindTexture(locationCloudsPng);
               GlStateManager.enableBlend();
               GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
               if (this.cloudRenderer.shouldUpdateGlList()) {
                  this.cloudRenderer.startUpdateGlList();
                  Vec3d vec3d = this.theWorld.getCloudColour(f);
                  float f3 = (float)vec3d.doubleValue;
                  float f4 = (float)vec3d.doubleValue3;
                  float f5 = (float)vec3d.doubleValue2;
                  if (n != 2) {
                     float f6 = (f3 * 30.0F + f4 * 59.0F + f5 * 11.0F) / 100.0F;
                     float f7 = (f3 * 30.0F + f4 * 70.0F) / 100.0F;
                     float f8 = (f3 * 30.0F + f5 * 70.0F) / 100.0F;
                     f3 = f6;
                     f4 = f7;
                     f5 = f8;
                  }

                  double d = this.cloudTickCounter + f;
                  double d2 = this.mc.getRenderViewEntity().prevPosX
                     + (this.mc.getRenderViewEntity().posX - this.mc.getRenderViewEntity().prevPosX) * f
                     + d * 0.03F;
                  double d3 = this.mc.getRenderViewEntity().prevPosZ + (this.mc.getRenderViewEntity().posZ - this.mc.getRenderViewEntity().prevPosZ) * f;
                  int n2 = MathHelper.floor_double(d2 / 2048.0);
                  int n3 = MathHelper.floor_double(d3 / 2048.0);
                  d2 -= n2 * 2048;
                  d3 -= n3 * 2048;
                  float f9 = this.theWorld.provider.getCloudHeight() - f2 + 0.33F;
                  f9 += this.mc.gameSettings.ofCloudsHeight * 128.0F;
                  float f10 = (float)(d2 * 4.8828125E-4);
                  float f11 = (float)(d3 * 4.8828125E-4);
                  worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

                  for (int i = -256; i < 256; i += 32) {
                     for (int j = -256; j < 256; j += 32) {
                        worldRenderer.pos(i, f9, j + 32)
                           .tex(i * 4.8828125E-4F + f10, (j + 32) * 4.8828125E-4F + f11)
                           .color(f3, f4, f5, 0.8F)
                           .endVertex();
                        worldRenderer.pos(i + 32, f9, j + 32)
                           .tex((i + 32) * 4.8828125E-4F + f10, (j + 32) * 4.8828125E-4F + f11)
                           .color(f3, f4, f5, 0.8F)
                           .endVertex();
                        worldRenderer.pos(i + 32, f9, j)
                           .tex((i + 32) * 4.8828125E-4F + f10, j * 4.8828125E-4F + f11)
                           .color(f3, f4, f5, 0.8F)
                           .endVertex();
                        worldRenderer.pos(i, f9, j)
                           .tex(i * 4.8828125E-4F + f10, j * 4.8828125E-4F + f11)
                           .color(f3, f4, f5, 0.8F)
                           .endVertex();
                     }
                  }

                  tessellator.draw();
                  this.cloudRenderer.endUpdateGlList();
               }

               this.cloudRenderer.renderGlList();
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GlStateManager.disableBlend();
               GlStateManager.enableCull();
            }

            if (Shaders.shaderPackLoaded) {
               Shaders.endClouds();
            }
         }
      }
   }

   public void stopChunkUpdates() {
      this.chunksToUpdate.clear();
      this.renderDispatcher.stopChunkUpdates();
   }

   private void postRenderDamagedBlocks() {
      GlStateManager.disableAlpha();
      GlStateManager.doPolygonOffset(0.0F, 0.0F);
      GlStateManager.disablePolygonOffset();
      GlStateManager.enableAlpha();
      GlStateManager.depthMask(true);
      GL11.glPopMatrix();
      if (Shaders.shaderPackLoaded) {
         ShadersRender.endBlockDamage();
      }
   }

   public void updateChunks(long l) {
      l = (long)(l + 1.0E8);
      this.displayListEntitiesDirty = this.displayListEntitiesDirty | this.renderDispatcher.runChunkUploads(l);
      if (!this.chunksToUpdateForced.isEmpty()) {
         Iterator iterator = this.chunksToUpdateForced.iterator();

         while (iterator.hasNext()) {
            RenderChunk renderChunk = (RenderChunk)iterator.next();
            if (!this.renderDispatcher.updateChunkLater(renderChunk)) {
               break;
            }

            renderChunk.setNeedsUpdate(false);
            iterator.remove();
            this.chunksToUpdate.remove(renderChunk);
            this.chunksToResortTransparency.remove(renderChunk);
         }
      }

      if (!this.chunksToResortTransparency.isEmpty()) {
         Iterator iterator2 = this.chunksToResortTransparency.iterator();
         if (iterator2.hasNext()) {
            RenderChunk renderChunk2 = (RenderChunk)iterator2.next();
            if (this.renderDispatcher.updateTransparencyLater(renderChunk2)) {
               iterator2.remove();
            }
         }
      }

      int n = 0;
      int updatesPerFrame = Config.getUpdatesPerFrame();
      int n3 = updatesPerFrame * 2;
      Iterator iterator3 = this.chunksToUpdate.iterator();

      while (iterator3.hasNext()) {
         RenderChunk renderChunk3 = (RenderChunk)iterator3.next();
         if (!this.renderDispatcher.updateChunkLater(renderChunk3)) {
            break;
         }

         renderChunk3.setNeedsUpdate(false);
         iterator3.remove();
         if (renderChunk3.getCompiledChunk().isEmpty() && updatesPerFrame < n3) {
            updatesPerFrame++;
         }

         if (++n >= updatesPerFrame) {
            break;
         }
      }
   }

   public static void drawOutlinedBoundingBox(AxisAlignedBB axisAlignedBB, int n, int n2, int n3, int n4) {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(3, DefaultVertexFormats.POSITION_COLOR);
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      tessellator.draw();
      worldRenderer.begin(3, DefaultVertexFormats.POSITION_COLOR);
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      tessellator.draw();
      worldRenderer.begin(1, DefaultVertexFormats.POSITION_COLOR);
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
      tessellator.draw();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void spawnParticle(int n, boolean flag, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      try {
         this.spawnEntityFX(n, flag, d, d2, d3, d4, d5, d6, nArray);
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception while adding particle");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Particle being added");
         crashReportCategory.addCrashSection("ID", n);
         if (nArray != null) {
            crashReportCategory.addCrashSection("Parameters", nArray);
         }

         crashReportCategory.addCrashSectionCallable("Position", () -> CrashReportCategory.getCoordinateInfo(d, d2, d3));
         throw new ReportedException(crashReport);
      }
   }

   private EntityFX spawnEntityFX(int n, boolean flag, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      if (this.mc != null && this.mc.getRenderViewEntity() != null && this.mc.effectRenderer != null) {
         int n2 = this.mc.gameSettings.particleSetting;
         if (n2 == 1 && this.theWorld.rand.nextInt(3) == 0) {
            n2 = 2;
         }

         double d7 = this.mc.getRenderViewEntity().posX - d;
         double d8 = this.mc.getRenderViewEntity().posY - d2;
         double d9 = this.mc.getRenderViewEntity().posZ - d3;
         if (n == EnumParticleTypes.EXPLOSION_HUGE.getParticleID() && !Config.isAnimatedExplosion()) {
            return null;
         } else if (n == EnumParticleTypes.EXPLOSION_LARGE.getParticleID() && !Config.isAnimatedExplosion()) {
            return null;
         } else if (n == EnumParticleTypes.EXPLOSION_NORMAL.getParticleID() && !Config.isAnimatedExplosion()) {
            return null;
         } else if (n == EnumParticleTypes.SUSPENDED.getParticleID() && !Config.isWaterParticles()) {
            return null;
         } else if (n == EnumParticleTypes.SUSPENDED_DEPTH.getParticleID() && !Config.isVoidParticles()) {
            return null;
         } else if (n == EnumParticleTypes.SMOKE_NORMAL.getParticleID() && !Config.isAnimatedSmoke()) {
            return null;
         } else if (n == EnumParticleTypes.SMOKE_LARGE.getParticleID() && !Config.isAnimatedSmoke()) {
            return null;
         } else if (n == EnumParticleTypes.SPELL_MOB.getParticleID() && !Config.isPotionParticles()) {
            return null;
         } else if (n == EnumParticleTypes.SPELL_MOB_AMBIENT.getParticleID() && !Config.isPotionParticles()) {
            return null;
         } else if (n == EnumParticleTypes.SPELL.getParticleID() && !Config.isPotionParticles()) {
            return null;
         } else if (n == EnumParticleTypes.SPELL_INSTANT.getParticleID() && !Config.isPotionParticles()) {
            return null;
         } else if (n == EnumParticleTypes.SPELL_WITCH.getParticleID() && !Config.isPotionParticles()) {
            return null;
         } else if (n == EnumParticleTypes.PORTAL.getParticleID() && !Config.isAnimatedPortal()) {
            return null;
         } else if (n == EnumParticleTypes.FLAME.getParticleID() && !Config.isAnimatedFlame()) {
            return null;
         } else if (n == EnumParticleTypes.REDSTONE.getParticleID() && !Config.isAnimatedRedstone()) {
            return null;
         } else if (n == EnumParticleTypes.DRIP_WATER.getParticleID() && !Config.isDrippingWaterLava()) {
            return null;
         } else if (n == EnumParticleTypes.DRIP_LAVA.getParticleID() && !Config.isDrippingWaterLava()) {
            return null;
         } else if (n == EnumParticleTypes.FIREWORKS_SPARK.getParticleID() && !Config.isFireworkParticles()) {
            return null;
         } else if (flag) {
            return this.mc.effectRenderer.spawnEffectParticle(n, d, d2, d3, d4, d5, d6, nArray);
         } else {
            double d10 = 256.0;
            if (n == EnumParticleTypes.CRIT.getParticleID()) {
               d10 = 38416.0;
            }

            if (d7 * d7 + d8 * d8 + d9 * d9 > d10) {
               return null;
            } else if (n2 > 1) {
               return null;
            } else {
               EntityFX entityFX = this.mc.effectRenderer.spawnEffectParticle(n, d, d2, d3, d4, d5, d6, nArray);
               if (n == EnumParticleTypes.WATER_BUBBLE.getParticleID()) {
                  CustomColors.handleEntityFX(entityFX, this.theWorld, d, d2, d3);
               }

               if (n == EnumParticleTypes.WATER_SPLASH.getParticleID()) {
                  CustomColors.handleEntityFX(entityFX, this.theWorld, d, d2, d3);
               }

               if (n == EnumParticleTypes.WATER_DROP.getParticleID()) {
                  CustomColors.handleEntityFX(entityFX, this.theWorld, d, d2, d3);
               }

               if (n == EnumParticleTypes.TOWN_AURA.getParticleID()) {
                  CustomColors.updateMyceliumFX(entityFX);
               }

               if (n == EnumParticleTypes.PORTAL.getParticleID()) {
                  CustomColors.updatePortalFX(entityFX);
               }

               if (n == EnumParticleTypes.REDSTONE.getParticleID()) {
                  CustomColors.updateReddustFX(entityFX, this.theWorld, d, d2, d3);
               }

               return entityFX;
            }
         }
      } else {
         return null;
      }
   }

   public void makeEntityOutlineShader() {
      if (OpenGlHelper.shadersSupported) {
         if (ShaderLinkHelper.getStaticShaderLinkHelper() == null) {
            ShaderLinkHelper.setNewStaticShaderLinkHelper();
         }

         ResourceLocation resourceLocation = new ResourceLocation("shaders/post/entity_outline.json");

         try {
            this.entityOutlineShader = new ShaderGroup(this.mc.getTextureManager(), this.mc.getResourceManager(), this.mc.getFramebuffer(), resourceLocation);
            this.entityOutlineShader.createBindFramebuffers(this.mc.displayWidth, this.mc.displayHeight);
            this.entityOutlineFramebuffer = this.entityOutlineShader.getFramebufferRaw("final");
         } catch (JsonSyntaxException | IOException object) {
            logger.warn("Failed to load shader: " + resourceLocation, object);
            this.entityOutlineShader = null;
            this.entityOutlineFramebuffer = null;
         }
      } else {
         this.entityOutlineShader = null;
         this.entityOutlineFramebuffer = null;
      }
   }

   public boolean isRenderEntityOutlines() {
      return false;
   }

   @Override
   public void playSoundToNearExcept(EntityPlayer entityPlayer, String string, double d, double d2, double d3, float f, float f2) {
   }

   public void renderSky(float f, int n) {
      if (Reflector.reflectorMethod90.isActive()) {
         WorldProvider worldProvider = this.mc.theWorld.provider;
         Object object = Reflector.createObject4(worldProvider, Reflector.reflectorMethod90);
         if (object != null) {
            Reflector.handleObject(object, Reflector.reflectorMethod95, f, this.theWorld, this.mc);
            return;
         }
      }

      if (this.mc.theWorld.provider.getDimensionId() == 1) {
         this.renderSkyEnd();
      } else if (this.mc.theWorld.provider.isSurfaceWorld()) {
         GlStateManager.disableTexture2D();
         boolean flag = Shaders.shaderPackLoaded;
         if (flag) {
            Shaders.disableTexture2D();
         }

         Vec3d vec3d = this.theWorld.getSkyColor(this.mc.getRenderViewEntity(), f);
         vec3d = CustomColors.createVec3d2(
            vec3d, this.mc.theWorld, this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().posY + 1.0, this.mc.getRenderViewEntity().posZ
         );
         if (flag) {
            Shaders.setSkyColor(vec3d);
         }

         float f2 = (float)vec3d.doubleValue;
         float f3 = (float)vec3d.doubleValue3;
         float f4 = (float)vec3d.doubleValue2;
         if (n != 2) {
            float f5 = (f2 * 30.0F + f3 * 59.0F + f4 * 11.0F) / 100.0F;
            float f6 = (f2 * 30.0F + f3 * 70.0F) / 100.0F;
            float f7 = (f2 * 30.0F + f4 * 70.0F) / 100.0F;
            f2 = f5;
            f3 = f6;
            f4 = f7;
         }

         GlStateManager.color(f2, f3, f4, 1.0F);
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         GlStateManager.depthMask(false);
         GlStateManager.enableFog();
         if (flag) {
            Shaders.fogEnabled = true;
            Shaders.handleText("fogMode", Shaders.fogMode);
         }

         GlStateManager.color(f2, f3, f4, 1.0F);
         if (flag) {
            Shaders.setUpPosition();
            GL11.glColor3f(Shaders.fogColorR, Shaders.fogColorG, Shaders.fogColorB);
            Shaders.drawHorizon();
            GL11.glColor3f(Shaders.skyColorR, Shaders.skyColorG, Shaders.skyColorB);
         }

         if (Config.isSkyEnabled()) {
            if (this.vboEnabled) {
               this.skyVBO.bindBuffer();
               GL11.glEnableClientState(32884);
               GL11.glVertexPointer(3, 5126, 12, 0L);
               this.skyVBO.drawArrays(7);
               this.skyVBO.unbindBuffer();
               GL11.glDisableClientState(32884);
            } else {
               GL11.glCallList(this.glSkyList);
            }
         }

         GlStateManager.disableFog();
         if (flag) {
            Shaders.fogEnabled = false;
            Shaders.handleText("fogMode", 0);
         }

         GlStateManager.disableAlpha();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         float[] fArray = this.theWorld.provider.calcSunriseSunsetColors(this.theWorld.getCelestialAngle(f), f);
         if (fArray != null && Config.isSunMoonEnabled()) {
            GlStateManager.disableTexture2D();
            if (flag) {
               Shaders.disableTexture2D();
            }

            GlStateManager.shadeModel(7425);
            GL11.glPushMatrix();
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(MathHelper.sin(this.theWorld.getCelestialAngleRadians(f)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            float f8 = fArray[0];
            float f9 = fArray[1];
            float f10 = fArray[2];
            if (n != 2) {
               float f11 = (f8 * 30.0F + f9 * 59.0F + f10 * 11.0F) / 100.0F;
               float f12 = (f8 * 30.0F + f9 * 70.0F) / 100.0F;
               float f13 = (f8 * 30.0F + f10 * 70.0F) / 100.0F;
               f8 = f11;
               f9 = f12;
               f10 = f13;
            }

            worldRenderer.begin(6, DefaultVertexFormats.POSITION_COLOR);
            worldRenderer.pos(0.0, 100.0, 0.0).color(f8, f9, f10, fArray[3]).endVertex();

            for (int i = 0; i <= 16; i++) {
               float f14 = i * (float) Math.PI * 2.0F / 16.0F;
               float f15 = MathHelper.sin(f14);
               float f16 = MathHelper.cos(f14);
               worldRenderer.pos(f15 * 120.0F, f16 * 120.0F, -f16 * 40.0F * fArray[3]).color(fArray[0], fArray[1], fArray[2], 0.0F).endVertex();
            }

            tessellator.draw();
            GL11.glPopMatrix();
            GlStateManager.shadeModel(7424);
         }

         GlStateManager.enableTexture2D();
         if (flag) {
            Shaders.enableTexture2D();
         }

         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         GL11.glPushMatrix();
         float f17 = 1.0F - this.theWorld.getRainStrength(f);
         GlStateManager.color(1.0F, 1.0F, 1.0F, f17);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         CustomSky.handleWorld(this.theWorld, this.renderEngine, this.theWorld.getCelestialAngle(f), f17);
         if (flag) {
            GL11.glRotatef(Shaders.sunPathRotation * 1.0F, 0.0F, 0.0F, 1.0F);
            Shaders.checkGLError("preCelestialRotate");
         }

         GL11.glRotatef(this.theWorld.getCelestialAngle(f) * 360.0F, 1.0F, 0.0F, 0.0F);
         if (flag) {
            Shaders.postCelestialRotate();
         }

         float f18 = 30.0F;
         if (Config.isSunTexture()) {
            this.renderEngine.bindTexture(locationSunPng);
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
            worldRenderer.pos(-f18, 100.0, -f18).tex(0.0, 0.0).endVertex();
            worldRenderer.pos(f18, 100.0, -f18).tex(1.0, 0.0).endVertex();
            worldRenderer.pos(f18, 100.0, f18).tex(1.0, 1.0).endVertex();
            worldRenderer.pos(-f18, 100.0, f18).tex(0.0, 1.0).endVertex();
            tessellator.draw();
         }

         f18 = 20.0F;
         if (Config.isMoonTexture()) {
            this.renderEngine.bindTexture(locationMoonPhasesPng);
            int moonPhase = this.theWorld.getMoonPhase();
            int n3 = moonPhase % 4;
            int n4 = moonPhase / 4 % 2;
            float f19 = n3 / 4.0F;
            float f20 = n4 / 2.0F;
            float f21 = (n3 + 1) / 4.0F;
            float f22 = (n4 + 1) / 2.0F;
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
            worldRenderer.pos(-f18, -100.0, f18).tex(f21, f22).endVertex();
            worldRenderer.pos(f18, -100.0, f18).tex(f19, f22).endVertex();
            worldRenderer.pos(f18, -100.0, -f18).tex(f19, f20).endVertex();
            worldRenderer.pos(-f18, -100.0, -f18).tex(f21, f20).endVertex();
            tessellator.draw();
         }

         GlStateManager.disableTexture2D();
         if (flag) {
            Shaders.disableTexture2D();
         }

         float f23 = this.theWorld.getStarBrightness(f) * f17;
         if (f23 > 0.0F && Config.isStarsEnabled() && !CustomSky.hasSkyLayers(this.theWorld)) {
            GlStateManager.color(f23, f23, f23, f23);
            if (this.vboEnabled) {
               this.starVBO.bindBuffer();
               GL11.glEnableClientState(32884);
               GL11.glVertexPointer(3, 5126, 12, 0L);
               this.starVBO.drawArrays(7);
               this.starVBO.unbindBuffer();
               GL11.glDisableClientState(32884);
            } else {
               GL11.glCallList(this.starGLCallList);
            }
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableBlend();
         GlStateManager.enableAlpha();
         GlStateManager.enableFog();
         if (flag) {
            Shaders.fogEnabled = true;
            Shaders.handleText("fogMode", Shaders.fogMode);
         }

         GL11.glPopMatrix();
         GlStateManager.disableTexture2D();
         if (flag) {
            Shaders.disableTexture2D();
         }

         GlStateManager.color(0.0F, 0.0F, 0.0F, 1.0F);
         double d = this.mc.thePlayer.getPositionEyes(f).doubleValue3 - this.theWorld.getHorizon();
         if (d < 0.0) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 12.0F, 0.0F);
            if (this.vboEnabled) {
               this.sky2VBO.bindBuffer();
               GL11.glEnableClientState(32884);
               GL11.glVertexPointer(3, 5126, 12, 0L);
               this.sky2VBO.drawArrays(7);
               this.sky2VBO.unbindBuffer();
               GL11.glDisableClientState(32884);
            } else {
               GL11.glCallList(this.glSkyList2);
            }

            GL11.glPopMatrix();
            float f24 = -((float)(d + 65.0));
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
            worldRenderer.pos(-1.0, f24, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, f24, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, f24, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, f24, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, f24, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, f24, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, f24, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, f24, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            tessellator.draw();
         }

         if (this.theWorld.provider.isSkyColored()) {
            GlStateManager.color(f2 * 0.2F + 0.04F, f3 * 0.2F + 0.04F, f4 * 0.6F + 0.1F, 1.0F);
         } else {
            GlStateManager.color(f2, f3, f4, 1.0F);
         }

         if (this.mc.gameSettings.renderDistanceChunks <= 4) {
            GlStateManager.color(this.mc.entityRenderer.fogColorRed, this.mc.entityRenderer.fogColorGreen, this.mc.entityRenderer.fogColorBlue, 1.0F);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -((float)(d - 16.0)), 0.0F);
         if (Config.isSkyEnabled()) {
            GL11.glCallList(this.glSkyList2);
         }

         GL11.glPopMatrix();
         GlStateManager.enableTexture2D();
         if (flag) {
            Shaders.enableTexture2D();
         }

         GlStateManager.depthMask(true);
      }
   }

   public void setWorldAndLoadRenderers(WorldClient worldClient) {
      if (this.theWorld != null) {
         this.theWorld.removeWorldAccess(this);
      }

      this.frustumUpdatePosX = Double.MIN_VALUE;
      this.frustumUpdatePosY = Double.MIN_VALUE;
      this.frustumUpdatePosZ = Double.MIN_VALUE;
      this.frustumUpdatePosChunkX = Integer.MIN_VALUE;
      this.frustumUpdatePosChunkY = Integer.MIN_VALUE;
      this.frustumUpdatePosChunkZ = Integer.MIN_VALUE;
      this.renderManager.set(worldClient);
      this.theWorld = worldClient;
      if (Config.isDynamicLights()) {
         DynamicLights.clear();
      }

      if (worldClient != null) {
         worldClient.addWorldAccess(this);
         this.loadRenderers();
      }
   }

   private void generateSky() {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      if (this.skyVBO != null) {
         this.skyVBO.deleteGlBuffers();
      }

      if (this.glSkyList >= 0) {
         GL11.glDeleteLists(this.glSkyList, 1);
         this.glSkyList = -1;
      }

      if (this.vboEnabled) {
         this.skyVBO = new VertexBuffer(this.vertexBufferFormat);
         this.renderSky(worldRenderer, 16.0F, false);
         worldRenderer.finishDrawing();
         worldRenderer.reset();
         this.skyVBO.bufferData(worldRenderer.getByteBuffer());
      } else {
         this.glSkyList = GLAllocation.generateDisplayLists(1);
         GL11.glNewList(this.glSkyList, 4864);
         this.renderSky(worldRenderer, 16.0F, false);
         tessellator.draw();
         GL11.glEndList();
      }
   }

   private void renderSkyEnd() {
      if (Config.isSkyEnabled()) {
         GlStateManager.disableFog();
         GlStateManager.disableAlpha();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         GlStateManager.depthMask(false);
         this.renderEngine.bindTexture(locationEndSkyPng);
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();

         for (int i = 0; i < 6; i++) {
            GL11.glPushMatrix();
            if (i == 1) {
               GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 2) {
               GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 3) {
               GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 4) {
               GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            }

            if (i == 5) {
               GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            }

            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(-100.0, -100.0, -100.0).tex(0.0, 0.0).color(40, 40, 40, 255).endVertex();
            worldRenderer.pos(-100.0, -100.0, 100.0).tex(0.0, 16.0).color(40, 40, 40, 255).endVertex();
            worldRenderer.pos(100.0, -100.0, 100.0).tex(16.0, 16.0).color(40, 40, 40, 255).endVertex();
            worldRenderer.pos(100.0, -100.0, -100.0).tex(16.0, 0.0).color(40, 40, 40, 255).endVertex();
            tessellator.draw();
            GL11.glPopMatrix();
         }

         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         GlStateManager.enableAlpha();
      }
   }

   public void setupTerrain(Entity entity, double d, ICamera iCamera, int n, boolean flag2) {
      if (this.mc.gameSettings.renderDistanceChunks != this.renderDistanceChunks) {
         this.loadRenderers();
      }

      this.theWorld.theProfiler.startSection("camera");
      double d2 = entity.posX - this.frustumUpdatePosX;
      double d3 = entity.posY - this.frustumUpdatePosY;
      double d4 = entity.posZ - this.frustumUpdatePosZ;
      if (this.frustumUpdatePosChunkX != entity.chunkCoordX
         || this.frustumUpdatePosChunkY != entity.chunkCoordY
         || this.frustumUpdatePosChunkZ != entity.chunkCoordZ
         || d2 * d2 + d3 * d3 + d4 * d4 > 16.0) {
         this.frustumUpdatePosX = entity.posX;
         this.frustumUpdatePosY = entity.posY;
         this.frustumUpdatePosZ = entity.posZ;
         this.frustumUpdatePosChunkX = entity.chunkCoordX;
         this.frustumUpdatePosChunkY = entity.chunkCoordY;
         this.frustumUpdatePosChunkZ = entity.chunkCoordZ;
         this.viewFrustum.updateChunkPositions(entity.posX, entity.posZ);
      }

      if (Config.isDynamicLights()) {
         DynamicLights.update(this);
      }

      this.theWorld.theProfiler.endStartSection("renderlistcamera");
      double d5 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * d;
      double d6 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * d;
      double d7 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * d;
      this.renderContainer.initialize(d5, d6, d7);
      this.theWorld.theProfiler.endStartSection("cull");
      if (this.debugFixedClippingHelper != null) {
         Frustum frustum = new Frustum(this.debugFixedClippingHelper);
         frustum.setPosition(this.debugTerrainFrustumPosition.x, this.debugTerrainFrustumPosition.y, this.debugTerrainFrustumPosition.z);
         iCamera = frustum;
      }

      this.mc.mcProfiler.endStartSection("culling");
      BlockPos blockPos = new BlockPos(d5, d6 + entity.getEyeHeight(), d7);
      RenderChunk renderChunk = this.viewFrustum.getRenderChunk(blockPos);
      BlockPos blockPos2 = new BlockPos(
         MathHelper.floor_double(d5 / 16.0) * 16, MathHelper.floor_double(d6 / 16.0) * 16, MathHelper.floor_double(d7 / 16.0) * 16
      );
      this.displayListEntitiesDirty = this.displayListEntitiesDirty
         || !this.chunksToUpdate.isEmpty()
         || entity.posX != this.lastViewEntityX
         || entity.posY != this.lastViewEntityY
         || entity.posZ != this.lastViewEntityZ
         || entity.rotationPitch != this.lastViewEntityPitch
         || entity.rotationYaw != this.lastViewEntityYaw;
      this.lastViewEntityX = entity.posX;
      this.lastViewEntityY = entity.posY;
      this.lastViewEntityZ = entity.posZ;
      this.lastViewEntityPitch = entity.rotationPitch;
      this.lastViewEntityYaw = entity.rotationYaw;
      boolean flag = this.debugFixedClippingHelper != null;
      Lagometer.timerVisibility.start();
      if (Shaders.isShadowPass) {
         this.renderInfos = this.renderInfosShadow;
         this.renderInfosEntities = this.renderInfosEntitiesShadow;
         this.renderInfosTileEntities = this.renderInfosTileEntitiesShadow;
         if (!flag && this.displayListEntitiesDirty) {
            this.renderInfos.clear();
            this.renderInfosEntities.clear();
            this.renderInfosTileEntities.clear();
            RenderInfoLazy renderInfoLazy = new RenderInfoLazy();
            Iterator iterator = ShadowUtils.makeShadowChunkIterator(this.theWorld, d, entity, this.renderDistanceChunks, this.viewFrustum);

            while (iterator.hasNext()) {
               RenderChunk renderChunk2 = (RenderChunk)iterator.next();
               if (renderChunk2 != null) {
                  renderInfoLazy.setRenderChunk(renderChunk2);
                  if (!renderChunk2.compiledChunk.isEmpty() || renderChunk2.isNeedsUpdate()) {
                     this.renderInfos.add(renderInfoLazy.getRenderInfo());
                  }

                  BlockPos blockPos3 = renderChunk2.getPosition();
                  if (ChunkUtils.hasEntities(this.theWorld.getChunkFromBlockCoords(blockPos3))) {
                     this.renderInfosEntities.add(renderInfoLazy.getRenderInfo());
                  }

                  if (!renderChunk2.getCompiledChunk().getTileEntities().isEmpty()) {
                     this.renderInfosTileEntities.add(renderInfoLazy.getRenderInfo());
                  }
               }
            }
         }
      } else {
         this.renderInfos = this.renderInfosNormal;
         this.renderInfosEntities = this.renderInfosEntitiesNormal;
         this.renderInfosTileEntities = this.renderInfosTileEntitiesNormal;
      }

      if (!flag && this.displayListEntitiesDirty && !Shaders.isShadowPass) {
         this.displayListEntitiesDirty = false;
         this.renderInfos.clear();
         this.renderInfosEntities.clear();
         this.renderInfosTileEntities.clear();
         this.visibilityDeque.clear();
         Deque deque = this.visibilityDeque;
         boolean flag4 = this.mc.renderChunksMany;
         if (renderChunk != null) {
            boolean flag5 = false;
            RenderGlobal.ContainerLocalRenderInformation containerLocalRenderInformation = new RenderGlobal.ContainerLocalRenderInformation(renderChunk, null, 0, null);
            Set set = SET_ALL_FACINGS;
            if (set.size() == 1) {
               Vector3f vector3f = this.getViewVector(entity, d);
               EnumFacing opposite = EnumFacing.getFacingFromVector(vector3f.x, vector3f.y, vector3f.z).getOpposite();
               set.remove(opposite);
            }

            if (set.isEmpty()) {
               flag5 = true;
            }

            if (flag5 && !flag2) {
               this.renderInfos.add(containerLocalRenderInformation);
            } else {
               if (flag2 && this.theWorld.getBlockState(blockPos).getBlock().isOpaqueCube()) {
                  flag4 = false;
               }

               renderChunk.setFrameIndex(n);
               deque.add(containerLocalRenderInformation);
            }
         } else {
            int n2 = blockPos.getY() > 0 ? 248 : 8;

            for (int i = -this.renderDistanceChunks; i <= this.renderDistanceChunks; i++) {
               for (int j = -this.renderDistanceChunks; j <= this.renderDistanceChunks; j++) {
                  RenderChunk renderChunk3 = this.viewFrustum.getRenderChunk(new BlockPos((i << 4) + 8, n2, (j << 4) + 8));
                  if (renderChunk3 != null && ((ICamera)iCamera).isBoundingBoxInFrustum(renderChunk3.boundingBox)) {
                     renderChunk3.setFrameIndex(n);
                     deque.add(new RenderGlobal.ContainerLocalRenderInformation(renderChunk3, null, 0, null));
                  }
               }
            }
         }

         EnumFacing[] enumFacingArray = EnumFacing.VALUES;
         int n3 = enumFacingArray.length;

         while (!deque.isEmpty()) {
            RenderGlobal.ContainerLocalRenderInformation containerLocalRenderInformation2 = (RenderGlobal.ContainerLocalRenderInformation)deque.poll();
            RenderChunk renderChunk4 = containerLocalRenderInformation2.renderChunk;
            EnumFacing enumFacing = containerLocalRenderInformation2.facing;
            BlockPos position = renderChunk4.getPosition();
            if (!renderChunk4.compiledChunk.isEmpty() || renderChunk4.isNeedsUpdate()) {
               this.renderInfos.add(containerLocalRenderInformation2);
            }

            if (ChunkUtils.hasEntities(this.theWorld.getChunkFromBlockCoords(position))) {
               this.renderInfosEntities.add(containerLocalRenderInformation2);
            }

            if (!renderChunk4.getCompiledChunk().getTileEntities().isEmpty()) {
               this.renderInfosTileEntities.add(containerLocalRenderInformation2);
            }

            for (EnumFacing enumFacing3 : enumFacingArray) {
               if ((!flag4 || !containerLocalRenderInformation2.set.contains(enumFacing3.getOpposite()))
                  && (!flag4 || enumFacing == null || renderChunk4.getCompiledChunk().isVisible(enumFacing.getOpposite(), enumFacing3))) {
                  RenderChunk renderChunk5 = this.computeRenderChunk(blockPos, renderChunk4, enumFacing3);
                  if (renderChunk5 != null && renderChunk5.setFrameIndex(n) && ((ICamera)iCamera).isBoundingBoxInFrustum(renderChunk5.boundingBox)) {
                     RenderGlobal.ContainerLocalRenderInformation containerLocalRenderInformation3 = new RenderGlobal.ContainerLocalRenderInformation(
                        renderChunk5, enumFacing3, containerLocalRenderInformation2.setFacing + 1, null
                     );
                     containerLocalRenderInformation3.set.addAll(containerLocalRenderInformation2.set);
                     containerLocalRenderInformation3.set.add(enumFacing3);
                     deque.add(containerLocalRenderInformation3);
                  }
               }
            }
         }
      }

      if (this.debugFixTerrainFrustum) {
         this.fixTerrainFrustum(d5, d6, d7);
         this.debugFixTerrainFrustum = false;
      }

      Lagometer.timerVisibility.end();
      if (Shaders.isShadowPass) {
         Shaders.mc.mcProfiler.endSection();
      } else {
         this.renderDispatcher.clearChunkUpdates();
         Set set2 = this.chunksToUpdate;
         this.chunksToUpdate = Sets.<RenderChunk>newLinkedHashSet();
         Iterator iterator2 = this.renderInfos.iterator();
         Lagometer.timerChunkUpdate.start();

         while (iterator2.hasNext()) {
            RenderGlobal.ContainerLocalRenderInformation containerLocalRenderInformation4 = (RenderGlobal.ContainerLocalRenderInformation)iterator2.next();
            RenderChunk renderChunk6 = containerLocalRenderInformation4.renderChunk;
            if (renderChunk6.isNeedsUpdate() || set2.contains(renderChunk6)) {
               this.displayListEntitiesDirty = true;
               if (this.isPositionInRenderChunk(blockPos2, containerLocalRenderInformation4.renderChunk)) {
                  if (!renderChunk6.isPlayerUpdate()) {
                     this.chunksToUpdateForced.add(renderChunk6);
                  } else {
                     this.mc.mcProfiler.startSection("build near");
                     this.renderDispatcher.updateChunkNow(renderChunk6);
                     renderChunk6.setNeedsUpdate(false);
                     this.mc.mcProfiler.endSection();
                  }
               } else {
                  this.chunksToUpdate.add(renderChunk6);
               }
            }
         }

         Lagometer.timerChunkUpdate.end();
         this.chunksToUpdate.addAll(set2);
         this.mc.mcProfiler.endSection();
      }
   }

   private void renderStars(WorldRenderer worldRenderer) {
      Random random = new Random(10842L);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION);

      for (int i = 0; i < 1500; i++) {
         double d = random.nextFloat() * 2.0F - 1.0F;
         double d2 = random.nextFloat() * 2.0F - 1.0F;
         double d3 = random.nextFloat() * 2.0F - 1.0F;
         double d4 = 0.15F + random.nextFloat() * 0.1F;
         double d5 = d * d + d2 * d2 + d3 * d3;
         if (d5 < 1.0 && d5 > 0.01) {
            d5 = 1.0 / Math.sqrt(d5);
            d *= d5;
            d2 *= d5;
            d3 *= d5;
            double d6 = d * 100.0;
            double d7 = d2 * 100.0;
            double d8 = d3 * 100.0;
            double d9 = Math.atan2(d, d3);
            double d10 = MathHelper.calculateAmount(d9);
            double d11 = MathHelper.calculateAmount2(d9);
            double d12 = Math.atan2(Math.sqrt(d * d + d3 * d3), d2);
            double d13 = MathHelper.calculateAmount(d12);
            double d14 = MathHelper.calculateAmount2(d12);
            double d15 = random.nextDouble() * Math.PI * 2.0;
            double d16 = MathHelper.calculateAmount(d15);
            double d17 = MathHelper.calculateAmount2(d15);

            for (int j = 0; j < 4; j++) {
               double d18 = ((j & 2) - 1) * d4;
               double d19 = ((j + 1 & 2) - 1) * d4;
               double d20 = d18 * d17 - d19 * d16;
               double d21 = d19 * d17 + d18 * d16;
               double d22 = d20 * d13 + 0.0 * d14;
               double d23 = 0.0 * d13 - d20 * d14;
               double d24 = d23 * d10 - d21 * d11;
               double d25 = d21 * d10 + d23 * d11;
               worldRenderer.pos(d6 + d24, d7 + d22, d8 + d25).endVertex();
            }
         }
      }
   }

   @Override
   public void sendBlockBreakProgress(int n, BlockPos blockPos, int n2) {
      if (n2 >= 0 && n2 < 10) {
         DestroyBlockProgress destroyBlockProgress = (DestroyBlockProgress)this.damagedBlocks.get(n);
         if (destroyBlockProgress == null || destroyBlockProgress.getPosition().getX() != blockPos.getX() || destroyBlockProgress.getPosition().getY() != blockPos.getY() || destroyBlockProgress.getPosition().getZ() != blockPos.getZ()) {
            destroyBlockProgress = new DestroyBlockProgress(n, blockPos);
            this.damagedBlocks.put(n, destroyBlockProgress);
         }

         destroyBlockProgress.setPartialBlockDamage(n2);
         destroyBlockProgress.setCloudUpdateTick(this.cloudTickCounter);
      } else {
         this.damagedBlocks.remove(n);
      }
   }

   public String getDebugInfoEntities() {
      return "E: "
         + this.countEntitiesRendered
         + "/"
         + this.countEntitiesTotal
         + ", B: "
         + this.countEntitiesHidden
         + ", I: "
         + (this.countEntitiesTotal - this.countEntitiesHidden - this.countEntitiesRendered)
         + ", "
         + Config.getVersionDebug();
   }

   @Override
   public void playRecord(String string, BlockPos blockPos) {
      ISound iSound = (ISound)this.mapSoundPositions.get(blockPos);
      if (iSound != null) {
         this.mc.getSoundHandler().stopSound(iSound);
         this.mapSoundPositions.remove(blockPos);
      }

      if (string != null) {
         ItemRecord itemRecord = ItemRecord.getRecord(string);
         if (itemRecord != null) {
            this.mc.ingameGUI.setRecordPlayingMessage(itemRecord.getRecordNameLocal());
         }

         ResourceLocation resourceLocation = null;
         if (Reflector.reflectorMethod75.isActive() && itemRecord != null) {
            resourceLocation = (ResourceLocation)Reflector.createObject4(itemRecord, Reflector.reflectorMethod75, string);
         }

         if (resourceLocation == null) {
            resourceLocation = new ResourceLocation(string);
         }

         PositionedSoundRecord positionedSoundRecord = PositionedSoundRecord.create(resourceLocation, blockPos.getX(), blockPos.getY(), blockPos.getZ());
         this.mapSoundPositions.put(blockPos, positionedSoundRecord);
         this.mc.getSoundHandler().playSound(positionedSoundRecord);
      }
   }

   private void renderCloudsFancy(float f, int n) {
      this.cloudRenderer.handleState(true, this.cloudTickCounter, f);
      f = 0.0F;
      GlStateManager.disableCull();
      float f2 = (float)(
         this.mc.getRenderViewEntity().lastTickPosY + (this.mc.getRenderViewEntity().posY - this.mc.getRenderViewEntity().lastTickPosY) * f
      );
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      double d = this.cloudTickCounter + f;
      double d2 = (
            this.mc.getRenderViewEntity().prevPosX + (this.mc.getRenderViewEntity().posX - this.mc.getRenderViewEntity().prevPosX) * f + d * 0.03F
         )
         / 12.0;
      double d3 = (this.mc.getRenderViewEntity().prevPosZ + (this.mc.getRenderViewEntity().posZ - this.mc.getRenderViewEntity().prevPosZ) * f) / 12.0
         + 0.33F;
      float f3 = this.theWorld.provider.getCloudHeight() - f2 + 0.33F;
      f3 += this.mc.gameSettings.ofCloudsHeight * 128.0F;
      int n2 = MathHelper.floor_double(d2 / 2048.0);
      int n3 = MathHelper.floor_double(d3 / 2048.0);
      d2 -= n2 * 2048;
      d3 -= n3 * 2048;
      this.renderEngine.bindTexture(locationCloudsPng);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      Vec3d vec3d = this.theWorld.getCloudColour(f);
      float f4 = (float)vec3d.doubleValue;
      float f5 = (float)vec3d.doubleValue3;
      float f6 = (float)vec3d.doubleValue2;
      if (n != 2) {
         float f7 = (f4 * 30.0F + f5 * 59.0F + f6 * 11.0F) / 100.0F;
         float f8 = (f4 * 30.0F + f5 * 70.0F) / 100.0F;
         float f9 = (f4 * 30.0F + f6 * 70.0F) / 100.0F;
         f4 = f7;
         f5 = f8;
         f6 = f9;
      }

      float f10 = f4 * 0.9F;
      float f11 = f5 * 0.9F;
      float f12 = f6 * 0.9F;
      float f13 = f4 * 0.7F;
      float f14 = f5 * 0.7F;
      float f15 = f6 * 0.7F;
      float f16 = f4 * 0.8F;
      float f17 = f5 * 0.8F;
      float f18 = f6 * 0.8F;
      float f19 = MathHelper.floor_double(d2) * 0.00390625F;
      float f20 = MathHelper.floor_double(d3) * 0.00390625F;
      float f21 = (float)(d2 - MathHelper.floor_double(d2));
      float f22 = (float)(d3 - MathHelper.floor_double(d3));
      GL11.glScalef(12.0F, 1.0F, 12.0F);

      for (int i = 0; i < 2; i++) {
         if (i == 0) {
            GlStateManager.colorMask(false, false, false, false);
         } else {
            switch (n) {
               case 0:
                  GlStateManager.colorMask(false, true, true, true);
                  break;
               case 1:
                  GlStateManager.colorMask(true, false, false, true);
                  break;
               case 2:
                  GlStateManager.colorMask(true, true, true, true);
            }
         }

         this.cloudRenderer.renderGlList();
      }

      if (this.cloudRenderer.shouldUpdateGlList()) {
         this.cloudRenderer.startUpdateGlList();

         for (int j = -3; j <= 4; j++) {
            for (int k = -3; k <= 4; k++) {
               worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
               float f23 = j * 8;
               float f24 = k * 8;
               float f25 = f23 - f21;
               float f26 = f24 - f22;
               if (f3 > -5.0F) {
                  worldRenderer.pos(f25 + 0.0F, f3 + 0.0F, f26 + 8.0F)
                     .tex((f23 + 0.0F) * 0.00390625F + f19, (f24 + 8.0F) * 0.00390625F + f20)
                     .color(f13, f14, f15, 0.8F)
                     .normal(0.0F, -1.0F, 0.0F)
                     .endVertex();
                  worldRenderer.pos(f25 + 8.0F, f3 + 0.0F, f26 + 8.0F)
                     .tex((f23 + 8.0F) * 0.00390625F + f19, (f24 + 8.0F) * 0.00390625F + f20)
                     .color(f13, f14, f15, 0.8F)
                     .normal(0.0F, -1.0F, 0.0F)
                     .endVertex();
                  worldRenderer.pos(f25 + 8.0F, f3 + 0.0F, f26 + 0.0F)
                     .tex((f23 + 8.0F) * 0.00390625F + f19, (f24 + 0.0F) * 0.00390625F + f20)
                     .color(f13, f14, f15, 0.8F)
                     .normal(0.0F, -1.0F, 0.0F)
                     .endVertex();
                  worldRenderer.pos(f25 + 0.0F, f3 + 0.0F, f26 + 0.0F)
                     .tex((f23 + 0.0F) * 0.00390625F + f19, (f24 + 0.0F) * 0.00390625F + f20)
                     .color(f13, f14, f15, 0.8F)
                     .normal(0.0F, -1.0F, 0.0F)
                     .endVertex();
               }

               if (f3 <= 5.0F) {
                  worldRenderer.pos(f25 + 0.0F, f3 + 4.0F - 9.765625E-4F, f26 + 8.0F)
                     .tex((f23 + 0.0F) * 0.00390625F + f19, (f24 + 8.0F) * 0.00390625F + f20)
                     .color(f4, f5, f6, 0.8F)
                     .normal(0.0F, 1.0F, 0.0F)
                     .endVertex();
                  worldRenderer.pos(f25 + 8.0F, f3 + 4.0F - 9.765625E-4F, f26 + 8.0F)
                     .tex((f23 + 8.0F) * 0.00390625F + f19, (f24 + 8.0F) * 0.00390625F + f20)
                     .color(f4, f5, f6, 0.8F)
                     .normal(0.0F, 1.0F, 0.0F)
                     .endVertex();
                  worldRenderer.pos(f25 + 8.0F, f3 + 4.0F - 9.765625E-4F, f26 + 0.0F)
                     .tex((f23 + 8.0F) * 0.00390625F + f19, (f24 + 0.0F) * 0.00390625F + f20)
                     .color(f4, f5, f6, 0.8F)
                     .normal(0.0F, 1.0F, 0.0F)
                     .endVertex();
                  worldRenderer.pos(f25 + 0.0F, f3 + 4.0F - 9.765625E-4F, f26 + 0.0F)
                     .tex((f23 + 0.0F) * 0.00390625F + f19, (f24 + 0.0F) * 0.00390625F + f20)
                     .color(f4, f5, f6, 0.8F)
                     .normal(0.0F, 1.0F, 0.0F)
                     .endVertex();
               }

               if (j > -1) {
                  for (int l = 0; l < 8; l++) {
                     worldRenderer.pos(f25 + l + 0.0F, f3 + 0.0F, f26 + 8.0F)
                        .tex((f23 + l + 0.5F) * 0.00390625F + f19, (f24 + 8.0F) * 0.00390625F + f20)
                        .color(f10, f11, f12, 0.8F)
                        .normal(-1.0F, 0.0F, 0.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + l + 0.0F, f3 + 4.0F, f26 + 8.0F)
                        .tex((f23 + l + 0.5F) * 0.00390625F + f19, (f24 + 8.0F) * 0.00390625F + f20)
                        .color(f10, f11, f12, 0.8F)
                        .normal(-1.0F, 0.0F, 0.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + l + 0.0F, f3 + 4.0F, f26 + 0.0F)
                        .tex((f23 + l + 0.5F) * 0.00390625F + f19, (f24 + 0.0F) * 0.00390625F + f20)
                        .color(f10, f11, f12, 0.8F)
                        .normal(-1.0F, 0.0F, 0.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + l + 0.0F, f3 + 0.0F, f26 + 0.0F)
                        .tex((f23 + l + 0.5F) * 0.00390625F + f19, (f24 + 0.0F) * 0.00390625F + f20)
                        .color(f10, f11, f12, 0.8F)
                        .normal(-1.0F, 0.0F, 0.0F)
                        .endVertex();
                  }
               }

               if (j <= 1) {
                  for (int m = 0; m < 8; m++) {
                     worldRenderer.pos(f25 + m + 1.0F - 9.765625E-4F, f3 + 0.0F, f26 + 8.0F)
                        .tex((f23 + m + 0.5F) * 0.00390625F + f19, (f24 + 8.0F) * 0.00390625F + f20)
                        .color(f10, f11, f12, 0.8F)
                        .normal(1.0F, 0.0F, 0.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + m + 1.0F - 9.765625E-4F, f3 + 4.0F, f26 + 8.0F)
                        .tex((f23 + m + 0.5F) * 0.00390625F + f19, (f24 + 8.0F) * 0.00390625F + f20)
                        .color(f10, f11, f12, 0.8F)
                        .normal(1.0F, 0.0F, 0.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + m + 1.0F - 9.765625E-4F, f3 + 4.0F, f26 + 0.0F)
                        .tex((f23 + m + 0.5F) * 0.00390625F + f19, (f24 + 0.0F) * 0.00390625F + f20)
                        .color(f10, f11, f12, 0.8F)
                        .normal(1.0F, 0.0F, 0.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + m + 1.0F - 9.765625E-4F, f3 + 0.0F, f26 + 0.0F)
                        .tex((f23 + m + 0.5F) * 0.00390625F + f19, (f24 + 0.0F) * 0.00390625F + f20)
                        .color(f10, f11, f12, 0.8F)
                        .normal(1.0F, 0.0F, 0.0F)
                        .endVertex();
                  }
               }

               if (k > -1) {
                  for (int index = 0; index < 8; index++) {
                     worldRenderer.pos(f25 + 0.0F, f3 + 4.0F, f26 + index + 0.0F)
                        .tex((f23 + 0.0F) * 0.00390625F + f19, (f24 + index + 0.5F) * 0.00390625F + f20)
                        .color(f16, f17, f18, 0.8F)
                        .normal(0.0F, 0.0F, -1.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + 8.0F, f3 + 4.0F, f26 + index + 0.0F)
                        .tex((f23 + 8.0F) * 0.00390625F + f19, (f24 + index + 0.5F) * 0.00390625F + f20)
                        .color(f16, f17, f18, 0.8F)
                        .normal(0.0F, 0.0F, -1.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + 8.0F, f3 + 0.0F, f26 + index + 0.0F)
                        .tex((f23 + 8.0F) * 0.00390625F + f19, (f24 + index + 0.5F) * 0.00390625F + f20)
                        .color(f16, f17, f18, 0.8F)
                        .normal(0.0F, 0.0F, -1.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + 0.0F, f3 + 0.0F, f26 + index + 0.0F)
                        .tex((f23 + 0.0F) * 0.00390625F + f19, (f24 + index + 0.5F) * 0.00390625F + f20)
                        .color(f16, f17, f18, 0.8F)
                        .normal(0.0F, 0.0F, -1.0F)
                        .endVertex();
                  }
               }

               if (k <= 1) {
                  for (int index2 = 0; index2 < 8; index2++) {
                     worldRenderer.pos(f25 + 0.0F, f3 + 4.0F, f26 + index2 + 1.0F - 9.765625E-4F)
                        .tex((f23 + 0.0F) * 0.00390625F + f19, (f24 + index2 + 0.5F) * 0.00390625F + f20)
                        .color(f16, f17, f18, 0.8F)
                        .normal(0.0F, 0.0F, 1.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + 8.0F, f3 + 4.0F, f26 + index2 + 1.0F - 9.765625E-4F)
                        .tex((f23 + 8.0F) * 0.00390625F + f19, (f24 + index2 + 0.5F) * 0.00390625F + f20)
                        .color(f16, f17, f18, 0.8F)
                        .normal(0.0F, 0.0F, 1.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + 8.0F, f3 + 0.0F, f26 + index2 + 1.0F - 9.765625E-4F)
                        .tex((f23 + 8.0F) * 0.00390625F + f19, (f24 + index2 + 0.5F) * 0.00390625F + f20)
                        .color(f16, f17, f18, 0.8F)
                        .normal(0.0F, 0.0F, 1.0F)
                        .endVertex();
                     worldRenderer.pos(f25 + 0.0F, f3 + 0.0F, f26 + index2 + 1.0F - 9.765625E-4F)
                        .tex((f23 + 0.0F) * 0.00390625F + f19, (f24 + index2 + 0.5F) * 0.00390625F + f20)
                        .color(f16, f17, f18, 0.8F)
                        .normal(0.0F, 0.0F, 1.0F)
                        .endVertex();
                  }
               }

               tessellator.draw();
            }
         }

         this.cloudRenderer.endUpdateGlList();
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableBlend();
      GlStateManager.enableCull();
   }

   public boolean hasCloudFog(double d, double d2, double d3, float f) {
      return false;
   }

   public static class ContainerLocalRenderInformation {
      public final int setFacing;
      public final RenderChunk renderChunk;
      public final EnumFacing facing;
      public final Set<EnumFacing> set = EnumSet.noneOf(EnumFacing.class);

      public ContainerLocalRenderInformation(RenderChunk renderChunk, EnumFacing facing, int setFacing, Object object) {
         this(renderChunk, facing, setFacing);
      }

      public ContainerLocalRenderInformation(RenderChunk renderChunk, EnumFacing facing, int setFacing) {
         this.renderChunk = renderChunk;
         this.facing = facing;
         this.setFacing = setFacing;
      }
   }
}
