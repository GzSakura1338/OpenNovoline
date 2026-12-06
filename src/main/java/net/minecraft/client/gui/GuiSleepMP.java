package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.play.client.C0BPacketEntityAction;

public class GuiSleepMP extends GuiChat {
   private void wakeFromSleep() {
      NetHandlerPlayClient netHandlerPlayClient = this.mc.thePlayer.sendQueue;
      netHandlerPlayClient.addToSendQueue(new C0BPacketEntityAction(this.mc.thePlayer, C0BPacketEntityAction.Action.STOP_SLEEPING));
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == 1) {
         this.wakeFromSleep();
      } else {
         super.actionPerformed(guiButton);
      }
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (n == 1) {
         this.wakeFromSleep();
      } else if (n != 28 && n != 156) {
         super.keyTyped(c, n);
      } else {
         String string = this.inputField.getText().trim();
         if (!string.isEmpty()) {
            this.mc.thePlayer.handleChatInput(string);
         }

         this.inputField.setText("");
         this.mc.ingameGUI.getChatGUI().resetScroll();
      }
   }

   @Override
   public void initGui() {
      super.initGui();
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height - 40, I18n.format("multiplayer.stopSleeping")));
   }
}
