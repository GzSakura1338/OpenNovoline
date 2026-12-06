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

public final class FriendsCommand
extends Command {
    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public void execute(char c, long l, String[] stringArray) {
        if (stringArray.length < 1) {
            this.run2();
            return;
        }
        if (stringArray.length == 1) {
            String string = stringArray[0];
            switch (string.toLowerCase()) {
                case "l": 
                case "list": {
                    List<String> list = this.novoline.getRelationManager().getNames(RelationType.FRIEND);
                    ClientMessage baseSub34 = ClientMessage.createClientMessage("Friends list:");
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
                    if (this.novoline.getRelationManager().checkRelationType(RelationType.FRIEND, entry -> true)) {
                        this.notifyInfo("Friend list was cleared");
                        return;
                    }
                    this.notifyInfo("Friend list is empty");
                    return;
                }
                default: {
                    RelationType relationType = this.novoline.getRelationManager().getRelation(string);
                    if (relationType == null || relationType == RelationType.TARGET) {
                        this.setText6(string);
                        return;
                    }
                    if (relationType != RelationType.FRIEND) return;
                    this.setText5(string);
                }
            }
            return;
        }
        try {
            String string = stringArray[0];
            String string3 = stringArray[1];
            switch (string.toLowerCase()) {
                case "add": {
                    this.setText6(string3);
                    return;
                }
                case "remove": 
                case "delete": 
                case "del": 
                case "rem": {
                    this.setText5(string3);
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
        Checks.notBlank(string, "name");
        boolean bl = false;
        String string2 = string.toLowerCase();
        RelationManager pathHolderHolder = this.novoline.getRelationManager();
        if (pathHolderHolder.getRelation(string2) != RelationType.FRIEND) {
            this.notifyError(string + " is not friend!");
            return;
        }
        boolean bl2 = pathHolderHolder.checkText(string2);
        if (bl2) {
            this.notifyInfo("Removed " + string + " from friends!");
            try {
                pathHolderHolder.getFile().save();
            }
            catch (IOException iOException) {
                this.notifyError("Can't save to file");
                pathHolderHolder.getLogger().warn("An error occurred while saving friends list", (Throwable)iOException);
            }
        } else {
            this.notifyError("Cannot remove " + string + " from friends!");
        }
    }

    public FriendsCommand(@NonNull Novoline listHolder8Holder, String text3, String text2, String string) {
        super(listHolder8Holder, text3, text2, string);
    }

    @Override
    public @Nullable List<String> tabComplete(String[] stringArray) {
        switch (stringArray.length) {
            case 1: {
                return this.filterByPrefix(Stream.of("add", "remove", "list"), stringArray[0], true);
            }
            case 2: {
                if (stringArray[0].equalsIgnoreCase("add")) {
                    return this.filterByPrefix(NetHandlerPlayClient.playerInfoMap.values().stream().map(NetworkPlayerInfo::getGameProfile).map(GameProfile::getName).filter(string -> !this.novoline.getRelationManager().checkText2((String)string, RelationType.FRIEND)), stringArray[1], true);
                }
                if (stringArray[0].equalsIgnoreCase("remove")) {
                    return this.filterByPrefix(this.novoline.getRelationManager().getNames(RelationType.FRIEND), stringArray[1], true);
                }
                return null;
            }
        }
        return null;
    }

    private void run2() {
        this.printUsage("Friends help:", ".friend", DetailLine.createDetailLine("add (name)", "adds friend"), DetailLine.createDetailLine("remove (name)", "removes friend"), DetailLine.createDetailLine("list", "shows friends"));
    }

    public void setText6(String string) {
        boolean bl;
        Checks.notBlank(string, "name");
        String string2 = string.toLowerCase();
        RelationManager pathHolderHolder = this.novoline.getRelationManager();
        RelationType relationType = pathHolderHolder.getRelation(string2);
        boolean bl2 = false;
        if (relationType != null) {
            switch (SwitchMap1.$SwitchMap$wtf$novoline$enums$RelationType[relationType.ordinal()]) {
                case 1: {
                    if (pathHolderHolder.checkText3(string2, RelationType.TARGET)) {
                        this.notifyWarning("Removed " + string + " from targets!");
                        break;
                    }
                    this.notifyWarning("Cannot remove " + string + " from targets!");
                    break;
                }
                case 2: {
                    this.notifyError(string + " is friend already!");
                    return;
                }
            }
        }
        if (bl = pathHolderHolder.checkText(string2, RelationType.FRIEND)) {
            this.notifyInfo("Added " + string + " to friends!");
            try {
                pathHolderHolder.getFile().save();
            }
            catch (IOException iOException) {
                this.notifyError("Can't save to file");
                pathHolderHolder.getLogger().warn("An error occurred while saving friends list", (Throwable)iOException);
            }
        } else {
            this.notifyError("Cannot add " + string + " to friends!");
        }
    }

    public static class SwitchMap1 {
        public static final int[] $SwitchMap$wtf$novoline$enums$RelationType = new int[RelationType.values().length];

        static {
            try {
                SwitchMap1.$SwitchMap$wtf$novoline$enums$RelationType[RelationType.TARGET.ordinal()] = 1;
            }
            catch (NoSuchFieldError noSuchFieldError) {
                // empty catch block
            }
            try {
                SwitchMap1.$SwitchMap$wtf$novoline$enums$RelationType[RelationType.FRIEND.ordinal()] = 2;
            }
            catch (NoSuchFieldError noSuchFieldError) {
                // empty catch block
            }
        }
    }
}

