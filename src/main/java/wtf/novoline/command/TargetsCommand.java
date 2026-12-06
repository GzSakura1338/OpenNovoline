/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.command;

import wtf.novoline.utils.chat.ClientMessage;
import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.Novoline;
import wtf.novoline.utils.RelationManager;
import wtf.novoline.utils.Checks;
import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.EnumChatFormatting;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.command.Command;
import wtf.novoline.enums.RelationType;

public final class TargetsCommand
extends Command {
    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public void execute(char c, long l, String[] stringArray) {
        if (stringArray.length < 1) {
            this.printUsage("Targets help:", ".target", DetailLine.createDetailLine("add (name)", "adds target"), DetailLine.createDetailLine("remove (name)", "removes target"), DetailLine.createDetailLine("list", "shows targets"));
            return;
        }
        if (stringArray.length == 1) {
            String string = stringArray[0];
            switch (string.toLowerCase()) {
                case "list": 
                case "l": {
                    List<String> list = this.novoline.getRelationManager().getNames(RelationType.TARGET);
                    ClientMessage baseSub34 = ClientMessage.createClientMessage("Targets list:");
                    if (list.isEmpty()) {
                        baseSub34.computeClientMessage2(ClientMessage.createClientMessage(" (empty)", EnumChatFormatting.RED));
                    }
                    this.handleClientMessage(baseSub34, true);
                    for (String string2 : list) {
                        this.setClientMessage(ClientMessage.createClientMessage(" - ").computeClientMessage2(ClientMessage.createClientMessage(string2, EnumChatFormatting.GRAY)));
                    }
                    return;
                }
                case "clear": {
                    if (this.novoline.getRelationManager().checkRelationType(RelationType.TARGET, entry -> true)) {
                        this.notifyInfo("Target list was cleared");
                        return;
                    }
                    this.notifyInfo("Target list is empty");
                    return;
                }
                default: {
                    RelationType relationType = this.novoline.getRelationManager().getRelation(string);
                    if (relationType == RelationType.FRIEND || relationType == null) {
                        this.setText5(string);
                        return;
                    }
                    if (relationType != RelationType.TARGET) return;
                    this.setText6(string);
                }
            }
            return;
        }
        try {
            String string = stringArray[0];
            String string3 = stringArray[1];
            switch (string.toLowerCase()) {
                case "clear": {
                    this.novoline.getRelationManager().checkRelationType(RelationType.TARGET, entry -> true);
                    return;
                }
                case "add": {
                    this.setText5(string3);
                    return;
                }
                case "remove": 
                case "delete": 
                case "del": 
                case "rem": {
                    this.setText6(string3);
                    return;
                }
                default: {
                    this.notifyError("Illegal command specified: " + stringArray[0] + "!");
                    return;
                }
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void setText5(String string) {
        boolean bl;
        Checks.notBlank(string, "name");
        boolean bl2 = false;
        String string2 = string.toLowerCase();
        RelationManager pathHolderHolder = this.novoline.getRelationManager();
        RelationType relationType = pathHolderHolder.getRelation(string2);
        if (relationType != null) {
            switch (SwitchMap1.$SwitchMap$wtf$novoline$enums$RelationType[relationType.ordinal()]) {
                case 1: {
                    this.notifyError(string + " is friend");
                    return;
                }
                case 2: {
                    this.notifyError(string + " is target already!");
                    return;
                }
            }
        }
        if (bl = pathHolderHolder.checkText(string2, RelationType.TARGET)) {
            this.notifyInfo("Added " + string + " to targets!");
            try {
                pathHolderHolder.getFile().save();
            }
            catch (IOException iOException) {
                this.notifyError("Can't save to file");
                pathHolderHolder.getLogger().warn("An error occurred while saving targets list", (Throwable)iOException);
            }
        } else {
            this.notifyError("Cannot add " + string + " to targets!");
        }
    }

    @Override
    public @Nullable List<String> tabComplete(String[] stringArray) {
        switch (stringArray.length) {
            case 1: {
                return this.filterByPrefix(Stream.of("add", "remove", "list"), stringArray[0], true);
            }
            case 2: {
                RelationManager pathHolderHolder = this.novoline.getRelationManager();
                if (stringArray[0].equalsIgnoreCase("add")) {
                    return this.filterByPrefix(NetHandlerPlayClient.playerInfoMap.values().stream().map(NetworkPlayerInfo::getGameProfile).map(GameProfile::getName).filter(string -> {
                        RelationType relationType = pathHolderHolder.getRelation((String)string);
                        boolean bl = true;
                        return relationType != RelationType.TARGET && relationType != RelationType.FRIEND;
                    }), stringArray[1], true);
                }
                if (stringArray[0].equalsIgnoreCase("remove")) {
                    return this.filterByPrefix(pathHolderHolder.getNames(RelationType.TARGET), stringArray[1], true);
                }
                return null;
            }
        }
        return null;
    }

    public void setText6(String string) {
        Checks.notBlank(string, "name");
        boolean bl = false;
        String string2 = string.toLowerCase();
        RelationManager pathHolderHolder = this.novoline.getRelationManager();
        if (pathHolderHolder.getRelation(string2) != RelationType.TARGET) {
            this.notifyError(string + " is not target!");
            return;
        }
        boolean bl2 = pathHolderHolder.checkText(string2);
        if (bl2) {
            this.notifyInfo("Removed " + string + " from targets!");
            try {
                pathHolderHolder.getFile().save();
            }
            catch (IOException iOException) {
                this.notifyError("Can't save to file");
                pathHolderHolder.getLogger().warn("An error occurred while saving targets list", (Throwable)iOException);
            }
        } else {
            this.notifyError("Cannot remove " + string + " from targets!");
        }
    }

    public TargetsCommand(@NonNull Novoline listHolder8Holder, String text3, List<String> list) {
        super(listHolder8Holder, text3, list);
    }

    public static class SwitchMap1 {
        public static final int[] $SwitchMap$wtf$novoline$enums$RelationType = new int[RelationType.values().length];

        static {
            try {
                SwitchMap1.$SwitchMap$wtf$novoline$enums$RelationType[RelationType.FRIEND.ordinal()] = 1;
            }
            catch (NoSuchFieldError noSuchFieldError) {
                // empty catch block
            }
            try {
                SwitchMap1.$SwitchMap$wtf$novoline$enums$RelationType[RelationType.TARGET.ordinal()] = 2;
            }
            catch (NoSuchFieldError noSuchFieldError) {
                // empty catch block
            }
        }
    }
}

