package wtf.novoline.event;

import net.minecraft.client.gui.GuiScreen;

public class GuiScreenEvent implements Event {
   private GuiScreen guiScreen;
   private GuiScreenAction action;
   private int intValue;
   private int intValue2;
   private int intValue3;

   public int getNumber() {
      return this.intValue3;
   }

   public GuiScreenEvent(GuiScreen guiScreen, int intValue, int intValue2) {
      this.guiScreen = guiScreen;
      this.intValue = intValue;
      this.intValue2 = intValue2;
      this.action = GuiScreenAction.RENDER;
   }

   public GuiScreenEvent(GuiScreen guiScreen, int intValue3) {
      this.guiScreen = guiScreen;
      this.intValue3 = intValue3;
      this.action = GuiScreenAction.RELEASE;
   }

   public GuiScreen getGuiScreen() {
      return this.guiScreen;
   }

   public int getNumber3() {
      return this.intValue2;
   }

   public GuiScreenEvent(GuiScreen guiScreen, int intValue, int intValue2, int intValue3) {
      this.guiScreen = guiScreen;
      this.intValue = intValue;
      this.intValue2 = intValue2;
      this.intValue3 = intValue3;
      this.action = GuiScreenAction.CLICK;
   }

   public GuiScreenAction getAction() {
      return this.action;
   }

   public GuiScreenEvent(GuiScreen guiScreen, long l) {
      this.guiScreen = guiScreen;
      this.action = l == 0L ? GuiScreenAction.CLOSE : GuiScreenAction.INITIAL;
   }

   public int getNumber2() {
      return this.intValue;
   }
}
