package net.minecraft.client.gui;

import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.HUD;

public class GuiNewChat extends Gui {
   private static final Logger logger = LogManager.getLogger();
   private final List<String> sentMessages = Lists.<String>newArrayList();
   private final List<ChatLine> chatLines = Lists.<ChatLine>newArrayList();
   private final Minecraft mc;
   private boolean isScrolled;
   private int scrollPos;
   private final List<ChatLine> drawnChatLines = Lists.<ChatLine>newArrayList();
   private int intValue;

   public void clearChatMessages() {
      this.drawnChatLines.clear();
      this.chatLines.clear();
      this.sentMessages.clear();
   }

   public void printChatMessage(IChatComponent iChatComponent) {
      this.printChatMessageWithOptionalDeletion(iChatComponent, 0);
   }

   public int getChatWidth() {
      return calculateChatboxWidth(this.mc.gameSettings.chatWidth);
   }

   public static int calculateChatboxHeight(float f) {
      int n = 180;
      int n2 = 20;
      return MathHelper.floor_float(f * (n - n2) + n2);
   }

   public int getChatHeight() {
      return calculateChatboxHeight(this.getChatOpen() ? this.mc.gameSettings.chatHeightFocused : this.mc.gameSettings.chatHeightUnfocused);
   }

   public float getChatScale() {
      return this.mc.gameSettings.chatScale;
   }

   private void setChatLine(IChatComponent iChatComponent, int n, int n2, boolean flag) {
      if (n != 0) {
         this.deleteChatLine(n);
      }

      int n3 = MathHelper.floor_float(this.getChatWidth() / this.getChatScale());
      new ArrayList();
      List list;
      if (this.getHUD().getChatFont().checkText2("Vanilla")) {
         list = GuiUtilRenderComponents.splitText(iChatComponent, n3, this.mc.fontRendererObj, false, false);
      } else {
         list = GuiUtilRenderComponents.createList(iChatComponent, n3, this.getHUD().computeCustomFontRenderer(18), false);
      }

      boolean chatOpen = this.getChatOpen();

      for (IChatComponent iChatComponent2 : (Iterable<IChatComponent>) (list)) {
         if (chatOpen && this.scrollPos > 0) {
            this.isScrolled = true;
            this.scroll(1);
         }

         this.drawnChatLines.add(0, new ChatLine(n2, iChatComponent2, n));
      }

      while (this.drawnChatLines.size() > this.getHUD().getChatSize()) {
         this.drawnChatLines.remove(this.drawnChatLines.size() - 1);
      }

      if (!flag) {
         this.chatLines.add(0, new ChatLine(n2, iChatComponent, n));

         while (this.chatLines.size() > this.getHUD().getChatSize()) {
            this.chatLines.remove(this.chatLines.size() - 1);
         }
      }
   }

   public void addToSentMessages(String string) {
      if (this.sentMessages.isEmpty() || !((String)this.sentMessages.get(this.sentMessages.size() - 1)).equals(string)) {
         this.sentMessages.add(string);
      }
   }

   public boolean getChatOpen() {
      return this.mc.currentScreen instanceof GuiChat;
   }

   public void printChatMessageWithOptionalDeletion(IChatComponent iChatComponent, int n) {
      this.setChatLine(iChatComponent, n, this.mc.ingameGUI.getUpdateCounter(), false);
      logger.info("[CHAT] " + iChatComponent.getUnformattedText());
   }

   public GuiNewChat(Minecraft mc) {
      this.mc = mc;
   }

   public void resetScroll() {
      this.scrollPos = 0;
      this.isScrolled = false;
   }

   public List<String> getSentMessages() {
      return this.sentMessages;
   }

   public void drawChat(int n) {
      if (this.mc.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN) {
         ScaledResolution scaledResolution = new ScaledResolution(this.mc);
         int lineCount = this.getLineCount();
         boolean flag = false;
         int n3 = 0;
         int n4 = this.drawnChatLines.size();
         float f = this.mc.gameSettings.chatOpacity * 0.9F + 0.1F;
         if (n4 > 0) {
            if (this.getChatOpen()) {
               flag = true;
            }

            if (this.intValue > 0) {
               float f2 = this.mc.gameSettings.guiScale == 3 ? 1.5F : 1.0F;
               double d = scaledResolution.getScaledHeight() - 27 - this.intValue * 9 - this.getHUD().getChatHeight().getValue();
               int n5 = this.intValue * 9;
               MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
                  .draw(
                     -10.0,
                     (float)(d * f2),
                     this.getChatWidth() * f2 + 10.0F,
                     n5 * f2,
                     (float)this.getHUD().getRoundness(),
                     this.getHUD().getChatSmoothness(),
                     new Color(0, 0, 0, this.getHUD().getChatAlpha().getValue()),
                     1.0F
                  );
            }

            this.intValue = 0;
            GL11.glPushMatrix();

            for (int i = 0; i + this.scrollPos < this.drawnChatLines.size() && i < lineCount; i++) {
               ChatLine chatLine = (ChatLine)this.drawnChatLines.get(i + this.scrollPos);
               if (chatLine != null) {
                  int n6 = n - chatLine.getUpdatedCounter();
                  if (n6 < 200 || flag) {
                     double d2 = n6 / 200.0;
                     d2 = 1.0 - d2;
                     d2 *= 10.0;
                     d2 = MathHelper.clamp_double(d2, 0.0, 1.0);
                     d2 *= d2;
                     int n7 = (int)(255.0 * d2);
                     if (flag) {
                        n7 = 255;
                     }

                     n7 = (int)(n7 * f);
                     n3++;
                     if (n7 > 3) {
                        int n8 = 0;
                        double d3 = scaledResolution.getScaledHeight() - 27 - i * 9 - this.getHUD().getChatHeight().getValue();
                        String formattedText = chatLine.getChatComponent().getFormattedText();
                        GlStateManager.enableBlend();
                        if (this.getHUD().getChatFont().checkText2("Vanilla")) {
                           this.mc.fontRendererObj.drawStringWithShadow(formattedText, n8 + 1.0F, (float)(d3 - 8.0), 16777215 + (n7 << 24));
                        } else {
                           this.getHUD().drawStringWithShadow(18, formattedText, n8 + 1, d3 - 8.0, 16777215 + (n7 << 24));
                        }

                        GlStateManager.disableAlpha();
                        GlStateManager.disableBlend();
                        this.intValue++;
                     }
                  }
               }
            }

            if (flag) {
               int n9 = this.getHUD().getChatFont().checkText2("Vanilla") ? this.mc.fontRendererObj.FONT_HEIGHT : this.getHUD().getFontHeight(18);
               GL11.glTranslatef(-3.0F, 0.0F, 0.0F);
               int n10 = n4 * n9 + n4;
               int n11 = n3 * n9 + n3;
               int n12 = this.scrollPos * n11 / n4;
               int n13 = n11 * n11 / n10;
               if (n10 != n11) {
                  int n14 = n12 > 0 ? 170 : 96;
                  int n15 = this.isScrolled ? 13382451 : 3355562;
                  this.handleNumber(0, -n12, 2, -n12 - n13, n15 + (n14 << 24));
                  this.handleNumber(2, -n12, 1, -n12 - n13, 13421772 + (n14 << 24));
               }
            }

            GL11.glPopMatrix();
         }
      }
   }

