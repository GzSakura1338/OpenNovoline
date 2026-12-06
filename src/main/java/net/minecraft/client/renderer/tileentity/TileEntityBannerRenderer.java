package net.minecraft.client.renderer.tileentity;

import cc.novoline.synthetic.BannerRendererAccess;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBanner;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.LayeredColorMaskTexture;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityBannerRenderer extends TileEntitySpecialRenderer<TileEntityBanner> {
   private static final Map<String, TileEntityBannerRenderer.TimedBannerTexture> DESIGNS = Maps.<String, TileEntityBannerRenderer.TimedBannerTexture>newHashMap();
   private static final ResourceLocation BANNERTEXTURES = new ResourceLocation("textures/entity/banner_base.png");
   private ModelBanner bannerModel = new ModelBanner();

   private ResourceLocation getBannerTexture(TileEntityBanner tileEntityBanner) {
      String patternResourceLocation = tileEntityBanner.getPatternResourceLocation();
      if (patternResourceLocation.isEmpty()) {
         return null;
      } else {
         TileEntityBannerRenderer.TimedBannerTexture timedBannerTexture = (TileEntityBannerRenderer.TimedBannerTexture)DESIGNS.get(patternResourceLocation);
         if (timedBannerTexture == null) {
            if (DESIGNS.size() >= 256) {
               long l = System.currentTimeMillis();
               Iterator iterator = DESIGNS.keySet().iterator();

               while (iterator.hasNext()) {
                  String string = (String)iterator.next();
                  TileEntityBannerRenderer.TimedBannerTexture timedBannerTexture2 = (TileEntityBannerRenderer.TimedBannerTexture)DESIGNS.get(string);
                  if (l - timedBannerTexture2.systemTime > 60000L) {
                     Minecraft.getMinecraft().getTextureManager().deleteTexture(timedBannerTexture2.bannerTexture);
                     iterator.remove();
                  }
               }

               if (DESIGNS.size() >= 256) {
                  return null;
               }
            }

            List patternList = tileEntityBanner.getPatternList();
            List colorList = tileEntityBanner.getColorList();
            ArrayList arrayList = Lists.newArrayList();

            for (TileEntityBanner.EnumBannerPattern enumBannerPattern : (Iterable<TileEntityBanner.EnumBannerPattern>) (patternList)) {
               arrayList.add("textures/entity/banner/" + enumBannerPattern.getPatternName() + ".png");
            }

            timedBannerTexture = new TileEntityBannerRenderer.TimedBannerTexture(null);
            timedBannerTexture.bannerTexture = new ResourceLocation(patternResourceLocation);
            Minecraft.getMinecraft().getTextureManager().loadTexture(timedBannerTexture.bannerTexture, new LayeredColorMaskTexture(BANNERTEXTURES, arrayList, colorList));
            DESIGNS.put(patternResourceLocation, timedBannerTexture);
         }

         timedBannerTexture.systemTime = System.currentTimeMillis();
         return timedBannerTexture.bannerTexture;
      }
   }

   public void renderTileEntityAt(TileEntityBanner tileEntityBanner, double d, double d2, double d3, float f, int n) {
      boolean flag = tileEntityBanner.getWorld() != null;
      boolean flag2 = !flag || tileEntityBanner.getBlockType() == Blocks.standing_banner;
      int n2 = flag ? tileEntityBanner.getBlockMetadata() : 0;
      long l = flag ? tileEntityBanner.getWorld().getTotalWorldTime() : 0L;
      GL11.glPushMatrix();
      float f2 = 0.6666667F;
      if (flag2) {
         GL11.glTranslatef((float)d + 0.5F, (float)d2 + 0.75F * f2, (float)d3 + 0.5F);
         float f3 = n2 * 360 / 16.0F;
         GL11.glRotatef(-f3, 0.0F, 1.0F, 0.0F);
         this.bannerModel.bannerStand.showModel = true;
      } else {
         float f4 = 0.0F;
         if (n2 == 2) {
            f4 = 180.0F;
         }

         if (n2 == 4) {
            f4 = 90.0F;
         }

         if (n2 == 5) {
            f4 = -90.0F;
         }

         GL11.glTranslatef((float)d + 0.5F, (float)d2 - 0.25F * f2, (float)d3 + 0.5F);
         GL11.glRotatef(-f4, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, -0.3125F, -0.4375F);
         this.bannerModel.bannerStand.showModel = false;
      }

      BlockPos pos = tileEntityBanner.getPos();
      float f5 = pos.getX() * 7 + pos.getY() * 9 + pos.getZ() * 13 + (float)l + f;
      this.bannerModel.bannerSlate.rotateAngleX = (-0.0125F + 0.01F * MathHelper.cos(f5 * (float) Math.PI * 0.02F)) * (float) Math.PI;
      GlStateManager.enableRescaleNormal();
      ResourceLocation resourceLocation = this.getBannerTexture(tileEntityBanner);
      if (resourceLocation != null) {
         this.bindTexture(resourceLocation);
         GL11.glPushMatrix();
         GL11.glScalef(f2, -f2, -f2);
         this.bannerModel.renderBanner();
         GL11.glPopMatrix();
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }

   public static class TimedBannerTexture {
      public long systemTime;
      public ResourceLocation bannerTexture;

      private TimedBannerTexture() {
      }

      public TimedBannerTexture(BannerRendererAccess bannerRendererAccess) {
         this();
      }
   }
}
