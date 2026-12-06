package net.minecraft.client.gui;

import wtf.novoline.utils.render.BackgroundShader;
import wtf.novoline.gui.ViaVersionButton;
import wtf.novoline.Novoline;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.render.StencilUtil;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.LanServerDetector$LanServer;
import net.minecraft.client.network.LanServerDetector$LanServerList;
import net.minecraft.client.network.LanServerDetector$ThreadLanServerFind;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import wtf.novoline.enums.ViaProtocol;

public class GuiMultiplayer extends GuiScreen implements GuiYesNoCallback {
   private static final Logger logger = LogManager.getLogger();
   private long longValue;
   private GuiButton btnDeleteServer;
   private GuiButton btnSelectServer;
   private List<ViaVersionButton> list = new CopyOnWriteArrayList();
   private boolean initialized;
   private final String text = Novoline.getInstance().getDataDirectoryPath() + "shader_properties.novo";
   private final OldServerPinger oldServerPinger = new OldServerPinger();
   private ServerData selectedServer;
   private boolean directConnect;
   private String hoveringText;
   private boolean editingServer;
   private boolean flag;
   private ServerList savedServerList;
   private final GuiScreen parentScreen;
   private LanServerDetector$LanServerList lanServerList;
   private boolean addingServer;
   private BackgroundShader backgroundShader;
   private ServerSelectionList serverListSelector;
   private LanServerDetector$ThreadLanServerFind lanServerDetector;
   private boolean deletingServer;
   private GuiButton btnEditServer;