   public IChatComponent getChatComponent(int n, int n2) {
      if (this.getChatOpen()) {
         ScaledResolution scaledResolution = new ScaledResolution(this.mc);
         int scaleFactor = scaledResolution.getScaleFactor();
         float chatScale = this.getChatScale();
         int n4 = n / scaleFactor - 3;
         int n5 = n2 / scaleFactor - (this.getHUD().getChatFont().checkText2("Vanilla") ? 27 : 40) - this.getHUD().getChatHeight().getValue();
         n4 = MathHelper.floor_float(n4 / chatScale);
         n5 = MathHelper.floor_float(n5 / chatScale);
         if (n4 >= 0 && n5 >= 0) {
            int n6 = Math.min(this.getLineCount(), this.drawnChatLines.size());
            int n7 = this.getHUD().getChatFont().checkText2("Vanilla") ? this.mc.fontRendererObj.FONT_HEIGHT : this.getHUD().getFontHeight(18);
            if (n4 <= MathHelper.floor_float(this.getChatWidth() / this.getChatScale()) && n5 < n7 * n6 + n6) {
               int n8 = n5 / n7 + this.scrollPos;
               if (n8 >= 0 && n8 < this.drawnChatLines.size()) {
                  ChatLine chatLine = (ChatLine)this.drawnChatLines.get(n8);
                  int n9 = 0;

                  for (IChatComponent iChatComponent : chatLine.getChatComponent()) {
                     if (iChatComponent instanceof ChatComponentText) {
                        if (this.getHUD().getChatFont().checkText2("Vanilla")) {
                           n9 += this.mc
                              .fontRendererObj
                              .calculateNumber(GuiUtilRenderComponents.removeFormattingIfDisabled(((ChatComponentText)iChatComponent).getText2(), false));
                        } else {
                           n9 += this.getHUD()
                              .computeCustomFontRenderer(18)
                              .getStringWidth(GuiUtilRenderComponents.removeFormattingIfDisabled(((ChatComponentText)iChatComponent).getText2(), false));
                        }

                        if (n9 > n4) {
                           return iChatComponent;
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public int getLineCount() {
      return this.getChatHeight() / 9;
   }

   public void deleteChatLine(int n) {
      Iterator iterator = this.drawnChatLines.iterator();

      while (iterator.hasNext()) {
         ChatLine chatLine = (ChatLine)iterator.next();
         if (chatLine.getChatLineID() == n) {
            iterator.remove();
         }
      }

      iterator = this.chatLines.iterator();

      while (iterator.hasNext()) {
         ChatLine chatLine2 = (ChatLine)iterator.next();
         if (chatLine2.getChatLineID() == n) {
            iterator.remove();
            break;
         }
      }
   }

   public static int calculateChatboxWidth(float f) {
      int n = 320;
      int n2 = 40;
      return MathHelper.floor_float(f * (n - n2) + n2);
   }

   public void refreshChat() {
      this.drawnChatLines.clear();
      this.resetScroll();

      for (int i = this.chatLines.size() - 1; i >= 0; i--) {
         ChatLine chatLine = (ChatLine)this.chatLines.get(i);
         this.setChatLine(chatLine.getChatComponent(), chatLine.getChatLineID(), chatLine.getUpdatedCounter(), true);
      }
   }

   public void scroll(int n) {
      this.scrollPos += n;
      int n2 = this.drawnChatLines.size();
      if (this.scrollPos > n2 - this.getLineCount()) {
         this.scrollPos = n2 - this.getLineCount();
      }

      if (this.scrollPos <= 0) {
         this.scrollPos = 0;
         this.isScrolled = false;
      }
   }

   public HUD getHUD() {
      return Novoline.getInstance().isNotInitialized() ? null : Modules.HUD.getModule();
   }
}
