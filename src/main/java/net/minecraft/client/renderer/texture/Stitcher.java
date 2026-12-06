package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.StitcherException;
import net.minecraft.util.MathHelper;

public class Stitcher {
   private final boolean forcePowerOf2;
   private final int maxHeight;
   private int currentHeight;
   private final int maxWidth;
   private int currentWidth;
   private final int maxTileDimension;
   private final List stitchSlots;
   private final Set setStitchHolders = Sets.newHashSetWithExpectedSize(256);
   private final int mipmapLevelStitcher;

   public Stitcher(int maxWidth, int maxHeight, boolean forcePowerOf2, int maxTileDimension, int mipmapLevelStitcher) {
      this.stitchSlots = Lists.newArrayListWithCapacity(256);
      this.mipmapLevelStitcher = mipmapLevelStitcher;
      this.maxWidth = maxWidth;
      this.maxHeight = maxHeight;
      this.forcePowerOf2 = forcePowerOf2;
      this.maxTileDimension = maxTileDimension;
   }

   public void doStitch() {
      Stitcher.Holder[] holderArray = (Stitcher.Holder[])this.setStitchHolders.toArray(new Stitcher.Holder[this.setStitchHolders.size()]);
      Arrays.sort(holderArray);

      for (Stitcher.Holder holder : holderArray) {
         if (!this.allocateSlot(holder)) {
            String string = String.format(
               "Unable to fit: %s, size: %dx%d, atlas: %dx%d, atlasMax: %dx%d - Maybe try a lower resolution resourcepack?",
               holder.getAtlasSprite().getIconName(),
               holder.getAtlasSprite().getIconWidth(),
               holder.getAtlasSprite().getIconHeight(),
               this.currentWidth,
               this.currentHeight,
               this.maxWidth,
               this.maxHeight
            );
            throw new StitcherException(holder, string);
         }
      }

      if (this.forcePowerOf2) {
         this.currentWidth = MathHelper.roundUpToPowerOfTwo(this.currentWidth);
         this.currentHeight = MathHelper.roundUpToPowerOfTwo(this.currentHeight);
      }
   }

   private static int getMipmapDimension(int n, int n2) {
      return (n >> n2) + ((n & (1 << n2) - 1) == 0 ? 0 : 1) << n2;
   }

   public int getCurrentHeight() {
      return this.currentHeight;
   }

   private boolean expandAndAllocateSlot(Stitcher.Holder holder) {
      int n = Math.min(holder.getWidth(), holder.getHeight());
      boolean flag = this.currentWidth == 0 && this.currentHeight == 0;
      boolean flag2;
      if (this.forcePowerOf2) {
         int n2 = MathHelper.roundUpToPowerOfTwo(this.currentWidth);
         int n3 = MathHelper.roundUpToPowerOfTwo(this.currentHeight);
         int n4 = MathHelper.roundUpToPowerOfTwo(this.currentWidth + n);
         int n5 = MathHelper.roundUpToPowerOfTwo(this.currentHeight + n);
         boolean flag3 = n4 <= this.maxWidth;
         boolean flag4 = n5 <= this.maxHeight;
         if (!flag3 && !flag4) {
            return false;
         }

         boolean flag5 = n2 != n4;
         boolean flag6 = n3 != n5;
         if (flag5 ^ flag6) {
            flag2 = !flag5;
         } else {
            flag2 = flag3 && n2 <= n3;
         }
      } else {
         boolean flag7 = this.currentWidth + n <= this.maxWidth;
         boolean flag8 = this.currentHeight + n <= this.maxHeight;
         if (!flag7 && !flag8) {
            return false;
         }

         flag2 = flag7 && (flag || this.currentWidth <= this.currentHeight);
      }

      int n6 = Math.max(holder.getWidth(), holder.getHeight());
      if (MathHelper.roundUpToPowerOfTwo((!flag2 ? this.currentHeight : this.currentWidth) + n6) > (!flag2 ? this.maxHeight : this.maxWidth)) {
         return false;
      } else {
         Stitcher.Slot slot;
         if (flag2) {
            if (holder.getWidth() > holder.getHeight()) {
               holder.rotate();
            }

            if (this.currentHeight == 0) {
               this.currentHeight = holder.getHeight();
            }

            slot = new Stitcher.Slot(this.currentWidth, 0, holder.getWidth(), this.currentHeight);
            this.currentWidth = this.currentWidth + holder.getWidth();
         } else {
            slot = new Stitcher.Slot(0, this.currentHeight, this.currentWidth, holder.getHeight());
            this.currentHeight = this.currentHeight + holder.getHeight();
         }

         slot.addSlot(holder);
         this.stitchSlots.add(slot);
         return true;
      }
   }

   public void addSprite(TextureAtlasSprite textureAtlasSprite) {
      Stitcher.Holder holder = new Stitcher.Holder(textureAtlasSprite, this.mipmapLevelStitcher);
      if (this.maxTileDimension > 0) {
         holder.setNewDimension(this.maxTileDimension);
      }

      this.setStitchHolders.add(holder);
   }

   private boolean allocateSlot(Stitcher.Holder holder) {
      for (Object object : this.stitchSlots) {
         if (((Stitcher.Slot)object).addSlot(holder)) {
            return true;
         }

         holder.rotate();
         if (((Stitcher.Slot)object).addSlot(holder)) {
            return true;
         }

         holder.rotate();
      }

      return this.expandAndAllocateSlot(holder);
   }

