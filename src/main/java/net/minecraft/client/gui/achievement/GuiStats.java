package net.minecraft.client.gui.achievement;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatCrafting;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatList;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiStats extends GuiScreen implements IProgressMeter {
   private StatFileWriter statWriter;
   public GuiScreen parentScreen;
   private GuiStats.StatsMobsList mobStats;
   private boolean doesGuiPauseGame;
   private GuiStats.StatsItem itemStats;
   private GuiSlot displaySlot;
   private GuiStats.StatsBlock blockStats;
   public String screenTitle = "Select world";
   private GuiStats.StatsGeneral generalStats;

   public void createStatsTabs() {
      this.generalStats = new GuiStats.StatsGeneral(this.mc);
      this.generalStats.registerScrollButtons(1, 1);
      this.itemStats = new GuiStats.StatsItem(this.mc);
      this.itemStats.registerScrollButtons(1, 1);
      this.blockStats = new GuiStats.StatsBlock(this.mc);
      this.blockStats.registerScrollButtons(1, 1);
      this.mobStats = new GuiStats.StatsMobsList(this.mc);
      this.mobStats.registerScrollButtons(1, 1);
   }

   public static void handleGuiStats(GuiStats guiStats, int n, int n2, Item item) {
      guiStats.drawStatsScreen(n, n2, item);
   }

   public GuiStats(GuiScreen parentScreen, StatFileWriter statWriter) {
      this.doesGuiPauseGame = true;
      this.parentScreen = parentScreen;
      this.statWriter = statWriter;
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      if (this.displaySlot != null) {
         this.displaySlot.handleMouseInput();
      }
   }

   @Override
   public void doneLoading() {
      if (this.doesGuiPauseGame) {
         this.createStatsTabs();
         this.createButtons();
         this.displaySlot = this.generalStats;
         this.doesGuiPauseGame = false;
      }
   }

   public static void handleGuiStats(GuiStats guiStats, int n, int n2, int n3, int n4) {
      guiStats.drawSprite(n, n2, n3, n4);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return !this.doesGuiPauseGame;
   }

   public static StatFileWriter statWriterOf(GuiStats guiStats) {
      return guiStats.statWriter;
   }

   private void drawButtonBackground(int n, int n2) {
      this.drawSprite(n, n2, 0, 0);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (guiButton.id == 1) {
            this.displaySlot = this.generalStats;
         } else if (guiButton.id == 3) {
            this.displaySlot = this.itemStats;
         } else if (guiButton.id == 2) {
            this.displaySlot = this.blockStats;
         } else if (guiButton.id == 4) {
            this.displaySlot = this.mobStats;
         } else {
            this.displaySlot.actionPerformed(guiButton);
         }
      }
   }

   private void drawStatsScreen(int n, int n2, Item item) {
      this.drawButtonBackground(n + 1, n2 + 1);
      GlStateManager.enableRescaleNormal();
      GL11.glPushMatrix();
      GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
      this.itemRender.renderItemIntoGUI(new ItemStack(item, 1, 0), n + 2, n2 + 2);
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      GlStateManager.disableRescaleNormal();
   }

   public void createButtons() {
      this.buttonList.add(new GuiButton(0, this.width / 2 + 4, this.height - 28, 150, 20, I18n.format("gui.done")));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 160, this.height - 52, 80, 20, I18n.format("stat.generalButton")));
      GuiButton guiButton;
      this.buttonList.add(guiButton = new GuiButton(2, this.width / 2 - 80, this.height - 52, 80, 20, I18n.format("stat.blocksButton")));
      GuiButton guiButton2;
      this.buttonList.add(guiButton2 = new GuiButton(3, this.width / 2, this.height - 52, 80, 20, I18n.format("stat.itemsButton")));
      GuiButton guiButton3;
      this.buttonList.add(guiButton3 = new GuiButton(4, this.width / 2 + 80, this.height - 52, 80, 20, I18n.format("stat.mobsButton")));
      if (this.blockStats.getSize() == 0) {
         guiButton.enabled = false;
      }

      if (this.itemStats.getSize() == 0) {
         guiButton2.enabled = false;
      }

      if (this.mobStats.getSize() == 0) {
         guiButton3.enabled = false;
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      if (this.doesGuiPauseGame) {
         this.drawDefaultBackground();
         this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
         this.drawCenteredString(
            this.fontRendererObj,
            lanSearchStates[(int)(Sys.getTime() * 1000L / Sys.getTimerResolution() / 150L % lanSearchStates.length)],
            this.width / 2,
            this.height / 2 + this.fontRendererObj.getHeight() * 2,
            16777215
         );
      } else {
         this.displaySlot.drawScreen(n, n2, f);
         this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 20, 16777215);
         super.drawScreen(n, n2, f);
      }
   }

   @Override
   public void initGui() {
      this.screenTitle = I18n.format("gui.stats");
      this.doesGuiPauseGame = true;
      this.mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.REQUEST_STATS));
   }

   private void drawSprite(int n, int n2, int n3, int n4) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(Gui.statIcons);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(n + 0, n2 + 18, Gui.zLevel).tex((n3 + 0) * 0.0078125F, (n4 + 18) * 0.0078125F).endVertex();
      worldRenderer.pos(n + 18, n2 + 18, Gui.zLevel).tex((n3 + 18) * 0.0078125F, (n4 + 18) * 0.0078125F).endVertex();
      worldRenderer.pos(n + 18, n2 + 0, Gui.zLevel).tex((n3 + 18) * 0.0078125F, (n4 + 0) * 0.0078125F).endVertex();
      worldRenderer.pos(n + 0, n2 + 0, Gui.zLevel).tex((n3 + 0) * 0.0078125F, (n4 + 0) * 0.0078125F).endVertex();
      tessellator.draw();
   }

   public abstract class Stats extends GuiSlot {
      public List<StatCrafting> statsHolder;
      public Comparator<StatCrafting> statSorter;
      public int sortDirection;
      public int sortedColumn;
      public int hoveredColumn = -1;

      @Override
      public void drawHoverTooltip(int n, int n2) {
         if (n2 >= this.top && n2 <= this.bottom) {
            int n3 = this.getSlotIndexFromScreenCoords(n, n2);
            int n4 = this.width / 2 - 92 - 16;
            if (n3 >= 0) {
               if (n < n4 + 40 || n > n4 + 40 + 20) {
                  return;
               }

               StatCrafting statCrafting = this.getStat(n3);
               this.drawItemTooltip(statCrafting, n, n2);
            } else {
               String string;
               if (n >= n4 + 115 - 18 && n <= n4 + 115) {
                  string = this.getColumnLabel(0);
               } else if (n >= n4 + 165 - 18 && n <= n4 + 165) {
                  string = this.getColumnLabel(1);
               } else {
                  if (n < n4 + 215 - 18 || n > n4 + 215) {
                     return;
                  }

                  string = this.getColumnLabel(2);
               }

               string = ("" + I18n.format(string)).trim();
               if (!string.isEmpty()) {
                  int n5 = n + 12;
                  int n6 = n2 - 12;
                  int n7 = GuiStats.this.fontRendererObj.calculateNumber(string);
                  GuiStats.this.drawGradientRect(n5 - 3, n6 - 3, n5 + n7 + 3, n6 + 8 + 3, -1073741824, -1073741824);
                  GuiStats.this.fontRendererObj.drawStringWithShadow(string, n5, n6, -1);
               }
            }
         }
      }

      public abstract String getColumnLabel(int n);

      public void drawStatValue(StatBase statBase, int n, int n2, boolean flag) {
         if (statBase != null) {
            String string = statBase.format(GuiStats.statWriterOf(GuiStats.this).readStat(statBase));
            GuiStats.this.drawString(
               GuiStats.this.fontRendererObj, string, n - GuiStats.this.fontRendererObj.calculateNumber(string), n2 + 5, flag ? 16777215 : 9474192
            );
         } else {
            String string2 = "-";
            GuiStats.this.drawString(
               GuiStats.this.fontRendererObj, string2, n - GuiStats.this.fontRendererObj.calculateNumber(string2), n2 + 5, flag ? 16777215 : 9474192
            );
         }
      }

      public Stats(Minecraft mc2) {
         super(mc2, GuiStats.this.width, GuiStats.this.height, 32, GuiStats.this.height - 64, 20);
         this.sortedColumn = -1;
         this.setShowSelectionBox(false);
         this.setHasListHeader(true, 20);
      }

      @Override
      public void drawBackground() {
         GuiStats.this.drawDefaultBackground();
      }

      @Override
      public void drawListHeader(int n, int n2, Tessellator tessellator) {
         if (!Mouse.isButtonDown(0)) {
            this.hoveredColumn = -1;
         }

         if (this.hoveredColumn == 0) {
            GuiStats.handleGuiStats(GuiStats.this, n + 115 - 18, n2 + 1, 0, 0);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 115 - 18, n2 + 1, 0, 18);
         }

         if (this.hoveredColumn == 1) {
            GuiStats.handleGuiStats(GuiStats.this, n + 165 - 18, n2 + 1, 0, 0);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 165 - 18, n2 + 1, 0, 18);
         }

         if (this.hoveredColumn == 2) {
            GuiStats.handleGuiStats(GuiStats.this, n + 215 - 18, n2 + 1, 0, 0);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 215 - 18, n2 + 1, 0, 18);
         }

         if (this.sortedColumn != -1) {
            int n3 = 79;
            int n4 = 18;
            if (this.sortedColumn == 1) {
               n3 = 129;
            } else if (this.sortedColumn == 2) {
               n3 = 179;
            }

            if (this.sortDirection == 1) {
               n4 = 36;
            }

            GuiStats.handleGuiStats(GuiStats.this, n + n3, n2 + 1, n4, 0);
         }
      }

      @Override
      public final int getSize() {
         return this.statsHolder.size();
      }

      public final StatCrafting getStat(int n) {
         return (StatCrafting)this.statsHolder.get(n);
      }

      public void setSortColumn(int n) {
         if (n != this.sortedColumn) {
            this.sortedColumn = n;
            this.sortDirection = -1;
         } else if (this.sortDirection == -1) {
            this.sortDirection = 1;
         } else {
            this.sortedColumn = -1;
            this.sortDirection = 0;
         }

         Collections.sort(this.statsHolder, this.statSorter);
      }

      public void drawItemTooltip(StatCrafting statCrafting, int n, int n2) {
         if (statCrafting != null) {
            Item item = statCrafting.getItem();
            ItemStack itemStack = new ItemStack(item);
            String unlocalizedName = itemStack.getUnlocalizedName();
            String string = ("" + I18n.format(unlocalizedName + ".name")).trim();
            if (!string.isEmpty()) {
               int n3 = n + 12;
               int n4 = n2 - 12;
               int n5 = GuiStats.this.fontRendererObj.calculateNumber(string);
               GuiStats.this.drawGradientRect(n3 - 3, n4 - 3, n3 + n5 + 3, n4 + 8 + 3, -1073741824, -1073741824);
               GuiStats.this.fontRendererObj.drawStringWithShadow(string, n3, n4, -1);
            }
         }
      }

      @Override
      public void handleHeaderClick(int n, int n2) {
         this.hoveredColumn = -1;
         if (n >= 79 && n < 115) {
            this.hoveredColumn = 0;
         } else if (n >= 129 && n < 165) {
            this.hoveredColumn = 1;
         } else if (n >= 179 && n < 215) {
            this.hoveredColumn = 2;
         }

         if (this.hoveredColumn >= 0) {
            this.setSortColumn(this.hoveredColumn);
            this.mc2.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
         }
      }

      @Override
      public boolean isSelected(int n) {
         return false;
      }

      @Override
      public void elementClicked(int n, boolean flag, int n2, int n3) {
      }
   }

   public class StatsBlock extends GuiStats.Stats {
      public StatsBlock(Minecraft mc2) {
         super(mc2);
         this.statsHolder = Lists.<StatCrafting>newArrayList();

         for (StatCrafting statCrafting : StatList.objectMineStats) {
            boolean flag = false;
            int n = Item.getIdFromItem(statCrafting.getItem());
            if (GuiStats.statWriterOf(GuiStats.this).readStat(statCrafting) > 0) {
               flag = true;
            } else if (StatList.objectUseStats[n] != null && GuiStats.statWriterOf(GuiStats.this).readStat(StatList.objectUseStats[n]) > 0) {
               flag = true;
            } else if (StatList.objectCraftStats[n] != null && GuiStats.statWriterOf(GuiStats.this).readStat(StatList.objectCraftStats[n]) > 0) {
               flag = true;
            }

            if (flag) {
               this.statsHolder.add(statCrafting);
            }
         }

         this.statSorter = new Comparator<StatCrafting>() {
            public int compare(StatCrafting statCrafting2, StatCrafting statCrafting3) {
               int n2 = Item.getIdFromItem(statCrafting2.getItem());
               int n3 = Item.getIdFromItem(statCrafting3.getItem());
               StatBase statBase = null;
               StatBase statBase2 = null;
               if (StatsBlock.this.sortedColumn == 2) {
                  statBase = StatList.mineBlockStatArray[n2];
                  statBase2 = StatList.mineBlockStatArray[n3];
               } else if (StatsBlock.this.sortedColumn == 0) {
                  statBase = StatList.objectCraftStats[n2];
                  statBase2 = StatList.objectCraftStats[n3];
               } else if (StatsBlock.this.sortedColumn == 1) {
                  statBase = StatList.objectUseStats[n2];
                  statBase2 = StatList.objectUseStats[n3];
               }

               if (statBase != null || statBase2 != null) {
                  if (statBase == null) {
                     return 1;
                  }

                  if (statBase2 == null) {
                     return -1;
                  }

                  int n4 = GuiStats.statWriterOf(GuiStats.this).readStat(statBase);
                  int n5 = GuiStats.statWriterOf(GuiStats.this).readStat(statBase2);
                  if (n4 != n5) {
                     return (n4 - n5) * StatsBlock.this.sortDirection;
                  }
               }

               return n2 - n3;
            }
         };
      }

      @Override
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         StatCrafting statCrafting = this.getStat(n);
         Item item = statCrafting.getItem();
         GuiStats.handleGuiStats(GuiStats.this, n2 + 40, n3, item);
         int n7 = Item.getIdFromItem(item);
         this.drawStatValue(StatList.objectCraftStats[n7], n2 + 115, n3, n % 2 == 0);
         this.drawStatValue(StatList.objectUseStats[n7], n2 + 165, n3, n % 2 == 0);
         this.drawStatValue(statCrafting, n2 + 215, n3, n % 2 == 0);
      }

      @Override
      public void drawListHeader(int n, int n2, Tessellator tessellator) {
         super.drawListHeader(n, n2, tessellator);
         if (this.hoveredColumn == 0) {
            GuiStats.handleGuiStats(GuiStats.this, n + 115 - 18 + 1, n2 + 1 + 1, 18, 18);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 115 - 18, n2 + 1, 18, 18);
         }

         if (this.hoveredColumn == 1) {
            GuiStats.handleGuiStats(GuiStats.this, n + 165 - 18 + 1, n2 + 1 + 1, 36, 18);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 165 - 18, n2 + 1, 36, 18);
         }

         if (this.hoveredColumn == 2) {
            GuiStats.handleGuiStats(GuiStats.this, n + 215 - 18 + 1, n2 + 1 + 1, 54, 18);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 215 - 18, n2 + 1, 54, 18);
         }
      }

      @Override
      public String getColumnLabel(int n) {
         return n == 0 ? "stat.crafted" : (n == 1 ? "stat.used" : "stat.mined");
      }
   }

   public class StatsGeneral extends GuiSlot {
      @Override
      public int getContentHeight() {
         return this.getSize() * 10;
      }

      @Override
      public void elementClicked(int n, boolean flag, int n2, int n3) {
      }

      @Override
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         StatBase statBase = (StatBase)StatList.generalStats.get(n);
         GuiStats.this.drawString(
            GuiStats.this.fontRendererObj, statBase.getStatName().getUnformattedText(), n2 + 2, n3 + 1, n % 2 == 0 ? 16777215 : 9474192
         );
         String string = statBase.format(GuiStats.statWriterOf(GuiStats.this).readStat(statBase));
         GuiStats.this.drawString(
            GuiStats.this.fontRendererObj,
            string,
            n2 + 2 + 213 - GuiStats.this.fontRendererObj.calculateNumber(string),
            n3 + 1,
            n % 2 == 0 ? 16777215 : 9474192
         );
      }

      @Override
      public int getSize() {
         return StatList.generalStats.size();
      }

      @Override
      public boolean isSelected(int n) {
         return false;
      }

      @Override
      public void drawBackground() {
         GuiStats.this.drawDefaultBackground();
      }

      public StatsGeneral(Minecraft mc2) {
         super(mc2, GuiStats.this.width, GuiStats.this.height, 32, GuiStats.this.height - 64, 10);
         this.setShowSelectionBox(false);
      }
   }

   public class StatsItem extends GuiStats.Stats {
      @Override
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         StatCrafting statCrafting = this.getStat(n);
         Item item = statCrafting.getItem();
         GuiStats.handleGuiStats(GuiStats.this, n2 + 40, n3, item);
         int n7 = Item.getIdFromItem(item);
         this.drawStatValue(StatList.objectBreakStats[n7], n2 + 115, n3, n % 2 == 0);
         this.drawStatValue(StatList.objectCraftStats[n7], n2 + 165, n3, n % 2 == 0);
         this.drawStatValue(statCrafting, n2 + 215, n3, n % 2 == 0);
      }

      public StatsItem(Minecraft mc2) {
         super(mc2);
         this.statsHolder = Lists.<StatCrafting>newArrayList();

         for (StatCrafting statCrafting : StatList.itemStats) {
            boolean flag = false;
            int n = Item.getIdFromItem(statCrafting.getItem());
            if (GuiStats.statWriterOf(GuiStats.this).readStat(statCrafting) > 0) {
               flag = true;
            } else if (StatList.objectBreakStats[n] != null && GuiStats.statWriterOf(GuiStats.this).readStat(StatList.objectBreakStats[n]) > 0) {
               flag = true;
            } else if (StatList.objectCraftStats[n] != null && GuiStats.statWriterOf(GuiStats.this).readStat(StatList.objectCraftStats[n]) > 0) {
               flag = true;
            }

            if (flag) {
               this.statsHolder.add(statCrafting);
            }
         }

         this.statSorter = new Comparator<StatCrafting>() {
            public int compare(StatCrafting statCrafting2, StatCrafting statCrafting3) {
               int n2 = Item.getIdFromItem(statCrafting2.getItem());
               int n3 = Item.getIdFromItem(statCrafting3.getItem());
               StatBase statBase = null;
               StatBase statBase2 = null;
               if (StatsItem.this.sortedColumn == 0) {
                  statBase = StatList.objectBreakStats[n2];
                  statBase2 = StatList.objectBreakStats[n3];
               } else if (StatsItem.this.sortedColumn == 1) {
                  statBase = StatList.objectCraftStats[n2];
                  statBase2 = StatList.objectCraftStats[n3];
               } else if (StatsItem.this.sortedColumn == 2) {
                  statBase = StatList.objectUseStats[n2];
                  statBase2 = StatList.objectUseStats[n3];
               }

               if (statBase != null || statBase2 != null) {
                  if (statBase == null) {
                     return 1;
                  }

                  if (statBase2 == null) {
                     return -1;
                  }

                  int n4 = GuiStats.statWriterOf(GuiStats.this).readStat(statBase);
                  int n5 = GuiStats.statWriterOf(GuiStats.this).readStat(statBase2);
                  if (n4 != n5) {
                     return (n4 - n5) * StatsItem.this.sortDirection;
                  }
               }

               return n2 - n3;
            }
         };
      }

      @Override
      public void drawListHeader(int n, int n2, Tessellator tessellator) {
         super.drawListHeader(n, n2, tessellator);
         if (this.hoveredColumn == 0) {
            GuiStats.handleGuiStats(GuiStats.this, n + 115 - 18 + 1, n2 + 1 + 1, 72, 18);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 115 - 18, n2 + 1, 72, 18);
         }

         if (this.hoveredColumn == 1) {
            GuiStats.handleGuiStats(GuiStats.this, n + 165 - 18 + 1, n2 + 1 + 1, 18, 18);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 165 - 18, n2 + 1, 18, 18);
         }

         if (this.hoveredColumn == 2) {
            GuiStats.handleGuiStats(GuiStats.this, n + 215 - 18 + 1, n2 + 1 + 1, 36, 18);
         } else {
            GuiStats.handleGuiStats(GuiStats.this, n + 215 - 18, n2 + 1, 36, 18);
         }
      }

      @Override
      public String getColumnLabel(int n) {
         return n == 1 ? "stat.crafted" : (n == 2 ? "stat.used" : "stat.depleted");
      }
   }

   public class StatsMobsList extends GuiSlot {
      private final List<EntityList.EntityEggInfo> eggInfos = Lists.<EntityList.EntityEggInfo>newArrayList();

      @Override
      public void drawBackground() {
         GuiStats.this.drawDefaultBackground();
      }

      @Override
      public int getSize() {
         return this.eggInfos.size();
      }

      @Override
      public boolean isSelected(int n) {
         return false;
      }

      public StatsMobsList(Minecraft mc2) {
         super(mc2, GuiStats.this.width, GuiStats.this.height, 32, GuiStats.this.height - 64, GuiStats.this.fontRendererObj.getHeight() * 4);
         this.setShowSelectionBox(false);

         for (EntityList.EntityEggInfo entityEggInfo : EntityList.entityEggs.values()) {
            if (GuiStats.statWriterOf(GuiStats.this).readStat(entityEggInfo.killEntityStat) > 0
               || GuiStats.statWriterOf(GuiStats.this).readStat(entityEggInfo.entityKilledByStat) > 0) {
               this.eggInfos.add(entityEggInfo);
            }
         }
      }

      @Override
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         EntityList.EntityEggInfo entityEggInfo = (EntityList.EntityEggInfo)this.eggInfos.get(n);
         String string = I18n.format("entity." + EntityList.getStringFromID(entityEggInfo.spawnedID) + ".name");
         int n7 = GuiStats.statWriterOf(GuiStats.this).readStat(entityEggInfo.killEntityStat);
         int n8 = GuiStats.statWriterOf(GuiStats.this).readStat(entityEggInfo.entityKilledByStat);
         String string2 = I18n.format("stat.entityKills", n7, string);
         String string3 = I18n.format("stat.entityKilledBy", string, n8);
         if (n7 == 0) {
            string2 = I18n.format("stat.entityKills.none", string);
         }

         if (n8 == 0) {
            string3 = I18n.format("stat.entityKilledBy.none", string);
         }

         GuiStats.this.drawString(GuiStats.this.fontRendererObj, string, n2 + 2 - 10, n3 + 1, 16777215);
         GuiStats.this.drawString(
            GuiStats.this.fontRendererObj, string2, n2 + 2, n3 + 1 + GuiStats.this.fontRendererObj.getHeight(), n7 == 0 ? 6316128 : 9474192
         );
         GuiStats.this.drawString(
            GuiStats.this.fontRendererObj, string3, n2 + 2, n3 + 1 + GuiStats.this.fontRendererObj.getHeight() * 2, n8 == 0 ? 6316128 : 9474192
         );
      }

      @Override
      public int getContentHeight() {
         return this.getSize() * GuiStats.this.fontRendererObj.getHeight() * 4;
      }

      @Override
      public void elementClicked(int n, boolean flag, int n2, int n3) {
      }
   }
}
