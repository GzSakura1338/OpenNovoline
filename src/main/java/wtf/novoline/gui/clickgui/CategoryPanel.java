package wtf.novoline.gui.clickgui;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.IconFont;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.chat.ColorCodes;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class CategoryPanel {
   private static final Color COLOR2 = new Color(20, 20, 20);
   private ClickGuiScreen screen;
   private double dragOffsetY;
   private double scroll;
   private double dragOffsetX;
   public double doubleValue15;
   private List<ModuleButton> moduleButtons;
   private boolean dragging;
   private double x;
   private double scrollTarget;
   private Stopwatch timer = new Stopwatch();
   private boolean expanded;
   private double y;
   private double height;
   private ModuleCategory moduleCategory;
   private double lastMouseY;
   public double doubleValue21;
   private double smoothScroll;
   private double hoverAnimation;
   private double resizeOffset;
   private boolean draggingScrollbar;
   private boolean resizing;

   public double getScroll() {
      return this.scroll;
   }

   public ModuleCategory getModuleCategory() {
      return this.moduleCategory;
   }

   public void setExpanded(boolean flag) {
      this.expanded = flag;
   }

   public void mouseClicked(int n, int n2, int n3) {
      if (this.isHovered(n, n2) && n3 == 0) {
         this.dragging = true;
         this.dragOffsetX = this.x - n;
         this.dragOffsetY = this.y - n2;
      }

      if (this.isHovered(n, n2) && n3 == 1) {
         this.expanded = !this.expanded;
      }

      double d = this.height - 39.0;
      if (n >= this.x + 130.0 - 4.0
         && n <= this.x + 130.0
         && n2 >= this.y + 23.0
         && n2 <= this.y + 20.0 + this.height - 3.0) {
         this.draggingScrollbar = true;
         this.lastMouseY = n2;
      }

      double d2 = Math.min(this.moduleButtons.size() * 20, this.height);
      if (n3 == 0
         && n >= this.x + 130.0 - 5.0
         && n <= this.x + 130.0
         && n2 >= this.y + 20.0 + d2
         && n2 <= this.y + 20.0 + d2 + 5.0) {
         this.resizing = true;
         this.resizeOffset = n2 - this.y;
      }

      if (this.expanded
         && n >= this.x
         && n <= this.x + 130.0
         && n2 >= this.y + 20.0
         && n2 <= this.y + 20.0 + this.height) {
         for (ModuleButton moduleButton : this.moduleButtons) {
            moduleButton.mouseClicked(n, n2, n3);
         }
      }
   }

   public void setHeight(double d) {
      this.height = d;
   }

   public void setNumber(int n) {
      this.scroll = n;
   }

   public boolean isHovered(int n, int n2) {
      return n >= this.x && n <= this.x + 120.0 && n2 >= this.y && n2 <= this.y + 20.0;
   }

   public double getY() {
      return this.y;
   }

   public double getScrollTarget() {
      return this.scrollTarget;
   }

   public double getX() {
      return this.x;
   }

   public List<ModuleButton> getModuleButtons() {
      return this.moduleButtons;
   }

   public void mouseReleased(int n, int n2, int n3) {
      this.dragging = false;
      this.draggingScrollbar = false;
      this.resizing = false;
      if (this.expanded) {
         for (ModuleButton moduleButton : this.moduleButtons) {
            moduleButton.mouseReleased();
         }
      }
   }

   public CategoryPanel(ClickGuiScreen clickGuiScreen, ModuleCategory moduleCategory, int x, int y) {
      this.moduleButtons = new CopyOnWriteArrayList();
      this.height = 200.0;
      this.screen = clickGuiScreen;
      this.moduleCategory = moduleCategory;
      this.x = x;
      this.y = y;

      for (Module module : clickGuiScreen.getNovoline().getModuleManager().getModules(moduleCategory)) {
         this.moduleButtons.add(new ModuleButton(this, module));
      }
   }

   public String getCategoryIcon() {
      String string = "";
      if (this.moduleCategory.name().equalsIgnoreCase("Combat")) {
         string = "D";
      } else if (this.moduleCategory.name().equalsIgnoreCase("Movement")) {
         string = "A";
      } else if (this.moduleCategory.name().equalsIgnoreCase("Player")) {
         string = "B";
      } else if (this.moduleCategory.name().equalsIgnoreCase("Visuals")) {
         string = "C";
      } else if (this.moduleCategory.name().equalsIgnoreCase("Exploits")) {
         string = "G";
      } else if (this.moduleCategory.name().equalsIgnoreCase("Misc")) {
         string = "F";
      }

      return string;
   }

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

      String categoryIcon = this.getCategoryIcon();
      CustomFontRenderer customFontRenderer = IconFont.FAMILY.ofSize(28);
      CustomFontRenderer customFontRenderer2 = SfBoldFont.FAMILY.ofSize(25);
      double opacity = clickGUI.getOpacity();
      if (clickGUI.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawRect(
            this.x, this.y - 2.0, this.x + 25.0, this.y + 20.0, new Color(36, 36, 36).getRGB()
         );
         RenderUtils.drawRect(
            this.x + 25.0, this.y - 2.0, this.x + 130.0, this.y + 20.0, new Color(45, 45, 45).getRGB()
         );
      } else {
         RenderUtils.drawRect(
            this.x, this.y - 2.0, this.x + 25.0, this.y + 20.0, new Color(n3).darker().getRGB()
         );
         RenderUtils.drawRect(
            this.x + 25.0, this.y - 2.0, this.x + 130.0, this.y + 20.0, new Color(n3).getRGB()
         );
      }

      this.screen
         .handleCustomFontRenderer2(
            customFontRenderer2,
            ColorCodes.createText3(this.moduleCategory.name().toLowerCase()),
            this.x + 29.0,
            this.y + 4.0,
            RenderUtils.interpolateColor(Color.WHITE.darker(), Color.WHITE, (float)this.hoverAnimation),
            true
         );
      this.screen
         .handleCustomFontRenderer2(
            customFontRenderer,
            categoryIcon,
            this.x + 5.5,
            this.y + 9.5 - customFontRenderer.getHeight() / 2,
            RenderUtils.interpolateColor(Color.WHITE.darker(), Color.WHITE, (float)this.hoverAnimation),
            true
         );
      if (this.expanded) {
         boolean flag = n >= this.x + 120.0 - 8.0
               && n <= this.x + 130.0 - 3.0
               && n2 >= this.y + 23.0
               && n2 <= this.y + 20.0 + this.height - 3.0
            || this.draggingScrollbar;
         StencilUtil.beginWrite(false);
         RenderUtils.drawRect(this.x, this.y + 20.0, this.x + 130.0, this.y + 20.0 + this.height, -1);
         StencilUtil.beginRead(true);
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0,
               this.x + 130.0,
               this.y + 20.0 + this.getContentHeight(),
               new Color(55, 55, 55).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0,
               this.x + 125.0,
               this.y + 20.0 + this.getContentHeight(),
               new Color(0, 0, 0, (int)(180.0 * opacity)).getRGB()
            );
         }

         for (ModuleButton moduleButton : this.moduleButtons) {
            moduleButton.draw(clickGUI, n, n2, f, flag, n3);
         }

         GL11.glDisable(2960);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         double d2 = this.height;
         double d3 = this.height;
         double d4 = this.moduleButtons.size() * 20 + this.getExpandedSettingsHeight();
         double d = d3 / d4 * d2;
         double d6 = d2 - d;
         double d7 = d4 - d2;
         double d8 = d7 / d6;
         this.scrollTarget = (int)(this.scroll * d8);
         this.smoothScroll = this.smoothScroll + (this.scrollTarget - this.smoothScroll) * 0.1;
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRoundedRectF(
               (float)this.x + 130.0F - 5.0F,
               (float)(this.y + 20.0),
               5.0F,
               (float)Math.min(this.moduleButtons.size() * 20, this.height),
               0.0F,
               new Color(45, 45, 45, 255).getRGB()
            );
         } else {
            RenderUtils.drawRoundedRectF(
               (float)this.x + 125.0F,
               (float)(this.y + 20.0),
               5.0F,
               (float)Math.min(d4, this.height),
               0.0F,
               new Color(0, 0, 0, (int)(200.0 * opacity)).getRGB()
            );
         }

         if (d4 > d3) {
            RenderUtils.drawRoundedRectF(
               (float)(this.x + 130.0 - 4.0),
               (float)(this.y + 20.0 + this.scroll),
               3.0F,
               (float)d - 1.0F,
               0.0F,
               new Color(0, 0, 0, (int)(100.0 * opacity)).getRGB()
            );
            if (n >= this.x
               && n <= this.x + 130.0
               && n2 >= this.y + 20.0
               && n2 <= this.y + 20.0 + this.height) {
               int dWheel = Mouse.getDWheel();
               if (dWheel != 0) {
                  if (dWheel < 0) {
                     this.scroll += 10.0;
                  } else {
                     this.scroll -= 10.0;
                  }
               }

               this.scroll = (int)MathHelper.clamp_double(this.scroll, 0.0, d2 - d);
            } else if (this.draggingScrollbar) {
            }
         } else {
            this.scrollTarget = 0.0;
            this.scroll = 0.0;
         }

         if (this.draggingScrollbar && n2 - this.lastMouseY != 0.0) {
            this.scroll = this.scroll + (n2 - this.lastMouseY);
            this.scroll = (int)MathHelper.clamp_double(this.scroll, 0.0, d2 - d);
            this.lastMouseY = n2;
         }

         double d9 = Math.min(this.moduleButtons.size() * 20 + this.getExpandedSettingsHeight(), this.height);
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0 + d9,
               this.x + 130.0,
               this.y + 20.0 + d9 + 5.0,
               new Color(45, 45, 45).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0 + d9,
               this.x + 130.0,
               this.y + 20.0 + d9 + 5.0,
               new Color(0, 0, 0, (int)(200.0 * opacity)).getRGB()
            );
         }

         float f2 = (float)(this.x + 130.0 - 3.2F);
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawString("◢", f2, (float)(this.y + 20.0 + d9) - 2.5F, new Color(80, 80, 80, 150).getRGB());
         if (this.resizing) {
            double d10 = 0.0;

            for (ModuleButton moduleButton2 : this.moduleButtons) {
               if (moduleButton2.isExpanded()) {
                  d10 += 20.0 + moduleButton2.getSettingsHeight();
               } else {
                  d10 += 20.0;
               }
            }

            this.height = MathHelper.clamp_double(n2 - (this.y + 20.0), 10.0, d10);
            this.scroll = 0.0;
            this.scrollTarget = 0.0;
         }
      }
   }

   public void drawArrow(double d, double d2, double d3, boolean flag) {
      GL11.glPushMatrix();
      GlStateManager.disableTexture2D();
      GL11.glBegin(5);
      if (flag) {
         GL11.glVertex2d(d + d3, d2 + d3);
         GL11.glVertex2d(d + d3 * 2.0, d2 + d3 * 2.0);
         GL11.glVertex2d(d + d3 * 3.0, d2 + d3);
      } else {
         d2 += d3 * 3.0;
         GL11.glVertex2d(d + d3 * 3.0, d2 - d3);
         GL11.glVertex2d(d + d3 * 2.0, d2 - d3 * 2.0);
         GL11.glVertex2d(d + d3, d2 - d3);
      }

      GL11.glEnd();
      GlStateManager.enableTexture2D();
      GL11.glPopMatrix();
   }

   public boolean contains(Module module) {
      for (ModuleButton moduleButton : this.moduleButtons) {
         if (module == moduleButton.getModule()) {
            return true;
         }
      }

      return false;
   }

   public double getHeight() {
      return this.height;
   }

   public double getSmoothScroll() {
      return this.smoothScroll;
   }

   public Stopwatch getTimer() {
      return this.timer;
   }

   public void setNumber2(int n) {
      this.scrollTarget = n;
   }

   public void setY(double d) {
      this.y = d;
   }

   public void drawArrow(double d, double d2, double d3, double d4, boolean flag) {
      GL11.glPushMatrix();
      GlStateManager.disableTexture2D();
      GL11.glBegin(5);
      double d5 = d3 * d4;
      if (flag) {
         GL11.glVertex2d(d + d3, d2 + d5);
         GL11.glVertex2d(d + d3 * 2.0, d2 + d5 * 2.0);
         GL11.glVertex2d(d + d3 * 3.0, d2 + d5);
      } else {
         d2 += d3 * 2.0;
         GL11.glVertex2d(d + d3 * 3.0, d2 - d5);
         GL11.glVertex2d(d + d3 * 2.0, d2 - d5 * 2.0);
         GL11.glVertex2d(d + d3, d2 - d5);
      }

      GL11.glEnd();
      GlStateManager.enableTexture2D();
      GL11.glPopMatrix();
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   public ClickGuiScreen getScreen() {
      return this.screen;
   }

   public void keyTyped(char c, int n) {
      for (ModuleButton moduleButton : this.moduleButtons) {
         if (moduleButton.isExpanded()) {
            moduleButton.keyTyped(c, n);
         }
      }
   }

   public void drawRotatedArrow(double d, double d2, double d3, double d4) {
      GL11.glPushMatrix();
      GlStateManager.disableTexture2D();
      GL11.glBegin(5);
      GL11.glVertex2d(d + -Math.sin(Math.toRadians(d4 - 90.0)) * d3, d2 + Math.cos(Math.toRadians(d4 - 90.0)) * d3);
      GL11.glVertex2d(d + -Math.sin(Math.toRadians(d4)) * d3 * 2.0, d2 + Math.cos(Math.toRadians(d4)) * d3 * 2.0);
      GL11.glVertex2d(d + -Math.sin(Math.toRadians(d4 + 90.0)) * d3 * 3.0, d2 + Math.cos(Math.toRadians(d4 + 90.0)) * d3);
      GL11.glEnd();
      GlStateManager.enableTexture2D();
      GL11.glPopMatrix();
   }

   public void setX(double d) {
      this.x = d;
   }

   public int getExpandedSettingsHeight() {
      int n = 0;

      for (ModuleButton moduleButton : this.moduleButtons) {
         n = (int)(n + moduleButton.getSettingsHeight());
      }

      return n;
   }

   public double getContentHeight() {
      double d = 0.0;

      for (ModuleButton moduleButton : this.moduleButtons) {
         d += 20.0 + moduleButton.getSettingsHeight();
      }

      return d;
   }
}
