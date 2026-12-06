package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.border.WorldBorder;

public class CommandWorldBorder extends CommandBase {
   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   public WorldBorder getWorldBorder() {
      return MinecraftServer.getServer().worldServers[0].getWorldBorder();
   }

   @Override
   public String getCommandName() {
      return "worldborder";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         throw new WrongUsageException("commands.worldborder.usage");
      } else {
         WorldBorder worldBorder = this.getWorldBorder();
         if (stringArray[0].equals("set")) {
            if (stringArray.length != 2 && stringArray.length != 3) {
               throw new WrongUsageException("commands.worldborder.set.usage");
            }

            double targetSize = worldBorder.getTargetSize();
            double d2 = CommandBase.parseDouble(stringArray[1], 1.0, 6.0E7);
            long l2 = stringArray.length > 2 ? CommandBase.parseLong(stringArray[2], 0L, 9223372036854775L) * 1000L : 0L;
            if (l2 > 0L) {
               worldBorder.setTransition(targetSize, d2, l2);
               if (targetSize > d2) {
                  CommandBase.notifyOperators(
                     iCommandSender,
                     this,
                     "commands.worldborder.setSlowly.shrink.success",
                     String.format("%.1f", d2),
                     String.format("%.1f", targetSize),
                     Long.toString(l2 / 1000L)
                  );
               } else {
                  CommandBase.notifyOperators(
                     iCommandSender,
                     this,
                     "commands.worldborder.setSlowly.grow.success",
                     String.format("%.1f", d2),
                     String.format("%.1f", targetSize),
                     Long.toString(l2 / 1000L)
                  );
               }
            } else {
               worldBorder.setTransition(d2);
               CommandBase.notifyOperators(iCommandSender, this, "commands.worldborder.set.success", String.format("%.1f", d2), String.format("%.1f", targetSize));
            }
         } else if (stringArray[0].equals("add")) {
            if (stringArray.length != 2 && stringArray.length != 3) {
               throw new WrongUsageException("commands.worldborder.add.usage");
            }

            double d3 = worldBorder.getDiameter();
            double d4 = d3 + CommandBase.parseDouble(stringArray[1], -d3, 6.0E7 - d3);
            long l3 = worldBorder.getTimeUntilTarget() + (stringArray.length > 2 ? CommandBase.parseLong(stringArray[2], 0L, 9223372036854775L) * 1000L : 0L);
            if (l3 > 0L) {
               worldBorder.setTransition(d3, d4, l3);
               if (d3 > d4) {
                  CommandBase.notifyOperators(
                     iCommandSender,
                     this,
                     "commands.worldborder.setSlowly.shrink.success",
                     String.format("%.1f", d4),
                     String.format("%.1f", d3),
                     Long.toString(l3 / 1000L)
                  );
               } else {
                  CommandBase.notifyOperators(
                     iCommandSender,
                     this,
                     "commands.worldborder.setSlowly.grow.success",
                     String.format("%.1f", d4),
                     String.format("%.1f", d3),
                     Long.toString(l3 / 1000L)
                  );
               }
            } else {
               worldBorder.setTransition(d4);
               CommandBase.notifyOperators(iCommandSender, this, "commands.worldborder.set.success", String.format("%.1f", d4), String.format("%.1f", d3));
            }
         } else if (stringArray[0].equals("center")) {
            if (stringArray.length != 3) {
               throw new WrongUsageException("commands.worldborder.center.usage");
            }

            BlockPos position = iCommandSender.getPosition();
            double d5 = CommandBase.parseDouble(position.getX() + 0.5, stringArray[1], true);
            double d6 = CommandBase.parseDouble(position.getZ() + 0.5, stringArray[2], true);
            worldBorder.setCenter(d5, d6);
            CommandBase.notifyOperators(iCommandSender, this, "commands.worldborder.center.success", d5, d6);
         } else if (stringArray[0].equals("damage")) {
            if (stringArray.length < 2) {
               throw new WrongUsageException("commands.worldborder.damage.usage");
            }

            if (stringArray[1].equals("buffer")) {
               if (stringArray.length != 3) {
                  throw new WrongUsageException("commands.worldborder.damage.buffer.usage");
               }

               double d7 = CommandBase.parseDouble(stringArray[2], 0.0, Double.MAX_VALUE);
               double damageBuffer = worldBorder.getDamageBuffer();
               worldBorder.setDamageBuffer(d7);
               CommandBase.notifyOperators(iCommandSender, this, "commands.worldborder.damage.buffer.success", String.format("%.1f", d7), String.format("%.1f", damageBuffer));
            } else if (stringArray[1].equals("amount")) {
               if (stringArray.length != 3) {
                  throw new WrongUsageException("commands.worldborder.damage.amount.usage");
               }

               double d = CommandBase.parseDouble(stringArray[2], 0.0, Double.MAX_VALUE);
               double damageAmount = worldBorder.getDamageAmount();
               worldBorder.setDamageAmount(d);
               CommandBase.notifyOperators(iCommandSender, this, "commands.worldborder.damage.amount.success", String.format("%.2f", d), String.format("%.2f", damageAmount));
            }
         } else if (stringArray[0].equals("warning")) {
            if (stringArray.length < 2) {
               throw new WrongUsageException("commands.worldborder.warning.usage");
            }

            int n2 = CommandBase.parseInt(stringArray[2], 0, Integer.MAX_VALUE);
            if (stringArray[1].equals("time")) {
               if (stringArray.length != 3) {
                  throw new WrongUsageException("commands.worldborder.warning.time.usage");
               }

               int warningTime = worldBorder.getWarningTime();
               worldBorder.setWarningTime(n2);
               CommandBase.notifyOperators(iCommandSender, this, "commands.worldborder.warning.time.success", n2, warningTime);
            } else if (stringArray[1].equals("distance")) {
               if (stringArray.length != 3) {
                  throw new WrongUsageException("commands.worldborder.warning.distance.usage");
               }

               int warningDistance = worldBorder.getWarningDistance();
               worldBorder.setWarningDistance(n2);
               CommandBase.notifyOperators(iCommandSender, this, "commands.worldborder.warning.distance.success", n2, warningDistance);
            }
         } else {
            if (!stringArray[0].equals("get")) {
               throw new WrongUsageException("commands.worldborder.usage");
            }

            double diameter = worldBorder.getDiameter();
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, MathHelper.floor_double(diameter + 0.5));
            iCommandSender.addChatMessage(new ChatComponentTranslation("commands.worldborder.get.success", String.format("%.0f", diameter)));
         }
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("set", "center", "damage", "warning", "add", "get"))
         : (
            stringArray.length == 2 && stringArray[0].equals("damage")
               ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("buffer", "amount"))
               : (
                  stringArray.length >= 2 && stringArray.length <= 3 && stringArray[0].equals("center")
                     ? CommandBase.getCoordinateXZTabCompletion(stringArray, 1, blockPos)
                     : (
                        stringArray.length == 2 && stringArray[0].equals("warning")
                           ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("time", "distance"))
                           : null
                     )
               )
         );
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.worldborder.usage";
   }
}
