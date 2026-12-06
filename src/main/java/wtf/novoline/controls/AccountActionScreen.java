package wtf.novoline.controls;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

public class AccountActionScreen extends GuiScreen {
   private GuiScreen hostScreen;

   @Override
   public void initGui() {
      super.initGui();
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height - 25, 200, 20, "Back"));
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      GL11.glPushMatrix();
      GL11.glScaled(2.0, 2.0, 2.0);
      String string = EnumChatFormatting.BOLD + "Credits";
      this.drawString(this.fontRendererObj, string, (this.width - this.fontRendererObj.calculateNumber(string) * 2) / 4, 5, -1);
      GL11.glPopMatrix();
      int n3 = (5 + this.fontRendererObj.FONT_HEIGHT) * 2 + 2;
      String string2 = EnumChatFormatting.GRAY + "" + EnumChatFormatting.BOLD + "ViaVersion Team";
      String string3 = EnumChatFormatting.GRAY + "" + EnumChatFormatting.BOLD + "FlorianMichael";
      String string4 = EnumChatFormatting.GRAY + "" + EnumChatFormatting.BOLD + "LaVache-FR";
      String string5 = EnumChatFormatting.GRAY + "" + EnumChatFormatting.BOLD + "Hiderichan / Foreheadchan";
      String string6 = EnumChatFormatting.GRAY + "" + EnumChatFormatting.BOLD + "Contact Info";
      this.drawString(this.fontRendererObj, string2, (this.width - this.fontRendererObj.calculateNumber(string2)) / 2, n3, -1);
      this.drawString(
         this.fontRendererObj, "ViaVersion", (this.width - this.fontRendererObj.calculateNumber("ViaVersion")) / 2, n3 + this.fontRendererObj.FONT_HEIGHT, -1
      );
      this.drawString(
         this.fontRendererObj,
         "ViaBackwards",
         (this.width - this.fontRendererObj.calculateNumber("ViaBackwards")) / 2,
         n3 + this.fontRendererObj.FONT_HEIGHT * 2,
         -1
      );
      this.drawString(
         this.fontRendererObj,
         "ViaRewind",
         (this.width - this.fontRendererObj.calculateNumber("ViaRewind")) / 2,
         n3 + this.fontRendererObj.FONT_HEIGHT * 3,
         -1
      );
      this.drawString(
         this.fontRendererObj, string3, (this.width - this.fontRendererObj.calculateNumber(string3)) / 2, n3 + this.fontRendererObj.FONT_HEIGHT * 5, -1
      );
      this.drawString(
         this.fontRendererObj, "ViaForge", (this.width - this.fontRendererObj.calculateNumber("ViaForge")) / 2, n3 + this.fontRendererObj.FONT_HEIGHT * 6, -1
      );
      this.drawString(
         this.fontRendererObj, string4, (this.width - this.fontRendererObj.calculateNumber(string4)) / 2, n3 + this.fontRendererObj.FONT_HEIGHT * 8, -1
      );
      this.drawString(
         this.fontRendererObj,
         "Original ViaMCP",
         (this.width - this.fontRendererObj.calculateNumber("Original ViaMCP")) / 2,
         n3 + this.fontRendererObj.FONT_HEIGHT * 9,
         -1
      );
      this.drawString(
         this.fontRendererObj, string5, (this.width - this.fontRendererObj.calculateNumber(string5)) / 2, n3 + this.fontRendererObj.FONT_HEIGHT * 11, -1
      );
      this.drawString(
         this.fontRendererObj,
         "ViaMCP Reborn",
         (this.width - this.fontRendererObj.calculateNumber("ViaMCP Reborn")) / 2,
         n3 + this.fontRendererObj.FONT_HEIGHT * 12,
         -1
      );
      this.drawString(
         this.fontRendererObj, string6, (this.width - this.fontRendererObj.calculateNumber(string6)) / 2, n3 + this.fontRendererObj.FONT_HEIGHT * 14, -1
      );
      this.drawString(
         this.fontRendererObj,
         "Discord: Hideri#9003",
         (this.width - this.fontRendererObj.calculateNumber("Discord: Hideri#9003")) / 2,
         n3 + this.fontRendererObj.FONT_HEIGHT * 15,
         -1
      );
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      this.drawString(
         this.fontRendererObj,
         EnumChatFormatting.GRAY + "(https://github.com/ViaVersion/ViaVersion)",
         this.width + this.fontRendererObj.calculateNumber("ViaVersion "),
         (n3 + this.fontRendererObj.FONT_HEIGHT) * 2 + this.fontRendererObj.FONT_HEIGHT / 2,
         -1
      );
      this.drawString(
         this.fontRendererObj,
         EnumChatFormatting.GRAY + "(https://github.com/ViaVersion/ViaBackward)",
         this.width + this.fontRendererObj.calculateNumber("ViaBackwards "),
         (n3 + this.fontRendererObj.FONT_HEIGHT * 2) * 2 + this.fontRendererObj.FONT_HEIGHT / 2,
         -1
      );
      this.drawString(
         this.fontRendererObj,
         EnumChatFormatting.GRAY + "(https://github.com/ViaVersion/ViaRewind)",
         this.width + this.fontRendererObj.calculateNumber("ViaRewind "),
         (n3 + this.fontRendererObj.FONT_HEIGHT * 3) * 2 + this.fontRendererObj.FONT_HEIGHT / 2,
         -1
      );
      this.drawString(
         this.fontRendererObj,
         EnumChatFormatting.GRAY + "(https://github.com/FlorianMichael/ViaForge)",
         this.width + this.fontRendererObj.calculateNumber("ViaForge "),
         (n3 + this.fontRendererObj.FONT_HEIGHT * 6) * 2 + this.fontRendererObj.FONT_HEIGHT / 2,
         -1
      );
      this.drawString(
         this.fontRendererObj,
         EnumChatFormatting.GRAY + "(https://github.com/LaVache-FR/ViaMCP)",
         this.width + this.fontRendererObj.calculateNumber("Original ViaMCP "),
         (n3 + this.fontRendererObj.FONT_HEIGHT * 9) * 2 + this.fontRendererObj.FONT_HEIGHT / 2,
         -1
      );
      this.drawString(
         this.fontRendererObj,
         EnumChatFormatting.GRAY + "(https://github.com/Foreheadchann/ViaMCP-Reborn)",
         this.width + this.fontRendererObj.calculateNumber("ViaMCP Reborn "),
         (n3 + this.fontRendererObj.FONT_HEIGHT * 12) * 2 + this.fontRendererObj.FONT_HEIGHT / 2,
         -1
      );
      GL11.glPopMatrix();
      super.drawScreen(n, n2, f);
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
   }

   public AccountActionScreen(GuiScreen hostScreen) {
      this.hostScreen = hostScreen;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == 1) {
         this.mc.displayGuiScreen(this.hostScreen);
      }
   }
}
