package net.minecraft.client.gui;

import com.google.common.base.Charsets;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.net.UnknownHostException;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

public class ServerListEntryNormal implements GuiListExtended.IGuiListEntry {
   private static final Logger logger = LogManager.getLogger();
   private static final ThreadPoolExecutor serverPingerThreads = new ScheduledThreadPoolExecutor(
      5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
   );
   private static final ResourceLocation UNKNOWN_SERVER = new ResourceLocation("textures/misc/unknown_server.png");
   private static final ResourceLocation SERVER_SELECTION_BUTTONS = new ResourceLocation("textures/gui/server_selection.png");
   private final GuiMultiplayer owner;
   private DynamicTexture serverIconTexture;
   private long lastClickTime;
   private final ServerData server;
   private String lastIconBase64;
   private final ResourceLocation serverIcon;
   private final Minecraft mc;

   @Override
   public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
      if (n5 <= 32) {
         if (n5 < 32 && n5 > 16 && this.canJoinServer()) {
            this.owner.selectServer(n);
            this.owner.connectToSelected();
            return true;
         }

         if (n5 < 16 && n6 < 16 && this.owner.canMoveServerUp(this, n)) {
            this.owner.moveServerUp(this, n, GuiScreen.isShiftKeyDown());
            return true;
         }

         if (n5 < 16 && n6 > 16 && this.owner.canMoveServerDown(this, n)) {
            this.owner.moveServerDown(this, n, GuiScreen.isShiftKeyDown());
            return true;
         }
      }

      this.owner.selectServer(n);
      if (Sys.getTime() * 1000L / Sys.getTimerResolution() - this.lastClickTime < 250L) {
         this.owner.connectToSelected();
      }

