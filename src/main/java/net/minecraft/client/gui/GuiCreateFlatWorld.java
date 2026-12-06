package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.gen.FlatLayerInfo;
import org.lwjgl.opengl.GL11;

public class GuiCreateFlatWorld extends GuiScreen {
   private String flatWorldTitle;
   private FlatGeneratorInfo theFlatGeneratorInfo = FlatGeneratorInfo.getDefaultFlatGenerator();
   private GuiButton editLayerButton;
   private GuiButton addLayerButton;
   private final GuiCreateWorld createWorldGui;
   private GuiCreateFlatWorld.Details createFlatWorldListSlotGui;
   private String tileLabel;
   private String heightLabel;
   private GuiButton removeLayerButton;

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      int n = this.theFlatGeneratorInfo.getFlatLayers().size() - this.createFlatWorldListSlotGui.selectedIndex - 1;
      if (guiButton.id == 1) {
         this.mc.displayGuiScreen(this.createWorldGui);
      } else if (guiButton.id == 0) {
         this.createWorldGui.chunkProviderSettingsJson = this.getPresetString();
         this.mc.displayGuiScreen(this.createWorldGui);
      } else if (guiButton.id == 5) {
         this.mc.displayGuiScreen(new GuiFlatPresets(this));
      } else if (guiButton.id == 4 && this.canModifySelection()) {
         this.theFlatGeneratorInfo.getFlatLayers().remove(n);
         this.createFlatWorldListSlotGui.selectedIndex = Math.min(
            this.createFlatWorldListSlotGui.selectedIndex, this.theFlatGeneratorInfo.getFlatLayers().size() - 1
         );
      }

