package wtf.novoline.gui.clickgui;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.font.ConfigIconsFont;
import wtf.novoline.font.IconFont2Font;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.gui.dashboard.ConfigList;
import wtf.novoline.gui.dashboard.ConfigToolbar;
import wtf.novoline.utils.render.RenderUtils;

public class ConfigsPanel extends CategoryPanel {
   public double doubleValue;
   private boolean expanded;
   private int dragOffsetY;
   private ConfigList configList;
   private ConfigToolbar configToolbar;
   private double x;
   private int resizeOffset;
   private double height = 140.0;
   private int intValue3;
   private int dragOffsetX;
   public double doubleValue4;
   private double y;
   private ClickGuiScreen clickGuiScreen;
   private boolean showingCloudConfigs;
   private boolean dragging;
   private double hoverAnimation;
   private boolean resizing;

   @Override
   public void draw(ClickGUI clickGUI, int n, int n2, float f, int n3) {
      if (this.dragging) {
         this.x = this.dragOffsetX + n;
         this.y = this.dragOffsetY + n2;
      }

      if (this.isHovered(n, n2) || this.expanded) {
         this.hoverAnimation += 0.05;
      } else if (this.hoverAnimation > 0.0) {
         this.hoverAnimation -= 0.05;
      }

      if (clickGUI.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawRect(this.x, this.y - 2.0, this.x + 29.0, this.y + 20.0, new Color(36, 36, 36).getRGB());
         RenderUtils.drawRect(
            this.x + 29.0, this.y - 2.0, this.x + 130.0, this.y + 20.0, new Color(45, 45, 45).getRGB()
         );
      } else {
         RenderUtils.drawRect(
            this.x, this.y - 2.0, this.x + 29.0, this.y + 20.0, new Color(n3).darker().getRGB()
         );
         RenderUtils.drawRect(this.x + 29.0, this.y - 2.0, this.x + 130.0, this.y + 20.0, new Color(n3).getRGB());
      }

      this.clickGuiScreen
         .handleCustomFontRenderer2(
            SfBoldFont.FAMILY.ofSize(25),
            "Configs",
            this.x + 33.0,
            this.y + 4.0,
            RenderUtils.interpolateColor(Color.WHITE.darker(), Color.WHITE, (float)this.hoverAnimation),
            true
         );
      this.clickGuiScreen
         .handleCustomFontRenderer2(IconFont2Font.FAMILY.ofSize(48), "A", this.x + 5.5, this.y - 1.0, 16777215, true);
      int n4 = clickGUI.getDropdownDesign().checkText2("Basic") ? 130 : 225;
      this.clickGuiScreen
         .handleCustomFontRenderer2(
            ConfigIconsFont.FAMILY.ofSize(30),
            "B",
            (float)this.x + 112.0F,
            (float)(this.y + 5.0),
            this.showingCloudConfigs ? new Color(200, 200, 200).getRGB() : new Color(n4, n4, n4).getRGB(),
            true
         );
      if (this.expanded) {
         if (this.showingCloudConfigs) {
            this.configToolbar.draw(clickGUI, n, n2, this.x, this.y + 20.0);
         } else {
            this.configList.draw(clickGUI, n, n2, this.x, this.y + 20.0, n3);
         }

         double d = this.height;
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0 + d + 60.0,
               this.x + 130.0,
               this.y + 20.0 + d + 65.0,
               new Color(37, 37, 37).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0 + d + 60.0,
               this.x + 130.0,
               this.y + 20.0 + d + 65.0,
               new Color(0, 0, 0, (int)(200.0 * clickGUI.getOpacity())).getRGB()
            );
         }

         float f2 = (float)(this.x + 130.0 - 3.2F);
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawString("◢", f2, (float)(this.y + 20.0 + d + 60.0) - 2.5F, new Color(80, 80, 80, 150).getRGB());
         if (this.resizing) {
            this.height = (int)MathHelper.clamp_double(n2 - 60 - (this.y + 20.0), 10.0, 9999.0);
         }
      }
   }

   @Override
   public void setX(double d) {
      this.x = d;
   }

   public ConfigToolbar getConfigToolbar() {
      return this.configToolbar;
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      if (this.showingCloudConfigs) {
         this.configToolbar.mouseReleased(n, n2, n3);
      } else {
         this.configList.mouseReleased(n, n2, n3);
      }

      this.resizing = this.dragging = false;
      super.mouseReleased(n, n2, n3);
   }

   @Override
   public void setExpanded(boolean flag) {
      this.expanded = flag;
   }

   public ConfigsPanel(ClickGuiScreen clickGuiScreen, int x, int y) {
      super(clickGuiScreen, null, x, y);
      this.x = x;
      this.y = y;
      this.clickGuiScreen = clickGuiScreen;
      this.configList = new ConfigList(clickGuiScreen, this);
      this.configToolbar = new ConfigToolbar(clickGuiScreen, this);
   }

   @Override
   public void keyTyped(char c, int n) {
      if (this.showingCloudConfigs) {
         this.configToolbar.keyTyped(c, n);
      } else {
         this.configList.keyTyped(c, n);
      }

      super.keyTyped(c, n);
   }

   @Override
   public boolean isExpanded() {
      return this.expanded;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.isHovered(n, n2) && n3 == 0) {
         if (n < this.x + 100.0) {
            this.dragging = true;
            this.dragOffsetX = (int)(this.x - n);
            this.dragOffsetY = (int)(this.y - n2);
         } else {
            this.showingCloudConfigs = !this.showingCloudConfigs;
            if (this.showingCloudConfigs) {
               Novoline.getInstance()
                  .getNotificationManager()
                  .show("Novoline Server", "Cloud Configs are temporarily unavailable", 2500, NotificationType.WARNING);
               this.showingCloudConfigs = false;
            }

            if (!this.showingCloudConfigs) {
               this.configList.reloadConfigs();
            } else {
               this.configToolbar.clearItems();
            }
         }
      } else if (this.isHovered(n, n2) && n3 == 1) {
         this.expanded = !this.expanded;
      }

      if (this.expanded) {
         if (this.showingCloudConfigs) {
            this.configToolbar.mouseClicked(n, n2, n3);
         } else {
            this.configList.mouseClicked(n, n2, n3);
         }

         if (n3 == 0
            && n >= this.x + 130.0 - 5.0
            && n <= this.x + 130.0
            && n2 >= this.y + 20.0 + this.height + 60.0
            && n2 <= this.y + 20.0 + this.height + 65.0) {
            this.resizing = true;
            this.resizeOffset = (int)(n2 - this.y);
         }
      }

      super.mouseClicked(n, n2, n3);
   }

   @Override
   public double getX() {
      return this.x;
   }

   @Override
   public void setHeight(double d) {
      this.height = d;
   }

   @Override
   public double getY() {
      return this.y;
   }

   @Override
   public boolean isHovered(int n, int n2) {
      return n >= this.x && n <= this.x + 130.0 && n2 >= this.y && n2 <= this.y + 20.0;
   }

   @Override
   public double getHeight() {
      return this.height;
   }

   @Override
   public void setY(double d) {
      this.y = d;
   }
}