      this.lastClickTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      return false;
   }

   @Override
   public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      if (!this.server.pinged) {
         this.server.pinged = true;
         this.server.pingToServer = -2L;
         this.server.serverMOTD = "";
         this.server.populationInfo = "";
         serverPingerThreads.submit(() -> {
            try {
               this.owner.getOldServerPinger().ping(this.server);
            } catch (UnknownHostException unknownHostException) {
               this.server.pingToServer = -1L;
               this.server.serverMOTD = EnumChatFormatting.DARK_RED + "Can't resolve hostname";
            } catch (Exception exception) {
               this.server.pingToServer = -1L;
               this.server.serverMOTD = EnumChatFormatting.DARK_RED + "Can't connect to server.";
            }
         });
      }

      boolean flag2 = this.server.version > 47;
      boolean flag3 = this.server.version < 47;
      boolean flag4 = flag2 || flag3;
      this.mc.fontRendererObj.drawString(this.server.serverName, n2 + 32 + 3, n3 + 1, 16777215);
      List list = this.mc.fontRendererObj.listFormattedStringToWidth(this.server.serverMOTD, n4 - 32 - 2);

      for (int i = 0; i < Math.min(list.size(), 2); i++) {
         this.mc.fontRendererObj.drawString((String)list.get(i), n2 + 32 + 3, n3 + 12 + this.mc.fontRendererObj.getHeight() * i, 8421504);
      }

      String string = flag4 ? EnumChatFormatting.DARK_RED + this.server.gameVersion : this.server.populationInfo;
      int n8 = this.mc.fontRendererObj.calculateNumber(string);
      this.mc.fontRendererObj.drawString(string, n2 + n4 - n8 - 15 - 2, n3 + 1, 8421504);
      int n9 = 0;
      String string2 = null;
      int n10;
      String string3;
      if (flag4) {
         n10 = 5;
         string3 = flag2 ? "Client out of date!" : "Server out of date!";
         string2 = this.server.playerList;
      } else if (this.server.pinged && this.server.pingToServer != -2L) {
         if (this.server.pingToServer < 0L) {
            n10 = 5;
         } else if (this.server.pingToServer < 150L) {
            n10 = 0;
         } else if (this.server.pingToServer < 300L) {
            n10 = 1;
         } else if (this.server.pingToServer < 600L) {
            n10 = 2;
         } else if (this.server.pingToServer < 1000L) {
            n10 = 3;
         } else {
            n10 = 4;
         }

         if (this.server.pingToServer < 0L) {
            string3 = "(no connection)";
         } else {
            string3 = this.server.pingToServer + "ms";
            string2 = this.server.playerList;
         }
      } else {
         n9 = 1;
         n10 = (int)(Sys.getTime() * 1000L / Sys.getTimerResolution() / 100L + n * 2 & 7L);
         if (n10 > 4) {
            n10 = 8 - n10;
         }

         string3 = "Pinging...";
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(Gui.icons);
      Gui.drawModalRectWithCustomSizedTexture(n2 + n4 - 15, n3, n9 * 10, 176 + n10 * 8, 10, 8, 256.0F, 256.0F);
      if (this.server.getBase64EncodedIconData() != null && !this.server.getBase64EncodedIconData().equals(this.lastIconBase64)) {
         this.lastIconBase64 = this.server.getBase64EncodedIconData();
         this.prepareServerIcon();
         this.owner.getServerList().saveServerList();
      }

      if (this.serverIconTexture != null) {
         this.drawTextureAt(n2, n3, this.serverIcon);
      } else {
         this.drawTextureAt(n2, n3, UNKNOWN_SERVER);
      }

      int n11 = n6 - n2;
      int n12 = n7 - n3;
      if (n11 >= n4 - 15 && n11 <= n4 - 5 && n12 >= 0 && n12 <= 8) {
         this.owner.setHoveringText(string3);
      } else if (n11 >= n4 - n8 - 15 - 2 && n11 <= n4 - 15 - 2 && n12 >= 0 && n12 <= 8) {
         this.owner.setHoveringText(string2);
      }

      if (this.mc.gameSettings.touchscreen || flag) {
         this.mc.getTextureManager().bindTexture(SERVER_SELECTION_BUTTONS);
         this.mc.ingameGUI.handleNumber(n2, n3, n2 + 32, n3 + 32, -1601138544);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         int n13 = n6 - n2;
         int n14 = n7 - n3;
         if (this.canJoinServer()) {
            if (n13 < 32 && n13 > 16) {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }

         if (this.owner.canMoveServerUp(this, n)) {
            if (n13 < 16 && n14 < 16) {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }

         if (this.owner.canMoveServerDown(this, n)) {
            if (n13 < 16 && n14 > 16) {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }
      }
   }

   public ServerData getServerData() {
      return this.server;
   }

   @Override
   public void setSelected(int n, int n2, int n3) {
   }

   public void drawTextureAt(int n, int n2, ResourceLocation resourceLocation) {
      this.mc.getTextureManager().bindTexture(resourceLocation);
      GlStateManager.enableBlend();
      Gui.drawModalRectWithCustomSizedTexture(n, n2, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
      GlStateManager.disableBlend();
   }

   private void prepareServerIcon() {
      if (this.server.getBase64EncodedIconData() == null) {
         this.mc.getTextureManager().deleteTexture(this.serverIcon);
         this.serverIconTexture = null;
      } else {
         ByteBuf byteBuf = Unpooled.copiedBuffer(this.server.getBase64EncodedIconData(), Charsets.UTF_8);
         ByteBuf byteBuf2 = Base64.decode(byteBuf);

         BufferedImage bufferedImage;
         label63: {
            try {
               bufferedImage = TextureUtil.readBufferedImage(new ByteBufInputStream(byteBuf2));
               Validate.validState(bufferedImage.getWidth() == 64, "Must be 64 pixels wide");
               Validate.validState(bufferedImage.getHeight() == 64, "Must be 64 pixels high");
               break label63;
            } catch (Throwable throwable) {
               logger.error("Invalid icon for server " + this.server.serverName + " (" + this.server.serverIP + ")", throwable);
               this.server.setBase64EncodedIconData(null);
            } finally {
               byteBuf.release();
               byteBuf2.release();
            }

            return;
         }

         if (this.serverIconTexture == null) {
            this.serverIconTexture = new DynamicTexture(bufferedImage.getWidth(), bufferedImage.getHeight());
            this.mc.getTextureManager().loadTexture(this.serverIcon, this.serverIconTexture);
         }

         bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), this.serverIconTexture.getTextureData(), 0, bufferedImage.getWidth());
         this.serverIconTexture.updateDynamicTexture();
      }
   }

   private boolean canJoinServer() {
      return true;
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public ServerListEntryNormal(GuiMultiplayer owner, ServerData serverData) {
      this.owner = owner;
      this.server = serverData;
      this.mc = Minecraft.getMinecraft();
      this.serverIcon = new ResourceLocation("servers/" + serverData.serverIP + "/icon");
      this.serverIconTexture = (DynamicTexture)this.mc.getTextureManager().getTexture(this.serverIcon);
   }
}
