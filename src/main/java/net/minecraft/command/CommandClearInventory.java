package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;

public class CommandClearInventory extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.clear.usage";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getPlayerNames()))
         : (stringArray.length == 2 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Item.itemRegistry.getKeys()) : null);
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      EntityPlayerMP entityPlayerMP = stringArray.length == 0 ? CommandBase.getCommandSenderAsPlayer(iCommandSender) : CommandBase.getPlayer(iCommandSender, stringArray[0]);
      Item item = stringArray.length >= 2 ? CommandBase.getItemByText(iCommandSender, stringArray[1]) : null;
      int n2 = stringArray.length >= 3 ? CommandBase.parseInt(stringArray[2], -1, Integer.MAX_VALUE) : -1;
      int n3 = stringArray.length >= 4 ? CommandBase.parseInt(stringArray[3], -1, Integer.MAX_VALUE) : -1;
      NBTTagCompound nbtTagCompound = null;
      if (stringArray.length >= 5) {
         try {
            nbtTagCompound = JsonToNBT.getTagFromJson(CommandBase.buildString(stringArray, 4));
         } catch (NBTException nbtException) {
            throw new CommandException("commands.clear.tagError", nbtException.getMessage());
         }
      }

      if (stringArray.length >= 2 && item == null) {
         throw new CommandException("commands.clear.failure", entityPlayerMP.getName());
      } else {
         int n4 = entityPlayerMP.inventory.clearMatchingItems(item, n2, n3, nbtTagCompound);
         entityPlayerMP.inventoryContainer.detectAndSendChanges();
         if (!entityPlayerMP.capabilities.isCreativeMode()) {
            entityPlayerMP.updateHeldItem();
         }

         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, n4);
         if (n4 == 0) {
            throw new CommandException("commands.clear.failure", entityPlayerMP.getName());
         } else {
            if (n3 == 0) {
               iCommandSender.addChatMessage(new ChatComponentTranslation("commands.clear.testing", entityPlayerMP.getName(), n4));
            } else {
               CommandBase.notifyOperators(iCommandSender, this, "commands.clear.success", entityPlayerMP.getName(), n4);
            }
         }
      }
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String[] getPlayerNames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   @Override
   public String getCommandName() {
      return "clear";
   }
}
