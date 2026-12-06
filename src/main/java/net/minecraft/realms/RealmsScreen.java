package net.minecraft.realms;

import com.mojang.util.UUIDTypeAdapter;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.GuiScreenRealmsProxy;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.item.ItemStack;
import net.minecraft.realms.RealmsButton;
import net.minecraft.util.ResourceLocation;

public class RealmsScreen {
   public static final int CONSTANT_8 = 8;
   public static final int CONSTANT_64 = 64;
   public static final int CONSTANT_82 = 8;
   private GuiScreenRealmsProxy guiScreenRealmsProxy = new GuiScreenRealmsProxy(this);
   public static final int CONSTANT_83 = 8;
   public static final int CONSTANT_40 = 40;
   public static final int CONSTANT_84 = 8;
   public static final int CONSTANT_642 = 64;
   public int intValue;
   public static final int CONSTANT_85 = 8;
   public static final int CONSTANT_86 = 8;
   public static final int CONSTANT_87 = 8;
   public Minecraft minecraft;
   public int intValue2;

   public void setRealmsButton(RealmsButton realmsButton) {
      this.guiScreenRealmsProxy.handleRealmsButton(realmsButton);
   }

   public void run2() {
   }

   public void run3() {
      this.guiScreenRealmsProxy.update2();
   }

   public static void handleText(String string) {
      ResourceLocation resourceLocation = new ResourceLocation(string);
      Minecraft.getMinecraft().getTextureManager().bindTexture(resourceLocation);
   }

   public List<RealmsButton> getList() {
      return this.guiScreenRealmsProxy.getList2();
   }

   public void drawTexturedModalRect(int n, int n2, int n3, int n4, int n5, int n6) {
      this.guiScreenRealmsProxy.drawTexturedModalRect(n, n2, n3, n4, n5, n6);
   }

   public void noop9() {
   }

   public void run5() {
   }

   public void handleNumber2(int n, int n2, int n3) {
   }

   public GuiScreenRealmsProxy getGuiScreenRealmsProxy() {
      return this.guiScreenRealmsProxy;
   }

   public void drawWorldBackground(int n) {
      this.guiScreenRealmsProxy.drawWorldBackground(n);
   }

   public void handleNumber(int n, int n2, int n3) {
   }

   public void handleText3(String string, int n, int n2, int n3) {
      this.guiScreenRealmsProxy.handleText2(string, n, n2, n3);
   }

   public void run6() {
   }

   public boolean doesGuiPauseGame() {
      return this.guiScreenRealmsProxy.doesGuiPauseGame();
   }

   public RealmsEditBox computeRealmsEditBox(int n, int n2, int n3, int n4, int n5) {
      return new RealmsEditBox(n, n2, n3, n4, n5);
   }

   public void handleInt(int n, int n2, float f) {
      for (int i = 0; i < this.guiScreenRealmsProxy.getList2().size(); i++) {
         ((RealmsButton)this.guiScreenRealmsProxy.getList2().get(i)).handleInt2(n, n2);
      }
   }

   public void renderToolTip(ItemStack itemStack, int n, int n2) {
      this.guiScreenRealmsProxy.renderToolTip(itemStack, n, n2);
   }

   public int getInt() {
      return this.guiScreenRealmsProxy.getInt();
   }

   public int getNumber() {
      return this.guiScreenRealmsProxy.width;
   }

   public void handleText2(String string, int n, int n2, int n3) {
      this.guiScreenRealmsProxy.handleString(string, n, n2, n3);
   }

   public List<String> getList(String string, int n) {
      return this.guiScreenRealmsProxy.getList(string, n);
   }

   public static RealmsButton createRealmsButton(int n, int n2, int n3, int n4, int n5, String string) {
      return new RealmsButton(n, n2, n3, n4, n5, string);
   }

   public void noop(RealmsButton realmsButton) {
   }

   public void setRealmsButton2(RealmsButton realmsButton) {
      this.guiScreenRealmsProxy.handleRealmsButton2(realmsButton);
   }

   public static void handleText(String string, String string2) {
      ResourceLocation resourceLocation = AbstractClientPlayer.getLocationSkin(string2);
      if (resourceLocation == null) {
         resourceLocation = DefaultPlayerSkin.getDefaultSkin(UUIDTypeAdapter.fromString(string));
      }

      AbstractClientPlayer.handleResourceLocation(resourceLocation, string2);
      Minecraft.getMinecraft().getTextureManager().bindTexture(resourceLocation);
   }

   public int calculateNumber(String string) {
      return this.guiScreenRealmsProxy.getInt2(string);
   }

   public void drawGradientRect(int n, int n2, int n3, int n4, int n5, int n6) {
      this.guiScreenRealmsProxy.drawGradientRect(n, n2, n3, n4, n5, n6);
   }

   public void handleNumber(int n, int n2, int n3, long l) {
   }

   public static RealmsButton createRealmsButton(int n, int n2, int n3, String string) {
      return new RealmsButton(n, n2, n3, string);
   }

   public void drawCreativeTabHoveringText(String string, int n, int n2) {
      this.guiScreenRealmsProxy.drawCreativeTabHoveringText(string, n, n2);
   }

   public void handleMinecraft(Minecraft minecraft, int n, int n2) {
   }

   public void run4() {
   }

   public void drawHoveringText(List<String> list, int n, int n2) {
      this.guiScreenRealmsProxy.drawHoveringText(list, n, n2);
   }

   public void handleText(String string, int n, int n2, int n3) {
      this.guiScreenRealmsProxy.handleText(string, n, n2, n3);
   }

   public void drawDefaultBackground() {
      this.guiScreenRealmsProxy.drawDefaultBackground();
   }

   public int getNumber2() {
      return this.guiScreenRealmsProxy.height;
   }

   public void handleState(boolean flag, int n) {
   }

   public RealmsAnvilLevelStorageSource getRealmsAnvilLevelStorageSource() {
      return new RealmsAnvilLevelStorageSource(Minecraft.getMinecraft().getSaveLoader());
   }

   public void handleChar(char c, int n) {
   }
}
