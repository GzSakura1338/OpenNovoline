package net.minecraft.realms;

import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IChatComponent;
import wtf.novoline.utils.MinecraftUtils;

public class DisconnectedRealmsScreen extends RealmsScreen {
   private List<String> list;
   private final RealmsScreen commandSuggestions;
   private int intValue13;
   private String text;
   private IChatComponent iChatComponent;

   @Override
   public void noop(RealmsButton realmsButton) {
      if (realmsButton.getInt2() == 0) {
         MinecraftUtils.displayScreen(this.commandSuggestions);
      }
   }

   @Override
   public void handleInt(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.handleText2(this.text, this.getNumber() / 2, this.getNumber2() / 2 - this.intValue13 / 2 - this.getInt() * 2, 11184810);
      int n3 = this.getNumber2() / 2 - this.intValue13 / 2;
      if (this.list != null) {
         for (String string : this.list) {
            this.handleText2(string, this.getNumber() / 2, n3, 16777215);
            n3 += this.getInt();
         }
      }

      super.handleInt(n, n2, f);
   }

   public DisconnectedRealmsScreen(RealmsScreen commandSuggestions, String string, IChatComponent iChatComponent) {
      this.commandSuggestions = commandSuggestions;
      this.text = I18n.format(string);
      this.iChatComponent = iChatComponent;
   }

   @Override
   public void handleChar(char c, int n) {
      if (n == 1) {
         MinecraftUtils.displayScreen(this.commandSuggestions);
      }
   }

   @Override
   public void noop9() {
      MinecraftUtils.handleState(false);
      this.run3();
      this.list = this.getList(this.iChatComponent.getFormattedText(), this.getNumber() - 50);
      this.intValue13 = this.list.size() * this.getInt();
      this.setRealmsButton(
         RealmsScreen.createRealmsButton(
            0, this.getNumber() / 2 - 100, this.getNumber2() / 2 + this.intValue13 / 2 + this.getInt(), I18n.format("gui.back")
         )
      );
   }
}
