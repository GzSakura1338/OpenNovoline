package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemRecord extends Item {
   private static final Map<String, ItemRecord> RECORDS = Maps.<String, ItemRecord>newHashMap();
   public final String recordName;

   @Override
   public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean flag) {
      list.add(this.getRecordNameLocal());
   }

   @Override
   public EnumRarity getRarity(ItemStack itemStack) {
      return EnumRarity.RARE;
   }

   public String getRecordNameLocal() {
      return StatCollector.translateToLocal("item.record." + this.recordName + ".desc");
   }

   public ItemRecord(String string) {
      this.recordName = string;
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabMisc);
      RECORDS.put("records." + string, this);
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (iBlockState.getBlock() == Blocks.jukebox && !(Boolean)iBlockState.getValue(BlockJukebox.HAS_RECORD)) {
         if (!world.isRemote) {
            ((BlockJukebox)Blocks.jukebox).insertRecord(world, blockPos, iBlockState, itemStack);
            world.playAuxSFXAtEntity((EntityPlayer)null, 1005, blockPos, Item.getIdFromItem(this));
            itemStack.stackSize--;
            entityPlayer.triggerAchievement(StatList.recordPlayedStat);
         }

         return true;
      } else {
         return false;
      }
   }

   public static ItemRecord getRecord(String string) {
      return (ItemRecord)RECORDS.get(string);
   }
}
