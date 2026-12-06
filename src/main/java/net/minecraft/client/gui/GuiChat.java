package net.minecraft.client.gui;

import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.event.EventBus;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class GuiChat extends GuiScreen {
   private static final Logger logger = LogManager.getLogger();
   private String defaultInputFieldText;
   private boolean waitingOnAutocomplete;
   private boolean playerNamesFound;
   private List<String> foundPlayerNames;
   private int autocompleteIndex;
   public GuiTextField inputField;
   private int sentHistoryCursor;
   private String historyBuffer = "";

   public GuiChat() {
      this.sentHistoryCursor = -1;
      this.foundPlayerNames = Lists.<String>newArrayList();
      this.defaultInputFieldText = "";
   }

   public void getSentHistory(int n) {
      int n2 = this.sentHistoryCursor + n;
      int n3 = this.mc.ingameGUI.getChatGUI().getSentMessages().size();
      n2 = MathHelper.clamp_int(n2, 0, n3);
      if (n2 != this.sentHistoryCursor) {
         if (n2 == n3) {
            this.sentHistoryCursor = n3;
            this.inputField.setText(this.historyBuffer);
         } else {
            if (this.sentHistoryCursor == n3) {
               this.historyBuffer = this.inputField.getText();
            }

            this.inputField.setText((String)this.mc.ingameGUI.getChatGUI().getSentMessages().get(n2));
            this.sentHistoryCursor = n2;
         }
      }
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      EventBus.post(new GuiScreenEvent(this, n3));
   }

   @Override
   public void updateScreen() {
      this.inputField.updateCursorCounter();
   }

   private void sendAutocompleteRequest(String string, String string2) {
      if (string.length() >= 1) {
         BlockPos blockPos = null;
         if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            blockPos = this.mc.objectMouseOver.getBlockPos();
         }

         this.mc.thePlayer.sendQueue.addToSendQueue(new C14PacketTabComplete(string, blockPos));
         this.waitingOnAutocomplete = true;
      }
   }

   @Override
   public void initGui() {
      EventBus.post(new GuiScreenEvent(this, 1L));
      Keyboard.enableRepeatEvents(true);
      this.sentHistoryCursor = this.mc.ingameGUI.getChatGUI().getSentMessages().size();
      this.inputField = new GuiTextField(0, this.fontRendererObj, 4, this.height - 12, this.width - 4, 12);
      this.inputField.setMaxStringLength(100);
      this.inputField.setEnableBackgroundDrawing(false);
      this.inputField.setFocused(true);
      this.inputField.setText(this.defaultInputFieldText);
      this.inputField.setCanLoseFocus(false);
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      if (n3 == 0) {
         IChatComponent iChatComponent = this.mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());
         if (this.handleComponentClick(iChatComponent)) {
            return;
         }
      }

      this.inputField.mouseClicked(n, n2, n3);
      super.mouseClicked(n, n2, n3);
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         if (eventDWheel > 1) {
            eventDWheel = 1;
         }

         if (eventDWheel < -1) {
            eventDWheel = -1;
         }

         if (!GuiScreen.isShiftKeyDown()) {
            eventDWheel *= 7;
         }

         this.mc.ingameGUI.getChatGUI().scroll(eventDWheel);
      }
   }

   public void autocompletePlayerNames() {
      if (this.playerNamesFound) {
         this.inputField
            .deleteFromCursor(this.inputField.findNthWordFromPos(-1, this.inputField.getCursorPosition(), false) - this.inputField.getCursorPosition());
         if (this.autocompleteIndex >= this.foundPlayerNames.size()) {
            this.autocompleteIndex = 0;
         }
      } else {
         int n = this.inputField.findNthWordFromPos(-1, this.inputField.getCursorPosition(), false);
         this.foundPlayerNames.clear();
         this.autocompleteIndex = 0;
         String string = this.inputField.getText().substring(n).toLowerCase();
         String string2 = this.inputField.getText().substring(0, this.inputField.getCursorPosition());
         this.sendAutocompleteRequest(string2, string);
         if (this.foundPlayerNames.isEmpty()) {
            return;
         }

         this.playerNamesFound = true;
         this.inputField.deleteFromCursor(n - this.inputField.getCursorPosition());
      }

      if (this.foundPlayerNames.size() > 1) {
         StringBuilder stringBuilder = new StringBuilder();

         for (String string3 : this.foundPlayerNames) {
            if (stringBuilder.length() > 0) {
               stringBuilder.append(", ");
            }

            stringBuilder.append(string3);
         }

         this.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(new ChatComponentText(stringBuilder.toString()), 1);
      }

      this.inputField.writeText((String)this.foundPlayerNames.get(this.autocompleteIndex++));
   }

   public GuiChat(String defaultInputFieldText) {
      this.sentHistoryCursor = -1;
      this.foundPlayerNames = Lists.<String>newArrayList();
      this.defaultInputFieldText = "";
      this.defaultInputFieldText = defaultInputFieldText;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.handleNumber(2, this.height - 14, this.width - 2, this.height - 2, Integer.MIN_VALUE);
      this.mc.standardGalacticFontRenderer.drawString("*", -10.0F, 0.0F, 0);
      this.inputField.drawTextBox();
      IChatComponent iChatComponent = this.mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());
      if (iChatComponent != null && iChatComponent.getChatStyle().getChatHoverEvent() != null) {
         this.handleComponentHover(iChatComponent, n, n2);
      }

      super.drawScreen(n, n2, f);
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      this.waitingOnAutocomplete = false;
      if (n == 15) {
         this.autocompletePlayerNames();
      } else {
         this.playerNamesFound = false;
      }

      if (n == 1) {
         this.mc.displayGuiScreen(null);
      } else if (n == 28 || n == 156) {
         String string = this.inputField.getText().trim();
         if (string.length() > 0) {
            this.sendChatMessage(string);
         }

         this.mc.displayGuiScreen(null);
      } else if (n == 200) {
         this.getSentHistory(-1);
      } else if (n == 208) {
         this.getSentHistory(1);
      } else if (n == 201) {
         this.mc.ingameGUI.getChatGUI().scroll(this.mc.ingameGUI.getChatGUI().getLineCount() - 1);
      } else if (n == 209) {
         this.mc.ingameGUI.getChatGUI().scroll(-this.mc.ingameGUI.getChatGUI().getLineCount() + 1);
      } else {
         this.inputField.textboxKeyTyped(c, n);
      }
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onAutocompleteResponse(String[] stringArray) {
      if (this.waitingOnAutocomplete) {
         this.playerNamesFound = false;
         this.foundPlayerNames.clear();

         for (String string : stringArray) {
            if (string.length() > 0) {
               this.foundPlayerNames.add(string);
            }
         }

         String string2 = this.inputField.getText().substring(this.inputField.findNthWordFromPos(-1, this.inputField.getCursorPosition(), false));
         String string3 = StringUtils.getCommonPrefix(stringArray);
         if (string3.length() > 0 && !string2.equalsIgnoreCase(string3)) {
            this.inputField
               .deleteFromCursor(this.inputField.findNthWordFromPos(-1, this.inputField.getCursorPosition(), false) - this.inputField.getCursorPosition());
            this.inputField.writeText(string3);
         } else if (this.foundPlayerNames.size() > 0) {
            this.playerNamesFound = true;
            this.autocompletePlayerNames();
         }
      }
   }

   @Override
   public void startClosing() {
      EventBus.post(new GuiScreenEvent(this, 0L));
      Keyboard.enableRepeatEvents(false);
      this.mc.ingameGUI.getChatGUI().resetScroll();
   }

   @Override
   public void setText(String string, boolean flag) {
      if (flag) {
         this.inputField.setText(string);
      } else {
         this.inputField.writeText(string);
      }
   }
}
