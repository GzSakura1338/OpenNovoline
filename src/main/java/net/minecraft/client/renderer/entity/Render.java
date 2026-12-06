package net.minecraft.client.renderer.entity;

import wtf.novoline.gui.alt.preview.PreviewPlayer;
import wtf.novoline.module.Modules;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.optifine.shaders.Shaders;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.misc.Optimizations;
import wtf.novoline.module.visuals.Chams;
import wtf.novoline.module.visuals.Glow;

public abstract class Render<T extends Entity> {
   private static final ResourceLocation shadowTextures = new ResourceLocation("textures/misc/shadow.png");
   public float shadowOpaque = 1.0F;
   public final RenderManager renderManager;
   public float shadowSize;

   public void doRenderShadowAndFire(Entity entity, double d, double d2, double d3, float f, float f2) {
      if (this.renderManager.options != null) {
         if (this.renderManager.options.entityShadows && this.shadowSize > 0.0F && !entity.isInvisible() && this.renderManager.isRenderShadow()) {
            double d4 = this.renderManager.getDistanceToCamera(entity.posX, entity.posY, entity.posZ);
            float f3 = (float)((1.0 - d4 / 256.0) * this.shadowOpaque);
            Chams module = Modules.CHAMS.getModule();
            Glow glow = Modules.GLOW.getModule();
            boolean flag = module.isEnabled() && module.getMode().checkText2("Shader") && !module.getTargets().isEmpty();
            boolean flag2 = glow.isEnabled() && glow.getMode().checkText2("Shader") && !glow.getTargets().isEmpty();
            if (f3 > 0.0F
               && (!flag || !module.shouldRender(entity))
               && (!flag2 || !glow.checkEntity2(entity))
               && (!Optimizations.isEnabled4() || !(entity instanceof EntityItem))) {
               this.renderShadow(entity, d, d2, d3, f3, f2);
            }
         }

         if (entity.canRenderOnFire() && (!(entity instanceof EntityPlayer) || !((EntityPlayer)entity).isSpectator())) {
            this.renderEntityOnFire(entity, d, d2, d3, f2);
         }
      }
   }

   public void bindTexture(ResourceLocation resourceLocation) {
      this.renderManager.renderEngine.bindTexture(resourceLocation);
   }

   public void doRender(T t, double d, double d2, double d3, float f, float f2) {
      if (!(t instanceof PreviewPlayer)) {
         this.renderName((T)t, d, d2, d3);
      }
   }

   public void renderOffsetLivingLabel(T t, double d, double d2, double d3, String string, float f, double d4) {
      this.renderLivingLabel((T)t, string, d, d2, d3, 64);
   }

   public boolean bindEntityTexture(T t) {
      ResourceLocation resourceLocation = this.getEntityTexture((T)t);
      if (resourceLocation == null) {
         return false;
      } else {
         this.bindTexture(resourceLocation);
         return true;
      }
   }

   public abstract ResourceLocation getEntityTexture(T t);

   public FontRenderer getFontRendererFromRenderManager() {
      return this.renderManager.getFontRenderer();
   }

