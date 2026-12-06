package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandGive extends CommandBase {
   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getPlayers()))
         : (stringArray.length == 2 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Item.itemRegistry.getKeys()) : null);
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 2) {
         throw new WrongUsageException("commands.give.usage");
      } else {
         EntityPlayerMP entityPlayerMP = CommandBase.getPlayer(iCommandSender, stringArray[0]);
         Item item = CommandBase.getItemByText(iCommandSender, stringArray[1]);
         int n2 = stringArray.length >= 3 ? CommandBase.parseInt(stringArray[2], 1, 64) : 1;
         int n3 = stringArray.length >= 4 ? CommandBase.parseInt(stringArray[3]) : 0;
         ItemStack itemStack = new ItemStack(item, n2, n3);
         if (stringArray.length >= 5) {
            String unformattedText = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 4, false).getUnformattedText();

            try {
               itemStack.setTagCompound(JsonToNBT.getTagFromJson(unformattedText));
            } catch (NBTException nbtException) {
               throw new CommandException("commands.give.tagError", nbtException.getMessage());
            }
         }

         boolean flag = entityPlayerMP.inventory.addItemStackToInventory(itemStack);
         if (flag) {
            entityPlayerMP.worldObj.playSoundAtEntity(entityPlayerMP, "random.pop", 0.2F, ((entityPlayerMP.getRNG().nextFloat() - entityPlayerMP.getRNG().nextFloat()) * 0.7F + 1.0F) * 2.0F);
            entityPlayerMP.inventoryContainer.detectAndSendChanges();
         }

         if (flag && itemStack.stackSize <= 0) {
            itemStack.stackSize = 1;
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, n2);
            EntityItem entityItem = entityPlayerMP.dropPlayerItemWithRandomChoice(itemStack, false);
            if (entityItem != null) {
               entityItem.makeFakeItem();
            }
         } else {
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, n2 - itemStack.stackSize);
            EntityItem entityItem2 = entityPlayerMP.dropPlayerItemWithRandomChoice(itemStack, false);
            if (entityItem2 != null) {
               entityItem2.setNoPickupDelay();
               entityItem2.setOwner(entityPlayerMP.getName());
            }
         }

         CommandBase.notifyOperators(iCommandSender, this, "commands.give.success", itemStack.getChatComponent(), n2, entityPlayerMP.getName());
      }
   }

   @Override
   public String getCommandName() {
      return "give";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.give.usage";
   }

   public String[] getPlayers() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }
}
