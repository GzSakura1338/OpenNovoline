/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import cc.novoline.misc.Util266;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerSelector;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

public class CommandHandler
implements ICommandManager {
    private static final Logger logger = LogManager.getLogger();
    public final Map<String, ICommand> commandMap = Maps.newHashMap();
    private final String text;
    private final Set<ICommand> commandSet = Sets.newHashSet();

    public CommandHandler(@NotNull String text) {
        this.text = text;
    }

    private int getUsernameIndex(ICommand iCommand, String[] stringArray) {
        if (iCommand != null) {
            for (int i = 0; i < stringArray.length; ++i) {
                if (!iCommand.isUsernameIndex(stringArray, i) || !PlayerSelector.matchesMultiplePlayers(stringArray[i])) continue;
                return i;
            }
        }
        return -1;
    }

    @NotNull
    public static String[] dropFirstString(@NotNull String[] stringArray) {
        String[] stringArray2 = new String[stringArray.length - 1];
        System.arraycopy(stringArray, 1, stringArray2, 0, stringArray.length - 1);
        return stringArray2;
    }

    @Override
    public List<ICommand> getPossibleCommands(ICommandSender iCommandSender) {
        ArrayList<ICommand> arrayList = Lists.newArrayList();
        for (ICommand iCommand : this.commandSet) {
            if (!iCommand.canCommandSenderUseCommand(iCommandSender)) continue;
            arrayList.add(iCommand);
        }
        return arrayList;
    }

    @Override
    public int executeCommand(ICommandSender iCommandSender, String string) {
        if ((string = string.trim()).startsWith(this.text)) {
            string = string.substring(1);
        }
        String[] stringArray = string.split(" ");
        String string2 = stringArray[0];
        stringArray = CommandHandler.dropFirstString(stringArray);
        ICommand iCommand = this.commandMap.get(string2);
        int n = this.getUsernameIndex(iCommand, stringArray);
        int n2 = 0;
        if (iCommand == null) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.notFound", new Object[0]);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
        } else if (iCommand.canCommandSenderUseCommand(iCommandSender)) {
            if (n > -1) {
                List<Entity> list = PlayerSelector.matchEntities(iCommandSender, stringArray[n], Entity.class);
                String string3 = stringArray[n];
                iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, list.size());
                for (Entity entity : list) {
                    stringArray[n] = entity.getUUID().toString();
                    if (!this.tryExecute(iCommandSender, stringArray, iCommand, string)) continue;
                    ++n2;
                }
                stringArray[n] = string3;
            } else {
                iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, 1);
                if (this.tryExecute(iCommandSender, stringArray, iCommand, string)) {
                    ++n2;
                }
            }
        } else {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.permission", new Object[0]);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.SUCCESS_COUNT, n2);
        return n2;
    }

    @Override
    public Map<String, ICommand> getCommands() {
        return this.commandMap;
    }

    public boolean tryExecute(ICommandSender iCommandSender, String[] stringArray, ICommand iCommand, String string) {
        long l = 0x4B73A06D60E8L ^ 0x324D8445DACL;
        long l2 = l ^ 0x3F120AA72138L;
        int n = (int)(l2 >>> 32);
        int n2 = (int)(l2 << 32 >>> 48);
        int n3 = (int)(l2 << 48 >>> 48);
        try {
            Util266.handleICommand(iCommand, n, iCommandSender, n2, stringArray, (short)n3);
            return true;
        }
        catch (WrongUsageException wrongUsageException) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.usage", new ChatComponentTranslation(wrongUsageException.getMessage(), wrongUsageException.getErrorObjects()));
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
        }
        catch (CommandException commandException) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(commandException.getMessage(), commandException.getErrorObjects());
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
        }
        catch (Throwable throwable) {
            logger.warn("Unexpected error occurred while processing command: \"" + string + "\"");
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.exception", new Object[0]);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
        }
        return false;
    }

    public void setICommand(ICommand iCommand) {
        this.commandMap.put(iCommand.getCommandName(), iCommand);
        this.commandSet.add(iCommand);
        for (String string : iCommand.getCommandAliases()) {
            ICommand iCommand2 = this.commandMap.get(string);
            if (iCommand2 != null && iCommand2.getCommandName().equals(string)) continue;
            this.commandMap.put(string, iCommand);
        }
    }

    @Override
    public List<String> getTabCompletionOptions(ICommandSender iCommandSender, @NotNull String string, BlockPos blockPos) {
        String[] stringArray = string.split(" ", -1);
        String string2 = stringArray[0];
        if (stringArray.length == 1) {
            ArrayList<String> arrayList = Lists.newArrayList();
            for (Map.Entry<String, ICommand> entry : this.commandMap.entrySet()) {
                if (!CommandBase.doesStringStartWith(string2, entry.getKey()) || !entry.getValue().canCommandSenderUseCommand(iCommandSender)) continue;
                arrayList.add(entry.getKey());
            }
            return arrayList;
        }
        ICommand iCommand = this.commandMap.get(string2);
        if (iCommand != null && iCommand.canCommandSenderUseCommand(iCommandSender)) {
            return iCommand.addTabCompletionOptions(iCommandSender, CommandHandler.dropFirstString(stringArray), blockPos);
        }
        return null;
    }
}

