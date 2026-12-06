package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;

public class CommandEffect extends CommandBase {
   @Override
   public String getCommandName() {
      return "effect";
   }

   public String[] getAllUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 2) {
         throw new WrongUsageException("commands.effect.usage");
      } else {
         EntityLivingBase entityLivingBase = CommandBase.getEntity(iCommandSender, stringArray[0], EntityLivingBase.class);
         if (stringArray[1].equals("clear")) {
            if (entityLivingBase.getActivePotionEffects().isEmpty()) {
               throw new CommandException("commands.effect.failure.notActive.all", entityLivingBase.getName());
            }

            entityLivingBase.clearActivePotions();
            CommandBase.notifyOperators(iCommandSender, this, "commands.effect.success.removed.all", entityLivingBase.getName());
         } else {
            int n2;
            try {
               n2 = CommandBase.parseInt(stringArray[1], 1, Integer.MAX_VALUE);
            } catch (NumberInvalidException numberInvalidException) {
               Potion potion = Potion.getPotionFromResourceLocation(stringArray[1]);
               if (potion == null) {
                  throw numberInvalidException;
               }

               n2 = potion.getId();
            }

            int n3 = 600;
            int n4 = 30;
            int n5 = 0;
            if (n2 < 0 || n2 >= Potion.potionTypes.length || Potion.potionTypes[n2] == null) {
               throw new NumberInvalidException("commands.effect.notFound", n2);
            }

            Potion potion2 = Potion.potionTypes[n2];
            if (stringArray.length >= 3) {
               n4 = CommandBase.parseInt(stringArray[2], 0, 1000000);
               if (potion2.isInstant()) {
                  n3 = n4;
               } else {
                  n3 = n4 * 20;
               }
            } else if (potion2.isInstant()) {
               n3 = 1;
            }

            if (stringArray.length >= 4) {
               n5 = CommandBase.parseInt(stringArray[3], 0, 255);
            }

            boolean flag = true;
            if (stringArray.length >= 5 && "true".equalsIgnoreCase(stringArray[4])) {
               flag = false;
            }

            if (n4 > 0) {
               PotionEffect potionEffect = new PotionEffect(n2, n3, n5, false, flag);
               entityLivingBase.addPotionEffect(potionEffect);
               CommandBase.notifyOperators(
                  iCommandSender, this, "commands.effect.success", new ChatComponentTranslation(potionEffect.getEffectName()), n2, n5, entityLivingBase.getName(), n4
               );
            } else {
               if (!entityLivingBase.isPotionActive(n2)) {
                  throw new CommandException("commands.effect.failure.notActive", new ChatComponentTranslation(potion2.getName()), entityLivingBase.getName());
               }

               entityLivingBase.removePotionEffect(n2);
               CommandBase.notifyOperators(iCommandSender, this, "commands.effect.success.removed", new ChatComponentTranslation(potion2.getName()), entityLivingBase.getName());
            }
         }
      }
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.effect.usage";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getAllUsernames()))
         : (
            stringArray.length == 2
               ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Potion.getPotionLocations())
               : (stringArray.length == 5 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("true", "false")) : null)
         );
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }
}
