package net.minecraft.client.multiplayer;

import wtf.novoline.utils.hypixel.ServerUtils;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.platform.ViaMCP;

public class GuiConnecting extends GuiScreen {
   private static final Logger logger = LogManager.getLogger();
   private static final AtomicInteger CONNECTION_ID = new AtomicInteger(0);
   private static final HashMap<String, Integer> MAP = new HashMap();
   private final GuiScreen previousGuiScreen;
   private boolean cancel;
   private NetworkManager networkManager;

   @Override
   public void updateScreen() {
      if (this.networkManager != null) {
         if (this.networkManager.isChannelOpen()) {
            this.networkManager.processReceivedPackets();
         } else {
            this.networkManager.checkDisconnected();
         }
      }
   }

   private boolean checkText(String string, String string2, int n) {
      try {
         byte[] address = InetAddress.getByName(string).getAddress();
         byte[] bArray = InetAddress.getByName(string2).getAddress();
         if (address.length != bArray.length) {
            return false;
         } else {
            int n2 = n;

            int n3;
            for (n3 = 0; n2 >= 8; n2 -= 8) {
               if (address[n3] != bArray[n3]) {
                  return false;
               }

               n3++;
            }

            int n4 = 65280 >> n2 & 0xFF;
            return (address[n3] & n4) == (bArray[n3] & n4);
         }
      } catch (Throwable throwable) {
         return false;
      }
   }

   public static NetworkManager createNetworkManager(GuiConnecting guiConnecting, NetworkManager networkManager) {
      return guiConnecting.networkManager = networkManager;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      if (this.networkManager == null) {
         this.drawCenteredString(this.fontRendererObj, I18n.format("connect.connecting"), this.width / 2, this.height / 2 - 20, 16777215);
      } else {
         this.drawCenteredString(this.fontRendererObj, I18n.format("connect.authorizing"), this.width / 2, this.height / 2 - 20, 16777215);
      }

      super.drawScreen(n, n2, f);
   }

   public GuiConnecting(GuiScreen previousGuiScreen, @NonNull Minecraft minecraft, @NonNull ServerData serverData) {
      this.mc = minecraft;
      this.previousGuiScreen = previousGuiScreen;
      ServerAddress serverAddress = ServerAddress.fromString(serverData.serverIP);
      minecraft.loadWorld(null);
      minecraft.setServerData(serverData);
      this.connect(serverAddress.getIP(), serverAddress.getPort());
   }

   public static Logger createLogger() {
      return logger;
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
   }

   public static GuiScreen previousGuiScreenOf(GuiConnecting guiConnecting) {
      return guiConnecting.previousGuiScreen;
   }

   public static HashMap createHashMap() {
      return MAP;
   }

