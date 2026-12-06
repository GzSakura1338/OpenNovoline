package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.BlockTallGrass;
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
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.gen.FlatLayerInfo;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiFlatPresets extends GuiScreen {
   private static final List<GuiFlatPresets.LayerItem> FLAT_WORLD_PRESETS = Lists.<GuiFlatPresets.LayerItem>newArrayList();
   private String presetsListLabel;
   private String presetsTitle;
   private GuiTextField presetField;
   private GuiButton selectButton;
   private String presetsShare;
   private final GuiCreateFlatWorld parentScreen;
   private GuiFlatPresets.ListSlot presetList;

   @Override
   public void initGui() {
      this.buttonList.clear();
      Keyboard.enableRepeatEvents(true);
      this.presetsTitle = I18n.format("createWorld.customize.presets.title");
      this.presetsShare = I18n.format("createWorld.customize.presets.share");
      this.presetsListLabel = I18n.format("createWorld.customize.presets.list");
      this.presetField = new GuiTextField(2, this.fontRendererObj, 50, 40, this.width - 100, 20);
      this.presetList = new GuiFlatPresets.ListSlot();
      this.presetField.setMaxStringLength(1230);
      this.presetField.setText(this.parentScreen.getPresetString());
      this.buttonList
         .add(this.selectButton = new GuiButton(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.format("createWorld.customize.presets.select")));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.format("gui.cancel")));
      this.updateButtonState();
   }

   static {
      addPresetWithFeatures(
         "Classic Flat",
         Item.getItemFromBlock(Blocks.grass),
         BiomeGenBase.plains,
         Arrays.asList("village"),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(2, Blocks.dirt),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      addPresetWithFeatures(
         "Tunnelers' Dream",
         Item.getItemFromBlock(Blocks.stone),
         BiomeGenBase.extremeHills,
         Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(5, Blocks.dirt),
         new FlatLayerInfo(230, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      addPresetWithFeatures(
         "Water World",
         Items.water_bucket,
         BiomeGenBase.deepOcean,
         Arrays.asList("biome_1", "oceanmonument"),
         new FlatLayerInfo(90, Blocks.water),
         new FlatLayerInfo(5, Blocks.sand),
         new FlatLayerInfo(5, Blocks.dirt),
         new FlatLayerInfo(5, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      addPresetInternal(
         "Overworld",
         Item.getItemFromBlock(Blocks.tallgrass),
         BlockTallGrass.EnumType.GRASS.getMeta(),
         BiomeGenBase.plains,
         Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(3, Blocks.dirt),
         new FlatLayerInfo(59, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      addPresetWithFeatures(
         "Snowy Kingdom",
         Item.getItemFromBlock(Blocks.snow_layer),
         BiomeGenBase.icePlains,
         Arrays.asList("village", "biome_1"),
         new FlatLayerInfo(1, Blocks.snow_layer),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(3, Blocks.dirt),
         new FlatLayerInfo(59, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      addPresetWithFeatures(
         "Bottomless Pit",
         Items.feather,
         BiomeGenBase.plains,
         Arrays.asList("village", "biome_1"),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(3, Blocks.dirt),
         new FlatLayerInfo(2, Blocks.cobblestone)
      );
      addPresetWithFeatures(
         "Desert",
         Item.getItemFromBlock(Blocks.sand),
         BiomeGenBase.desert,
         Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
         new FlatLayerInfo(8, Blocks.sand),
         new FlatLayerInfo(52, Blocks.sandstone),
         new FlatLayerInfo(3, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      addPreset(
         "Redstone Ready",
         Items.redstone,
         BiomeGenBase.desert,
         new FlatLayerInfo(52, Blocks.sandstone),
         new FlatLayerInfo(3, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
   }

   private static void addPreset(String string, Item item, BiomeGenBase biomeGenBase, FlatLayerInfo... flatLayerInfoArray) {
      addPresetInternal(string, item, 0, biomeGenBase, (List<String>)null, flatLayerInfoArray);
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.presetList.drawScreen(n, n2, f);
      this.drawCenteredString(this.fontRendererObj, this.presetsTitle, this.width / 2, 8, 16777215);
      this.drawString(this.fontRendererObj, this.presetsShare, 50, 30, 10526880);
      this.drawString(this.fontRendererObj, this.presetsListLabel, 50, 70, 10526880);
      this.presetField.drawTextBox();
      super.drawScreen(n, n2, f);
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.presetList.handleMouseInput();
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      this.presetField.mouseClicked(n, n2, n3);
      super.mouseClicked(n, n2, n3);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == 0 && this.canSelectPreset()) {
         this.parentScreen.setPresetString(this.presetField.getText());
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 1) {
         this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   public GuiFlatPresets(GuiCreateFlatWorld parentScreen) {
      this.parentScreen = parentScreen;
   }

   public static GuiTextField presetFieldOf(GuiFlatPresets guiFlatPresets) {
      return guiFlatPresets.presetField;
   }

   public static GuiFlatPresets.ListSlot presetListOf(GuiFlatPresets guiFlatPresets) {
      return guiFlatPresets.presetList;
   }

   @Override
   public void updateScreen() {
      this.presetField.updateCursorCounter();
      super.updateScreen();
   }

   public void updateButtonState() {
      boolean flag = this.canSelectPreset();
      this.selectButton.enabled = flag;
   }

   private boolean canSelectPreset() {
      return this.presetList.selectedIndex > -1 && this.presetList.selectedIndex < FLAT_WORLD_PRESETS.size() || this.presetField.getText().length() > 1;
   }

   private static void addPresetInternal(String string, Item item, int n, BiomeGenBase biomeGenBase, List<String> list, FlatLayerInfo... flatLayerInfoArray) {
      FlatGeneratorInfo flatGeneratorInfo = new FlatGeneratorInfo();

      for (int i = flatLayerInfoArray.length - 1; i >= 0; i--) {
         flatGeneratorInfo.getFlatLayers().add(flatLayerInfoArray[i]);
      }

      flatGeneratorInfo.setBiome(biomeGenBase.biomeID);
      flatGeneratorInfo.updateLayerYValues();
      if (list != null) {
         for (String string2 : list) {
            flatGeneratorInfo.getWorldFeatures().put(string2, Maps.newHashMap());
         }
      }

      FLAT_WORLD_PRESETS.add(new GuiFlatPresets.LayerItem(item, n, string, flatGeneratorInfo.toString()));
   }

   public static List getFLAT_WORLD_PRESETS() {
      return FLAT_WORLD_PRESETS;
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (!this.presetField.textboxKeyTyped(c, n)) {
         super.keyTyped(c, n);
      }
   }

   @Override
   public void startClosing() {
      Keyboard.enableRepeatEvents(false);
   }

   private static void addPresetWithFeatures(String string, Item item, BiomeGenBase biomeGenBase, List<String> list, FlatLayerInfo... flatLayerInfoArray) {
      addPresetInternal(string, item, 0, biomeGenBase, list, flatLayerInfoArray);
   }

   public static class LayerItem {
      public int metadata;
      public Item item;
      public String displayName;
      public String presetData;

      public LayerItem(Item item, int metadata, String displayName, String presetData) {
         this.item = item;
         this.metadata = metadata;
         this.displayName = displayName;
         this.presetData = presetData;
      }
   }

   public class ListSlot extends GuiSlot {
      public int selectedIndex = -1;

      @Override
      public int getSize() {
         return GuiFlatPresets.getFLAT_WORLD_PRESETS().size();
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
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         GuiFlatPresets.LayerItem layerItem = (GuiFlatPresets.LayerItem)GuiFlatPresets.getFLAT_WORLD_PRESETS().get(n);
         this.drawPresetIcon(n2, n3, layerItem.item, layerItem.metadata);
         GuiFlatPresets.this.fontRendererObj.drawString(layerItem.displayName, n2 + 18 + 5, n3 + 6, 16777215);
      }

      public ListSlot() {
         super(GuiFlatPresets.this.mc, GuiFlatPresets.this.width, GuiFlatPresets.this.height, 80, GuiFlatPresets.this.height - 37, 24);
      }

      @Override
      public void drawBackground() {
      }

      @Override
      public boolean isSelected(int n) {
         return n == this.selectedIndex;
      }

      private void drawPresetIcon(int n, int n2, Item item, int n3) {
         this.drawPresetIconBackground(n + 1, n2 + 1);
         GlStateManager.enableRescaleNormal();
         GL11.glPushMatrix();
         GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
         RenderHelper.enableStandardItemLighting();
         GL11.glPopMatrix();
         GuiFlatPresets.this.itemRender.renderItemIntoGUI(new ItemStack(item, 1, n3), n + 2, n2 + 2);
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         GlStateManager.disableRescaleNormal();
      }

      private void drawPresetIconBackground(int n, int n2) {
         this.drawTexturedRect(n, n2, 0, 0);
      }

      @Override
      public void elementClicked(int n, boolean flag, int n2, int n3) {
         this.selectedIndex = n;
         GuiFlatPresets.this.updateButtonState();
         GuiFlatPresets.presetFieldOf(GuiFlatPresets.this)
            .setText(((GuiFlatPresets.LayerItem)GuiFlatPresets.getFLAT_WORLD_PRESETS().get(GuiFlatPresets.presetListOf(GuiFlatPresets.this).selectedIndex)).presetData);
      }
   }
}
