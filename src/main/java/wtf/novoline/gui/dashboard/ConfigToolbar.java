package wtf.novoline.gui.dashboard;

import java.awt.Color;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import net.skidunion.UserInfo;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import wtf.novoline.gui.dashboard.DashboardMenu;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.gui.clickgui.ClickGuiScreen;
import wtf.novoline.gui.clickgui.ConfigsPanel;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class ConfigToolbar {
   private double lastMouseY;
   private double scrollTarget;
   private DashboardMenu dashboardMenu;
   private double y;
   private double x;
   private ConfigSortDropdown configSortDropdown;
   private boolean flag;
   private double smoothScroll;
   private double scrollbarPosition;
   private boolean flag2;
   private boolean draggingScrollbar;
   private List<ConfigListItem> items = new CopyOnWriteArrayList();
   private boolean flag4;
   private boolean flag5;
   private ClickGuiScreen clickGuiScreen;
   private ConfigsPanel configsPanel;

   public void draw(ClickGUI clickGUI, int n, int n2, double d, double d2) {
      this.x = d;
      this.y = d2;
      StencilUtil.beginWrite(false);
      RenderUtils.drawRect(d, d2, d + 130.0, d2 + this.configsPanel.getHeight() + 20.0, -1);
      StencilUtil.beginRead(true);
      RenderUtils.drawRect(d, d2, d + 130.0, d2 + this.configsPanel.getHeight() + 20.0, new Color(55, 55, 55).getRGB());
      double d3 = this.configsPanel.getHeight() + 20.0;
      double d4 = this.configsPanel.getHeight() + 20.0;
      double d5 = this.items.size() * 20;
      double d6 = d4 / d5 * d3;
      double d7 = d3 - d6;
      double d8 = d5 - d3;
      double d9 = d8 / d7;
      this.scrollTarget = (int)(this.scrollbarPosition * d9);
      this.smoothScroll = this.smoothScroll + (this.scrollTarget - this.smoothScroll) * 0.1;

      try {
         double d10 = d2;

         for (ConfigListItem configListItem : this.items) {
            configListItem.handleClickGuiScreen(this.clickGuiScreen, n, n2, d, d10 - this.smoothScroll);
            d10 += 20.0;
         }
      } catch (ConcurrentModificationException concurrentModificationException) {
      }

      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      RenderUtils.drawRoundedRectF((float)d + 130.0F - 5.0F, (float)d2, 5.0F, (float)this.configsPanel.getHeight() + 20.0F, 0.0F, new Color(45, 45, 45).getRGB());
      if (d5 > d4) {
         RenderUtils.drawRoundedRectF(
            (float)(d + 130.0 - 4.0), (float)(d2 + this.scrollbarPosition), 3.0F, (float)d6 - 1.0F, 0.0F, new Color(50, 50, 50, 255).getRGB()
         );
         if (n >= d && n <= d + 120.0 && n2 >= d2 && n2 <= d2 + this.configsPanel.getHeight() + 20.0) {
            int dWheel = Mouse.getDWheel();
            if (dWheel < 0) {
               this.scrollbarPosition += 10.0;
            } else {
               this.scrollbarPosition -= 10.0;
            }

            this.scrollbarPosition = (int)MathHelper.clamp_double(this.scrollbarPosition, 0.0, d3 - d6);
         }
      } else {
         this.scrollTarget = 0.0;
         this.scrollbarPosition = 0.0;
      }

      if (this.draggingScrollbar && n2 - this.lastMouseY != 0.0) {
         this.scrollbarPosition = this.scrollbarPosition + (n2 - this.lastMouseY);
         this.scrollbarPosition = (int)MathHelper.clamp_double(this.scrollbarPosition, 0.0, d3 - d6);
         this.lastMouseY = n2;
      }

      RenderUtils.drawRect(
         d, d2 + this.configsPanel.getHeight() + 20.0, d + 130.0, d2 + this.configsPanel.getHeight() + 60.0, new Color(45, 45, 45, 255).getRGB()
      );
      this.dashboardMenu
         .handleAmount(
            d + 2.0,
            d2 + this.configsPanel.getHeight() + 23.0,
            15.0,
            124.5,
            this.dashboardMenu.isHovered(n, n2) ? new Color(60, 60, 60).getRGB() : new Color(54, 54, 54).getRGB(),
            new Color(50, 50, 50).getRGB(),
            n,
            n
         );
      this.configSortDropdown
         .handleAmount(
            d + 2.0,
            d2 + this.configsPanel.getHeight() + 40.5,
            124.5,
            17.0,
            this.configSortDropdown.checkNumber(n, n2) ? new Color(60, 60, 60).getRGB() : new Color(54, 54, 54).getRGB(),
            new Color(50, 50, 50).getRGB(),
            n,
            n2
         );
   }

   public void mouseClicked(int n, int n2, int n3) {
      if (n2 > this.y && n2 < this.y + this.configsPanel.getHeight() + 20.0 && n < this.x + 115.0) {
         for (ConfigListItem configListItem : this.items) {
            configListItem.handleNumber(n, n2, n3);
         }
      }

      this.configSortDropdown.handleNumber(n3, n, n2);
      this.dashboardMenu.handleNumber2(n3, n, n2);
      if (n >= this.x + 120.0 - 8.0
         && n <= this.x + 120.0
         && n2 >= this.y
         && n2 <= this.y + this.configsPanel.getHeight() + 20.0) {
         this.draggingScrollbar = true;
         this.lastMouseY = n2;
      }
   }

   public void clearItems() {
      this.items.clear();
   }

   public void mouseReleased(int n, int n2, int n3) {
      this.draggingScrollbar = false;
   }

   public ConfigToolbar(ClickGuiScreen clickGuiScreen, ConfigsPanel configsPanel) {
      this.configsPanel = configsPanel;
      this.dashboardMenu = new DashboardMenu();
      this.clickGuiScreen = clickGuiScreen;
      this.configSortDropdown = new ConfigSortDropdown("Sort by", string -> this.items.clear());
   }

   public void keyTyped(char c, int n) {
      this.dashboardMenu.keyTyped(c, n);
   }

   public void setList(List<String> list) {
      this.items.clear();

      for (String string : list) {
         String[] stringArray = string.split("\\+");
         String[] stringArray2 = stringArray[0].split("/");
         String string2 = stringArray2[0];
         String string3 = stringArray2[1];
         long l = Long.parseLong(stringArray[1]);
         long l2 = Long.parseLong(stringArray[2]);
         if (this.configSortDropdown.getConfigSortMode() == ConfigSortMode.SELF_ONLY) {
            if (string3.equals(UserInfo.username)) {
               this.items.add(new ConfigListItem(string3, string2, l, l2, this));
            }
         } else {
            this.items.add(new ConfigListItem(string3, string2, l, l2, this));
         }
      }

      if (this.configSortDropdown.getConfigSortMode() == ConfigSortMode.MOST_RECENT) {
         this.items = (List<ConfigListItem>)this.items.stream().sorted(Comparator.comparingLong(ConfigListItem::getNumber2).reversed()).collect(Collectors.toList());
      } else if (this.configSortDropdown.getConfigSortMode() == ConfigSortMode.AVERAGE_BAN_TIME) {
         this.items = (List<ConfigListItem>)this.items.stream().sorted(Comparator.comparingLong(ConfigListItem::getNumber).reversed()).collect(Collectors.toList());
      }
   }
}