   public OldServerPinger getOldServerPinger() {
      return this.oldServerPinger;
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      if (this.lanServerList.getWasUpdated()) {
         List lanServers = this.lanServerList.getLanServers();
         this.lanServerList.setWasNotUpdated();
         this.serverListSelector.updateLanServers(lanServers);
      }

      this.oldServerPinger.pingPendingNetworks();
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.serverListSelector.handleMouseInput();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.hoveringText = null;
      this.drawDefaultBackground();
      if (this.flag) {
         GlStateManager.disableCull();
         this.backgroundShader.handleNumber(this.width * 2, this.height * 2, n, n2, (float)(System.currentTimeMillis() - this.longValue) / 1000.0F);
         GL11.glBegin(7);
         GL11.glVertex2f(-1.0F, -1.0F);
         GL11.glVertex2f(-1.0F, 1.0F);
         GL11.glVertex2f(1.0F, 1.0F);
         GL11.glVertex2f(1.0F, -1.0F);
         GL11.glEnd();
         GL20.glUseProgram(0);
         GlStateManager.disableCull();
      }

      StencilUtil.beginWrite(false);
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      this.handleNumber(0, 30, 9999, scaledResolution.getScaledHeight() - 60, -1);
      StencilUtil.beginRead(true);
      this.serverListSelector.handleNumber(n, n2, f);
      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      this.handleNumber(0, 0, 9999, 30, new Color(0, 0, 0, 100).getRGB());
      this.handleNumber(0, scaledResolution.getScaledHeight() - 60, 9999, scaledResolution.getScaledHeight(), new Color(0, 0, 0, 100).getRGB());
      int n3 = 30;
      ServerUtils.serverListScroll = (int)(ServerUtils.serverListScroll + (ServerUtils.serverListScrollTarget - ServerUtils.serverListScroll) * 0.1);
      ServerUtils.serverListScroll = MathHelper.clamp_int(ServerUtils.serverListScroll, 0, 90 * this.list.size() - scaledResolution.getScaledWidth() + 60);
      StencilUtil.beginWrite(false);
      this.handleNumber(30, 0, scaledResolution.getScaledWidth() - 30, 30, -1);
      StencilUtil.beginRead(true);

      for (ViaVersionButton viaVersionButton : this.list) {
         viaVersionButton.draw(n3 - ServerUtils.serverListScroll, 5, n, n2);
         n3 += 90;
      }

      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      if (n >= 0 && n <= 30 && n2 >= 0 && n2 <= 30) {
         this.handleAmount(12.0, 14.5, true, new Color(255, 255, 255, 255));
      } else {
         this.handleAmount(12.0, 14.5, true, new Color(200, 200, 200, 255));
      }

      if (n >= scaledResolution.getScaledWidth() - 30 && n <= scaledResolution.getScaledWidth() && n2 >= 0 && n2 <= 30) {
         this.handleAmount(scaledResolution.getScaledWidth() - 12, 14.5, false, new Color(255, 255, 255, 255));
      } else {
         this.handleAmount(scaledResolution.getScaledWidth() - 12, 14.5, false, new Color(200, 200, 200, 255));
      }

      super.drawScreen(n, n2, f);
      if (this.hoveringText != null) {
         this.drawHoveringText(Lists.<String>newArrayList(Splitter.on("\n").split(this.hoveringText)), n, n2);
      }
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      int selectedSlotIndex = this.serverListSelector.getSelectedSlotIndex();
      GuiListExtended.IGuiListEntry iGuiListEntry = selectedSlotIndex < 0 ? null : this.serverListSelector.getListEntry(selectedSlotIndex);
      if (n == 211) {
         GuiListExtended.IGuiListEntry iGuiListEntry2 = this.serverListSelector.getSelectedSlotIndex() < 0
            ? null
            : this.serverListSelector.getListEntry(this.serverListSelector.getSelectedSlotIndex());
         String string = ((ServerListEntryNormal)iGuiListEntry2).getServerData().serverName;
         if (string != null) {
            this.deletingServer = true;
            String string2 = I18n.format("selectServer.deleteQuestion");
            String string3 = "'" + string + "' " + I18n.format("selectServer.deleteWarning");
            String string4 = I18n.format("selectServer.deleteButton");
            String string5 = I18n.format("gui.cancel");
            GuiYesNo guiYesNo = new GuiYesNo(this, string2, string3, string4, string5, this.serverListSelector.getSelectedSlotIndex());
            this.mc.displayGuiScreen(guiYesNo);
         }
      } else if (n == 63) {
         this.refreshServerList();
      } else if (selectedSlotIndex >= 0) {
         if (n == 200) {
            if (GuiScreen.isShiftKeyDown()) {
               if (selectedSlotIndex > 0 && iGuiListEntry instanceof ServerListEntryNormal) {
                  this.savedServerList.swapServers(selectedSlotIndex, selectedSlotIndex - 1);
                  this.selectServer(this.serverListSelector.getSelectedSlotIndex() - 1);
                  this.serverListSelector.scrollBy(-this.serverListSelector.getSlotHeight());
                  this.serverListSelector.updateServerList(this.savedServerList);
               }
            } else if (selectedSlotIndex > 0) {
               this.selectServer(this.serverListSelector.getSelectedSlotIndex() - 1);
               this.serverListSelector.scrollBy(-this.serverListSelector.getSlotHeight());
               if (this.serverListSelector.getListEntry(this.serverListSelector.getSelectedSlotIndex()) instanceof ServerListEntryLanScan) {
                  if (this.serverListSelector.getSelectedSlotIndex() > 0) {
                     this.selectServer(this.serverListSelector.getSize() - 1);
                     this.serverListSelector.scrollBy(-this.serverListSelector.getSlotHeight());
                  } else {
                     this.selectServer(-1);
                  }
               }
            } else {
               this.selectServer(-1);
            }
         } else if (n == 208) {
            if (GuiScreen.isShiftKeyDown()) {
               if (selectedSlotIndex < this.savedServerList.countServers() - 1) {
                  this.savedServerList.swapServers(selectedSlotIndex, selectedSlotIndex + 1);
                  this.selectServer(selectedSlotIndex + 1);
                  this.serverListSelector.scrollBy(this.serverListSelector.getSlotHeight());
                  this.serverListSelector.updateServerList(this.savedServerList);
               }
            } else if (selectedSlotIndex < this.serverListSelector.getSize()) {
               this.selectServer(this.serverListSelector.getSelectedSlotIndex() + 1);
               this.serverListSelector.scrollBy(this.serverListSelector.getSlotHeight());
               if (this.serverListSelector.getListEntry(this.serverListSelector.getSelectedSlotIndex()) instanceof ServerListEntryLanScan) {
                  if (this.serverListSelector.getSelectedSlotIndex() < this.serverListSelector.getSize() - 1) {
                     this.selectServer(this.serverListSelector.getSize() + 1);
                     this.serverListSelector.scrollBy(this.serverListSelector.getSlotHeight());
                  } else {
                     this.selectServer(-1);
                  }
               }
            } else {
               this.selectServer(-1);
            }
         } else if (n != 28 && n != 156) {
            super.keyTyped(c, n);
         } else {
            this.actionPerformed((GuiButton)this.buttonList.get(2));
         }
      } else {
         super.keyTyped(c, n);
      }
   }

