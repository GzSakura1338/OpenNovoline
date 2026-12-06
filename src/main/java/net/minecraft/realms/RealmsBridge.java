package net.minecraft.realms;


import java.lang.reflect.Constructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RealmsBridge extends RealmsScreen {
   private static final Logger logger = LogManager.getLogger();
   private GuiScreen guiScreen;

   public void handleGuiScreen(GuiScreen guiScreen) {
      this.guiScreen = guiScreen;

      try {
         Class clazz = Class.forName("com.mojang.realmsclient.RealmsMainScreen");
         Constructor constructor = clazz.getDeclaredConstructor(RealmsScreen.class);
         constructor.setAccessible(true);
         Object object = constructor.newInstance(this);
         Minecraft.getMinecraft().displayGuiScreen(((RealmsScreen)object).getGuiScreenRealmsProxy());
      } catch (Exception exception) {
         logger.error("Realms module missing", exception);
      }
   }

   @Override
   public void noop9() {
      Minecraft.getMinecraft().displayGuiScreen(this.guiScreen);
   }
}
