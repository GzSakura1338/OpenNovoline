package net.minecraft.client.gui;

import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.gui.LoginScreen;

import wtf.novoline.event.EventBus;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityList;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import tv.twitch.chat.ChatUserInfo;

public abstract class GuiScreen extends Gui implements GuiYesNoCallback {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Set<String> PROTOCOLS = Sets.<String>newHashSet("http", "https");
   private static final Splitter NEWLINE_SPLITTER = Splitter.on('\n');
   private int touchValue;
   public List<GuiLabel> labelList;
   public int height;
   public GuiButton selectedButton;
   public List<GuiButton> buttonList = Lists.<GuiButton>newArrayList();
   public Minecraft mc;
   private URI clickedLinkURI;
   public int width;
   private int eventButton;
   private long lastMouseEvent;
   public boolean allowUserInput;
   public FontRenderer fontRendererObj;
   public RenderItem itemRender;

   public boolean doesGuiPauseGame() {
      return true;
   }

   public void initGui() {
      EventBus.post(new GuiScreenEvent(this, 1L));
   }

   public void drawBackground(int n) {
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      worldRenderer.pos(0.0, this.height, 0.0).tex(0.0, this.height / 32.0F + n).color(64, 64, 64, 255).endVertex();
      worldRenderer.pos(this.width, this.height, 0.0).tex(this.width / 32.0F, this.height / 32.0F + n).color(64, 64, 64, 255).endVertex();
      worldRenderer.pos(this.width, 0.0, 0.0).tex(this.width / 32.0F, n).color(64, 64, 64, 255).endVertex();
      worldRenderer.pos(0.0, 0.0, 0.0).tex(0.0, n).color(64, 64, 64, 255).endVertex();
      tessellator.draw();
   }

   public void keyTyped(char c, int n) throws IOException {
      if (n == 1) {
         this.mc.displayGuiScreen(null);
         if (this.mc.currentScreen == null) {
            this.mc.setIngameFocus();
         }
      }
   }

   public void startClosing() {
      EventBus.post(new GuiScreenEvent(this, 0L));
   }

   public void drawDefaultBackground() {
      this.drawWorldBackground(0);
   }

   public void handleInput() throws IOException {
      if (Mouse.isCreated()) {
         while (Mouse.next()) {
            this.handleMouseInput();
         }
      }

      if (Keyboard.isCreated()) {
         while (Keyboard.next()) {
            this.handleKeyboardInput();
         }
      }
   }

   public void renderToolTip(ItemStack itemStack, int n, int n2) {
      List list = itemStack.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);

      for (int i = 0; i < list.size(); i++) {
         if (i == 0) {
            list.set(i, itemStack.getRarity().rarityColor + (String)list.get(i));
         } else {
            list.set(i, EnumChatFormatting.GRAY + (String)list.get(i));
         }
      }