   public ServerList getServerList() {
      return this.savedServerList;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      if (n >= 0 && n <= 30 && n2 >= 0 && n2 <= 30 && n3 == 0) {
         ServerUtils.serverListScrollTarget -= 100;
      }

      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      if (n >= scaledResolution.getScaledWidth() - 30 && n <= scaledResolution.getScaledWidth() && n2 >= 0 && n2 <= 30 && n3 == 0) {
         ServerUtils.serverListScrollTarget += 100;
      }

      ServerUtils.serverListScrollTarget = MathHelper.clamp_int(ServerUtils.serverListScrollTarget, 0, 90 * this.list.size() - scaledResolution.getScaledWidth() + 60);
      if (n >= 30 && n <= scaledResolution.getScaledWidth() - 30) {
         for (ViaVersionButton viaVersionButton : this.list) {
            viaVersionButton.mouseClicked(n, n2);
         }
      }

      super.mouseClicked(n, n2, n3);
      this.serverListSelector.mouseClicked(n, n2, n3);
   }

   private void connectToServer(@NonNull ServerData serverData) {
      this.mc.getNovoline().setServerData(serverData);
      this.mc.displayGuiScreen(new GuiConnecting(this, this.mc, serverData));
   }

   @Override
   public void startClosing() {
      Keyboard.enableRepeatEvents(false);
      if (this.lanServerDetector != null) {
         this.lanServerDetector.interrupt();
         this.lanServerDetector = null;
      }

      this.oldServerPinger.clearPendingNetworks();
   }

   public void moveServerUp(ServerListEntryNormal serverListEntryNormal, int n, boolean flag) {
      int n2 = flag ? 0 : n - 1;
      this.savedServerList.swapServers(n, n2);
      if (this.serverListSelector.getSelectedSlotIndex() == n) {
         this.selectServer(n2);
      }

      this.serverListSelector.updateServerList(this.savedServerList);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         GuiListExtended.IGuiListEntry iGuiListEntry = this.serverListSelector.getSelectedSlotIndex() < 0
            ? null
            : this.serverListSelector.getListEntry(this.serverListSelector.getSelectedSlotIndex());
         if (guiButton.id == 2 && iGuiListEntry instanceof ServerListEntryNormal) {
            String string = ((ServerListEntryNormal)iGuiListEntry).getServerData().serverName;
            if (string != null) {
               this.deletingServer = true;
               String string2 = I18n.format("selectServer.deleteQuestion");
               String string3 = "'" + string + "' " + I18n.format("selectServer.deleteWarning");
               String string4 = I18n.format("selectServer.deleteButton");
               String string5 = I18n.format("gui.cancel");
               GuiYesNo guiYesNo = new GuiYesNo(this, string2, string3, string4, string5, this.serverListSelector.getSelectedSlotIndex());
               this.mc.displayGuiScreen(guiYesNo);
            }
         } else if (guiButton.id == 1) {
            this.connectToSelected();
         } else if (guiButton.id == 4) {
            this.directConnect = true;
            this.mc.displayGuiScreen(new GuiScreenServerList(this, this.selectedServer = new ServerData(I18n.format("selectServer.defaultName"), "", false)));
         } else if (guiButton.id == 3) {
            this.addingServer = true;
            this.mc.displayGuiScreen(new GuiScreenAddServer(this, this.selectedServer = new ServerData(I18n.format("selectServer.defaultName"), "", false)));
         } else if (guiButton.id == 7 && iGuiListEntry instanceof ServerListEntryNormal) {
            this.editingServer = true;
            ServerData serverData = ((ServerListEntryNormal)iGuiListEntry).getServerData();
            this.selectedServer = new ServerData(serverData.serverName, serverData.serverIP, false);
            this.selectedServer.copyFrom(serverData);
            this.mc.displayGuiScreen(new GuiScreenAddServer(this, this.selectedServer));
         } else if (guiButton.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (guiButton.id == 8) {
            ServerData.list.clear();
            this.refreshServerList();
         }
      }
   }

