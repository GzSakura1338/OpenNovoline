package net.minecraft.client.gui.inventory;

import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiEditSign extends GuiScreen {
   private int updateCounter;
   private GuiButton doneBtn;
   private int editLine;
   private TileEntitySign tileSign;

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled && guiButton.id == 0) {
         this.tileSign.markDirty();
         this.mc.displayGuiScreen((GuiScreen)null);
      }
   }

   @Override
   public void startClosing() {
      Keyboard.enableRepeatEvents(false);
      NetHandlerPlayClient netHandler = this.mc.getNetHandler();
      if (netHandler != null) {
         netHandler.addToSendQueue(new C12PacketUpdateSign(this.tileSign.getPos(), this.tileSign.signText));
      }

      this.tileSign.setEditable(true);
   }

   @Override
   public void initGui() {
      this.buttonList.clear();
      Keyboard.enableRepeatEvents(true);
      this.buttonList.add(this.doneBtn = new GuiButton(0, this.width / 2 - 100, this.height / 4 + 120, I18n.format("gui.done")));
      this.tileSign.setEditable(false);
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("sign.edit"), this.width / 2, 40, 16777215);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glTranslatef(this.width / 2, 0.0F, 50.0F);
      float f2 = 93.75F;
      GL11.glScalef(-f2, -f2, -f2);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      Block blockType = this.tileSign.getBlockType();
      if (blockType == Blocks.standing_sign) {
         float f3 = this.tileSign.getBlockMetadata() * 360 / 16.0F;
         GL11.glRotatef(f3, 0.0F, 1.0F, 0.0F);
      } else {
         int blockMetadata = this.tileSign.getBlockMetadata();
         float f4 = 0.0F;
         if (blockMetadata == 2) {
            f4 = 180.0F;
         }

         if (blockMetadata == 4) {
            f4 = 90.0F;
         }

         if (blockMetadata == 5) {
            f4 = -90.0F;
         }

         GL11.glRotatef(f4, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslatef(0.0F, -1.0625F, 0.0F);
      if (this.updateCounter / 6 % 2 == 0) {
         this.tileSign.lineBeingEdited = this.editLine;
      }

      TileEntityRendererDispatcher.instance.renderTileEntityAt(this.tileSign, -0.5, -0.75, -0.5, 0.0F);
      this.tileSign.lineBeingEdited = -1;
      GL11.glPopMatrix();
      super.drawScreen(n, n2, f);
   }

   @Override
   public void updateScreen() {
      this.updateCounter++;
   }

   public GuiEditSign(TileEntitySign tileSign) {
      this.tileSign = tileSign;
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (n == 200) {
         this.editLine = this.editLine - 1 & 3;
      }

      if (n == 208 || n == 28 || n == 156) {
         this.editLine = this.editLine + 1 & 3;
      }

      String unformattedText = this.tileSign.signText[this.editLine].getUnformattedText();
      if (n == 14 && !unformattedText.isEmpty()) {
         unformattedText = unformattedText.substring(0, unformattedText.length() - 1);
      }

      if (ChatAllowedCharacters.isAllowedCharacter(c) && this.fontRendererObj.calculateNumber(unformattedText + c) <= 90) {
         unformattedText = unformattedText + c;
      }

      this.tileSign.signText[this.editLine] = new ChatComponentText(unformattedText);
      if (n == 1) {
         this.actionPerformed(this.doneBtn);
      }
   }
}
