/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.network;

import wtf.novoline.utils.ServerPinger;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.status.INetHandlerStatusClient;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.network.status.server.S01PacketPong;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.Sys;
import wtf.novoline.util.Helper1;

public class OldServerPinger2$INetHandlerStatusClientImpl
implements INetHandlerStatusClient {
    public final /* synthetic */ ServerPinger this$0;
    public final /* synthetic */ String val$p_pingServer_1_;
    public final /* synthetic */ NetworkManager val$networkmanager;
    public final /* synthetic */ Helper1 val$p_pingServer_2_;
    private boolean flag = false;

    @Override
    public void handleServerInfo(S00PacketServerInfo s00PacketServerInfo) {
        ServerStatusResponse response = s00PacketServerInfo.getResponse();
        if (response.getPlayerCountData() != null) {
            this.val$p_pingServer_2_.text = String.valueOf(response.getPlayerCountData().getOnlinePlayerCount());
            if (ArrayUtils.isNotEmpty(response.getPlayerCountData().getPlayers())) {
                StringBuilder stringBuilder = new StringBuilder();
                for (GameProfile gameProfile : response.getPlayerCountData().getPlayers()) {
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append("\n");
                    }
                    stringBuilder.append(gameProfile.getName());
                }
                if (response.getPlayerCountData().getPlayers().length < response.getPlayerCountData().getOnlinePlayerCount()) {
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append("\n");
                    }
                    stringBuilder.append("... and ").append(response.getPlayerCountData().getOnlinePlayerCount() - response.getPlayerCountData().getPlayers().length).append(" more ...");
                }
                this.val$p_pingServer_2_.text2 = stringBuilder.toString();
            }
        } else {
            this.val$p_pingServer_2_.text2 = "";
        }
        this.val$networkmanager.sendPacket(new C01PacketPing(Sys.getTime() * 1000L / Sys.getTimerResolution()));
        this.flag = true;
    }

    @Override
    public void handlePong(S01PacketPong s01PacketPong) {
        this.val$networkmanager.closeChannel(new ChatComponentText("Finished"));
    }

    public OldServerPinger2$INetHandlerStatusClientImpl(ServerPinger listHolder6, Helper1 helper1, NetworkManager val$networkmanager, String val$p_pingServer_1_) {
        this.this$0 = listHolder6;
        this.val$p_pingServer_2_ = helper1;
        this.val$networkmanager = val$networkmanager;
        this.val$p_pingServer_1_ = val$p_pingServer_1_;
    }

    @Override
    public void onDisconnect(IChatComponent iChatComponent) {
        if (!this.flag) {
            ServerPinger.createLogger().error("Can't ping " + this.val$p_pingServer_1_ + ": " + iChatComponent.getUnformattedText());
        }
    }
}

