package net.minecraft.client.gui;

import net.minecraft.realms.RealmsScreen;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.realms.RealmsButton;

public class GuiScreenRealmsProxy extends GuiScreen {
   private RealmsScreen commandSuggestions;

   @Override
   public void handleMouseInput() throws IOException {
      this.commandSuggestions.run5();
      super.handleMouseInput();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.commandSuggestions.handleInt(n, n2, f);
   }

   @Override
   public void updateScreen() {
      this.commandSuggestions.run4();
      super.updateScreen();
   }

   public void handleRealmsButton(RealmsButton realmsButton) {
      super.buttonList.add(realmsButton.getGuiButtonRealmsProxy());
   }

   public List<RealmsButton> getList2() {
      ArrayList arrayList = Lists.newArrayListWithExpectedSize(super.buttonList.size());

      for (GuiButton guiButton : super.buttonList) {
         arrayList.add(((GuiButtonRealmsProxy)guiButton).getRealmsButton());
      }

      return arrayList;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      this.commandSuggestions.handleNumber2(n, n2, n3);
      super.mouseClicked(n, n2, n3);
   }

   @Override
   public void startClosing() {
      this.commandSuggestions.run6();
      super.startClosing();
   }

   @Override
   public void initGui() {
      this.commandSuggestions.noop9();
      super.initGui();
   }

   public void handleRealmsButton2(RealmsButton realmsButton) {
      super.buttonList.remove(realmsButton);
   }

   public int getInt() {
      return this.fontRendererObj.getHeight();
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      this.commandSuggestions.handleNumber(n, n2, n3);
   }

   public void handleText(String string, int n, int n2, int n3) {
      this.fontRendererObj.drawStringWithShadow(string, n, n2, n3);
   }

   @Override
   public void drawTexturedModalRect(int n, int n2, int n3, int n4, int n5, int n6) {
      this.commandSuggestions.drawTexturedModalRect(n, n2, n3, n4, n5, n6);
      super.drawTexturedModalRect(n, n2, n3, n4, n5, n6);
   }

   @Override
   public void confirmClicked(boolean flag, int n) {
      this.commandSuggestions.handleState(flag, n);
   }

   public int getInt2(String string) {
      return this.fontRendererObj.calculateNumber(string);
   }

   public void handleText2(String string, int n, int n2, int n3) {
      super.drawString(this.fontRendererObj, string, n, n2, n3);
   }

   public void handleString(String string, int n, int n2, int n3) {
      super.drawCenteredString(this.fontRendererObj, string, n, n2, n3);
   }

   public void update2() {
      super.buttonList.clear();
   }

   @Override
   public void drawWorldBackground(int n) {
      super.drawWorldBackground(n);
   }

   @Override
   public final void actionPerformed(GuiButton guiButton) throws IOException {
      this.commandSuggestions.noop(((GuiButtonRealmsProxy)guiButton).getRealmsButton());
   }

   public List<String> getList(String string, int n) {
      return this.fontRendererObj.listFormattedStringToWidth(string, n);
   }

   @Override
   public void renderToolTip(ItemStack itemStack, int n, int n2) {
      super.renderToolTip(itemStack, n, n2);
   }

   public RealmsScreen getCommandSuggestions() {
      return this.commandSuggestions;
   }

   @Override
   public void drawHoveringText(List<String> list, int n, int n2) {
      super.drawHoveringText(list, n, n2);
   }

   @Override
   public void handleKeyboardInput() throws IOException {
      this.commandSuggestions.run2();
      super.handleKeyboardInput();
   }

   @Override
   public void drawCreativeTabHoveringText(String string, int n, int n2) {
      super.drawCreativeTabHoveringText(string, n, n2);
   }

   @Override
   public void drawDefaultBackground() {
      super.drawDefaultBackground();
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      this.commandSuggestions.handleChar(c, n);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return super.doesGuiPauseGame();
   }

   @Override
   public void mouseClickMove(int n, int n2, int n3, long l) {
      this.commandSuggestions.handleNumber(n, n2, n3, l);
   }

   public GuiScreenRealmsProxy(RealmsScreen commandSuggestions) {
      this.commandSuggestions = commandSuggestions;
      super.buttonList = Collections.synchronizedList(Lists.newArrayList());
   }

   @Override
   public void drawGradientRect(int n, int n2, int n3, int n4, int n5, int n6) {
      super.drawGradientRect(n, n2, n3, n4, n5, n6);
   }
}
