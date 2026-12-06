package wtf.novoline.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;
import wtf.novoline.controls.AccountActionScreen;
import wtf.novoline.enums.ViaProtocol;
import wtf.novoline.platform.ViaMCP;

public class ViaSettingsScreen extends GuiScreen {
   private GuiScreen guiScreen;
   public ViaSettingsScreen.GuiSlotChild guiSlotChild;

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      this.guiSlotChild.actionPerformed(guiButton);
      int n = 116;
      if (guiButton.id == 1) {
         this.mc.displayGuiScreen(this.guiScreen);
      }

      if (guiButton.id == 2) {
         this.mc.displayGuiScreen(new AccountActionScreen(this));
      }
   }

   @Override
   public void handleMouseInput() throws IOException {
      this.guiSlotChild.handleMouseInput();
      super.handleMouseInput();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.guiSlotChild.drawScreen(n, n2, f);
      GL11.glPushMatrix();
      GL11.glScaled(2.0, 2.0, 2.0);
      String string = EnumChatFormatting.BOLD + "ViaMCP Reborn";
      this.drawString(this.fontRendererObj, string, (this.width - this.fontRendererObj.calculateNumber(string) * 2) / 4, 5, -1);
      GL11.glPopMatrix();
      String name = ViaProtocol.createProtocolVersion(ViaMCP.getViaMCP().getVersion()).getName();
      String string3 = ViaProtocol.createViaRelease(ViaMCP.getViaMCP().getVersion()).getName();
      String date = ViaProtocol.createViaRelease(ViaMCP.getViaMCP().getVersion()).getDate();
      String string5 = "Version: " + name + " - " + string3;
      String string6 = "Released: " + date;
      int n3 = (5 + this.fontRendererObj.FONT_HEIGHT) * 2 + 2;
      this.drawString(
         this.fontRendererObj,
         EnumChatFormatting.GRAY + "" + EnumChatFormatting.BOLD + "Version Information",
         (this.width - this.fontRendererObj.calculateNumber("Version Information")) / 2,
         n3,
         -1
      );
      this.drawString(this.fontRendererObj, string5, (this.width - this.fontRendererObj.calculateNumber(string5)) / 2, n3 + this.fontRendererObj.FONT_HEIGHT, -1);
      this.drawString(
         this.fontRendererObj, string6, (this.width - this.fontRendererObj.calculateNumber(string6)) / 2, n3 + this.fontRendererObj.FONT_HEIGHT * 2, -1
      );
      super.drawScreen(n, n2, f);
   }

   @Override
   public void initGui() {
      super.initGui();
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height - 25, 200, 20, "Back"));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 180, this.height - 25, 75, 20, "Credits"));
      this.guiSlotChild = new ViaSettingsScreen.GuiSlotChild(this.mc, this.width, this.height, 32, this.height - 32);
   }

   public ViaSettingsScreen(GuiScreen guiScreen) {
      this.guiScreen = guiScreen;
   }

   public class GuiSlotChild extends GuiSlot {
      @Override
      public void drawBackground() {
         ViaSettingsScreen.this.drawDefaultBackground();
      }

      @Override
      public boolean isSelected(int n) {
         return false;
      }

      public GuiSlotChild(Minecraft mc2, int n, int height, int n3, int bottom) {
         super(mc2, n, height, n3 + 30, bottom, 18);
      }

      @Override
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         ViaSettingsScreen.this.drawCenteredString(
            this.mc2.fontRendererObj,
            (
                  ViaMCP.getViaMCP().getVersion() == ViaProtocol.values()[n].getProtocolVersion().getVersion()
                     ? EnumChatFormatting.GREEN.toString() + EnumChatFormatting.BOLD
                     : EnumChatFormatting.GRAY.toString()
               )
               + ViaProtocol.createProtocolVersion(ViaProtocol.values()[n].getProtocolVersion().getVersion()).getName(),
            this.width / 2,
            n3 + 2,
            -1
         );
         GL11.glPushMatrix();
         GL11.glScaled(0.5, 0.5, 0.5);
         ViaSettingsScreen.this.drawCenteredString(
            this.mc2.fontRendererObj,
            "PVN: " + ViaProtocol.createProtocolVersion(ViaProtocol.values()[n].getProtocolVersion().getVersion()).getVersion(),
            this.width,
            (n3 + 2) * 2 + 20,
            -1
         );
         GL11.glPopMatrix();
      }

      @Override
      public int getSize() {
         return ViaProtocol.values().length;
      }

      @Override
      public void elementClicked(int n, boolean flag, int n2, int n3) {
         int version = ViaProtocol.values()[n].getProtocolVersion().getVersion();
         ViaMCP.getViaMCP().setVersion(version);
         ViaMCP.getViaMCP().asyncVersionSlider.setNumber(version);
      }
   }
}