   public GuiMultiplayer(GuiScreen parentScreen) {
      this.longValue = System.currentTimeMillis();
      this.parentScreen = parentScreen;
      if (!Files.exists(Paths.get(this.text), new LinkOption[0])) {
         try {
            FileWriter fileWriter = new FileWriter(this.text);
            fileWriter.append("loginMenu: true \n");
            fileWriter.append("mainMenu: true \n");
            fileWriter.append("altRepository: true \n");
            fileWriter.append("multiplayer: true \n");
            fileWriter.close();
            this.flag = true;
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      } else {
         try {
            Scanner scanner = new Scanner(Paths.get(this.text));

            while (scanner.hasNextLine()) {
               String string = scanner.nextLine();
               if (string.startsWith("multiplayer: ")) {
                  this.flag = Boolean.parseBoolean(string.split("multiplayer: ")[1].replace(" ", ""));
               }
            }
         } catch (IOException ioException2) {
            ioException2.printStackTrace();
         }
      }

      label35: {
         IOException ioException3;
         try {
            if (!this.flag) {
               break label35;
            }

            try {
               this.backgroundShader = new BackgroundShader("/assets/minecraft/shaders/program/novoline_mp.fsh");
               break label35;
            } catch (IOException ioException4) {
               ioException3 = ioException4;
            }
         } catch (IllegalStateException illegalStateException) {
            throw createException(illegalStateException);
         }

         throw new IllegalStateException("Failed to load backgound shader", ioException3);
      }

      this.longValue = System.currentTimeMillis();
   }

   public void createButtons() {
      this.buttonList.add(this.btnEditServer = new GuiButton(7, this.width / 2 - 154, this.height - 28, 70, 20, I18n.format("selectServer.edit")));
      this.buttonList.add(this.btnDeleteServer = new GuiButton(2, this.width / 2 - 74, this.height - 28, 70, 20, I18n.format("selectServer.delete")));
      this.buttonList.add(this.btnSelectServer = new GuiButton(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.format("selectServer.select")));
      this.buttonList.add(new GuiButton(4, this.width / 2 - 50, this.height - 52, 100, 20, I18n.format("selectServer.direct")));
      this.buttonList.add(new GuiButton(3, this.width / 2 + 4 + 50, this.height - 52, 100, 20, I18n.format("selectServer.add")));
      this.buttonList.add(new GuiButton(8, this.width / 2 + 4, this.height - 28, 70, 20, I18n.format("selectServer.refresh")));
      this.buttonList.add(new GuiButton(0, this.width / 2 + 4 + 76, this.height - 28, 75, 20, I18n.format("gui.cancel")));
      this.selectServer(this.serverListSelector.getSelectedSlotIndex());
   }

   private void refreshServerList() {
      this.mc.displayGuiScreen(new GuiMultiplayer(this.parentScreen));
   }

   public void moveServerDown(ServerListEntryNormal serverListEntryNormal, int n, boolean flag) {
      int n2 = flag ? this.savedServerList.countServers() - 1 : n + 1;
      this.savedServerList.swapServers(n, n2);
      if (this.serverListSelector.getSelectedSlotIndex() == n) {
         this.selectServer(n2);
      }

      this.serverListSelector.updateServerList(this.savedServerList);
   }

   @Override
   public void confirmClicked(boolean flag, int n) {
      GuiListExtended.IGuiListEntry iGuiListEntry = this.serverListSelector.getSelectedSlotIndex() < 0
         ? null
         : this.serverListSelector.getListEntry(this.serverListSelector.getSelectedSlotIndex());
      if (this.deletingServer) {
         this.deletingServer = false;
         if (flag && iGuiListEntry instanceof ServerListEntryNormal) {
            this.savedServerList.removeServerData(this.serverListSelector.getSelectedSlotIndex());
            this.savedServerList.saveServerList();
            this.serverListSelector.setSelectedSlotIndex(-1);
            this.serverListSelector.updateServerList(this.savedServerList);
         }

         this.mc.displayGuiScreen(this);
      } else if (this.directConnect) {
         this.directConnect = false;
         if (flag) {
            this.connectToServer(this.selectedServer);
         } else {
            this.mc.displayGuiScreen(this);
         }
      } else if (this.addingServer) {
         this.addingServer = false;
         if (flag) {
            this.savedServerList.addServerData(this.selectedServer);
            this.savedServerList.saveServerList();
            this.serverListSelector.setSelectedSlotIndex(-1);
            this.serverListSelector.updateServerList(this.savedServerList);
         }

         this.mc.displayGuiScreen(this);
      } else if (this.editingServer) {
         this.editingServer = false;
         if (flag && iGuiListEntry instanceof ServerListEntryNormal) {
            ServerData serverData = ((ServerListEntryNormal)iGuiListEntry).getServerData();
            serverData.serverName = this.selectedServer.serverName;
            serverData.serverIP = this.selectedServer.serverIP;
            serverData.copyFrom(this.selectedServer);
            this.savedServerList.saveServerList();
            this.serverListSelector.updateServerList(this.savedServerList);
         }

         this.mc.displayGuiScreen(this);
      }
   }

   public boolean canMoveServerDown(ServerListEntryNormal serverListEntryNormal, int n) {
      return n < this.savedServerList.countServers() - 1;
   }

   private static <T extends Exception> T createException(T t) {
      return t;
   }

   public void setHoveringText(String string) {
      this.hoveringText = string;
   }

   public void handleAmount(double d, double d2, boolean flag, Color color) {
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glLineWidth(3.0F);
      RenderUtils.glColor(color);
      GL11.glBegin(3);
      if (flag) {
         GL11.glVertex2d(d + 5.0, d2 + 5.0);
         GL11.glVertex2d(d, d2);
         GL11.glVertex2d(d + 5.0, d2 - 5.0);
      } else {
         GL11.glVertex2d(d - 5.0, d2 + 5.0);
         GL11.glVertex2d(d, d2);
         GL11.glVertex2d(d - 5.0, d2 - 5.0);
      }

      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void connectToSelected() {
      GuiListExtended.IGuiListEntry iGuiListEntry = this.serverListSelector.getSelectedSlotIndex() < 0
         ? null
         : this.serverListSelector.getListEntry(this.serverListSelector.getSelectedSlotIndex());
      if (iGuiListEntry instanceof ServerListEntryNormal) {
         this.connectToServer(((ServerListEntryNormal)iGuiListEntry).getServerData());
      } else if (iGuiListEntry instanceof ServerListEntryLanDetected) {
         LanServerDetector$LanServer lanServer = ((ServerListEntryLanDetected)iGuiListEntry).getLanServer();
         this.connectToServer(new ServerData(lanServer.getServerMotd(), lanServer.getServerIpPort(), true));
      }
   }

   public boolean canMoveServerUp(ServerListEntryNormal serverListEntryNormal, int n) {
      return n > 0;
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      super.mouseReleased(n, n2, n3);
      this.serverListSelector.mouseReleased(n, n2, n3);
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      if (!this.initialized) {
         this.initialized = true;
         this.savedServerList = new ServerList(this.mc);
         this.savedServerList.loadServerList();
         this.lanServerList = new LanServerDetector$LanServerList();

         try {
            this.lanServerDetector = new LanServerDetector$ThreadLanServerFind(this.lanServerList);
            this.lanServerDetector.start();
         } catch (Exception exception) {
            logger.warn("Unable to start LAN server detection: " + exception.getMessage());
         }

         this.serverListSelector = new ServerSelectionList(this, this.mc, this.width, this.height, 32, this.height - 64, 36);
         this.serverListSelector.updateServerList(this.savedServerList);
      } else {
         this.serverListSelector.setDimensions(this.width, this.height, 32, this.height - 64);
      }

      ServerData.list.clear();
      this.createButtons();
      this.list.clear();

      for (ViaProtocol viaProtocol : ViaProtocol.values()) {
         this.list.add(new ViaVersionButton(viaProtocol.getProtocolVersion().getVersion()));
      }

      Collections.reverse(this.list);
   }

   public void selectServer(int n) {
      this.serverListSelector.setSelectedSlotIndex(n);
      GuiListExtended.IGuiListEntry iGuiListEntry = n < 0 ? null : this.serverListSelector.getListEntry(n);
      this.btnSelectServer.enabled = false;
      this.btnEditServer.enabled = false;
      this.btnDeleteServer.enabled = false;
      if (iGuiListEntry != null && !(iGuiListEntry instanceof ServerListEntryLanScan)) {
         this.btnSelectServer.enabled = true;
         if (iGuiListEntry instanceof ServerListEntryNormal) {
            this.btnEditServer.enabled = true;
            this.btnDeleteServer.enabled = true;
         }
      }
   }
}
