package net.minecraft.item;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentProcessor;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;

public class ItemEditableBook extends Item {
   @Override
   public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean flag) {
      if (itemStack.hasTagCompound()) {
         NBTTagCompound tagCompound = itemStack.getTagCompound();
         String string = tagCompound.getString("author");
         if (!StringUtils.isEmpty(string)) {
            list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("book.byAuthor", string));
         }

         list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("book.generation." + tagCompound.getInteger("generation")));
      }
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      if (!world.isRemote) {
         this.resolveContents(itemStack, entityPlayer);
      }

      entityPlayer.displayGUIBook(itemStack);
      entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
      return itemStack;
   }

   @Override
   public String getItemStackDisplayName(ItemStack itemStack) {
      if (itemStack.hasTagCompound()) {
         NBTTagCompound tagCompound = itemStack.getTagCompound();
         String string = tagCompound.getString("title");
         if (!StringUtils.isEmpty(string)) {
            return string;
         }
      }

      return super.getItemStackDisplayName(itemStack);
   }

   @Override
   public boolean hasEffect(ItemStack itemStack) {
      return true;
   }

   private void resolveContents(ItemStack itemStack, EntityPlayer entityPlayer) {
      if (itemStack != null && itemStack.getTagCompound() != null) {
         NBTTagCompound tagCompound = itemStack.getTagCompound();
         if (!tagCompound.getBoolean("resolved")) {
            tagCompound.setBoolean("resolved", true);
            if (validBookTagContents(tagCompound)) {
               NBTTagList nbtTagList = tagCompound.getTagList("pages", 8);

               for (int i = 0; i < nbtTagList.tagCount(); i++) {
                  String string = nbtTagList.getStringTagAt(i);

                  Object object;
                  try {
                     object = IChatComponent.Serializer.jsonToComponent(string);
                     object = ChatComponentProcessor.processComponent(entityPlayer, (IChatComponent)object, entityPlayer);
                  } catch (Exception exception) {
                     object = new ChatComponentText(string);
                  }

                  nbtTagList.set(i, new NBTTagString(IChatComponent.Serializer.componentToJson((IChatComponent)object)));
               }

               tagCompound.setTag("pages", nbtTagList);
               if (entityPlayer instanceof EntityPlayerMP && entityPlayer.getCurrentEquippedItem() == itemStack) {
                  Slot slot = entityPlayer.openContainer.getSlotFromInventory(entityPlayer.inventory, entityPlayer.inventory.currentItem);
                  ((EntityPlayerMP)entityPlayer).playerNetServerHandler.sendPacket(new S2FPacketSetSlot(0, slot.slotNumber, itemStack));
               }
            }
         }
      }
   }

   public ItemEditableBook() {
      this.setMaxStackSize(1);
   }

   public static boolean validBookTagContents(NBTTagCompound nbtTagCompound) {
      if (!ItemWritableBook.isNBTValid(nbtTagCompound)) {
         return false;
      } else if (!nbtTagCompound.hasKey("title", 8)) {
         return false;
      } else {
         String string = nbtTagCompound.getString("title");
         return string != null && string.length() <= 32 && nbtTagCompound.hasKey("author", 8);
      }
   }
}
