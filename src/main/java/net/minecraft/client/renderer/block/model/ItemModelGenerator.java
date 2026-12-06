package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.util.vector.Vector3f;

public class ItemModelGenerator {
   public static final List<String> LAYERS = Lists.<String>newArrayList("layer0", "layer1", "layer2", "layer3", "layer4");

   private void createOrExpandSpan(List<ItemModelGenerator.Span> list, ItemModelGenerator.SpanFacing spanFacing, int n, int n2) {
      ItemModelGenerator.Span span = null;

      for (ItemModelGenerator.Span span2 : list) {
         if (span2.getFacing() == spanFacing) {
            int n3 = ItemModelGenerator.SpanFacing.checkSpanFacing(spanFacing) ? n2 : n;
            if (span2.getAnchor() == n3) {
               span = span2;
               break;
            }
         }
      }

      int n4 = ItemModelGenerator.SpanFacing.checkSpanFacing(spanFacing) ? n2 : n;
      int n5 = ItemModelGenerator.SpanFacing.checkSpanFacing(spanFacing) ? n : n2;
      if (span == null) {
         list.add(new ItemModelGenerator.Span(spanFacing, n5, n4));
      } else {
         span.expand(n5);
      }
   }

   public ModelBlock makeItemModel(TextureMap textureMap, ModelBlock modelBlock) {
      HashMap hashMap = Maps.newHashMap();
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < LAYERS.size(); i++) {
         String string = (String)LAYERS.get(i);
         if (!modelBlock.isTexturePresent(string)) {
            break;
         }

         String string2 = modelBlock.resolveTextureName(string);
         hashMap.put(string, string2);
         TextureAtlasSprite textureAtlasSprite = textureMap.getAtlasSprite(new ResourceLocation(string2).toString());
         arrayList.addAll(this.getLayerParts(i, string, textureAtlasSprite));
      }

