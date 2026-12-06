package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.GameRules;

public class CommandGameRule extends CommandBase {
   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.gamerule.usage";
   }

   @Override
   public String getCommandName() {
      return "gamerule";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      if (stringArray.length == 1) {
         return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getGameRules().getRules()));
      } else {
         if (stringArray.length == 2) {
            GameRules gameRules = this.getGameRules();
            if (gameRules.areSameType(stringArray[0], GameRules.ValueType.BOOLEAN_VALUE)) {
               return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("true", "false"));
            }
         }

         return null;
      }
   }

   public static void notifyGameRuleChange(GameRules gameRules, String string) {
      if ("reducedDebugInfo".equals(string)) {
         byte b = (byte)(gameRules.getBoolean(string) ? 22 : 23);

         for (EntityPlayerMP entityPlayerMP : MinecraftServer.getServer().getConfigurationManager().getPlayerList()) {
            entityPlayerMP.playerNetServerHandler.sendPacket(new S19PacketEntityStatus(entityPlayerMP, b));
         }
      }
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      GameRules gameRules = this.getGameRules();
      String string = stringArray.length > 0 ? stringArray[0] : "";
      String string2 = stringArray.length > 1 ? CommandBase.buildString(stringArray, 1) : "";
      switch (stringArray.length) {
         case 0:
            iCommandSender.addChatMessage(new ChatComponentText(CommandBase.joinNiceString(gameRules.getRules())));
            break;
         case 1:
            if (!gameRules.hasRule(string)) {
               throw new CommandException("commands.gamerule.norule", string);
            }

            String string3 = gameRules.getString(string);
            iCommandSender.addChatMessage(new ChatComponentText(string).appendText(" = ").appendText(string3));
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, gameRules.getInt(string));
            break;
         default:
            if (gameRules.areSameType(string, GameRules.ValueType.BOOLEAN_VALUE) && !"true".equals(string2) && !"false".equals(string2)) {
               throw new CommandException("commands.generic.boolean.invalid", string2);
            }

            gameRules.setOrCreateGameRule(string, string2);
            notifyGameRuleChange(gameRules, string);
            CommandBase.notifyOperators(iCommandSender, this, "commands.gamerule.success");
      }
   }

   private GameRules getGameRules() {
      return MinecraftServer.getServer().worldServerForDimension(0).getGameRules();
   }
}
