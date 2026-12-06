package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.Block;

public class ItemMultiTexture extends ItemBlock {
   public final Block theBlock;
   public final Function<ItemStack, String> nameFunction;

   @Override
   public int getMetadata(int n) {
      return n;
   }

   public ItemMultiTexture(Block block, Block theBlock, final String[] stringArray) {
      this(block, theBlock, new Function<ItemStack, String>() {
         public String apply(ItemStack itemStack) {
            int metadata = itemStack.getMetadata();
            if (metadata < 0 || metadata >= stringArray.length) {
               metadata = 0;
            }

            return stringArray[metadata];
         }
      });
   }

   @Override
   public String getUnlocalizedName(ItemStack itemStack) {
      return super.getUnlocalizedName() + "." + this.nameFunction.apply(itemStack);
   }

   public ItemMultiTexture(Block block, Block theBlock, Function<ItemStack, String> nameFunction) {
      super(block);
      this.theBlock = theBlock;
      this.nameFunction = nameFunction;
      this.setMaxDamage(0);
      this.setHasSubtypes(true);
   }
}
