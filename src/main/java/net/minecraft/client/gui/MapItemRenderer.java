package net.minecraft.client.gui;

import cc.novoline.synthetic.MapItemRendererAccess;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec4b;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class MapItemRenderer {
   private static final ResourceLocation mapIcons = new ResourceLocation("textures/map/map_icons.png");
   private final Map<String, MapItemRenderer.Instance> loadedMaps = Maps.<String, MapItemRenderer.Instance>newHashMap();
   private final TextureManager textureManager;

   public void renderMap(MapData mapData, boolean flag) {
      this.getMapRendererInstance(mapData).render(flag);
   }

   public MapItemRenderer(TextureManager textureManager) {
      this.textureManager = textureManager;
   }

   private MapItemRenderer.Instance getMapRendererInstance(MapData mapData) {
      MapItemRenderer.Instance instance = (MapItemRenderer.Instance)this.loadedMaps.get(mapData.mapName);
      if (instance == null) {
         instance = new MapItemRenderer.Instance(mapData, null);
         this.loadedMaps.put(mapData.mapName, instance);
      }

      return instance;
   }

   public static ResourceLocation getMapIcons() {
      return mapIcons;
   }

   public void clearLoadedMaps() {
      for (MapItemRenderer.Instance instance : this.loadedMaps.values()) {
         this.textureManager.deleteTexture(instance.location);
      }

      this.loadedMaps.clear();
   }

   public void updateMapTexture(MapData mapData) {
      this.getMapRendererInstance(mapData).updateMapTexture();
   }

   public static TextureManager textureManagerOf(MapItemRenderer mapItemRenderer) {
      return mapItemRenderer.textureManager;
   }

   public class Instance {
      private final MapData mapData;
      private final int[] mapTextureData;
      private final ResourceLocation location;
      private final DynamicTexture mapTexture;

      public Instance(MapData mapData, MapItemRendererAccess mapItemRendererAccess) {
         this(mapData);
      }

      private void updateMapTexture() {
         for (int i = 0; i < 16384; i++) {
            int n = this.mapData.colors[i] & 255;
            if (n / 4 == 0) {
               this.mapTextureData[i] = (i + i / 128 & 1) * 8 + 16 << 24;
            } else {
               this.mapTextureData[i] = MapColor.mapColorArray[n / 4].getMapColor(n & 3);
            }
         }

         this.mapTexture.updateDynamicTexture();
      }

      private void render(boolean flag) {
         int n = 0;
         int n2 = 0;
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         float f = 0.0F;
         MapItemRenderer.textureManagerOf(MapItemRenderer.this).bindTexture(this.location);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(1, 771, 0, 1);
         GlStateManager.disableAlpha();
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
         worldRenderer.pos(n + f, n2 + 128 - f, -0.01F).tex(0.0, 1.0).endVertex();
         worldRenderer.pos(n + 128 - f, n2 + 128 - f, -0.01F).tex(1.0, 1.0).endVertex();
         worldRenderer.pos(n + 128 - f, n2 + f, -0.01F).tex(1.0, 0.0).endVertex();
         worldRenderer.pos(n + f, n2 + f, -0.01F).tex(0.0, 0.0).endVertex();
         tessellator.draw();
         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
         MapItemRenderer.textureManagerOf(MapItemRenderer.this).bindTexture(MapItemRenderer.getMapIcons());
         int n3 = 0;

         for (Vec4b vec4b : this.mapData.mapDecorations.values()) {
            if (!flag || vec4b.getIconBit() == 1) {
               GL11.glPushMatrix();
               GL11.glTranslatef(n + vec4b.getX() / 2.0F + 64.0F, n2 + vec4b.getY() / 2.0F + 64.0F, -0.02F);
               GL11.glRotatef(vec4b.getRotation() * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
               GL11.glScalef(4.0F, 4.0F, 3.0F);
               GL11.glTranslatef(-0.125F, 0.125F, 0.0F);
               byte iconBit = vec4b.getIconBit();
               float f2 = iconBit % 4 / 4.0F;
               float f3 = iconBit / 4 / 4.0F;
               float f4 = (iconBit % 4 + 1) / 4.0F;
               float f5 = (iconBit / 4 + 1) / 4.0F;
               worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
               worldRenderer.pos(-1.0, 1.0, n3 * -0.001F).tex(f2, f3).endVertex();
               worldRenderer.pos(1.0, 1.0, n3 * -0.001F).tex(f4, f3).endVertex();
               worldRenderer.pos(1.0, -1.0, n3 * -0.001F).tex(f4, f5).endVertex();
               worldRenderer.pos(-1.0, -1.0, n3 * -0.001F).tex(f2, f5).endVertex();
               tessellator.draw();
               GL11.glPopMatrix();
               n3++;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, -0.04F);
         GL11.glScalef(1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }

      private Instance(MapData mapData) {
         this.mapData = mapData;
         this.mapTexture = new DynamicTexture(128, 128);
         this.mapTextureData = this.mapTexture.getTextureData();
         this.location = MapItemRenderer.textureManagerOf(MapItemRenderer.this).getDynamicTextureLocation("map/" + mapData.mapName, this.mapTexture);
         Arrays.fill(this.mapTextureData, 0);
      }
   }
}
