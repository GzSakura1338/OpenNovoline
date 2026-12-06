package net.minecraft.command;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandDebug extends CommandBase {
   private static final Logger logger = LogManager.getLogger();
   private int profileStartTick;
   private long profileStartTime;

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         throw new WrongUsageException("commands.debug.usage");
      } else {
         if (stringArray[0].equals("start")) {
            if (stringArray.length != 1) {
               throw new WrongUsageException("commands.debug.usage");
            }

            CommandBase.notifyOperators(iCommandSender, this, "commands.debug.start");
            MinecraftServer.getServer().enableProfiling();
            this.profileStartTime = System.currentTimeMillis();
            this.profileStartTick = MinecraftServer.getServer().getTickCounter();
         } else {
            if (!stringArray[0].equals("stop")) {
               throw new WrongUsageException("commands.debug.usage");
            }

            if (stringArray.length != 1) {
               throw new WrongUsageException("commands.debug.usage");
            }

            if (!MinecraftServer.getServer().theProfiler.profilingEnabled) {
               throw new CommandException("commands.debug.notStarted");
            }

            long l2 = System.currentTimeMillis();
            int tickCounter = MinecraftServer.getServer().getTickCounter();
            long l3 = l2 - this.profileStartTime;
            int n3 = tickCounter - this.profileStartTick;
            this.saveProfileResults(l3, n3);
            MinecraftServer.getServer().theProfiler.profilingEnabled = false;
            CommandBase.notifyOperators(iCommandSender, this, "commands.debug.stop", (float)l3 / 1000.0F, n3);
         }
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public String getCommandName() {
      return "debug";
   }

   private void appendProfilerSection(int n, String string, StringBuilder stringBuilder) {
      List list = MinecraftServer.getServer().theProfiler.getProfilingData(string);
      if (list != null && list.size() >= 3) {
         for (int i = 1; i < list.size(); i++) {
            Profiler.Result result = (Profiler.Result)list.get(i);
            stringBuilder.append(String.format("[%02d] ", n));

            for (int j = 0; j < n; j++) {
               stringBuilder.append(" ");
            }

            stringBuilder.append(result.sectionName)
               .append(" - ")
               .append(String.format("%.2f", result.usePercentage))
               .append("%/")
               .append(String.format("%.2f", result.totalUsePercentage))
               .append("%\n");
            if (!result.sectionName.equals("unspecified")) {
               try {
                  this.appendProfilerSection(n + 1, string + "." + result.sectionName, stringBuilder);
               } catch (Exception exception) {
                  stringBuilder.append("[[ EXCEPTION ").append(exception).append(" ]]");
               }
            }
         }
      }
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.debug.usage";
   }

   private static String getWittyComment() {
      String[] stringArray = new String[]{
         "Shiny numbers!",
         "Am I not running fast enough? :(",
         "I'm working as hard as I can!",
         "Will I ever be good enough for you? :(",
         "Speedy. Zoooooom!",
         "Hello world",
         "40% better than a crash report.",
         "Now with extra numbers",
         "Now with less numbers",
         "Now with the same numbers",
         "You should add flames to things, it makes them go faster!",
         "Do you feel the need for... optimization?",
         "*cracks redstone whip*",
         "Maybe if you treated it better then it'll have more motivation to work faster! Poor server."
      };

      try {
         return stringArray[(int)(System.nanoTime() % stringArray.length)];
      } catch (Throwable throwable) {
         return "Witty comment unavailable :(";
      }
   }

   private void saveProfileResults(long l, int n) {
      File file = new File(
         MinecraftServer.getServer().getFile("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt"
      );
      file.getParentFile().mkdirs();

      try {
         FileWriter fileWriter = new FileWriter(file);
         fileWriter.write(this.getProfileResults(l, n));
         fileWriter.close();
      } catch (Throwable throwable) {
         logger.error("Could not save profiler results to " + file, throwable);
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("start", "stop")) : null;
   }

   private String getProfileResults(long l, int n) {
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append("---- Minecraft Profiler Results ----\n");
      stringBuilder.append("// ");
      stringBuilder.append(getWittyComment());
      stringBuilder.append("\n\n");
      stringBuilder.append("Time span: ").append(l).append(" ms\n");
      stringBuilder.append("Tick span: ").append(n).append(" ticks\n");
      stringBuilder.append("// This is approximately ")
         .append(String.format("%.2f", n / ((float)l / 1000.0F)))
         .append(" ticks per second. It should be ")
         .append(20)
         .append(" ticks per second\n\n");
      stringBuilder.append("--- BEGIN PROFILE DUMP ---\n\n");
      this.appendProfilerSection(0, "root", stringBuilder);
      stringBuilder.append("--- END PROFILE DUMP ---\n\n");
      return stringBuilder.toString();
   }
}