   public void connect(final String string, final int n) {
      ViaMCP.getViaMCP().setLastServer(string + ":" + n);
      logger.info("Connecting to {}, {}", string, n);
      (new Thread("Server Connector #" + CONNECTION_ID.incrementAndGet()) {
            public void run() {
               InetAddress inetAddress = null;

               try {
                  if (GuiConnecting.cancelOf(GuiConnecting.this)) {
                     return;
                  }

                  inetAddress = InetAddress.getByName(string);
                  if (string.endsWith("hypixel.net") || string.endsWith("hypixel.net.")) {
                     boolean flag = false;

                     for (Entry entry : (Iterable<Entry>) (GuiConnecting.createHashMap().entrySet())) {
                        String string2 = (String)entry.getKey();
                        int n2 = (Integer)entry.getValue();
                        if (GuiConnecting.checkGuiConnecting(GuiConnecting.this, string, string2, n2)) {
                           flag = true;
                           break;
                        }
                     }

                     if (!flag) {
                        GuiConnecting.createLogger().warn("Connecting to *.hypixel.net, but the IP ({}) is not within any of the hypixel ranges", inetAddress);
                        ServerUtils.setUnknownHypixelIp(true);
                     } else {
                        ServerUtils.setUnknownHypixelIp(false);
                     }
                  }

                  ServerUtils.updateServer(GuiConnecting.mcOf6(GuiConnecting.this).getCurrentServerData());
                  GuiConnecting.createNetworkManager(
                     GuiConnecting.this,
                     NetworkManager.createNetworkManagerAndConnect(
                        inetAddress, n, GuiConnecting.mcOf2(GuiConnecting.this).gameSettings.isUsingNativeTransport()
                     )
                  );
                  GuiConnecting.networkManagerOf(GuiConnecting.this)
                     .setNetHandler(
                        new NetHandlerLoginClient(
                           GuiConnecting.networkManagerOf(GuiConnecting.this),
                           GuiConnecting.mcOf4(GuiConnecting.this),
                           GuiConnecting.previousGuiScreenOf(GuiConnecting.this)
                        )
                     );
                  GuiConnecting.networkManagerOf(GuiConnecting.this).sendPacket(new C00Handshake(47, string, n, EnumConnectionState.LOGIN));
                  GuiConnecting.networkManagerOf(GuiConnecting.this)
                     .sendPacket(new C00PacketLoginStart(GuiConnecting.mcOf5(GuiConnecting.this).getSession().getProfile()));
               } catch (UnknownHostException unknownHostException) {
                  if (GuiConnecting.cancelOf(GuiConnecting.this)) {
                     return;
                  }

                  GuiConnecting.createLogger().error("Couldn't connect to server", unknownHostException);
                  GuiConnecting.mcOf(GuiConnecting.this)
                     .displayGuiScreen(
                        new GuiDisconnected(
                           GuiConnecting.previousGuiScreenOf(GuiConnecting.this),
                           "connect.failed",
                           new ChatComponentTranslation("disconnect.genericReason", "Unknown host")
                        )
                     );
               } catch (Exception exception) {
                  if (GuiConnecting.cancelOf(GuiConnecting.this)) {
                     return;
                  }

                  GuiConnecting.createLogger().error("Couldn't connect to server", exception);
                  String string3 = exception.toString();
                  if (inetAddress != null) {
                     String string4 = inetAddress.toString() + ":" + n;
                     string3 = string3.replaceAll(string4, "");
                  }

                  GuiConnecting.mcOf3(GuiConnecting.this)
                     .displayGuiScreen(
                        new GuiDisconnected(
                           GuiConnecting.previousGuiScreenOf(GuiConnecting.this), "connect.failed", new ChatComponentTranslation("disconnect.genericReason", string3)
                        )
                     );
               }
            }
         })
         .start();
   }

   public static Minecraft mcOf(GuiConnecting guiConnecting) {
      return guiConnecting.mc;
   }

   public static Minecraft mcOf2(GuiConnecting guiConnecting) {
      return guiConnecting.mc;
   }

   public static Minecraft mcOf3(GuiConnecting guiConnecting) {
      return guiConnecting.mc;
   }

   static {
      MAP.put("209.222.114.0", 23);
      MAP.put("173.245.48.0", 20);
      MAP.put("103.21.244.0", 22);
      MAP.put("103.22.200.0", 22);
      MAP.put("103.31.4.0", 22);
      MAP.put("141.101.64.0", 18);
      MAP.put("108.162.192.0", 20);
      MAP.put("190.93.240.0", 20);
      MAP.put("188.114.96.0", 20);
      MAP.put("197.234.240.0", 22);
      MAP.put("198.41.128.0", 17);
      MAP.put("162.158.0.0", 15);
      MAP.put("104.16.0.0", 12);
      MAP.put("172.64.0.0", 13);
      MAP.put("131.0.72.0", 22);
   }

   public static NetworkManager networkManagerOf(GuiConnecting guiConnecting) {
      return guiConnecting.networkManager;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == 0) {
         this.cancel = true;
         if (this.networkManager != null) {
            this.networkManager.closeChannel(new ChatComponentText("Aborted"));
         }

         this.mc.displayGuiScreen(this.previousGuiScreen);
      }
   }

   @Override
   public void initGui() {
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 2, I18n.format("gui.cancel")));
      super.initGui();
   }

   public static boolean cancelOf(GuiConnecting guiConnecting) {
      return guiConnecting.cancel;
   }

   public static Minecraft mcOf4(GuiConnecting guiConnecting) {
      return guiConnecting.mc;
   }

   public GuiConnecting(GuiScreen previousGuiScreen, @NonNull Minecraft minecraft, String string, int n) {
      this.mc = minecraft;
      this.previousGuiScreen = previousGuiScreen;
      minecraft.loadWorld(null);
      this.connect(string, n);
   }

   public static Minecraft mcOf5(GuiConnecting guiConnecting) {
      return guiConnecting.mc;
   }

   public static boolean checkGuiConnecting(GuiConnecting guiConnecting, String string, String string2, int n) {
      return guiConnecting.checkText(string, string2, n);
   }

   public static Minecraft mcOf6(GuiConnecting guiConnecting) {
      return guiConnecting.mc;
   }
}