      if (arrayList.isEmpty()) {
         return null;
      } else {
         hashMap.put("particle", modelBlock.isTexturePresent("particle") ? modelBlock.resolveTextureName("particle") : (String)hashMap.get("layer0"));
         return new ModelBlock(arrayList, hashMap, false, false, modelBlock.getAllTransforms());
      }
   }

   private List<ItemModelGenerator.Span> getSpans(TextureAtlasSprite textureAtlasSprite) {
      int iconWidth = textureAtlasSprite.getIconWidth();
      int iconHeight = textureAtlasSprite.getIconHeight();
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < textureAtlasSprite.getFrameCount(); i++) {
         int[] nArray = textureAtlasSprite.getFrameTextureData(i)[0];

         for (int j = 0; j < iconHeight; j++) {
            for (int k = 0; k < iconWidth; k++) {
               boolean flag = !this.isTransparent(nArray, k, j, iconWidth, iconHeight);
               this.checkTransition(ItemModelGenerator.SpanFacing.UP, arrayList, nArray, k, j, iconWidth, iconHeight, flag);
               this.checkTransition(ItemModelGenerator.SpanFacing.DOWN, arrayList, nArray, k, j, iconWidth, iconHeight, flag);
               this.checkTransition(ItemModelGenerator.SpanFacing.LEFT, arrayList, nArray, k, j, iconWidth, iconHeight, flag);
               this.checkTransition(ItemModelGenerator.SpanFacing.RIGHT, arrayList, nArray, k, j, iconWidth, iconHeight, flag);
            }
         }
      }

      return arrayList;
   }

   private boolean isTransparent(int[] nArray, int n, int n2, int n3, int n4) {
      return n < 0 || n2 < 0 || n >= n3 || n2 >= n4 || (nArray[n2 * n3 + n] >> 24 & 0xFF) == 0;
   }

   private List<BlockPart> getLayerParts(int n, String string, TextureAtlasSprite textureAtlasSprite) {
      HashMap hashMap = Maps.newHashMap();
      hashMap.put(EnumFacing.SOUTH, new BlockPartFace((EnumFacing)null, n, string, new BlockFaceUV(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0)));
      hashMap.put(EnumFacing.NORTH, new BlockPartFace((EnumFacing)null, n, string, new BlockFaceUV(new float[]{16.0F, 0.0F, 0.0F, 16.0F}, 0)));
      ArrayList arrayList = Lists.newArrayList();
      arrayList.add(new BlockPart(new Vector3f(0.0F, 0.0F, 7.5F), new Vector3f(16.0F, 16.0F, 8.5F), hashMap, (BlockPartRotation)null, true));
      arrayList.addAll(this.getSideElements(textureAtlasSprite, string, n));
      return arrayList;
   }

   private List<BlockPart> getSideElements(TextureAtlasSprite textureAtlasSprite, String string, int n) {
      float iconWidth = textureAtlasSprite.getIconWidth();
      float iconHeight = textureAtlasSprite.getIconHeight();
      ArrayList arrayList = Lists.newArrayList();

      for (ItemModelGenerator.Span span : this.getSpans(textureAtlasSprite)) {
         float f3 = 0.0F;
         float f4 = 0.0F;
         float f5 = 0.0F;
         float f = 0.0F;
         float f7 = 0.0F;
         float f8 = 0.0F;
         float f9 = 0.0F;
         float f10 = 0.0F;
         float f11 = 0.0F;
         float f12 = 0.0F;
         float min = span.getMin();
         float max = span.getMax();
         float anchor = span.getAnchor();
         ItemModelGenerator.SpanFacing facing = span.getFacing();
         switch (facing) {
            case UP:
               f7 = min;
               f3 = min;
               f5 = f8 = max + 1.0F;
               f9 = anchor;
               f4 = anchor;
               f10 = anchor;
               f = anchor;
               f11 = 16.0F / iconWidth;
               f12 = 16.0F / (iconHeight - 1.0F);
               break;
            case DOWN:
               f10 = anchor;
               f9 = anchor;
               f7 = min;
               f3 = min;
               f5 = f8 = max + 1.0F;
               f4 = anchor + 1.0F;
               f = anchor + 1.0F;
               f11 = 16.0F / iconWidth;
               f12 = 16.0F / (iconHeight - 1.0F);
               break;
            case LEFT:
               f7 = anchor;
               f3 = anchor;
               f8 = anchor;
               f5 = anchor;
               f10 = min;
               f4 = min;
               f = f9 = max + 1.0F;
               f11 = 16.0F / (iconWidth - 1.0F);
               f12 = 16.0F / iconHeight;
               break;
            case RIGHT:
               f8 = anchor;
               f7 = anchor;
               f3 = anchor + 1.0F;
               f5 = anchor + 1.0F;
               f10 = min;
               f4 = min;
               f = f9 = max + 1.0F;
               f11 = 16.0F / (iconWidth - 1.0F);
               f12 = 16.0F / iconHeight;
         }

         float f16 = 16.0F / iconWidth;
         float f17 = 16.0F / iconHeight;
         f3 *= f16;
         f5 *= f16;
         f4 *= f17;
         f *= f17;
         f4 = 16.0F - f4;
         f = 16.0F - f;
         f7 *= f11;
         f8 *= f11;
         f9 *= f12;
         f10 *= f12;
         HashMap hashMap = Maps.newHashMap();
         hashMap.put(facing.getFacing(), new BlockPartFace((EnumFacing)null, n, string, new BlockFaceUV(new float[]{f7, f9, f8, f10}, 0)));
         switch (facing) {
            case UP:
               arrayList.add(new BlockPart(new Vector3f(f3, f4, 7.5F), new Vector3f(f5, f4, 8.5F), hashMap, (BlockPartRotation)null, true));
               break;
            case DOWN:
               arrayList.add(new BlockPart(new Vector3f(f3, f, 7.5F), new Vector3f(f5, f, 8.5F), hashMap, (BlockPartRotation)null, true));
               break;
            case LEFT:
               arrayList.add(new BlockPart(new Vector3f(f3, f4, 7.5F), new Vector3f(f3, f, 8.5F), hashMap, (BlockPartRotation)null, true));
               break;
            case RIGHT:
               arrayList.add(new BlockPart(new Vector3f(f5, f4, 7.5F), new Vector3f(f5, f, 8.5F), hashMap, (BlockPartRotation)null, true));
         }
      }

      return arrayList;
   }

   private void checkTransition(
      ItemModelGenerator.SpanFacing spanFacing, List<ItemModelGenerator.Span> list, int[] nArray, int n, int n2, int n3, int n4, boolean flag
   ) {
      boolean flag2 = this.isTransparent(nArray, n + spanFacing.getXOffset(), n2 + spanFacing.getYOffset(), n3, n4) && flag;
      if (flag2) {
         this.createOrExpandSpan(list, spanFacing, n, n2);
      }
   }

   public static class Span {
      private int max;
      private int min;
      private final ItemModelGenerator.SpanFacing spanFacing;
      private final int anchor;

      public ItemModelGenerator.SpanFacing getFacing() {
         return this.spanFacing;
      }

      public int getMax() {
         return this.max;
      }

      public Span(ItemModelGenerator.SpanFacing spanFacing, int n, int anchor) {
         this.spanFacing = spanFacing;
         this.min = n;
         this.max = n;
         this.anchor = anchor;
      }

      public int getMin() {
         return this.min;
      }

      public int getAnchor() {
         return this.anchor;
      }

      public void expand(int n) {
         if (n < this.min) {
            this.min = n;
         } else if (n > this.max) {
            this.max = n;
         }
      }
   }

   public static enum SpanFacing {
      UP(EnumFacing.UP, 0, -1),
      DOWN(EnumFacing.DOWN, 0, 1),
      LEFT(EnumFacing.EAST, -1, 0),
      RIGHT(EnumFacing.WEST, 1, 0);

      private final EnumFacing facing;
      private final int yOffset;
      private final int xOffset;

      public int getXOffset() {
         return this.xOffset;
      }

      private boolean isHorizontal() {
         return this == DOWN || this == UP;
      }

      private SpanFacing(EnumFacing facing, int xOffset, int yOffset) {
         this.facing = facing;
         this.xOffset = xOffset;
         this.yOffset = yOffset;
      }

      public int getYOffset() {
         return this.yOffset;
      }

      public static boolean checkSpanFacing(ItemModelGenerator.SpanFacing spanFacing) {
         return spanFacing.isHorizontal();
      }

      public EnumFacing getFacing() {
         return this.facing;
      }
   }
}
