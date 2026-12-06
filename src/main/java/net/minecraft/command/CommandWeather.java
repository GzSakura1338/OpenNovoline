package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;

public class CommandWeather extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.weather.usage";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length >= 1 && stringArray.length <= 2) {
         int n2 = (300 + new Random().nextInt(600)) * 20;
         if (stringArray.length >= 2) {
            n2 = CommandBase.parseInt(stringArray[1], 1, 1000000) * 20;
         }

         WorldServer worldServer = MinecraftServer.getServer().worldServers[0];
         WorldInfo worldInfo = worldServer.getWorldInfo();
         if ("clear".equalsIgnoreCase(stringArray[0])) {
            worldInfo.setCleanWeatherTime(n2);
            worldInfo.setRainTime(0);
            worldInfo.setThunderTime(0);
            worldInfo.setRaining(false);
            worldInfo.setThundering(false);
            CommandBase.notifyOperators(iCommandSender, this, "commands.weather.clear");
         } else if ("rain".equalsIgnoreCase(stringArray[0])) {
            worldInfo.setCleanWeatherTime(0);
            worldInfo.setRainTime(n2);
            worldInfo.setThunderTime(n2);
            worldInfo.setRaining(true);
            worldInfo.setThundering(false);
            CommandBase.notifyOperators(iCommandSender, this, "commands.weather.rain");
         } else {
            if (!"thunder".equalsIgnoreCase(stringArray[0])) {
               throw new WrongUsageException("commands.weather.usage");
            }

            worldInfo.setCleanWeatherTime(0);
            worldInfo.setRainTime(n2);
            worldInfo.setThunderTime(n2);
            worldInfo.setRaining(true);
            worldInfo.setThundering(true);
            CommandBase.notifyOperators(iCommandSender, this, "commands.weather.thunder");
         }
      } else {
         throw new WrongUsageException("commands.weather.usage");
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("clear", "rain", "thunder")) : null;
   }

   @Override
   public String getCommandName() {
      return "weather";
   }
}