   public void renderLivingLabel(T t, String string, double d, double d2, double d3, int n) {
      double d4 = t.getDistanceSqToEntity(this.renderManager.livingPlayer);
      if (d4 <= n * n) {
         FontRenderer fontRendererFromRenderManager = this.getFontRendererFromRenderManager();
         float f = 1.6F;
         float f2 = 0.016666668F * f;
         GL11.glPushMatrix();
         GL11.glTranslatef((float)d + 0.0F, (float)d2 + t.height + 0.5F, (float)d3);
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(-f2, -f2, f2);
         GlStateManager.disableLighting();
         GlStateManager.depthMask(false);
         GlStateManager.disableDepth();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         int n2 = 0;
         if (string.equals("deadmau5")) {
            n2 = -10;
         }

         int n3 = fontRendererFromRenderManager.calculateNumber(string) / 2;
         GlStateManager.disableTexture2D();
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
         worldRenderer.pos(-n3 - 1, -1 + n2, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
         worldRenderer.pos(-n3 - 1, 8 + n2, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
         worldRenderer.pos(n3 + 1, 8 + n2, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
         worldRenderer.pos(n3 + 1, -1 + n2, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
         tessellator.draw();
         GlStateManager.enableTexture2D();
         fontRendererFromRenderManager.drawString(string, -fontRendererFromRenderManager.calculateNumber(string) / 2, n2, 553648127);
         GlStateManager.enableDepth();
         GlStateManager.depthMask(true);
         fontRendererFromRenderManager.drawString(string, -fontRendererFromRenderManager.calculateNumber(string) / 2, n2, -1);
         GlStateManager.enableLighting();
         GlStateManager.disableBlend();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }
   }

   private void renderEntityOnFire(Entity entity, double d, double d2, double d3, float f) {
      GlStateManager.disableLighting();
      TextureMap textureMapBlocks = Minecraft.getMinecraft().getTextureMapBlocks();
      TextureAtlasSprite textureAtlasSprite = textureMapBlocks.getAtlasSprite("minecraft:blocks/fire_layer_0");
      TextureAtlasSprite textureAtlasSprite2 = textureMapBlocks.getAtlasSprite("minecraft:blocks/fire_layer_1");
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      float f2 = entity.width * 1.4F;
      GL11.glScalef(f2, f2, f2);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      float f3 = 0.5F;
      float f4 = 0.0F;
      float f5 = entity.height / f2;
      float f6 = (float)(entity.posY - entity.getEntityBoundingBox().minY);
      GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.0F, -0.3F + (int)f5 * 0.02F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      float f7 = 0.0F;
      int n = 0;
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);

      while (f5 > 0.0F) {
         TextureAtlasSprite textureAtlasSprite3 = n % 2 == 0 ? textureAtlasSprite : textureAtlasSprite2;
         this.bindTexture(TextureMap.locationBlocksTexture);
         float minU = textureAtlasSprite3.getMinU();
         float minV = textureAtlasSprite3.getMinV();
         float maxU = textureAtlasSprite3.getMaxU();
         float maxV = textureAtlasSprite3.getMaxV();
         if (n / 2 % 2 == 0) {
            float f12 = maxU;
            maxU = minU;
            minU = f12;
         }

         worldRenderer.pos(f3 - f4, 0.0F - f6, f7).tex(maxU, maxV).endVertex();
         worldRenderer.pos(-f3 - f4, 0.0F - f6, f7).tex(minU, maxV).endVertex();
         worldRenderer.pos(-f3 - f4, 1.4F - f6, f7).tex(minU, minV).endVertex();
         worldRenderer.pos(f3 - f4, 1.4F - f6, f7).tex(maxU, minV).endVertex();
         f5 -= 0.45F;
         f6 -= 0.45F;
         f3 *= 0.9F;
         f7 += 0.03F;
         n++;
      }

      tessellator.draw();
      GL11.glPopMatrix();
      GlStateManager.enableLighting();
   }

   public void renderName(T t, double d, double d2, double d3) {
      if (this.canRenderName((T)t)) {
         this.renderLivingLabel((T)t, t.getDisplayName().getFormattedText(), d, d2, d3, 64);
      }
   }

   public RenderManager getRenderManager() {
      return this.renderManager;
   }

   private void renderShadow(Entity entity, double d, double d2, double d3, float f, float f2) {
      if (!Shaders.shaderPackLoaded || !Shaders.shouldSkipDefaultShadow) {
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         this.renderManager.renderEngine.bindTexture(shadowTextures);
         World worldFromRenderManager = this.getWorldFromRenderManager();
         GlStateManager.depthMask(false);
         float f3 = this.shadowSize;
         if (entity instanceof EntityLiving) {
            EntityLiving entityLiving = (EntityLiving)entity;
            f3 *= entityLiving.getRenderSizeModifier();
            if (entityLiving.isChild()) {
               f3 *= 0.5F;
            }
         }

         double d4 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * f2;
         double d5 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * f2;
         double d6 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * f2;
         int n = MathHelper.floor_double(d4 - f3);
         int n2 = MathHelper.floor_double(d4 + f3);
         int n3 = MathHelper.floor_double(d5 - f3);
         int n4 = MathHelper.floor_double(d5);
         int n5 = MathHelper.floor_double(d6 - f3);
         int n6 = MathHelper.floor_double(d6 + f3);
         double d7 = d - d4;
         double d8 = d2 - d5;
         double d9 = d3 - d6;
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

         for (BlockPos blockPos : BlockPos.getAllInBoxMutable(new BlockPos(n, n3, n5), new BlockPos(n2, n4, n6))) {
            Block block = worldFromRenderManager.getBlockState(blockPos.down()).getBlock();
            if (block.getRenderType() != -1 && worldFromRenderManager.getLightFromNeighbors(blockPos) > 3) {
               this.renderShadowBlock(block, d, d2, d3, blockPos, f, f3, d7, d8, d9);
            }
         }

         tessellator.draw();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableBlend();
         GlStateManager.depthMask(true);
      }
   }

   private World getWorldFromRenderManager() {
      return this.renderManager.worldObj;
   }

   public boolean shouldRender(T t, ICamera iCamera, double d, double d2, double d3) {
      AxisAlignedBB entityBoundingBox = t.getEntityBoundingBox();
      if (entityBoundingBox.hasNaN() || entityBoundingBox.getAverageEdgeLength() == 0.0) {
         entityBoundingBox = new AxisAlignedBB(t.posX - 2.0, t.posY - 2.0, t.posZ - 2.0, t.posX + 2.0, t.posY + 2.0, t.posZ + 2.0);
      }

      return t.isInRangeToRender3d(d, d2, d3) && (t.ignoreFrustumCheck || iCamera.isBoundingBoxInFrustum(entityBoundingBox));
   }

   public static void renderOffsetAABB(AxisAlignedBB axisAlignedBB, double d, double d2, double d3) {
      GlStateManager.disableTexture2D();
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      worldRenderer.setTranslation(d, d2, d3);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_NORMAL);
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(0.0F, 0.0F, -1.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(0.0F, 0.0F, -1.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(0.0F, 0.0F, -1.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(0.0F, 0.0F, -1.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(0.0F, 0.0F, 1.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(0.0F, 0.0F, 1.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(0.0F, 0.0F, 1.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(0.0F, 0.0F, 1.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(0.0F, -1.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(0.0F, -1.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(0.0F, -1.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(0.0F, -1.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(-1.0F, 0.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(-1.0F, 0.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(-1.0F, 0.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(-1.0F, 0.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(1.0F, 0.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(1.0F, 0.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(1.0F, 0.0F, 0.0F).endVertex();
      worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(1.0F, 0.0F, 0.0F).endVertex();
      tessellator.draw();
      worldRenderer.setTranslation(0.0, 0.0, 0.0);
      GlStateManager.enableTexture2D();
   }

   private void renderShadowBlock(
      Block block, double d, double d2, double d3, BlockPos blockPos, float f, float f2, double d4, double d5, double d6
   ) {
      if (block.isFullCube()) {
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         double d7 = (f - (d2 - (blockPos.getY() + d5)) / 2.0) * 0.5 * this.getWorldFromRenderManager().getLightBrightness(blockPos);
         if (d7 >= 0.0) {
            if (d7 > 1.0) {
               d7 = 1.0;
            }

            double d8 = blockPos.getX() + block.getBlockBoundsMinX() + d4;
            double d9 = blockPos.getX() + block.getBlockBoundsMaxX() + d4;
            double d10 = blockPos.getY() + block.getBlockBoundsMinY() + d5 + 0.015625;
            double d11 = blockPos.getZ() + block.getBlockBoundsMinZ() + d6;
            double d12 = blockPos.getZ() + block.getBlockBoundsMaxZ() + d6;
            float f3 = (float)((d - d8) / 2.0 / f2 + 0.5);
            float f4 = (float)((d - d9) / 2.0 / f2 + 0.5);
            float f5 = (float)((d3 - d11) / 2.0 / f2 + 0.5);
            float f6 = (float)((d3 - d12) / 2.0 / f2 + 0.5);
            worldRenderer.pos(d8, d10, d11).tex(f3, f5).color(1.0F, 1.0F, 1.0F, (float)d7).endVertex();
            worldRenderer.pos(d8, d10, d12).tex(f3, f6).color(1.0F, 1.0F, 1.0F, (float)d7).endVertex();
            worldRenderer.pos(d9, d10, d12).tex(f4, f6).color(1.0F, 1.0F, 1.0F, (float)d7).endVertex();
            worldRenderer.pos(d9, d10, d11).tex(f4, f5).color(1.0F, 1.0F, 1.0F, (float)d7).endVertex();
         }
      }
   }

   public boolean canRenderName(T t) {
      return t.getAlwaysRenderNameTagForRender() && t.hasCustomName();
   }

   public Render(RenderManager renderManager) {
      this.renderManager = renderManager;
   }
}
