package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.EnumDifficulty;

public class CommandDifficulty extends CommandBase {
   public EnumDifficulty getDifficultyFromCommand(String string) throws CommandException, NumberInvalidException {
      return string.equalsIgnoreCase("peaceful") || string.equalsIgnoreCase("p")
         ? EnumDifficulty.PEACEFUL
         : (
            string.equalsIgnoreCase("easy") || string.equalsIgnoreCase("e")
               ? EnumDifficulty.EASY
               : (
                  !string.equalsIgnoreCase("normal") && !string.equalsIgnoreCase("n")
                     ? (
                        !string.equalsIgnoreCase("hard") && !string.equalsIgnoreCase("h")
                           ? EnumDifficulty.getDifficultyEnum(CommandBase.parseInt(string, 0, 3))
                           : EnumDifficulty.HARD
                     )
                     : EnumDifficulty.NORMAL
               )
         );
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length <= 0) {
         throw new WrongUsageException("commands.difficulty.usage");
      } else {
         EnumDifficulty enumDifficulty = this.getDifficultyFromCommand(stringArray[0]);
         MinecraftServer.getServer().setDifficultyForAllWorlds(enumDifficulty);
         CommandBase.notifyOperators(iCommandSender, this, "commands.difficulty.success", new ChatComponentTranslation(enumDifficulty.getDifficultyResourceKey()));
      }
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.difficulty.usage";
   }

   @Override
   public String getCommandName() {
      return "difficulty";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("peaceful", "easy", "normal", "hard")) : null;
   }
}