      this.drawHoveringText(list, n, n2);
   }

   public void handleMouseInput() throws IOException {
      int n = Mouse.getEventX() * this.width / this.mc.displayWidth;
      int n2 = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
      int eventButton = Mouse.getEventButton();
      if (Mouse.getEventButtonState()) {
         if (this.mc.gameSettings.touchscreen && this.touchValue++ > 0) {
            return;
         }

         this.eventButton = eventButton;
         this.lastMouseEvent = Sys.getTime() * 1000L / Sys.getTimerResolution();
         this.mouseClicked(n, n2, this.eventButton);
      } else if (eventButton != -1) {
         if (this.mc.gameSettings.touchscreen && --this.touchValue > 0) {
            return;
         }

         this.eventButton = -1;
         this.mouseReleased(n, n2, eventButton);
      } else if (this.eventButton != -1 && this.lastMouseEvent > 0L) {
         long l = Sys.getTime() * 1000L / Sys.getTimerResolution() - this.lastMouseEvent;
         this.mouseClickMove(n, n2, this.eventButton, l);
      }
   }

   public void drawScreen(int n, int n2, float f) {
      if (!(this instanceof LoginScreen)) {
         for (GuiButton guiButton : this.buttonList) {
            guiButton.drawButton(this.mc, n, n2);
         }
      }

      for (GuiLabel guiLabel : this.labelList) {
         guiLabel.drawLabel(this.mc, n, n2);
      }

      EventBus.post(new GuiScreenEvent(this, n, n2));
   }

   public void mouseReleased(int n, int n2, int n3) {
      EventBus.post(new GuiScreenEvent(this, n3));
      if (this.selectedButton != null && n3 == 0) {
         this.selectedButton.mouseReleased(n, n2);
         this.selectedButton = null;
      }
   }

   public void handleKeyboardInput() throws IOException {
      char eventCharacter = Keyboard.getEventCharacter();
      int eventKey = Keyboard.getEventKey();
      if (Keyboard.getEventKeyState() || eventKey == 0 && Character.isDefined(eventCharacter)) {
         this.keyTyped(eventCharacter, eventKey);
      }

      this.mc.dispatchKeypresses();
   }

   public static void setClipboardString(String string) {
      if (!StringUtils.isEmpty(string)) {
         try {
            StringSelection stringSelection = new StringSelection(string);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
         } catch (Exception exception) {
         }
      }
   }

   public void updateScreen() {
   }

   public void handleComponentHover(IChatComponent iChatComponent, int n, int n2) {
      if (iChatComponent != null && iChatComponent.getChatStyle().getChatHoverEvent() != null) {
         HoverEvent chatHoverEvent = iChatComponent.getChatStyle().getChatHoverEvent();
         if (chatHoverEvent.getAction() == HoverEvent.Action.SHOW_ITEM) {
            ItemStack itemStack = null;

            try {
               NBTTagCompound nbtTagCompound = JsonToNBT.getTagFromJson(chatHoverEvent.getValue().getUnformattedText());
               if (nbtTagCompound != null) {
                  itemStack = ItemStack.loadItemStackFromNBT(nbtTagCompound);
               }
            } catch (NBTException nbtException) {
            }

            if (itemStack != null) {
               this.renderToolTip(itemStack, n, n2);
            } else {
               this.drawCreativeTabHoveringText(EnumChatFormatting.RED + "Invalid Item!", n, n2);
            }
         } else if (chatHoverEvent.getAction() == HoverEvent.Action.SHOW_ENTITY) {
            if (this.mc.gameSettings.advancedItemTooltips) {
               try {
                  NBTTagCompound nbtTagCompound2 = JsonToNBT.getTagFromJson(chatHoverEvent.getValue().getUnformattedText());
                  if (nbtTagCompound2 != null) {
                     ArrayList arrayList = Lists.newArrayList();
                     NBTTagCompound nbtTagCompound3 = nbtTagCompound2;
                     arrayList.add(nbtTagCompound3.getString("name"));
                     if (nbtTagCompound3.hasKey("type", 8)) {
                        String string = nbtTagCompound3.getString("type");
                        arrayList.add("Type: " + string + " (" + EntityList.getIDFromString(string) + ")");
                     }

                     arrayList.add(nbtTagCompound3.getString("id"));
                     this.drawHoveringText(arrayList, n, n2);
                  } else {
                     this.drawCreativeTabHoveringText(EnumChatFormatting.RED + "Invalid Entity!", n, n2);
                  }
               } catch (NBTException nbtException2) {
                  this.drawCreativeTabHoveringText(EnumChatFormatting.RED + "Invalid Entity!", n, n2);
               }
            }
         } else if (chatHoverEvent.getAction() == HoverEvent.Action.SHOW_TEXT) {
            this.drawHoveringText(NEWLINE_SPLITTER.splitToList(chatHoverEvent.getValue().getFormattedText()), n, n2);
         } else if (chatHoverEvent.getAction() == HoverEvent.Action.SHOW_ACHIEVEMENT) {
            StatBase statBase = StatList.getOneShotStat(chatHoverEvent.getValue().getUnformattedText());
            if (statBase != null) {
               IChatComponent statName = statBase.getStatName();
               ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("stats.tooltip.type." + (statBase.isAchievement() ? "achievement" : "statistic"));
               chatComponentTranslation.getChatStyle().setItalic(true);
               String string2 = statBase instanceof Achievement ? ((Achievement)statBase).getDescription() : null;
               ArrayList arrayList2 = Lists.newArrayList(statName.getFormattedText(), chatComponentTranslation.getFormattedText());
               if (string2 != null) {
                  arrayList2.addAll(this.fontRendererObj.listFormattedStringToWidth(string2, 150));
               }

               this.drawHoveringText(arrayList2, n, n2);
            } else {
               this.drawCreativeTabHoveringText(EnumChatFormatting.RED + "Invalid statistic/achievement!", n, n2);
            }
         }

         GlStateManager.disableLighting();
      }
   }

   public static boolean isShiftKeyDown() {
      return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
   }

   public void setWorldAndResolution(Minecraft minecraft, int n, int n2) {
      this.mc = minecraft;
      this.itemRender = minecraft.getRenderItem();
      this.fontRendererObj = minecraft.fontRendererObj;
      this.width = n;
      this.height = n2;
      this.buttonList.clear();
      this.initGui();
   }

   public void mouseClicked(int n, int n2, int n3) throws IOException {
      EventBus.post(new GuiScreenEvent(this, n, n2, n3));
      if (n3 == 0) {
         for (int i = 0; i < this.buttonList.size(); i++) {
            GuiButton guiButton = (GuiButton)this.buttonList.get(i);
            if (guiButton.mousePressed(this.mc, n, n2)) {
               this.selectedButton = guiButton;
               guiButton.playPressSound(this.mc.getSoundHandler());
               this.actionPerformed(guiButton);
            }
         }
      }
   }

   @Override
   public void confirmClicked(boolean flag, int n) {
      if (n == 31102009) {
         if (flag) {
            this.openWebLink(this.clickedLinkURI);
         }

         this.clickedLinkURI = null;
         this.mc.displayGuiScreen(this);
      }
   }

   public void onGuiClosed() {
   }

   public static boolean isKeyComboCtrlC(int n) {
      return n == 46 && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public void setText(String string, boolean flag) {
   }

   public void mouseClickMove(int n, int n2, int n3, long l) {
   }

   public void drawHoveringText(List<String> list, int n, int n2) {
      if (!list.isEmpty()) {
         GlStateManager.disableRescaleNormal();
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         GlStateManager.disableLighting();
         GlStateManager.disableDepth();
         int n3 = 0;

         for (String string : list) {
            int n4 = this.fontRendererObj.calculateNumber(string);
            if (n4 > n3) {
               n3 = n4;
            }
         }

         int n5 = n + 12;
         int n6 = n2 - 12;
         int n7 = 8;
         if (list.size() > 1) {
            n7 += 2 + (list.size() - 1) * 10;
         }

         if (n5 + n3 > this.width) {
            n5 -= 28 + n3;
         }

         if (n6 + n7 + 6 > this.height) {
            n6 = this.height - n7 - 6;
         }

         Gui.zLevel = 300.0F;
         this.itemRender.zLevel = 300.0F;
         int n8 = -267386864;
         this.drawGradientRect(n5 - 3, n6 - 4, n5 + n3 + 3, n6 - 3, n8, n8);
         this.drawGradientRect(n5 - 3, n6 + n7 + 3, n5 + n3 + 3, n6 + n7 + 4, n8, n8);
         this.drawGradientRect(n5 - 3, n6 - 3, n5 + n3 + 3, n6 + n7 + 3, n8, n8);
         this.drawGradientRect(n5 - 4, n6 - 3, n5 - 3, n6 + n7 + 3, n8, n8);
         this.drawGradientRect(n5 + n3 + 3, n6 - 3, n5 + n3 + 4, n6 + n7 + 3, n8, n8);
         int n9 = 1347420415;
         int n10 = (n9 & 16711422) >> 1 | n9 & 0xFF000000;
         this.drawGradientRect(n5 - 3, n6 - 3 + 1, n5 - 3 + 1, n6 + n7 + 3 - 1, n9, n10);
         this.drawGradientRect(n5 + n3 + 2, n6 - 3 + 1, n5 + n3 + 3, n6 + n7 + 3 - 1, n9, n10);
         this.drawGradientRect(n5 - 3, n6 - 3, n5 + n3 + 3, n6 - 3 + 1, n9, n9);
         this.drawGradientRect(n5 - 3, n6 + n7 + 2, n5 + n3 + 3, n6 + n7 + 3, n10, n10);

         for (int i = 0; i < list.size(); i++) {
            String string2 = (String)list.get(i);
            this.fontRendererObj.drawStringWithShadow(string2, n5, n6, -1);
            if (i == 0) {
               n6 += 2;
            }

            n6 += 10;
         }

         Gui.zLevel = 0.0F;
         this.itemRender.zLevel = 0.0F;
         GlStateManager.enableLighting();
         GlStateManager.enableDepth();
         RenderHelper.enableStandardItemLighting();
         GlStateManager.enableRescaleNormal();
      }
   }

   public static boolean isKeyComboCtrlV(int n) {
      return n == 47 && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public void onResize(Minecraft minecraft, int n, int n2) {
      this.setWorldAndResolution(minecraft, n, n2);
   }

   public static boolean isKeyComboCtrlX(int n) {
      return n == 45 && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public static boolean isKeyComboCtrlA(int n) {
      return n == 30 && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public boolean handleComponentClick(IChatComponent iChatComponent) {
      if (iChatComponent != null) {
         ClickEvent chatClickEvent = iChatComponent.getChatStyle().getChatClickEvent();
         if (isShiftKeyDown()) {
            if (iChatComponent.getChatStyle().getInsertion() != null) {
               this.setText(iChatComponent.getChatStyle().getInsertion(), false);
            }
         } else if (chatClickEvent != null) {
            if (chatClickEvent.getAction() == ClickEvent.Action.OPEN_URL) {
               if (!this.mc.gameSettings.chatLinks) {
                  return false;
               }

               try {
                  URI uri = new URI(chatClickEvent.getValue());
                  String scheme = uri.getScheme();
                  if (scheme == null) {
                     throw new URISyntaxException(chatClickEvent.getValue(), "Missing protocol");
                  }

                  if (!PROTOCOLS.contains(scheme.toLowerCase())) {
                     throw new URISyntaxException(chatClickEvent.getValue(), "Unsupported protocol: " + scheme.toLowerCase());
                  }

                  if (this.mc.gameSettings.chatLinksPrompt) {
                     this.clickedLinkURI = uri;
                     this.mc.displayGuiScreen(new GuiConfirmOpenLink(this, chatClickEvent.getValue(), 31102009));
                  } else {
                     this.openWebLink(uri);
                  }
               } catch (URISyntaxException uriSyntaxException) {
                  LOGGER.error("Can't open url for " + chatClickEvent, uriSyntaxException);
               }
            } else if (chatClickEvent.getAction() == ClickEvent.Action.OPEN_FILE) {
               URI uri2 = new File(chatClickEvent.getValue()).toURI();
               this.openWebLink(uri2);
            } else if (chatClickEvent.getAction() == ClickEvent.Action.SUGGEST_COMMAND) {
               this.setText(chatClickEvent.getValue(), true);
            } else if (chatClickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
               this.sendChatMessage(chatClickEvent.getValue(), false);
            } else if (chatClickEvent.getAction() == ClickEvent.Action.TWITCH_USER_INFO) {
               ChatUserInfo chatUserInfo = this.mc.getIStream().getChatUserInfo(chatClickEvent.getValue());
               if (chatUserInfo != null) {
                  this.mc.displayGuiScreen(new GuiTwitchUserMode(this.mc.getIStream(), chatUserInfo));
               } else {
                  LOGGER.error("Tried to handle twitch user but couldn't find them!");
               }
            } else {
               LOGGER.error("Don't know how to handle " + chatClickEvent);
            }

            return true;
         }
      }

      return false;
   }

   public void sendChatMessage(String string, boolean flag) {
      if (flag) {
         this.mc.ingameGUI.getChatGUI().addToSentMessages(string);
      }

      this.mc.thePlayer.handleChatInput(string);
   }

   public void sendChatMessage(String string) {
      this.sendChatMessage(string, true);
   }

   public static boolean isCtrlKeyDown() {
      return Minecraft.isRunningOnMac ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
   }

   public static boolean isAltKeyDown() {
      return Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
   }

   public void drawWorldBackground(int n) {
      if (this.mc.theWorld != null) {
         this.drawGradientRect(0, 0, this.width, this.height, -1072689136, -804253680);
      } else {
         this.drawBackground(n);
      }
   }

   public void actionPerformed(GuiButton guiButton) throws IOException {
   }

   private void openWebLink(URI uri) {
      try {
         Class clazz = Class.forName("java.awt.Desktop");
         Class[] clazzArray = new Class[0];
         Object object = clazz.getMethod("getDesktop", clazzArray).invoke(null);
         clazzArray = new Class[]{URI.class};
         clazz.getMethod("browse", clazzArray).invoke(object, uri);
      } catch (Throwable throwable) {
         LOGGER.error("Couldn't open link", throwable);
      }
   }

   public static String getClipboardString() {
      try {
         Transferable transferable = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
         if (transferable != null && transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            return (String)transferable.getTransferData(DataFlavor.stringFlavor);
         }
      } catch (Exception exception) {
      }

      return "";
   }

   public void drawCreativeTabHoveringText(String string, int n, int n2) {
      this.drawHoveringText(Collections.singletonList(string), n, n2);
   }

   public GuiScreen() {
      this.labelList = Lists.<GuiLabel>newArrayList();
      this.allowUserInput = true;
   }
}