   public List getStichSlots() {
      ArrayList arrayList = Lists.newArrayList();

      for (Object object : this.stitchSlots) {
         ((Stitcher.Slot)object).getAllStitchSlots(arrayList);
      }

      ArrayList arrayList2 = Lists.newArrayList();

      for (Object object2 : arrayList) {
         Stitcher.Slot slot = (Stitcher.Slot)object2;
         Stitcher.Holder stitchHolder = slot.getStitchHolder();
         TextureAtlasSprite atlasSprite = stitchHolder.getAtlasSprite();
         atlasSprite.initSprite(this.currentWidth, this.currentHeight, slot.getOriginX(), slot.getOriginY(), stitchHolder.isRotated());
         arrayList2.add(atlasSprite);
      }

      return arrayList2;
   }

   public int getCurrentWidth() {
      return this.currentWidth;
   }

   public static int calculateNumber(int n, int n2) {
      return getMipmapDimension(n, n2);
   }

   public static class Holder implements Comparable<Stitcher.Holder> {
      private boolean rotated;
      private float scaleFactor = 1.0F;
      private final int height;
      private final TextureAtlasSprite theTexture;
      private final int mipmapLevelHolder;
      private final int width;

      public void setNewDimension(int n) {
         if (this.width > n && this.height > n) {
            this.scaleFactor = (float)n / Math.min(this.width, this.height);
         }
      }

      public TextureAtlasSprite getAtlasSprite() {
         return this.theTexture;
      }

      public Holder(TextureAtlasSprite textureAtlasSprite, int n) {
         this.theTexture = textureAtlasSprite;
         this.width = textureAtlasSprite.getIconWidth();
         this.height = textureAtlasSprite.getIconHeight();
         this.mipmapLevelHolder = n;
         this.rotated = Stitcher.calculateNumber(this.height, n) > Stitcher.calculateNumber(this.width, n);
      }

      public boolean isRotated() {
         return this.rotated;
      }

      public int getWidth() {
         return this.rotated
            ? Stitcher.calculateNumber((int)(this.height * this.scaleFactor), this.mipmapLevelHolder)
            : Stitcher.calculateNumber((int)(this.width * this.scaleFactor), this.mipmapLevelHolder);
      }

      public int getHeight() {
         return this.rotated
            ? Stitcher.calculateNumber((int)(this.width * this.scaleFactor), this.mipmapLevelHolder)
            : Stitcher.calculateNumber((int)(this.height * this.scaleFactor), this.mipmapLevelHolder);
      }

      public int compareTo(Stitcher.Holder holder) {
         int n;
         if (this.getHeight() == holder.getHeight()) {
            if (this.getWidth() == holder.getWidth()) {
               if (this.theTexture.getIconName() == null) {
                  return holder.theTexture.getIconName() == null ? 0 : -1;
               }

               return this.theTexture.getIconName().compareTo(holder.theTexture.getIconName());
            }

            n = this.getWidth() < holder.getWidth() ? 1 : -1;
         } else {
            n = this.getHeight() < holder.getHeight() ? 1 : -1;
         }

         return n;
      }

      public String toString() {
         return "Holder{width=" + this.width + ", height=" + this.height + ", name=" + this.theTexture.getIconName() + '}';
      }

      public void rotate() {
         this.rotated = !this.rotated;
      }
   }

   public static class Slot {
      private final int height;
      private final int originY;
      private List subSlots;
      private final int originX;
      private final int width;
      private Stitcher.Holder holder;

      public String toString() {
         return "Slot{originX="
            + this.originX
            + ", originY="
            + this.originY
            + ", width="
            + this.width
            + ", height="
            + this.height
            + ", texture="
            + this.holder
            + ", subSlots="
            + this.subSlots
            + '}';
      }

      public Slot(int originX, int originY, int width, int height) {
         this.originX = originX;
         this.originY = originY;
         this.width = width;
         this.height = height;
      }

      public int getOriginY() {
         return this.originY;
      }

      public boolean addSlot(Stitcher.Holder holder) {
         if (this.holder != null) {
            return false;
         } else {
            int width = holder.getWidth();
            int height = holder.getHeight();
            if (width <= this.width && height <= this.height) {
               if (width == this.width && height == this.height) {
                  this.holder = holder;
                  return true;
               } else {
                  if (this.subSlots == null) {
                     this.subSlots = Lists.newArrayListWithCapacity(1);
                     this.subSlots.add(new Stitcher.Slot(this.originX, this.originY, width, height));
                     int n3 = this.width - width;
                     int n = this.height - height;
                     if (n > 0 && n3 > 0) {
                        int n5 = Math.max(this.height, n3);
                        int n6 = Math.max(this.width, n);
                        if (n5 >= n6) {
                           this.subSlots.add(new Stitcher.Slot(this.originX, this.originY + height, width, n));
                           this.subSlots.add(new Stitcher.Slot(this.originX + width, this.originY, n3, this.height));
                        } else {
                           this.subSlots.add(new Stitcher.Slot(this.originX + width, this.originY, n3, height));
                           this.subSlots.add(new Stitcher.Slot(this.originX, this.originY + height, this.width, n));
                        }
                     } else if (n3 == 0) {
                        this.subSlots.add(new Stitcher.Slot(this.originX, this.originY + height, width, n));
                     } else if (n == 0) {
                        this.subSlots.add(new Stitcher.Slot(this.originX + width, this.originY, n3, height));
                     }
                  }

                  for (Object object : this.subSlots) {
                     if (((Stitcher.Slot)object).addSlot(holder)) {
                        return true;
                     }
                  }

                  return false;
               }
            } else {
               return false;
            }
         }
      }

      public Stitcher.Holder getStitchHolder() {
         return this.holder;
      }

      public int getOriginX() {
         return this.originX;
      }

      public void getAllStitchSlots(List list) {
         if (this.holder != null) {
            list.add(this);
         } else if (this.subSlots != null) {
            for (Object object : this.subSlots) {
               ((Stitcher.Slot)object).getAllStitchSlots(list);
            }
         }
      }
   }
}
