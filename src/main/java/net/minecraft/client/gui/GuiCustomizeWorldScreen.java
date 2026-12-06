package net.minecraft.client.gui;

import com.google.common.primitives.Floats;
import java.io.IOException;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderSettings;

public class GuiCustomizeWorldScreen extends GuiScreen implements GuiSliderFormatHelper, GuiPageButtonList.GuiResponder {
   private GuiButton confirmYesButton;
   private GuiButton confirmNoButton;
   private int pendingConfirmationAction;
   private GuiCreateWorld parentScreen;
   public String[] pageNames;
   private Random random;
   private GuiButton defaultsButton;
   private ChunkProviderSettings.Factory settings;
   private GuiButton presetsButton;
   public String pageText;
   private Predicate<String> predicate;
   private GuiButton nextButton;
   private boolean ignoreNextMouseRelease;
   private GuiButton previousButton;
   private GuiPageButtonList pageList;
   private boolean settingsChanged;
   private GuiButton randomizeButton;
   public String title = "Customize World Settings";
   public String pageName;
   private GuiButton doneButton;
   private ChunkProviderSettings.Factory defaultSettings;

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      super.mouseReleased(n, n2, n3);
      if (this.ignoreNextMouseRelease) {
         this.ignoreNextMouseRelease = false;
      } else if (this.pendingConfirmationAction == 0) {
         this.pageList.mouseReleased(n, n2, n3);
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.pageList.drawScreen(n, n2, f);
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 2, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.pageText, this.width / 2, 12, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.pageName, this.width / 2, 22, 16777215);
      super.drawScreen(n, n2, f);
      if (this.pendingConfirmationAction != 0) {
         this.handleNumber(0, 0, this.width, this.height, Integer.MIN_VALUE);
         this.drawHorizontalLine(this.width / 2 - 91, this.width / 2 + 90, 99, -2039584);
         this.drawHorizontalLine(this.width / 2 - 91, this.width / 2 + 90, 185, -6250336);
         this.drawVerticalLine(this.width / 2 - 91, 99, 185, -2039584);
         this.drawVerticalLine(this.width / 2 + 90, 99, 185, -6250336);
         GlStateManager.disableLighting();
         GlStateManager.disableFog();
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         worldRenderer.pos(this.width / 2 - 90, 185.0, 0.0).tex(0.0, 2.65625).color(64, 64, 64, 64).endVertex();
         worldRenderer.pos(this.width / 2 + 90, 185.0, 0.0).tex(5.625, 2.65625).color(64, 64, 64, 64).endVertex();
         worldRenderer.pos(this.width / 2 + 90, 100.0, 0.0).tex(5.625, 0.0).color(64, 64, 64, 64).endVertex();
         worldRenderer.pos(this.width / 2 - 90, 100.0, 0.0).tex(0.0, 0.0).color(64, 64, 64, 64).endVertex();
         tessellator.draw();
         this.drawCenteredString(this.fontRendererObj, I18n.format("createWorld.customize.custom.confirmTitle"), this.width / 2, 105, 16777215);
         this.drawCenteredString(this.fontRendererObj, I18n.format("createWorld.customize.custom.confirm1"), this.width / 2, 125, 16777215);
         this.drawCenteredString(this.fontRendererObj, I18n.format("createWorld.customize.custom.confirm2"), this.width / 2, 135, 16777215);
         this.confirmYesButton.drawButton(this.mc, n, n2);
         this.confirmNoButton.drawButton(this.mc, n, n2);
      }
   }

   private void updatePageButtons() {
      this.previousButton.enabled = this.pageList.getPage() != 0;
      this.nextButton.enabled = this.pageList.getPage() != this.pageList.getPageCount() - 1;
      this.pageText = I18n.format("book.pageIndicator", this.pageList.getPage() + 1, this.pageList.getPageCount());
      this.pageName = this.pageNames[this.pageList.getPage()];
      this.randomizeButton.enabled = this.pageList.getPage() != this.pageList.getPageCount() - 1;
   }

   private void showConfirmation(int n) {
      this.pendingConfirmationAction = n;
      this.setConfirmationVisible(true);
   }

   public String getSettingsJson() {
      return this.settings.toString().replace("\n", "");
   }

   @Override
   public void setEntryValue(int n, float f) {
      switch (n) {
         case 100:
            this.settings.mainNoiseScaleX = f;
            break;
         case 101:
            this.settings.mainNoiseScaleY = f;
            break;
         case 102:
            this.settings.mainNoiseScaleZ = f;
            break;
         case 103:
            this.settings.depthNoiseScaleX = f;
            break;
         case 104:
            this.settings.depthNoiseScaleZ = f;
            break;
         case 105:
            this.settings.depthNoiseScaleExponent = f;
            break;
         case 106:
            this.settings.baseSize = f;
            break;
         case 107:
            this.settings.coordinateScale = f;
            break;
         case 108:
            this.settings.heightScale = f;
            break;
         case 109:
            this.settings.stretchY = f;
            break;
         case 110:
            this.settings.upperLimitScale = f;
            break;
         case 111:
            this.settings.lowerLimitScale = f;
            break;
         case 112:
            this.settings.biomeDepthWeight = f;
            break;
         case 113:
            this.settings.biomeDepthOffset = f;
            break;
         case 114:
            this.settings.biomeScaleWeight = f;
            break;
         case 115:
            this.settings.biomeScaleOffset = f;
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         case 123:
         case 124:
         case 125:
         case 126:
         case 127:
         case 128:
         case 129:
         case 130:
         case 131:
         case 132:
         case 133:
         case 134:
         case 135:
         case 136:
         case 137:
         case 138:
         case 139:
         case 140:
         case 141:
         case 142:
         case 143:
         case 144:
         case 145:
         case 146:
         case 147:
         case 148:
         case 149:
         case 150:
         case 151:
         case 152:
         case 153:
         case 154:
         case 155:
         case 156:
         case 161:
         case 188:
         default:
            break;
         case 157:
            this.settings.dungeonChance = (int)f;
            break;
         case 158:
            this.settings.waterLakeChance = (int)f;
            break;
         case 159:
            this.settings.lavaLakeChance = (int)f;
            break;
         case 160:
            this.settings.seaLevel = (int)f;
            break;
         case 162:
            this.settings.fixedBiome = (int)f;
            break;
         case 163:
            this.settings.biomeSize = (int)f;
            break;
         case 164:
            this.settings.riverSize = (int)f;
            break;
         case 165:
            this.settings.dirtSize = (int)f;
            break;
         case 166:
            this.settings.dirtCount = (int)f;
            break;
         case 167:
            this.settings.dirtMinHeight = (int)f;
            break;
         case 168:
            this.settings.dirtMaxHeight = (int)f;
            break;
         case 169:
            this.settings.gravelSize = (int)f;
            break;
         case 170:
            this.settings.gravelCount = (int)f;
            break;
         case 171:
            this.settings.gravelMinHeight = (int)f;
            break;
         case 172:
            this.settings.gravelMaxHeight = (int)f;
            break;
         case 173:
            this.settings.graniteSize = (int)f;
            break;
         case 174:
            this.settings.graniteCount = (int)f;
            break;
         case 175:
            this.settings.graniteMinHeight = (int)f;
            break;
         case 176:
            this.settings.graniteMaxHeight = (int)f;
            break;
         case 177:
            this.settings.dioriteSize = (int)f;
            break;
         case 178:
            this.settings.dioriteCount = (int)f;
            break;
         case 179:
            this.settings.dioriteMinHeight = (int)f;
            break;
         case 180:
            this.settings.dioriteMaxHeight = (int)f;
            break;
         case 181:
            this.settings.andesiteSize = (int)f;
            break;
         case 182:
            this.settings.andesiteCount = (int)f;
            break;
         case 183:
            this.settings.andesiteMinHeight = (int)f;
            break;
         case 184:
            this.settings.andesiteMaxHeight = (int)f;
            break;
         case 185:
            this.settings.coalSize = (int)f;
            break;
         case 186:
            this.settings.coalCount = (int)f;
            break;
         case 187:
            this.settings.coalMinHeight = (int)f;
            break;
         case 189:
            this.settings.coalMaxHeight = (int)f;
            break;
         case 190:
            this.settings.ironSize = (int)f;
            break;
         case 191:
            this.settings.ironCount = (int)f;
            break;
         case 192:
            this.settings.ironMinHeight = (int)f;
            break;
         case 193:
            this.settings.ironMaxHeight = (int)f;
            break;
         case 194:
            this.settings.goldSize = (int)f;
            break;
         case 195:
            this.settings.goldCount = (int)f;
            break;
         case 196:
            this.settings.goldMinHeight = (int)f;
            break;
         case 197:
            this.settings.goldMaxHeight = (int)f;
            break;
         case 198:
            this.settings.redstoneSize = (int)f;
            break;
         case 199:
            this.settings.redstoneCount = (int)f;
            break;
         case 200:
            this.settings.redstoneMinHeight = (int)f;
            break;
         case 201:
            this.settings.redstoneMaxHeight = (int)f;
            break;
         case 202:
            this.settings.diamondSize = (int)f;
            break;
         case 203:
            this.settings.diamondCount = (int)f;
            break;
         case 204:
            this.settings.diamondMinHeight = (int)f;
            break;
         case 205:
            this.settings.diamondMaxHeight = (int)f;
            break;
         case 206:
            this.settings.lapisSize = (int)f;
            break;
         case 207:
            this.settings.lapisCount = (int)f;
            break;
         case 208:
            this.settings.lapisCenterHeight = (int)f;
            break;
         case 209:
            this.settings.lapisSpread = (int)f;
      }

      if (n >= 100 && n < 116) {
         Gui gui = this.pageList.getComponent(n - 100 + 132);
         if (gui != null) {
            ((GuiTextField)gui).setText(this.formatValue(n, f));
         }
      }

      if (!this.settings.equals(this.defaultSettings)) {
         this.setSettingsChanged(true);
      }
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         switch (guiButton.id) {
            case 300:
               this.parentScreen.chunkProviderSettingsJson = this.settings.toString();
               this.mc.displayGuiScreen(this.parentScreen);
               break;
            case 301:
               for (int i = 0; i < this.pageList.getSize(); i++) {
                  GuiPageButtonList.GuiEntry guiEntry = this.pageList.getListEntry(i);
                  Gui leftComponent = guiEntry.getLeftComponent();
                  if (leftComponent instanceof GuiButton) {
                     GuiButton guiButton2 = (GuiButton)leftComponent;
                     if (guiButton2 instanceof GuiSlider) {
                        float f = ((GuiSlider)guiButton2).getSliderPosition() * (0.75F + this.random.nextFloat() * 0.5F)
                           + (this.random.nextFloat() * 0.1F - 0.05F);
                        ((GuiSlider)guiButton2).setSliderPosition(MathHelper.clamp_float(f, 0.0F, 1.0F));
                     } else if (guiButton2 instanceof GuiListButton) {
                        ((GuiListButton)guiButton2).setValue(this.random.nextBoolean());
                     }
                  }

                  Gui rightComponent = guiEntry.getRightComponent();
                  if (rightComponent instanceof GuiButton) {
                     GuiButton guiButton3 = (GuiButton)rightComponent;
                     if (guiButton3 instanceof GuiSlider) {
                        float f2 = ((GuiSlider)guiButton3).getSliderPosition() * (0.75F + this.random.nextFloat() * 0.5F)
                           + (this.random.nextFloat() * 0.1F - 0.05F);
                        ((GuiSlider)guiButton3).setSliderPosition(MathHelper.clamp_float(f2, 0.0F, 1.0F));
                     } else if (guiButton3 instanceof GuiListButton) {
                        ((GuiListButton)guiButton3).setValue(this.random.nextBoolean());
                     }
                  }
               }

               return;
            case 302:
               this.pageList.previousPage();
               this.updatePageButtons();
               break;
            case 303:
               this.pageList.nextPage();
               this.updatePageButtons();
               break;
            case 304:
               if (this.settingsChanged) {
                  this.showConfirmation(304);
               }
               break;
            case 305:
               this.mc.displayGuiScreen(new GuiScreenCustomizePresets(this));
               break;
            case 306:
               this.handleConfirmation();
               break;
            case 307:
               this.pendingConfirmationAction = 0;
               this.handleConfirmation();
         }
      }
   }

   private void initPageList() {
      GuiPageButtonList.GuiListEntry[] guiListEntryArray = new GuiPageButtonList.GuiListEntry[]{
         new GuiPageButtonList.GuiSlideEntry(160, I18n.format("createWorld.customize.custom.seaLevel"), true, this, 1.0F, 255.0F, this.settings.seaLevel),
         new GuiPageButtonList.GuiButtonEntry(148, I18n.format("createWorld.customize.custom.useCaves"), true, this.settings.useCaves),
         new GuiPageButtonList.GuiButtonEntry(150, I18n.format("createWorld.customize.custom.useStrongholds"), true, this.settings.useStrongholds),
         new GuiPageButtonList.GuiButtonEntry(151, I18n.format("createWorld.customize.custom.useVillages"), true, this.settings.useVillages),
         new GuiPageButtonList.GuiButtonEntry(152, I18n.format("createWorld.customize.custom.useMineShafts"), true, this.settings.useMineShafts),
         new GuiPageButtonList.GuiButtonEntry(153, I18n.format("createWorld.customize.custom.useTemples"), true, this.settings.useTemples),
         new GuiPageButtonList.GuiButtonEntry(210, I18n.format("createWorld.customize.custom.useMonuments"), true, this.settings.useMonuments),
         new GuiPageButtonList.GuiButtonEntry(154, I18n.format("createWorld.customize.custom.useRavines"), true, this.settings.useRavines),
         new GuiPageButtonList.GuiButtonEntry(149, I18n.format("createWorld.customize.custom.useDungeons"), true, this.settings.useDungeons),
         new GuiPageButtonList.GuiSlideEntry(
            157, I18n.format("createWorld.customize.custom.dungeonChance"), true, this, 1.0F, 100.0F, this.settings.dungeonChance
         ),
         new GuiPageButtonList.GuiButtonEntry(155, I18n.format("createWorld.customize.custom.useWaterLakes"), true, this.settings.useWaterLakes),
         new GuiPageButtonList.GuiSlideEntry(
            158, I18n.format("createWorld.customize.custom.waterLakeChance"), true, this, 1.0F, 100.0F, this.settings.waterLakeChance
         ),
         new GuiPageButtonList.GuiButtonEntry(156, I18n.format("createWorld.customize.custom.useLavaLakes"), true, this.settings.useLavaLakes),
         new GuiPageButtonList.GuiSlideEntry(
            159, I18n.format("createWorld.customize.custom.lavaLakeChance"), true, this, 10.0F, 100.0F, this.settings.lavaLakeChance
         ),
         new GuiPageButtonList.GuiButtonEntry(161, I18n.format("createWorld.customize.custom.useLavaOceans"), true, this.settings.useLavaOceans),
         new GuiPageButtonList.GuiSlideEntry(162, I18n.format("createWorld.customize.custom.fixedBiome"), true, this, -1.0F, 37.0F, this.settings.fixedBiome),
         new GuiPageButtonList.GuiSlideEntry(163, I18n.format("createWorld.customize.custom.biomeSize"), true, this, 1.0F, 8.0F, this.settings.biomeSize),
         new GuiPageButtonList.GuiSlideEntry(164, I18n.format("createWorld.customize.custom.riverSize"), true, this, 1.0F, 5.0F, this.settings.riverSize)
      };
      GuiPageButtonList.GuiListEntry[] guiListEntryArray2 = new GuiPageButtonList.GuiListEntry[]{
         new GuiPageButtonList.GuiLabelEntry(416, I18n.format("tile.dirt.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(165, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.dirtSize),
         new GuiPageButtonList.GuiSlideEntry(166, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.dirtCount),
         new GuiPageButtonList.GuiSlideEntry(167, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.dirtMinHeight),
         new GuiPageButtonList.GuiSlideEntry(168, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.dirtMaxHeight),
         new GuiPageButtonList.GuiLabelEntry(417, I18n.format("tile.gravel.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(169, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.gravelSize),
         new GuiPageButtonList.GuiSlideEntry(170, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.gravelCount),
         new GuiPageButtonList.GuiSlideEntry(
            171, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.gravelMinHeight
         ),
         new GuiPageButtonList.GuiSlideEntry(
            172, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.gravelMaxHeight
         ),
         new GuiPageButtonList.GuiLabelEntry(418, I18n.format("tile.stone.granite.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(173, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.graniteSize),
         new GuiPageButtonList.GuiSlideEntry(174, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.graniteCount),
         new GuiPageButtonList.GuiSlideEntry(
            175, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.graniteMinHeight
         ),
         new GuiPageButtonList.GuiSlideEntry(
            176, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.graniteMaxHeight
         ),
         new GuiPageButtonList.GuiLabelEntry(419, I18n.format("tile.stone.diorite.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(177, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.dioriteSize),
         new GuiPageButtonList.GuiSlideEntry(178, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.dioriteCount),
         new GuiPageButtonList.GuiSlideEntry(
            179, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.dioriteMinHeight
         ),
         new GuiPageButtonList.GuiSlideEntry(
            180, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.dioriteMaxHeight
         ),
         new GuiPageButtonList.GuiLabelEntry(420, I18n.format("tile.stone.andesite.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(181, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.andesiteSize),
         new GuiPageButtonList.GuiSlideEntry(182, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.andesiteCount),
         new GuiPageButtonList.GuiSlideEntry(
            183, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.andesiteMinHeight
         ),
         new GuiPageButtonList.GuiSlideEntry(
            184, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.andesiteMaxHeight
         ),
         new GuiPageButtonList.GuiLabelEntry(421, I18n.format("tile.oreCoal.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(185, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.coalSize),
         new GuiPageButtonList.GuiSlideEntry(186, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.coalCount),
         new GuiPageButtonList.GuiSlideEntry(187, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.coalMinHeight),
         new GuiPageButtonList.GuiSlideEntry(189, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.coalMaxHeight),
         new GuiPageButtonList.GuiLabelEntry(422, I18n.format("tile.oreIron.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(190, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.ironSize),
         new GuiPageButtonList.GuiSlideEntry(191, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.ironCount),
         new GuiPageButtonList.GuiSlideEntry(192, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.ironMinHeight),
         new GuiPageButtonList.GuiSlideEntry(193, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.ironMaxHeight),
         new GuiPageButtonList.GuiLabelEntry(423, I18n.format("tile.oreGold.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(194, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.goldSize),
         new GuiPageButtonList.GuiSlideEntry(195, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.goldCount),
         new GuiPageButtonList.GuiSlideEntry(196, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.goldMinHeight),
         new GuiPageButtonList.GuiSlideEntry(197, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.goldMaxHeight),
         new GuiPageButtonList.GuiLabelEntry(424, I18n.format("tile.oreRedstone.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(198, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.redstoneSize),
         new GuiPageButtonList.GuiSlideEntry(199, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.redstoneCount),
         new GuiPageButtonList.GuiSlideEntry(
            200, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.redstoneMinHeight
         ),
         new GuiPageButtonList.GuiSlideEntry(
            201, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.redstoneMaxHeight
         ),
         new GuiPageButtonList.GuiLabelEntry(425, I18n.format("tile.oreDiamond.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(202, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.diamondSize),
         new GuiPageButtonList.GuiSlideEntry(203, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.diamondCount),
         new GuiPageButtonList.GuiSlideEntry(
            204, I18n.format("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.settings.diamondMinHeight
         ),
         new GuiPageButtonList.GuiSlideEntry(
            205, I18n.format("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.settings.diamondMaxHeight
         ),
         new GuiPageButtonList.GuiLabelEntry(426, I18n.format("tile.oreLapis.name"), false),
         null,
         new GuiPageButtonList.GuiSlideEntry(206, I18n.format("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.settings.lapisSize),
         new GuiPageButtonList.GuiSlideEntry(207, I18n.format("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.settings.lapisCount),
         new GuiPageButtonList.GuiSlideEntry(
            208, I18n.format("createWorld.customize.custom.center"), false, this, 0.0F, 255.0F, this.settings.lapisCenterHeight
         ),
         new GuiPageButtonList.GuiSlideEntry(209, I18n.format("createWorld.customize.custom.spread"), false, this, 0.0F, 255.0F, this.settings.lapisSpread)
      };
      GuiPageButtonList.GuiListEntry[] guiListEntryArray3 = new GuiPageButtonList.GuiListEntry[]{
         new GuiPageButtonList.GuiSlideEntry(
            100, I18n.format("createWorld.customize.custom.mainNoiseScaleX"), false, this, 1.0F, 5000.0F, this.settings.mainNoiseScaleX
         ),
         new GuiPageButtonList.GuiSlideEntry(
            101, I18n.format("createWorld.customize.custom.mainNoiseScaleY"), false, this, 1.0F, 5000.0F, this.settings.mainNoiseScaleY
         ),
         new GuiPageButtonList.GuiSlideEntry(
            102, I18n.format("createWorld.customize.custom.mainNoiseScaleZ"), false, this, 1.0F, 5000.0F, this.settings.mainNoiseScaleZ
         ),
         new GuiPageButtonList.GuiSlideEntry(
            103, I18n.format("createWorld.customize.custom.depthNoiseScaleX"), false, this, 1.0F, 2000.0F, this.settings.depthNoiseScaleX
         ),
         new GuiPageButtonList.GuiSlideEntry(
            104, I18n.format("createWorld.customize.custom.depthNoiseScaleZ"), false, this, 1.0F, 2000.0F, this.settings.depthNoiseScaleZ
         ),
         new GuiPageButtonList.GuiSlideEntry(
            105, I18n.format("createWorld.customize.custom.depthNoiseScaleExponent"), false, this, 0.01F, 20.0F, this.settings.depthNoiseScaleExponent
         ),
         new GuiPageButtonList.GuiSlideEntry(106, I18n.format("createWorld.customize.custom.baseSize"), false, this, 1.0F, 25.0F, this.settings.baseSize),
         new GuiPageButtonList.GuiSlideEntry(
            107, I18n.format("createWorld.customize.custom.coordinateScale"), false, this, 1.0F, 6000.0F, this.settings.coordinateScale
         ),
         new GuiPageButtonList.GuiSlideEntry(
            108, I18n.format("createWorld.customize.custom.heightScale"), false, this, 1.0F, 6000.0F, this.settings.heightScale
         ),
         new GuiPageButtonList.GuiSlideEntry(109, I18n.format("createWorld.customize.custom.stretchY"), false, this, 0.01F, 50.0F, this.settings.stretchY),
         new GuiPageButtonList.GuiSlideEntry(
            110, I18n.format("createWorld.customize.custom.upperLimitScale"), false, this, 1.0F, 5000.0F, this.settings.upperLimitScale
         ),
         new GuiPageButtonList.GuiSlideEntry(
            111, I18n.format("createWorld.customize.custom.lowerLimitScale"), false, this, 1.0F, 5000.0F, this.settings.lowerLimitScale
         ),
         new GuiPageButtonList.GuiSlideEntry(
            112, I18n.format("createWorld.customize.custom.biomeDepthWeight"), false, this, 1.0F, 20.0F, this.settings.biomeDepthWeight
         ),
         new GuiPageButtonList.GuiSlideEntry(
            113, I18n.format("createWorld.customize.custom.biomeDepthOffset"), false, this, 0.0F, 20.0F, this.settings.biomeDepthOffset
         ),
         new GuiPageButtonList.GuiSlideEntry(
            114, I18n.format("createWorld.customize.custom.biomeScaleWeight"), false, this, 1.0F, 20.0F, this.settings.biomeScaleWeight
         ),
         new GuiPageButtonList.GuiSlideEntry(
            115, I18n.format("createWorld.customize.custom.biomeScaleOffset"), false, this, 0.0F, 20.0F, this.settings.biomeScaleOffset
         )
      };
      GuiPageButtonList.GuiListEntry[] guiListEntryArray4 = new GuiPageButtonList.GuiListEntry[]{
         new GuiPageButtonList.GuiLabelEntry(400, I18n.format("createWorld.customize.custom.mainNoiseScaleX") + ":", false),
         new GuiPageButtonList.EditBoxEntry(132, String.format("%5.3f", this.settings.mainNoiseScaleX), false, this.predicate),
         new GuiPageButtonList.GuiLabelEntry(401, I18n.format("createWorld.customize.custom.mainNoiseScaleY") + ":", false),
         new GuiPageButtonList.EditBoxEntry(133, String.format("%5.3f", this.settings.mainNoiseScaleY), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(402, I18n.format("createWorld.customize.custom.mainNoiseScaleZ") + ":", false),
         new GuiPageButtonList.EditBoxEntry(134, String.format("%5.3f", this.settings.mainNoiseScaleZ), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(403, I18n.format("createWorld.customize.custom.depthNoiseScaleX") + ":", false),
         new GuiPageButtonList.EditBoxEntry(135, String.format("%5.3f", this.settings.depthNoiseScaleX), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(404, I18n.format("createWorld.customize.custom.depthNoiseScaleZ") + ":", false),
         new GuiPageButtonList.EditBoxEntry(136, String.format("%5.3f", this.settings.depthNoiseScaleZ), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(405, I18n.format("createWorld.customize.custom.depthNoiseScaleExponent") + ":", false),
         new GuiPageButtonList.EditBoxEntry(137, String.format("%2.3f", this.settings.depthNoiseScaleExponent), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(406, I18n.format("createWorld.customize.custom.baseSize") + ":", false),
         new GuiPageButtonList.EditBoxEntry(138, String.format("%2.3f", this.settings.baseSize), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(407, I18n.format("createWorld.customize.custom.coordinateScale") + ":", false),
         new GuiPageButtonList.EditBoxEntry(139, String.format("%5.3f", this.settings.coordinateScale), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(408, I18n.format("createWorld.customize.custom.heightScale") + ":", false),
         new GuiPageButtonList.EditBoxEntry(140, String.format("%5.3f", this.settings.heightScale), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(409, I18n.format("createWorld.customize.custom.stretchY") + ":", false),
         new GuiPageButtonList.EditBoxEntry(141, String.format("%2.3f", this.settings.stretchY), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(410, I18n.format("createWorld.customize.custom.upperLimitScale") + ":", false),
         new GuiPageButtonList.EditBoxEntry(142, String.format("%5.3f", this.settings.upperLimitScale), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(411, I18n.format("createWorld.customize.custom.lowerLimitScale") + ":", false),
         new GuiPageButtonList.EditBoxEntry(143, String.format("%5.3f", this.settings.lowerLimitScale), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(412, I18n.format("createWorld.customize.custom.biomeDepthWeight") + ":", false),
         new GuiPageButtonList.EditBoxEntry(144, String.format("%2.3f", this.settings.biomeDepthWeight), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(413, I18n.format("createWorld.customize.custom.biomeDepthOffset") + ":", false),
         new GuiPageButtonList.EditBoxEntry(145, String.format("%2.3f", this.settings.biomeDepthOffset), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(414, I18n.format("createWorld.customize.custom.biomeScaleWeight") + ":", false),
         new GuiPageButtonList.EditBoxEntry(146, String.format("%2.3f", this.settings.biomeScaleWeight), false, this.predicate::test),
         new GuiPageButtonList.GuiLabelEntry(415, I18n.format("createWorld.customize.custom.biomeScaleOffset") + ":", false),
         new GuiPageButtonList.EditBoxEntry(147, String.format("%2.3f", this.settings.biomeScaleOffset), false, this.predicate::test)
      };
      this.pageList = new GuiPageButtonList(this.mc, this.width, this.height, 32, this.height - 32, 25, this, guiListEntryArray, guiListEntryArray2, guiListEntryArray3, guiListEntryArray4);

      for (int i = 0; i < 4; i++) {
         this.pageNames[i] = I18n.format("createWorld.customize.custom.page" + i);
      }

      this.updatePageButtons();
   }

   @Override
   public void setEntryValue(int n, boolean flag) {
      switch (n) {
         case 148:
            this.settings.useCaves = flag;
            break;
         case 149:
            this.settings.useDungeons = flag;
            break;
         case 150:
            this.settings.useStrongholds = flag;
            break;
         case 151:
            this.settings.useVillages = flag;
            break;
         case 152:
            this.settings.useMineShafts = flag;
            break;
         case 153:
            this.settings.useTemples = flag;
            break;
         case 154:
            this.settings.useRavines = flag;
            break;
         case 155:
            this.settings.useWaterLakes = flag;
            break;
         case 156:
            this.settings.useLavaLakes = flag;
            break;
         case 161:
            this.settings.useLavaOceans = flag;
            break;
         case 210:
            this.settings.useMonuments = flag;
      }

      if (!this.settings.equals(this.defaultSettings)) {
         this.setSettingsChanged(true);
      }
   }

   private void handleConfirmation() throws IOException {
      switch (this.pendingConfirmationAction) {
         case 300:
            this.actionPerformed((GuiListButton)this.pageList.getComponent(300));
            break;
         case 304:
            this.resetSettingsToDefaults();
      }

      this.pendingConfirmationAction = 0;
      this.ignoreNextMouseRelease = true;
      this.setConfirmationVisible(false);
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.pageList.handleMouseInput();
   }

   private void adjustFocusedValue(float f) {
      Gui activeComponent = this.pageList.getActiveComponent();
      if (activeComponent instanceof GuiTextField) {
         float f2 = f;
         if (GuiScreen.isShiftKeyDown()) {
            f2 = f * 0.1F;
            if (GuiScreen.isCtrlKeyDown()) {
               f2 *= 0.1F;
            }
         } else if (GuiScreen.isCtrlKeyDown()) {
            f2 = f * 10.0F;
            if (GuiScreen.isAltKeyDown()) {
               f2 *= 10.0F;
            }
         }

         GuiTextField guiTextField = (GuiTextField)activeComponent;
         Float floatValue = Floats.tryParse(guiTextField.getText());
         if (floatValue != null) {
            floatValue = floatValue + f2;
            int id = guiTextField.getId();
            String string = this.formatValue(guiTextField.getId(), floatValue);
            guiTextField.setText(string);
            this.setEntryValue(id, string);
         }
      }
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      super.mouseClicked(n, n2, n3);
      if (this.pendingConfirmationAction == 0 && !this.ignoreNextMouseRelease) {
         this.pageList.mouseClicked(n, n2, n3);
      }
   }

   private String formatValue(int n, float f) {
      switch (n) {
         case 100:
         case 101:
         case 102:
         case 103:
         case 104:
         case 107:
         case 108:
         case 110:
         case 111:
         case 132:
         case 133:
         case 134:
         case 135:
         case 136:
         case 139:
         case 140:
         case 142:
         case 143:
            return String.format("%5.3f", f);
         case 105:
         case 106:
         case 109:
         case 112:
         case 113:
         case 114:
         case 115:
         case 137:
         case 138:
         case 141:
         case 144:
         case 145:
         case 146:
         case 147:
            return String.format("%2.3f", f);
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         case 123:
         case 124:
         case 125:
         case 126:
         case 127:
         case 128:
         case 129:
         case 130:
         case 131:
         case 148:
         case 149:
         case 150:
         case 151:
         case 152:
         case 153:
         case 154:
         case 155:
         case 156:
         case 157:
         case 158:
         case 159:
         case 160:
         case 161:
         default:
            return String.format("%d", (int)f);
         case 162:
            if (f < 0.0F) {
               return I18n.format("gui.all");
            } else if ((int)f >= BiomeGenBase.hell.biomeID) {
               BiomeGenBase biomeGenBase = BiomeGenBase.getBiomeGenArray()[(int)f + 2];
               return biomeGenBase != null ? biomeGenBase.biomeName : "?";
            } else {
               BiomeGenBase biomeGenBase2 = BiomeGenBase.getBiomeGenArray()[(int)f];
               return biomeGenBase2 != null ? biomeGenBase2.biomeName : "?";
            }
      }
   }

   @Override
   public void initGui() {
      int n = 0;
      int n2 = 0;
      if (this.pageList != null) {
         n = this.pageList.getPage();
         n2 = this.pageList.getAmountScrolled();
      }

      this.title = I18n.format("options.customizeTitle");
      this.buttonList.clear();
      this.buttonList.add(this.previousButton = new GuiButton(302, 20, 5, 80, 20, I18n.format("createWorld.customize.custom.prev")));
      this.buttonList.add(this.nextButton = new GuiButton(303, this.width - 100, 5, 80, 20, I18n.format("createWorld.customize.custom.next")));
      this.buttonList
         .add(this.defaultsButton = new GuiButton(304, this.width / 2 - 187, this.height - 27, 90, 20, I18n.format("createWorld.customize.custom.defaults")));
      this.buttonList
         .add(this.randomizeButton = new GuiButton(301, this.width / 2 - 92, this.height - 27, 90, 20, I18n.format("createWorld.customize.custom.randomize")));
      this.buttonList
         .add(this.presetsButton = new GuiButton(305, this.width / 2 + 3, this.height - 27, 90, 20, I18n.format("createWorld.customize.custom.presets")));
      this.buttonList.add(this.doneButton = new GuiButton(300, this.width / 2 + 98, this.height - 27, 90, 20, I18n.format("gui.done")));
      this.defaultsButton.enabled = this.settingsChanged;
      this.confirmYesButton = new GuiButton(306, this.width / 2 - 55, 160, 50, 20, I18n.format("gui.yes"));
      this.confirmYesButton.visible = false;
      this.buttonList.add(this.confirmYesButton);
      this.confirmNoButton = new GuiButton(307, this.width / 2 + 5, 160, 50, 20, I18n.format("gui.no"));
      this.confirmNoButton.visible = false;
      this.buttonList.add(this.confirmNoButton);
      if (this.pendingConfirmationAction != 0) {
         this.confirmYesButton.visible = true;
         this.confirmNoButton.visible = true;
      }

      this.initPageList();
      if (n != 0) {
         this.pageList.setPage(n);
         this.pageList.scrollBy(n2);
         this.updatePageButtons();
      }
   }

   @Override
   public String getText(int n, String string, float f) {
      return string + ": " + this.formatValue(n, f);
   }

   private void setConfirmationVisible(boolean flag) {
      this.confirmYesButton.visible = flag;
      this.confirmNoButton.visible = flag;
      this.randomizeButton.enabled = !flag;
      this.doneButton.enabled = !flag;
      this.previousButton.enabled = !flag;
      this.nextButton.enabled = !flag;
      this.defaultsButton.enabled = this.settingsChanged && !flag;
      this.presetsButton.enabled = !flag;
      this.pageList.setButtonsEnabled(!flag);
   }

   public void loadSettingsJson(String string) {
      if (string != null && !string.isEmpty()) {
         this.settings = ChunkProviderSettings.Factory.jsonToFactory(string);
      } else {
         this.settings = new ChunkProviderSettings.Factory();
      }
   }

   private void resetSettingsToDefaults() {
      this.settings.setDefaults();
      this.initPageList();
      this.setSettingsChanged(false);
   }

   @Override
   public void setEntryValue(int n, String string) {
      float f = 0.0F;

      try {
         f = Float.parseFloat(string);
      } catch (NumberFormatException numberFormatException) {
      }

      float f2 = 0.0F;
      switch (n) {
         case 132:
            f2 = this.settings.mainNoiseScaleX = MathHelper.clamp_float(f, 1.0F, 5000.0F);
            break;
         case 133:
            f2 = this.settings.mainNoiseScaleY = MathHelper.clamp_float(f, 1.0F, 5000.0F);
            break;
         case 134:
            f2 = this.settings.mainNoiseScaleZ = MathHelper.clamp_float(f, 1.0F, 5000.0F);
            break;
         case 135:
            f2 = this.settings.depthNoiseScaleX = MathHelper.clamp_float(f, 1.0F, 2000.0F);
            break;
         case 136:
            f2 = this.settings.depthNoiseScaleZ = MathHelper.clamp_float(f, 1.0F, 2000.0F);
            break;
         case 137:
            f2 = this.settings.depthNoiseScaleExponent = MathHelper.clamp_float(f, 0.01F, 20.0F);
            break;
         case 138:
            f2 = this.settings.baseSize = MathHelper.clamp_float(f, 1.0F, 25.0F);
            break;
         case 139:
            f2 = this.settings.coordinateScale = MathHelper.clamp_float(f, 1.0F, 6000.0F);
            break;
         case 140:
            f2 = this.settings.heightScale = MathHelper.clamp_float(f, 1.0F, 6000.0F);
            break;
         case 141:
            f2 = this.settings.stretchY = MathHelper.clamp_float(f, 0.01F, 50.0F);
            break;
         case 142:
            f2 = this.settings.upperLimitScale = MathHelper.clamp_float(f, 1.0F, 5000.0F);
            break;
         case 143:
            f2 = this.settings.lowerLimitScale = MathHelper.clamp_float(f, 1.0F, 5000.0F);
            break;
         case 144:
            f2 = this.settings.biomeDepthWeight = MathHelper.clamp_float(f, 1.0F, 20.0F);
            break;
         case 145:
            f2 = this.settings.biomeDepthOffset = MathHelper.clamp_float(f, 0.0F, 20.0F);
            break;
         case 146:
            f2 = this.settings.biomeScaleWeight = MathHelper.clamp_float(f, 1.0F, 20.0F);
            break;
         case 147:
            f2 = this.settings.biomeScaleOffset = MathHelper.clamp_float(f, 0.0F, 20.0F);
      }

      if (f2 != f && f != 0.0F) {
         ((GuiTextField)this.pageList.getComponent(n)).setText(this.formatValue(n, f2));
      }

      ((GuiSlider)this.pageList.getComponent(n - 132 + 100)).setSliderValue(f2, false);
      if (!this.settings.equals(this.defaultSettings)) {
         this.setSettingsChanged(true);
      }
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      super.keyTyped(c, n);
      if (this.pendingConfirmationAction == 0) {
         switch (n) {
            case 200:
               this.adjustFocusedValue(1.0F);
               break;
            case 208:
               this.adjustFocusedValue(-1.0F);
               break;
            default:
               this.pageList.handleKeyTyped(c, n);
         }
      }
   }

   public GuiCustomizeWorldScreen(GuiScreen guiScreen, String string) {
      this.pageText = "Page 1 of 3";
      this.pageName = "Basic Settings";
      this.pageNames = new String[4];
      this.settingsChanged = false;
      this.pendingConfirmationAction = 0;
      this.ignoreNextMouseRelease = false;
      this.predicate = string2 -> {
         Float floatValue = Floats.tryParse(string2);
         return string2.isEmpty() || floatValue != null && Floats.isFinite(floatValue) && floatValue >= 0.0F;
      };
      this.defaultSettings = new ChunkProviderSettings.Factory();
      this.random = new Random();
      this.parentScreen = (GuiCreateWorld)guiScreen;
      this.loadSettingsJson(string);
   }

   private void setSettingsChanged(boolean flag) {
      this.settingsChanged = flag;
      this.defaultsButton.enabled = flag;
   }
}
