package net.minecraft.command;

import net.minecraft.command.server.CommandAchievement;
import net.minecraft.command.server.CommandBanIp;
import net.minecraft.command.server.CommandBanPlayer;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.command.server.CommandBroadcast;
import net.minecraft.command.server.CommandDeOp;
import net.minecraft.command.server.CommandEmote;
import net.minecraft.command.server.CommandListBans;
import net.minecraft.command.server.CommandListPlayers;
import net.minecraft.command.server.CommandMessage;
import net.minecraft.command.server.CommandMessageRaw;
import net.minecraft.command.server.CommandOp;
import net.minecraft.command.server.CommandPardonIp;
import net.minecraft.command.server.CommandPardonPlayer;
import net.minecraft.command.server.CommandPublishLocalServer;
import net.minecraft.command.server.CommandSaveAll;
import net.minecraft.command.server.CommandSaveOff;
import net.minecraft.command.server.CommandSaveOn;
import net.minecraft.command.server.CommandScoreboard;
import net.minecraft.command.server.CommandSetBlock;
import net.minecraft.command.server.CommandSetDefaultSpawnpoint;
import net.minecraft.command.server.CommandStop;
import net.minecraft.command.server.CommandSummon;
import net.minecraft.command.server.CommandTeleport;
import net.minecraft.command.server.CommandTestFor;
import net.minecraft.command.server.CommandTestForBlock;
import net.minecraft.command.server.CommandWhitelist;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.rcon.RConConsoleSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import org.jetbrains.annotations.NotNull;

public class ServerCommandManager extends CommandHandler implements IAdminCommand {
   public ServerCommandManager(@NotNull String text) {
      super(text);
      this.setICommand(new CommandTime());
      this.setICommand(new CommandGameMode());
      this.setICommand(new CommandDifficulty());
      this.setICommand(new CommandDefaultGameMode());
      this.setICommand(new CommandKill());
      this.setICommand(new CommandToggleDownfall());
      this.setICommand(new CommandWeather());
      this.setICommand(new CommandXP());
      this.setICommand(new CommandTeleport());
      this.setICommand(new CommandGive());
      this.setICommand(new CommandReplaceItem());
      this.setICommand(new CommandStats());
      this.setICommand(new CommandEffect());
      this.setICommand(new CommandEnchant());
      this.setICommand(new CommandParticle());
      this.setICommand(new CommandEmote());
      this.setICommand(new CommandShowSeed());
      this.setICommand(new CommandHelp());
      this.setICommand(new CommandDebug());
      this.setICommand(new CommandMessage());
      this.setICommand(new CommandBroadcast());
      this.setICommand(new CommandSetSpawnpoint());
      this.setICommand(new CommandSetDefaultSpawnpoint());
      this.setICommand(new CommandGameRule());
      this.setICommand(new CommandClearInventory());
      this.setICommand(new CommandTestFor());
      this.setICommand(new CommandSpreadPlayers());
      this.setICommand(new CommandPlaySound());
      this.setICommand(new CommandScoreboard());
      this.setICommand(new CommandExecuteAt());
      this.setICommand(new CommandTrigger());
      this.setICommand(new CommandAchievement());
      this.setICommand(new CommandSummon());
      this.setICommand(new CommandSetBlock());
      this.setICommand(new CommandFill());
      this.setICommand(new CommandClone());
      this.setICommand(new CommandCompare());
      this.setICommand(new CommandBlockData());
      this.setICommand(new CommandTestForBlock());
      this.setICommand(new CommandMessageRaw());
      this.setICommand(new CommandWorldBorder());
      this.setICommand(new CommandTitle());
      this.setICommand(new CommandEntityData());
      if (MinecraftServer.getServer().isDedicatedServer()) {
         this.setICommand(new CommandOp());
         this.setICommand(new CommandDeOp());
         this.setICommand(new CommandStop());
         this.setICommand(new CommandSaveAll());
         this.setICommand(new CommandSaveOff());
         this.setICommand(new CommandSaveOn());
         this.setICommand(new CommandBanIp());
         this.setICommand(new CommandPardonIp());
         this.setICommand(new CommandBanPlayer());
         this.setICommand(new CommandListBans());
         this.setICommand(new CommandPardonPlayer());
         this.setICommand(new CommandServerKick());
         this.setICommand(new CommandListPlayers());
         this.setICommand(new CommandWhitelist());
         this.setICommand(new CommandSetPlayerTimeout());
      } else {
         this.setICommand(new CommandPublishLocalServer());
      }

      CommandBase.setAdminCommander(this);
   }

   @Override
   public void notifyOperators(ICommandSender iCommandSender, ICommand iCommand, int n, String string, Object... objectArray) {
      boolean flag = true;
      MinecraftServer server = MinecraftServer.getServer();
      if (!iCommandSender.sendCommandFeedback()) {
         flag = false;
      }

      ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("chat.type.admin", iCommandSender.getName(), new ChatComponentTranslation(string, objectArray));
      ChatStyle chatStyle = chatComponentTranslation.getChatStyle();
      chatStyle.setColor(EnumChatFormatting.GRAY);
      chatStyle.setItalic(Boolean.TRUE);
      if (flag) {
         for (EntityPlayer entityPlayer : server.getConfigurationManager().getPlayerList()) {
            if (entityPlayer != iCommandSender && server.getConfigurationManager().canSendCommands(entityPlayer.getGameProfile()) && iCommand.canCommandSenderUseCommand(iCommandSender)) {
               boolean flag2 = iCommandSender instanceof MinecraftServer && MinecraftServer.getServer().shouldBroadcastConsoleToOps();
               boolean flag3 = iCommandSender instanceof RConConsoleSource && MinecraftServer.getServer().shouldBroadcastRconToOps();
               if (flag2 || flag3 || !(iCommandSender instanceof RConConsoleSource) && !(iCommandSender instanceof MinecraftServer)) {
                  entityPlayer.addChatMessage(chatComponentTranslation);
               }
            }
         }
      }

      if (iCommandSender != server && server.worldServers[0].getGameRules().getBoolean("logAdminCommands")) {
         server.addChatMessage(chatComponentTranslation);
      }

      boolean flag4 = server.worldServers[0].getGameRules().getBoolean("sendCommandFeedback");
      if (iCommandSender instanceof CommandBlockLogic) {
         flag4 = ((CommandBlockLogic)iCommandSender).shouldTrackOutput();
      }

      if ((n & 1) != 1 && flag4 || iCommandSender instanceof MinecraftServer) {
         iCommandSender.addChatMessage(new ChatComponentTranslation(string, objectArray));
      }
   }
}
