package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

public class ItemAxe extends ItemTool {
   private static final Set<Block> EFFECTIVE_ON = Sets.<Block>newHashSet(
      Blocks.planks, Blocks.bookshelf, Blocks.log, Blocks.log2, Blocks.chest, Blocks.pumpkin, Blocks.lit_pumpkin, Blocks.melon_block, Blocks.ladder
   );

   public ItemAxe(Item.ToolMaterial toolMaterial) {
      super(3.0F, toolMaterial, EFFECTIVE_ON);
   }

   @Override
   public float getStrVsBlock(ItemStack itemStack, Block block) {
      return block.getMaterial() != Material.wood && block.getMaterial() != Material.plants && block.getMaterial() != Material.vine
         ? super.getStrVsBlock(itemStack, block)
         : this.efficiencyOnProperMaterial;
   }
}
