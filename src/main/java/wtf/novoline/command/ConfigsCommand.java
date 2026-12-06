/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.command;

import wtf.novoline.utils.chat.ClientMessage;
import wtf.novoline.utils.chat.DetailLine;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import wtf.novoline.config.ConfigIOException;
import wtf.novoline.utils.InvalidArgumentException;
import wtf.novoline.Novoline;
import wtf.novoline.config.ConfigManager;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.command.Command;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.utils.notification.NotificationType;

public final class ConfigsCommand
extends Command {
    public static String text = "";

    public static void handleConfigManager3(@NonNull ConfigManager moduleManagerHolder, @NonNull String string) {
        if (string.trim().isEmpty()) {
            Novoline.getInstance().getNotificationManager().show("Name may not be blank!", 2000, NotificationType.ERROR);
            return;
        }
        try {
            moduleManagerHolder.save(string);
            Novoline.getInstance().getNotificationManager().show("Saved config " + string + "!", 2000, NotificationType.SUCCESS);
        }
        catch (ConfigIOException iOExceptionSub) {
            Novoline.getLogger().warn("An I/O error occurred while reading config!", (Throwable)iOExceptionSub);
            Novoline.getInstance().getNotificationManager().show("Cannot read config!", 2000, NotificationType.ERROR);
        }
        catch (IOException iOException) {
            Novoline.getLogger().warn("An I/O error occurred while saving config!", (Throwable)iOException);
            Novoline.getInstance().getNotificationManager().show("Cannot save config!", 2000, NotificationType.ERROR);
        }
        catch (ObjectMappingException exceptionSub) {
            Novoline.getLogger().warn("An I/O error occurred while serializing config!", (Throwable)exceptionSub);
            Novoline.getInstance().getNotificationManager().show("Cannot save config!", 2000, NotificationType.ERROR);
        }
        catch (Throwable throwable) {
            Novoline.getLogger().warn("An unexpected error occurred while saving config!", throwable);
            Novoline.getInstance().getNotificationManager().show("Cannot save config!", 2000, NotificationType.ERROR);
        }
    }

    @Override
    public void execute(char c, long l, String[] stringArray) {
        String string2;
        if (stringArray.length < 1) {
            this.printUsage("Configs help:", ".configs", DetailLine.createDetailLine("list", "shows all configs"), DetailLine.createDetailLine("load (name)", "loads a config"), DetailLine.createDetailLine("save (name)", "saves a config"), DetailLine.createDetailLine("delete (name)", "removes a config"));
            return;
        }
        ConfigManager moduleManagerHolder = this.novoline.getModuleManager().getConfigManager();
        switch (string2 = stringArray[0].toLowerCase()) {
            case "download": 
            case "upload": 
            case "remove": 
            case "info": 
            case "load": 
            case "save": 
            case "delete": {
                if (stringArray.length < 2) {
                    this.printChat("Usage: .config " + string2 + " <name>", EnumChatFormatting.RED);
                    return;
                }
                String string3 = stringArray[1];
                switch (string2) {
                    case "load": {
                        ConfigsCommand.handleConfigManager(moduleManagerHolder, string3);
                        return;
                    }
                    case "save": {
                        ConfigsCommand.handleConfigManager3(moduleManagerHolder, string3);
                        return;
                    }
                    case "delete": {
                        ConfigsCommand.handleConfigManager2(moduleManagerHolder, string3);
                        return;
                    }
                    case "upload": {
                        String string4 = ConfigsCommand.createText(moduleManagerHolder, string3);
                        return;
                    }
                    case "download": {
                        return;
                    }
                    case "remove": {
                        return;
                    }
                }
                return;
            }
            case "list": {
                List<String> list = moduleManagerHolder.listConfigs();
                ClientMessage baseSub34 = ClientMessage.createClientMessage("List of configs:");
                if (list.isEmpty()) {
                    baseSub34.computeClientMessage(" (empty)", EnumChatFormatting.RED);
                }
                this.handleClientMessage(baseSub34, true);
                list.forEach(string -> this.setClientMessage(ClientMessage.createClientMessage("> ", EnumChatFormatting.GRAY).computeClientMessage((String)string, EnumChatFormatting.GREEN)));
                return;
            }
        }
        this.notifyError("Unknown command: " + stringArray[0]);
    }

    public ConfigsCommand(@NonNull Novoline listHolder8Holder, String text3, String text2, List<String> list) {
        super(listHolder8Holder, text3, text2, list);
    }

    public static void handleConfigManager(@NonNull ConfigManager moduleManagerHolder, @NonNull String string, ModuleCategory[] moduleCategoryArray) {
        if (string.trim().isEmpty()) {
            Novoline.getInstance().getNotificationManager().show("Name may not be blank!", 2000, NotificationType.ERROR);
            return;
        }
        try {
            moduleManagerHolder.load(string, true, moduleCategoryArray);
            Novoline.getInstance().getNotificationManager().show("Loaded config " + string + "!", 2000, NotificationType.SUCCESS);
            text = string;
        }
        catch (FileNotFoundException fileNotFoundException) {
            Novoline.getInstance().getNotificationManager().show("Config not found!", 2000, NotificationType.ERROR);
        }
        catch (IOException iOException) {
            Novoline.getLogger().warn("An I/O error occurred while reading config!", (Throwable)iOException);
            Novoline.getInstance().getNotificationManager().show("Cannot read config!", 2000, NotificationType.ERROR);
        }
        catch (ObjectMappingException exceptionSub) {
            Novoline.getLogger().warn("An error occurred while deserializing config!", (Throwable)exceptionSub);
            Novoline.getInstance().getNotificationManager().show("Cannot load config!", 2000, NotificationType.ERROR);
        }
        catch (InvalidArgumentException illegalArgumentExceptionSub) {
            Novoline.getInstance().getNotificationManager().show("Config is outdated!", 2000, NotificationType.ERROR);
        }
        catch (Throwable throwable) {
            Novoline.getLogger().warn("An unexpected error occurred while loading config!", throwable);
            Novoline.getInstance().getNotificationManager().show("Cannot load config!", 2000, NotificationType.ERROR);
        }
    }

    public static void handleConfigManager2(@NonNull ConfigManager moduleManagerHolder, @NonNull String string) {
        if (string.trim().isEmpty()) {
            Novoline.getInstance().getNotificationManager().show("Name may not be blank!", 2000, NotificationType.ERROR);
            return;
        }
        try {
            moduleManagerHolder.delete(string);
            Novoline.getInstance().getNotificationManager().show("Deleted config " + string + "!", 2000, NotificationType.SUCCESS);
        }
        catch (FileNotFoundException fileNotFoundException) {
            Novoline.getInstance().getNotificationManager().show("Config not found!", 2000, NotificationType.ERROR);
        }
        catch (IOException iOException) {
            Novoline.getLogger().error("An I/O error occurred while deleting config!", (Throwable)iOException);
            Novoline.getInstance().getNotificationManager().show("Cannot delete config!", 2000, NotificationType.ERROR);
        }
        catch (Throwable throwable) {
            Novoline.getLogger().warn("An unexpected error occurred while deleting config!", throwable);
            Novoline.getInstance().getNotificationManager().show("Cannot delete config!", 2000, NotificationType.ERROR);
        }
    }

    public static String createText(@NonNull ConfigManager moduleManagerHolder, @NonNull String string) {
        if (string.trim().isEmpty()) {
            Novoline.getInstance().getNotificationManager().show("Name may not be blank!", 2000, NotificationType.ERROR);
            return null;
        }
        try {
            return moduleManagerHolder.saveToString(string);
        }
        catch (IOException iOException) {
            Novoline.getLogger().warn("An I/O error occurred while saving config!", (Throwable)iOException);
            Novoline.getInstance().getNotificationManager().show("Cannot save config!", 2000, NotificationType.ERROR);
        }
        catch (ObjectMappingException exceptionSub) {
            Novoline.getLogger().warn("An I/O error occurred while serializing config!", (Throwable)exceptionSub);
            Novoline.getInstance().getNotificationManager().show("Cannot save config!", 2000, NotificationType.ERROR);
        }
        return null;
    }

    public static void handleConfigManager(@NonNull ConfigManager moduleManagerHolder, @NonNull String string) {
        if (string.trim().isEmpty()) {
            Novoline.getInstance().getNotificationManager().show("Name may not be blank!", 2000, NotificationType.ERROR);
            return;
        }
        try {
            moduleManagerHolder.load(string, true);
            Novoline.getInstance().getNotificationManager().show("Loaded config " + string + "!", 2000, NotificationType.SUCCESS);
            text = string;
        }
        catch (FileNotFoundException fileNotFoundException) {
            Novoline.getInstance().getNotificationManager().show("Config not found!", 2000, NotificationType.ERROR);
        }
        catch (IOException iOException) {
            Novoline.getLogger().warn("An I/O error occurred while reading config!", (Throwable)iOException);
            Novoline.getInstance().getNotificationManager().show("Cannot read config!", 2000, NotificationType.ERROR);
        }
        catch (ObjectMappingException exceptionSub) {
            Novoline.getLogger().warn("An error occurred while deserializing config!", (Throwable)exceptionSub);
            Novoline.getInstance().getNotificationManager().show("Cannot load config!", 2000, NotificationType.ERROR);
        }
        catch (InvalidArgumentException illegalArgumentExceptionSub) {
            Novoline.getInstance().getNotificationManager().show("Config is outdated!", 2000, NotificationType.ERROR);
        }
        catch (Throwable throwable) {
            Novoline.getLogger().warn("An unexpected error occurred while loading config!", throwable);
            Novoline.getInstance().getNotificationManager().show("Cannot load config!", 2000, NotificationType.ERROR);
        }
    }
}

