package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.BlockFlower;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;

public class TileEntityBanner extends TileEntity {
   private NBTTagList patterns;
   private List<TileEntityBanner.EnumBannerPattern> patternList;
   private int baseColor;
   private String patternResourceLocation;
   private boolean hasBannerData;
   private List<EnumDyeColor> colorList;

   private void initializeBannerData() {
      if (this.patternList == null || this.colorList == null || this.patternResourceLocation == null) {
         if (!this.hasBannerData) {
            this.patternResourceLocation = "";
         } else {
            this.patternList = Lists.<TileEntityBanner.EnumBannerPattern>newArrayList();
            this.colorList = Lists.<EnumDyeColor>newArrayList();
            this.patternList.add(TileEntityBanner.EnumBannerPattern.BASE);
            this.colorList.add(EnumDyeColor.byDyeDamage(this.baseColor));
            this.patternResourceLocation = "b" + this.baseColor;
            if (this.patterns != null) {
               for (int i = 0; i < this.patterns.tagCount(); i++) {
                  NBTTagCompound nbtTagCompound = this.patterns.getCompoundTagAt(i);
                  TileEntityBanner.EnumBannerPattern enumBannerPattern = TileEntityBanner.EnumBannerPattern.getPatternByID(nbtTagCompound.getString("Pattern"));
                  if (enumBannerPattern != null) {
                     this.patternList.add(enumBannerPattern);
                     int n = nbtTagCompound.getInteger("Color");
                     this.colorList.add(EnumDyeColor.byDyeDamage(n));
                     this.patternResourceLocation = this.patternResourceLocation + enumBannerPattern.getPatternID() + n;
                  }
               }
            }
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      setBaseColorAndPatterns(nbtTagCompound, this.baseColor, this.patterns);
   }

   public static void removeBannerData(ItemStack itemStack) {
      NBTTagCompound nbtTagCompound = itemStack.getSubCompound("BlockEntityTag", false);
      if (nbtTagCompound != null && nbtTagCompound.hasKey("Patterns", 9)) {
         NBTTagList nbtTagList = nbtTagCompound.getTagList("Patterns", 10);
         if (nbtTagList.tagCount() > 0) {
            nbtTagList.removeTag(nbtTagList.tagCount() - 1);
            if (nbtTagList.hasNoTags()) {
               itemStack.getTagCompound().removeTag("BlockEntityTag");
               if (itemStack.getTagCompound().hasNoTags()) {
                  itemStack.setTagCompound((NBTTagCompound)null);
               }
            }
         }
      }
   }

   public int getBaseColor() {
      return this.baseColor;
   }

   @Override
   public Packet getDescriptionPacket() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      this.writeToNBT(nbtTagCompound);
      return new S35PacketUpdateTileEntity(this.pos, 6, nbtTagCompound);
   }

   public List<EnumDyeColor> getColorList() {
      this.initializeBannerData();
      return this.colorList;
   }

   public void setItemValues(ItemStack itemStack) {
      this.patterns = null;
      if (itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("BlockEntityTag", 10)) {
         NBTTagCompound nbtTagCompound = itemStack.getTagCompound().getCompoundTag("BlockEntityTag");
         if (nbtTagCompound.hasKey("Patterns")) {
            this.patterns = (NBTTagList)nbtTagCompound.getTagList("Patterns", 10).copy();
         }

         if (nbtTagCompound.hasKey("Base", 99)) {
            this.baseColor = nbtTagCompound.getInteger("Base");
         } else {
            this.baseColor = itemStack.getMetadata() & 15;
         }
      } else {
         this.baseColor = itemStack.getMetadata() & 15;
      }

      this.patternList = null;
      this.colorList = null;
      this.patternResourceLocation = "";
      this.hasBannerData = true;
   }

   public String getPatternResourceLocation() {
      this.initializeBannerData();
      return this.patternResourceLocation;
   }

   public static int getPatterns(ItemStack itemStack) {
      NBTTagCompound nbtTagCompound = itemStack.getSubCompound("BlockEntityTag", false);
      return nbtTagCompound != null && nbtTagCompound.hasKey("Patterns") ? nbtTagCompound.getTagList("Patterns", 10).tagCount() : 0;
   }

   public static int getBaseColor(ItemStack itemStack) {
      NBTTagCompound nbtTagCompound = itemStack.getSubCompound("BlockEntityTag", false);
      return nbtTagCompound != null && nbtTagCompound.hasKey("Base") ? nbtTagCompound.getInteger("Base") : itemStack.getMetadata();
   }

   public NBTTagList getPatterns() {
      return this.patterns;
   }

   public static void setBaseColorAndPatterns(NBTTagCompound nbtTagCompound, int n, NBTTagList nbtTagList) {
      nbtTagCompound.setInteger("Base", n);
      if (nbtTagList != null) {
         nbtTagCompound.setTag("Patterns", nbtTagList);
      }
   }

   public List<TileEntityBanner.EnumBannerPattern> getPatternList() {
      this.initializeBannerData();
      return this.patternList;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      this.baseColor = nbtTagCompound.getInteger("Base");
      this.patterns = nbtTagCompound.getTagList("Patterns", 10);
      this.patternList = null;
      this.colorList = null;
      this.patternResourceLocation = null;
      this.hasBannerData = true;
   }

   public static enum EnumBannerPattern {
      BASE("base", "b"),
      SQUARE_BOTTOM_LEFT("square_bottom_left", "bl", "   ", "   ", "#  "),
      SQUARE_BOTTOM_RIGHT("square_bottom_right", "br", "   ", "   ", "  #"),
      SQUARE_TOP_LEFT("square_top_left", "tl", "#  ", "   ", "   "),
      SQUARE_TOP_RIGHT("square_top_right", "tr", "  #", "   ", "   "),
      STRIPE_BOTTOM("stripe_bottom", "bs", "   ", "   ", "###"),
      STRIPE_TOP("stripe_top", "ts", "###", "   ", "   "),
      STRIPE_LEFT("stripe_left", "ls", "#  ", "#  ", "#  "),
      STRIPE_RIGHT("stripe_right", "rs", "  #", "  #", "  #"),
      STRIPE_CENTER("stripe_center", "cs", " # ", " # ", " # "),
      STRIPE_MIDDLE("stripe_middle", "ms", "   ", "###", "   "),
      STRIPE_DOWNRIGHT("stripe_downright", "drs", "#  ", " # ", "  #"),
      STRIPE_DOWNLEFT("stripe_downleft", "dls", "  #", " # ", "#  "),
      STRIPE_SMALL("small_stripes", "ss", "# #", "# #", "   "),
      CROSS("cross", "cr", "# #", " # ", "# #"),
      STRAIGHT_CROSS("straight_cross", "sc", " # ", "###", " # "),
      TRIANGLE_BOTTOM("triangle_bottom", "bt", "   ", " # ", "# #"),
      TRIANGLE_TOP("triangle_top", "tt", "# #", " # ", "   "),
      TRIANGLES_BOTTOM("triangles_bottom", "bts", "   ", "# #", " # "),
      TRIANGLES_TOP("triangles_top", "tts", " # ", "# #", "   "),
      DIAGONAL_LEFT("diagonal_left", "ld", "## ", "#  ", "   "),
      DIAGONAL_RIGHT("diagonal_up_right", "rd", "   ", "  #", " ##"),
      DIAGONAL_LEFT_MIRROR("diagonal_up_left", "lud", "   ", "#  ", "## "),
      DIAGONAL_RIGHT_MIRROR("diagonal_right", "rud", " ##", "  #", "   "),
      CIRCLE_MIDDLE("circle", "mc", "   ", " # ", "   "),
      RHOMBUS_MIDDLE("rhombus", "mr", " # ", "# #", " # "),
      HALF_VERTICAL("half_vertical", "vh", "## ", "## ", "## "),
      HALF_HORIZONTAL("half_horizontal", "hh", "###", "###", "   "),
      HALF_VERTICAL_MIRROR("half_vertical_right", "vhr", " ##", " ##", " ##"),
      HALF_HORIZONTAL_MIRROR("half_horizontal_bottom", "hhb", "   ", "###", "###"),
      BORDER("border", "bo", "###", "# #", "###"),
      CURLY_BORDER("curly_border", "cbo", new ItemStack(Blocks.vine)),
      CREEPER("creeper", "cre", new ItemStack(Items.skull, 1, 4)),
      GRADIENT("gradient", "gra", "# #", " # ", " # "),
      GRADIENT_UP("gradient_up", "gru", " # ", " # ", "# #"),
      BRICKS("bricks", "bri", new ItemStack(Blocks.brick_block)),
      SKULL("skull", "sku", new ItemStack(Items.skull, 1, 1)),
      FLOWER("flower", "flo", new ItemStack(Blocks.red_flower, 1, BlockFlower.EnumFlowerType.OXEYE_DAISY.getMeta())),
      MOJANG("mojang", "moj", new ItemStack(Items.golden_apple, 1, 1));

      private String patternID;
      private ItemStack patternCraftingStack;
      private String[] craftingLayers = new String[3];
      private String patternName;

      public boolean hasValidCrafting() {
         return this.patternCraftingStack != null || this.craftingLayers[0] != null;
      }

      public String getPatternID() {
         return this.patternID;
      }

      public boolean hasCraftingStack() {
         return this.patternCraftingStack != null;
      }

      public static TileEntityBanner.EnumBannerPattern getPatternByID(String string) {
         for (TileEntityBanner.EnumBannerPattern enumBannerPattern : values()) {
            if (enumBannerPattern.patternID.equals(string)) {
               return enumBannerPattern;
            }
         }

         return null;
      }

      private EnumBannerPattern(String patternName, String patternID) {
         this.patternName = patternName;
         this.patternID = patternID;
      }

      public ItemStack getCraftingStack() {
         return this.patternCraftingStack;
      }

      private EnumBannerPattern(String patternName, String patternID, ItemStack patternCraftingStack) {
         this(patternName, patternID);
         this.patternCraftingStack = patternCraftingStack;
      }

      private EnumBannerPattern(String patternName, String patternID, String string3, String string, String string5) {
         this(patternName, patternID);
         this.craftingLayers[0] = string3;
         this.craftingLayers[1] = string;
         this.craftingLayers[2] = string5;
      }

      public String[] getCraftingLayers() {
         return this.craftingLayers;
      }

      public String getPatternName() {
         return this.patternName;
      }
   }
}
