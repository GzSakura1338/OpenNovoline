/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.realms;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.util.ChatComponentTranslation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wtf.novoline.utils.MinecraftUtils;

public class RealmsConnect {
    private static final Logger logger = LogManager.getLogger();
    private volatile boolean flag = false;
    private NetworkManager networkManager;
    private final RealmsScreen commandSuggestions;

    public void update() {
        this.flag = true;
    }

    public void run() {
        if (this.networkManager != null) {
            if (this.networkManager.isChannelOpen()) {
                this.networkManager.processReceivedPackets();
            } else {
                this.networkManager.checkDisconnected();
            }
        }
    }

    public static boolean flagOf(RealmsConnect realmsConnect) {
        return realmsConnect.flag;
    }

    public static NetworkManager createNetworkManager(RealmsConnect realmsConnect, NetworkManager networkManager) {
        realmsConnect.networkManager = networkManager;
        return realmsConnect.networkManager;
    }

    public static Logger createLogger() {
        return logger;
    }

    public RealmsConnect(RealmsScreen guiScreenRealmsProxyHolder) {
        this.commandSuggestions = guiScreenRealmsProxyHolder;
    }

    public void handleText(String string, int n) {
        MinecraftUtils.handleState(true);
        new ThreadChild("Realms-connect-task", string, n).start();
    }

    public static NetworkManager networkManagerOf(RealmsConnect realmsConnect) {
        return realmsConnect.networkManager;
    }

    public static RealmsScreen commandSuggestionsOf(RealmsConnect realmsConnect) {
        return realmsConnect.commandSuggestions;
    }

    public class ThreadChild
    extends Thread {
        public final /* synthetic */ String val$text;
        public final /* synthetic */ int val$intValue;

        @Override
        public void run() {
            InetAddress inetAddress = null;
            try {
                inetAddress = InetAddress.getByName(this.val$text);
                if (RealmsConnect.flagOf(RealmsConnect.this)) {
                    return;
                }
                RealmsConnect.createNetworkManager(RealmsConnect.this, NetworkManager.createNetworkManagerAndConnect(inetAddress, this.val$intValue, Minecraft.getMinecraft().gameSettings.isUsingNativeTransport()));
                if (RealmsConnect.flagOf(RealmsConnect.this)) {
                    return;
                }
                RealmsConnect.networkManagerOf(RealmsConnect.this).setNetHandler(new NetHandlerLoginClient(RealmsConnect.networkManagerOf(RealmsConnect.this), Minecraft.getMinecraft(), RealmsConnect.commandSuggestionsOf(RealmsConnect.this).getGuiScreenRealmsProxy()));
                if (RealmsConnect.flagOf(RealmsConnect.this)) {
                    return;
                }
                RealmsConnect.networkManagerOf(RealmsConnect.this).sendPacket(new C00Handshake(47, this.val$text, this.val$intValue, EnumConnectionState.LOGIN));
                if (RealmsConnect.flagOf(RealmsConnect.this)) {
                    return;
                }
                RealmsConnect.networkManagerOf(RealmsConnect.this).sendPacket(new C00PacketLoginStart(Minecraft.getMinecraft().getSession().getProfile()));
            }
            catch (UnknownHostException unknownHostException) {
                Minecraft.getMinecraft().getResourcePackRepository().clearResourcePack();
                if (RealmsConnect.flagOf(RealmsConnect.this)) {
                    return;
                }
                RealmsConnect.createLogger().error("Couldn't connect to world", (Throwable)unknownHostException);
                Minecraft.getMinecraft().getResourcePackRepository().clearResourcePack();
                MinecraftUtils.displayScreen(new DisconnectedRealmsScreen(RealmsConnect.commandSuggestionsOf(RealmsConnect.this), "connect.failed", new ChatComponentTranslation("disconnect.genericReason", "Unknown host '" + this.val$text + "'")));
            }
            catch (Exception exception) {
                Minecraft.getMinecraft().getResourcePackRepository().clearResourcePack();
                if (RealmsConnect.flagOf(RealmsConnect.this)) {
                    return;
                }
                RealmsConnect.createLogger().error("Couldn't connect to world", (Throwable)exception);
                String string = exception.toString();
                if (inetAddress != null) {
                    String string2 = inetAddress.toString() + ":" + this.val$intValue;
                    string = string.replaceAll(string2, "");
                }
                MinecraftUtils.displayScreen(new DisconnectedRealmsScreen(RealmsConnect.commandSuggestionsOf(RealmsConnect.this), "connect.failed", new ChatComponentTranslation("disconnect.genericReason", string)));
            }
        }

        public ThreadChild(String arg0, String val$text, int val$intValue) {
            super(arg0);
            this.val$text = val$text;
            this.val$intValue = val$intValue;
        }
    }
}

