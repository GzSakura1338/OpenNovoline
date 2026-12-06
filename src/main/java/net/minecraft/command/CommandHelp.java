package net.minecraft.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

public class CommandHelp extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.help.usage";
   }

   @Override
   public List<String> getCommandAliases() {
      return Arrays.asList("?");
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      if (stringArray.length == 1) {
         Set set = this.getCommands().keySet();
         return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList((String[])set.toArray(new String[0])));
      } else {
         return null;
      }
   }

   public Map<String, ICommand> getCommands() {
      return MinecraftServer.getServer().getCommandManager().getCommands();
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 0;
   }

   public List<ICommand> getSortedPossibleCommands(ICommandSender iCommandSender) {
      List list = MinecraftServer.getServer().getCommandManager().getPossibleCommands(iCommandSender);
      Collections.sort(list);
      return list;
   }

   @Override
   public String getCommandName() {
      return "help";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      List list = this.getSortedPossibleCommands(iCommandSender);
      int n2 = (list.size() - 1) / 7;

      int n3;
      try {
         n3 = stringArray.length == 0 ? 0 : CommandBase.parseInt(stringArray[0], 1, n2 + 1) - 1;
      } catch (NumberInvalidException numberInvalidException) {
         Map commands = this.getCommands();
         ICommand iCommand = (ICommand)commands.get(stringArray[0]);
         if (iCommand != null) {
            throw new WrongUsageException(iCommand.getCommandUsage(iCommandSender));
         }

         if (MathHelper.parseIntWithDefault(stringArray[0], -1) != -1) {
            throw numberInvalidException;
         }

         throw new CommandNotFoundException();
      }

      int n4 = Math.min((n3 + 1) * 7, list.size());
      ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.help.header", n3 + 1, n2 + 1);
      chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
      iCommandSender.addChatMessage(chatComponentTranslation);

      for (int i = n3 * 7; i < n4; i++) {
         ICommand iCommand2 = (ICommand)list.get(i);
         ChatComponentTranslation chatComponentTranslation2 = new ChatComponentTranslation(iCommand2.getCommandUsage(iCommandSender));
         chatComponentTranslation2.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + iCommand2.getCommandName() + " "));
         iCommandSender.addChatMessage(chatComponentTranslation2);
      }

      if (n3 == 0 && iCommandSender instanceof EntityPlayer) {
         ChatComponentTranslation chatComponentTranslation3 = new ChatComponentTranslation("commands.help.footer");
         chatComponentTranslation3.getChatStyle().setColor(EnumChatFormatting.GREEN);
         iCommandSender.addChatMessage(chatComponentTranslation3);
      }
   }
}
