package net.minecraft.command;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandReplaceItem extends CommandBase {
   private static final Map<String, Integer> SHORTCUTS = Maps.<String, Integer>newHashMap();

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.replaceitem.usage";
   }

   @Override
   public String getCommandName() {
      return "replaceitem";
   }

   private int getSlotForShortcut(String string) throws CommandException {
      if (!SHORTCUTS.containsKey(string)) {
         throw new CommandException("commands.generic.parameter.invalid", string);
      } else {
         return (Integer)SHORTCUTS.get(string);
      }
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return stringArray.length > 0 && stringArray[0].equals("entity") && n == 1;
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         throw new WrongUsageException("commands.replaceitem.usage");
      } else {
         boolean flag;
         if (stringArray[0].equals("entity")) {
            flag = false;
         } else {
            if (!stringArray[0].equals("block")) {
               throw new WrongUsageException("commands.replaceitem.usage");
            }

            flag = true;
         }

         int n2;
         if (flag) {
            if (stringArray.length < 6) {
               throw new WrongUsageException("commands.replaceitem.block.usage");
            }

            n2 = 4;
         } else {
            if (stringArray.length < 4) {
               throw new WrongUsageException("commands.replaceitem.entity.usage");
            }

            n2 = 2;
         }

         int n3 = this.getSlotForShortcut(stringArray[n2++]);

         Item item;
         try {
            item = CommandBase.getItemByText(iCommandSender, stringArray[n2]);
         } catch (NumberInvalidException numberInvalidException) {
            if (Block.getBlockFromName(stringArray[n2]) != Blocks.air) {
               throw numberInvalidException;
            }

            item = null;
         }

         n2++;
         int n4 = stringArray.length > n2 ? CommandBase.parseInt(stringArray[n2++], 1, 64) : 1;
         int n5 = stringArray.length > n2 ? CommandBase.parseInt(stringArray[n2++]) : 0;
         ItemStack itemStack = new ItemStack(item, n4, n5);
         if (stringArray.length > n2) {
            String unformattedText = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, n2, false).getUnformattedText();

            try {
               itemStack.setTagCompound(JsonToNBT.getTagFromJson(unformattedText));
            } catch (NBTException nbtException) {
               throw new CommandException("commands.replaceitem.tagError", nbtException.getMessage());
            }
         }

         if (itemStack.getItem() == null) {
            itemStack = null;
         }

         if (flag) {
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, 0);
            BlockPos blockPos = CommandBase.parseBlockPos(iCommandSender, stringArray, 1, false);
            World entityWorld = iCommandSender.getEntityWorld();
            TileEntity tileEntity = entityWorld.getTileEntity(blockPos);
            if (tileEntity == null || !(tileEntity instanceof IInventory)) {
               throw new CommandException("commands.replaceitem.noContainer", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }

            IInventory iInventory = (IInventory)tileEntity;
            if (n3 >= 0 && n3 < iInventory.getSizeInventory()) {
               iInventory.setInventorySlotContents(n3, itemStack);
            }
         } else {
            Entity entity = CommandBase.getEntity(iCommandSender, stringArray[1], Entity.class);
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, 0);
            if (entity instanceof EntityPlayer) {
               ((EntityPlayer)entity).inventoryContainer.detectAndSendChanges();
            }

            if (!entity.replaceItemInInventory(n3, itemStack)) {
               throw new CommandException("commands.replaceitem.failed", n3, n4, itemStack == null ? "Air" : itemStack.getChatComponent());
            }

            if (entity instanceof EntityPlayer) {
               ((EntityPlayer)entity).inventoryContainer.detectAndSendChanges();
            }
         }

         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, n4);
         CommandBase.notifyOperators(iCommandSender, this, "commands.replaceitem.success", n3, n4, itemStack == null ? "Air" : itemStack.getChatComponent());
      }
   }

   static {
      for (int i = 0; i < 54; i++) {
         SHORTCUTS.put("slot.container." + i, i);
      }

      for (int j = 0; j < 9; j++) {
         SHORTCUTS.put("slot.hotbar." + j, j);
      }

      for (int k = 0; k < 27; k++) {
         SHORTCUTS.put("slot.inventory." + k, 9 + k);
      }

      for (int l = 0; l < 27; l++) {
         SHORTCUTS.put("slot.enderchest." + l, 200 + l);
      }

      for (int m = 0; m < 8; m++) {
         SHORTCUTS.put("slot.villager." + m, 300 + m);
      }

      for (int index = 0; index < 15; index++) {
         SHORTCUTS.put("slot.horse." + index, 500 + index);
      }

      SHORTCUTS.put("slot.weapon", 99);
      SHORTCUTS.put("slot.armor.head", 103);
      SHORTCUTS.put("slot.armor.chest", 102);
      SHORTCUTS.put("slot.armor.legs", 101);
      SHORTCUTS.put("slot.armor.feet", 100);
      SHORTCUTS.put("slot.horse.saddle", 400);
      SHORTCUTS.put("slot.horse.armor", 401);
      SHORTCUTS.put("slot.horse.chest", 499);
   }

   public String[] getUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("entity", "block"))
         : (
            stringArray.length == 2 && stringArray[0].equals("entity")
               ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getUsernames()))
               : (
                  stringArray.length >= 2 && stringArray.length <= 4 && stringArray[0].equals("block")
                     ? CommandBase.getCoordinateTabCompletion(stringArray, 1, blockPos)
                     : (
                        (stringArray.length != 3 || !stringArray[0].equals("entity")) && (stringArray.length != 5 || !stringArray[0].equals("block"))
                           ? (
                              stringArray.length == 4 && stringArray[0].equals("entity") || stringArray.length == 6 && stringArray[0].equals("block")
                                 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Item.itemRegistry.getKeys())
                                 : null
                           )
                           : CommandBase.getListOfStringsMatchingLastWord(stringArray, SHORTCUTS.keySet())
                     )
               )
         );
   }
}
