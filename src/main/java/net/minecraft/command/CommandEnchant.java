package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandEnchant extends CommandBase {
   public String[] getListOfPlayers() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getListOfPlayers()))
         : (stringArray.length == 2 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Enchantment.getRegisteredResourceLocations()) : null);
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 2) {
         throw new WrongUsageException("commands.enchant.usage");
      } else {
         EntityPlayerMP entityPlayerMP = CommandBase.getPlayer(iCommandSender, stringArray[0]);
         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, 0);

         int n2;
         try {
            n2 = CommandBase.parseInt(stringArray[1], 0, Integer.MAX_VALUE);
         } catch (NumberInvalidException numberInvalidException) {
            Enchantment enchantment = Enchantment.getEnchantmentByLocation(stringArray[1]);
            if (enchantment == null) {
               throw numberInvalidException;
            }

            n2 = enchantment.effectId;
         }

         int n3 = 1;
         ItemStack currentEquippedItem = entityPlayerMP.getCurrentEquippedItem();
         if (currentEquippedItem == null) {
            throw new CommandException("commands.enchant.noItem");
         } else {
            Enchantment enchantment2 = Enchantment.getEnchantmentById(n2);
            if (enchantment2 == null) {
               throw new NumberInvalidException("commands.enchant.notFound", n2);
            } else if (!enchantment2.canApply(currentEquippedItem)) {
               throw new CommandException("commands.enchant.cantEnchant");
            } else {
               if (stringArray.length >= 3) {
                  n3 = CommandBase.parseInt(stringArray[2], enchantment2.getMinLevel(), enchantment2.getMaxLevel());
               }

               if (currentEquippedItem.hasTagCompound()) {
                  NBTTagList enchantmentTagList = currentEquippedItem.getEnchantmentTagList();
                  if (enchantmentTagList != null) {
                     for (int i = 0; i < enchantmentTagList.tagCount(); i++) {
                        short s = enchantmentTagList.getCompoundTagAt(i).getShort("id");
                        if (Enchantment.getEnchantmentById(s) != null) {
                           Enchantment enchantment3 = Enchantment.getEnchantmentById(s);
                           if (!enchantment3.canApplyTogether(enchantment2)) {
                              throw new CommandException(
                                 "commands.enchant.cantCombine",
                                 enchantment2.getTranslatedName(n3),
                                 enchantment3.getTranslatedName(enchantmentTagList.getCompoundTagAt(i).getShort("lvl"))
                              );
                           }
                        }
                     }
                  }
               }

               currentEquippedItem.addEnchantment(enchantment2, n3);
               CommandBase.notifyOperators(iCommandSender, this, "commands.enchant.success");
               iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, 1);
            }
         }
      }
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.enchant.usage";
   }

   @Override
   public String getCommandName() {
      return "enchant";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }
}