      this.theFlatGeneratorInfo.updateLayerYValues();
      this.updateButtonState();
   }

   private boolean canModifySelection() {
      return this.createFlatWorldListSlotGui.selectedIndex > -1
         && this.createFlatWorldListSlotGui.selectedIndex < this.theFlatGeneratorInfo.getFlatLayers().size();
   }

   public String getPresetString() {
      return this.theFlatGeneratorInfo.toString();
   }

   @Override
   public void initGui() {
      this.buttonList.clear();
      this.flatWorldTitle = I18n.format("createWorld.customize.flat.title");
      this.tileLabel = I18n.format("createWorld.customize.flat.tile");
      this.heightLabel = I18n.format("createWorld.customize.flat.height");
      this.createFlatWorldListSlotGui = new GuiCreateFlatWorld.Details();
      this.buttonList
         .add(
            this.addLayerButton = new GuiButton(
               2, this.width / 2 - 154, this.height - 52, 100, 20, I18n.format("createWorld.customize.flat.addLayer") + " (NYI)"
            )
         );
      this.buttonList
         .add(
            this.editLayerButton = new GuiButton(
               3, this.width / 2 - 50, this.height - 52, 100, 20, I18n.format("createWorld.customize.flat.editLayer") + " (NYI)"
            )
         );
      this.buttonList
         .add(this.removeLayerButton = new GuiButton(4, this.width / 2 - 155, this.height - 52, 150, 20, I18n.format("createWorld.customize.flat.removeLayer")));
      this.buttonList.add(new GuiButton(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.format("gui.done")));
      this.buttonList.add(new GuiButton(5, this.width / 2 + 5, this.height - 52, 150, 20, I18n.format("createWorld.customize.presets")));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.format("gui.cancel")));
      this.addLayerButton.visible = this.editLayerButton.visible = false;
      this.theFlatGeneratorInfo.updateLayerYValues();
      this.updateButtonState();
   }

   public void updateButtonState() {
      boolean flag = this.canModifySelection();
      this.removeLayerButton.enabled = flag;
      this.editLayerButton.enabled = flag;
      this.editLayerButton.enabled = false;
      this.addLayerButton.enabled = false;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.createFlatWorldListSlotGui.drawScreen(n, n2, f);
      this.drawCenteredString(this.fontRendererObj, this.flatWorldTitle, this.width / 2, 8, 16777215);
      int n3 = this.width / 2 - 92 - 16;
      this.drawString(this.fontRendererObj, this.tileLabel, n3, 32, 16777215);
      this.drawString(this.fontRendererObj, this.heightLabel, n3 + 2 + 213 - this.fontRendererObj.calculateNumber(this.heightLabel), 32, 16777215);
      super.drawScreen(n, n2, f);
   }

   public void setPresetString(String string) {
      this.theFlatGeneratorInfo = FlatGeneratorInfo.createFlatGeneratorFromString(string);
   }

   public static FlatGeneratorInfo theFlatGeneratorInfoOf(GuiCreateFlatWorld guiCreateFlatWorld) {
      return guiCreateFlatWorld.theFlatGeneratorInfo;
   }

   public GuiCreateFlatWorld(GuiCreateWorld createWorldGui, String string) {
      this.createWorldGui = createWorldGui;
      this.setPresetString(string);
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.createFlatWorldListSlotGui.handleMouseInput();
   }

   public class Details extends GuiSlot {
      public int selectedIndex = -1;

      @Override
      public int getScrollBarX() {
         return this.width - 70;
      }

      @Override
      public int getSize() {
         return GuiCreateFlatWorld.theFlatGeneratorInfoOf(GuiCreateFlatWorld.this).getFlatLayers().size();
      }

      private void drawTexturedRect(int n, int n2, int n3, int n4) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc2.getTextureManager().bindTexture(Gui.statIcons);
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
         worldRenderer.pos(n + 0, n2 + 18, Gui.zLevel).tex((n3 + 0) * 0.0078125F, (n4 + 18) * 0.0078125F).endVertex();
         worldRenderer.pos(n + 18, n2 + 18, Gui.zLevel).tex((n3 + 18) * 0.0078125F, (n4 + 18) * 0.0078125F).endVertex();
         worldRenderer.pos(n + 18, n2 + 0, Gui.zLevel).tex((n3 + 18) * 0.0078125F, (n4 + 0) * 0.0078125F).endVertex();
         worldRenderer.pos(n + 0, n2 + 0, Gui.zLevel).tex((n3 + 0) * 0.0078125F, (n4 + 0) * 0.0078125F).endVertex();
         tessellator.draw();
      }

      @Override
      public void drawBackground() {
      }

      @Override
      public boolean isSelected(int n) {
         return n == this.selectedIndex;
      }

      private void drawItemStackBackground(int n, int n2) {
         this.drawTexturedRect(n, n2, 0, 0);
      }

      @Override
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         FlatLayerInfo flatLayerInfo = (FlatLayerInfo)GuiCreateFlatWorld.theFlatGeneratorInfoOf(GuiCreateFlatWorld.this)
            .getFlatLayers()
            .get(GuiCreateFlatWorld.theFlatGeneratorInfoOf(GuiCreateFlatWorld.this).getFlatLayers().size() - n - 1);
         IBlockState layerMaterial = flatLayerInfo.getLayerMaterial();
         Block block = layerMaterial.getBlock();
         Item item = Item.getItemFromBlock(block);
         ItemStack itemStack = block != Blocks.air && item != null ? new ItemStack(item, 1, block.getMetaFromState(layerMaterial)) : null;
         String string = itemStack == null ? "Air" : item.getItemStackDisplayName(itemStack);
         if (item == null) {
            if (block == Blocks.water || block == Blocks.flowing_water) {
               item = Items.water_bucket;
            } else if (block == Blocks.lava || block == Blocks.flowing_lava) {
               item = Items.lava_bucket;
            }

            if (item != null) {
               itemStack = new ItemStack(item, 1, block.getMetaFromState(layerMaterial));
               string = block.getLocalizedName();
            }
         }

         this.drawItemStack(n2, n3, itemStack);
         GuiCreateFlatWorld.this.fontRendererObj.drawString(string, n2 + 18 + 5, n3 + 3, 16777215);
         String string2;
         if (n == 0) {
            string2 = I18n.format("createWorld.customize.flat.layer.top", flatLayerInfo.getLayerCount());
         } else if (n == GuiCreateFlatWorld.theFlatGeneratorInfoOf(GuiCreateFlatWorld.this).getFlatLayers().size() - 1) {
            string2 = I18n.format("createWorld.customize.flat.layer.bottom", flatLayerInfo.getLayerCount());
         } else {
            string2 = I18n.format("createWorld.customize.flat.layer", flatLayerInfo.getLayerCount());
         }

         GuiCreateFlatWorld.this.fontRendererObj
            .drawString(string2, n2 + 2 + 213 - GuiCreateFlatWorld.this.fontRendererObj.calculateNumber(string2), n3 + 3, 16777215);
      }

      public Details() {
         super(GuiCreateFlatWorld.this.mc, GuiCreateFlatWorld.this.width, GuiCreateFlatWorld.this.height, 43, GuiCreateFlatWorld.this.height - 60, 24);
      }

      @Override
      public void elementClicked(int n, boolean flag, int n2, int n3) {
         this.selectedIndex = n;
         GuiCreateFlatWorld.this.updateButtonState();
      }

      private void drawItemStack(int n, int n2, ItemStack itemStack) {
         this.drawItemStackBackground(n + 1, n2 + 1);
         GlStateManager.enableRescaleNormal();
         if (itemStack != null && itemStack.getItem() != null) {
            GL11.glPushMatrix();
            GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
            GuiCreateFlatWorld.this.itemRender.renderItemIntoGUI(itemStack, n + 2, n2 + 2);
            GlStateManager.disableLighting();
            GlStateManager.matrixMode(0);
            GlStateManager.matrixMode(1);
            GlStateManager.disableColorMaterial();
         }

         GlStateManager.disableRescaleNormal();
      }
   }
}
