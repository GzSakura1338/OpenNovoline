package net.minecraft.command;

import com.google.gson.JsonParseException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentProcessor;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.exception.ExceptionUtils;

public class CommandTitle extends CommandBase {
   @Override
   public String getCommandName() {
      return "title";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.title.usage";
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 2) {
         throw new WrongUsageException("commands.title.usage");
      } else {
         if (stringArray.length < 3) {
            if ("title".equals(stringArray[1]) || "subtitle".equals(stringArray[1])) {
               throw new WrongUsageException("commands.title.usage.title");
            }

            if ("times".equals(stringArray[1])) {
               throw new WrongUsageException("commands.title.usage.times");
            }
         }

         EntityPlayerMP entityPlayerMP = CommandBase.getPlayer(iCommandSender, stringArray[0]);
         S45PacketTitle.Type type = S45PacketTitle.Type.byName(stringArray[1]);
         if (type == S45PacketTitle.Type.CLEAR || type == S45PacketTitle.Type.RESET) {
            if (stringArray.length != 2) {
               throw new WrongUsageException("commands.title.usage");
            }

            S45PacketTitle s45PacketTitle = new S45PacketTitle(type, null);
            entityPlayerMP.playerNetServerHandler.sendPacket(s45PacketTitle);
            CommandBase.notifyOperators(iCommandSender, this, "commands.title.success");
         } else if (type == S45PacketTitle.Type.TIMES) {
            if (stringArray.length != 5) {
               throw new WrongUsageException("commands.title.usage");
            }

            int n2 = CommandBase.parseInt(stringArray[2]);
            int n3 = CommandBase.parseInt(stringArray[3]);
            int n4 = CommandBase.parseInt(stringArray[4]);
            S45PacketTitle s45PacketTitle2 = new S45PacketTitle(n2, n3, n4);
            entityPlayerMP.playerNetServerHandler.sendPacket(s45PacketTitle2);
            CommandBase.notifyOperators(iCommandSender, this, "commands.title.success");
         } else {
            if (stringArray.length < 3) {
               throw new WrongUsageException("commands.title.usage");
            }

            String string = CommandBase.buildString(stringArray, 2);

            IChatComponent iChatComponent;
            try {
               iChatComponent = IChatComponent.Serializer.jsonToComponent(string);
            } catch (JsonParseException jsonParseException) {
               Throwable throwable = ExceptionUtils.getRootCause(jsonParseException);
               throw new SyntaxErrorException("commands.tellraw.jsonException", throwable == null ? "" : throwable.getMessage());
            }

            S45PacketTitle s45PacketTitle3 = new S45PacketTitle(type, ChatComponentProcessor.processComponent(iCommandSender, iChatComponent, entityPlayerMP));
            entityPlayerMP.playerNetServerHandler.sendPacket(s45PacketTitle3);
            CommandBase.notifyOperators(iCommandSender, this, "commands.title.success");
         }
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()))
         : (stringArray.length == 2 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(S45PacketTitle.Type.getNames())) : null);
   }
}
