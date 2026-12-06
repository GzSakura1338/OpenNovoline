/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.command;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventBus;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S30PacketWindowItems;
import wtf.novoline.utils.notification.NotificationType;

public class HypixelRewardClaimer {
    private int intValue;
    private boolean flag;
    private boolean flag2;
    private Timer timer = new Timer();
    private Minecraft minecraft;
    private boolean flag3;
    private boolean flag4 = true;

    @EventTarget
    public void onPacket(PacketEvent baseSub19) {
        S02PacketChat s02PacketChat;
        if (baseSub19.getPacketDirection() == PacketDirection.OUTGOING) {
            if (baseSub19.getPacket() instanceof C03PacketPlayer && this.flag) {
                if (this.timer.hasElapsed(50L)) {
                    this.minecraft.getNetHandler().addToSendQueueUnregistered(new C01PacketChatMessage("/rewards"));
                    this.timer.reset();
                }
                this.flag = false;
            }
        } else if (baseSub19.getPacket() instanceof S2DPacketOpenWindow) {
            S2DPacketOpenWindow s2DPacketOpenWindow = (S2DPacketOpenWindow)baseSub19.getPacket();
            if (s2DPacketOpenWindow.getWindowTitle().getUnformattedText().equals("Hypixel Leveling")) {
                this.flag2 = true;
                this.flag3 = true;
                baseSub19.setCancelled(true);
            }
        } else if (baseSub19.getPacket() instanceof S30PacketWindowItems) {
            S30PacketWindowItems s30PacketWindowItems = (S30PacketWindowItems)baseSub19.getPacket();
            List<ItemStack> list = Arrays.asList(s30PacketWindowItems.getItemStacks());
            String string = "\u00a7aHypixel Level Reward";
            Predicate<ItemStack> predicate = itemStack -> itemStack != null && itemStack.getDisplayName().startsWith(string);
            this.intValue = s30PacketWindowItems.getWindowId();
            if (this.flag2) {
                if (list.stream().anyMatch(predicate)) {
                    for (int i = 0; i < list.size(); ++i) {
                        ItemStack itemStack2 = list.get(i);
                        if (itemStack2 == null || !itemStack2.getDisplayName().startsWith(string)) continue;
                        this.minecraft.playerController.handleNumber(this.intValue, i, 0, 0, this.minecraft.thePlayer);
                        this.flag2 = false;
                        break;
                    }
                } else if (list.get(26) == null) {
                    this.minecraft.getNovoline().getNotificationManager().show("Hypixel", "All rewards were received", 2000, NotificationType.INFO);
                    this.minecraft.getNetHandler().addToSendQueueUnregistered(new C0DPacketCloseWindow(this.intValue));
                    EventBus.unregister(this);
                    this.flag2 = false;
                } else {
                    this.minecraft.playerController.handleNumber(this.intValue, 26, 0, 0, this.minecraft.thePlayer);
                }
            }
        } else if (baseSub19.getPacket() instanceof S02PacketChat && (s02PacketChat = (S02PacketChat)baseSub19.getPacket()).getChatComponent().getFormattedText().startsWith("\u00a7aYou claimed your")) {
            this.minecraft.getNetHandler().addToSendQueueUnregistered(new C0DPacketCloseWindow(this.intValue));
            this.flag3 = false;
            this.flag = true;
        }
    }

    public HypixelRewardClaimer(char c, Minecraft minecraft, int n, int n2) {
        minecraft.getNetHandler().addToSendQueueUnregistered(new C01PacketChatMessage("/rewards"));
        this.minecraft = minecraft;
    }
}

