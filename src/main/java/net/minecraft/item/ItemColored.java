package net.minecraft.item;

import net.minecraft.block.Block;

public class ItemColored extends ItemBlock {
   private final Block coloredBlock;
   private String[] subtypeNames;

   @Override
   public String getUnlocalizedName(ItemStack itemStack) {
      if (this.subtypeNames == null) {
         return super.getUnlocalizedName(itemStack);
      } else {
         int metadata = itemStack.getMetadata();
         return metadata >= 0 && metadata < this.subtypeNames.length ? super.getUnlocalizedName(itemStack) + "." + this.subtypeNames[metadata] : super.getUnlocalizedName(itemStack);
      }
   }

   @Override
   public int getColorFromItemStack(ItemStack itemStack, int n) {
      return this.coloredBlock.getRenderColor(this.coloredBlock.getStateFromMeta(itemStack.getMetadata()));
   }

   @Override
   public int getMetadata(int n) {
      return n;
   }

   public ItemColored setSubtypeNames(String[] stringArray) {
      this.subtypeNames = stringArray;
      return this;
   }

   public ItemColored(Block block, boolean flag) {
      super(block);
      this.coloredBlock = block;
      if (flag) {
         this.setMaxDamage(0);
         this.setHasSubtypes(true);
      }
   }
}
