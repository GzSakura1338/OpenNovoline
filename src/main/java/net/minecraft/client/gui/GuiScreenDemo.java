package net.minecraft.client.gui;


import java.io.IOException;
import java.net.URI;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiScreenDemo extends GuiScreen {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation field_146348_f = new ResourceLocation("textures/gui/demo_background.png");

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      int n3 = (this.width - 248) / 2 + 10;
      int n4 = (this.height - 166) / 2 + 8;
      this.fontRendererObj.drawString(I18n.format("demo.help.title"), n3, n4, 2039583);
      n4 += 12;
      GameSettings gameSettings = this.mc.gameSettings;
      this.fontRendererObj
         .drawString(
            I18n.format(
               "demo.help.movementShort",
               GameSettings.getKeyDisplayString(gameSettings.keyBindForward.getKeyCode()),
               GameSettings.getKeyDisplayString(gameSettings.keyBindLeft.getKeyCode()),
               GameSettings.getKeyDisplayString(gameSettings.keyBindBack.getKeyCode()),
               GameSettings.getKeyDisplayString(gameSettings.keyBindRight.getKeyCode())
            ),
            n3,
            n4,
            5197647
         );
      this.fontRendererObj.drawString(I18n.format("demo.help.movementMouse"), n3, n4 + 12, 5197647);
      this.fontRendererObj.drawString(I18n.format("demo.help.jump", GameSettings.getKeyDisplayString(gameSettings.keyBindJump.getKeyCode())), n3, n4 + 24, 5197647);
      this.fontRendererObj
         .drawString(I18n.format("demo.help.inventory", GameSettings.getKeyDisplayString(gameSettings.keyBindInventory.getKeyCode())), n3, n4 + 36, 5197647);
      this.fontRendererObj.drawSplitString(I18n.format("demo.help.fullWrapped"), n3, n4 + 68, 218, 2039583);
      super.drawScreen(n, n2, f);
   }

   @Override
   public void drawDefaultBackground() {
      super.drawDefaultBackground();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(field_146348_f);
      int n = (this.width - 248) / 2;
      int n2 = (this.height - 166) / 2;
      this.drawTexturedModalRect(n, n2, 0, 0, 248, 166);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      switch (guiButton.id) {
         case 1:
            guiButton.enabled = false;

            try {
               Class clazz = Class.forName("java.awt.Desktop");
               Class[] clazzArray = new Class[0];
               Object object = clazz.getMethod("getDesktop", clazzArray).invoke(null);
               clazzArray = new Class[]{URI.class};
               clazz.getMethod("browse", clazzArray).invoke(object, new URI("http://www.minecraft.net/store?source=demo"));
            } catch (Throwable throwable) {
               logger.error("Couldn't open link", throwable);
            }
            break;
         case 2:
            this.mc.displayGuiScreen(null);
            this.mc.setIngameFocus();
      }
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
   }

   @Override
   public void initGui() {
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(1, this.width / 2 - 116, this.height / 2 + 62 + -16, 114, 20, I18n.format("demo.help.buy")));
      this.buttonList.add(new GuiButton(2, this.width / 2 + 2, this.height / 2 + 62 + -16, 114, 20, I18n.format("demo.help.later")));
   }
}
