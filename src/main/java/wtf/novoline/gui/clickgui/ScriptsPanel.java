package wtf.novoline.gui.clickgui;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.Novoline;
import wtf.novoline.font.IconFont2Font;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.gui.component.ActionButton;
import wtf.novoline.script.Script;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class ScriptsPanel extends CategoryPanel {
   private static final Color COLOR = new Color(20, 20, 20);
   private boolean expanded;
   private boolean dragging;
   private ActionButton actionButton;
   private List<ScriptEntry> scriptEntries;
   private ActionButton actionButton2;
   private ClickGuiScreen clickGuiScreen;
   private double scrollTarget;
   private double hoverAnimation;
   private double resizeOffset;
   private double x;
   private int intValue;
   private double smoothScroll;
   private double y;
   private double lastMouseY;
   private boolean resizing;
   private boolean draggingScrollbar;
   public double doubleValue8;
   private int dragOffsetX;
   private int dragOffsetY;
   private double height = 160.0;
   private ActionButton actionButton3;
   public double doubleValue10;
   private double scrollbarPosition;

   @Override
   public boolean isHovered(int n, int n2) {
      return n >= this.x && n <= this.x + 130.0 && n2 >= this.y && n2 <= this.y + 20.0;
   }

   @Override
   public double getHeight() {
      return this.height;
   }

   @Override
   public boolean isExpanded() {
      return this.expanded;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.isHovered(n, n2) && n3 == 0) {
         this.dragging = true;
         this.dragOffsetX = (int)(this.x - n);
         this.dragOffsetY = (int)(this.y - n2);
      }

      if (this.isHovered(n, n2) && n3 == 1) {
         this.expanded = !this.expanded;
         if (this.expanded) {
            this.reloadScripts();
         }
      }

      if (n >= this.x + 130.0 - 8.0
         && n <= this.x + 130.0
         && n2 >= this.y + 20.0
         && n2 <= this.y + 20.0 + this.height) {
         this.draggingScrollbar = true;
         this.lastMouseY = n2;
      }

      if (n3 == 0
         && n >= this.x + 130.0 - 5.0
         && n <= this.x + 130.0
         && n2 >= this.y + 20.0 + this.height + 40.0
         && n2 <= this.y + 20.0 + this.height + 45.0) {
         this.resizing = true;
         this.resizeOffset = n2 - this.y;
      }

      if (this.expanded) {
         if (n2 >= this.y + 20.0 && n2 < this.y + 20.0 + this.height) {
            for (ScriptEntry scriptEntry : this.scriptEntries) {
               scriptEntry.handleNumber(n, n2, n3);
            }
         }

         this.actionButton2.handleNumber(n, n2, n3);
         this.actionButton3.handleNumber(n, n2, n3);
         this.actionButton.handleNumber(n, n2, n3);
      }
   }

   public void reloadScripts() {
      this.scriptEntries.clear();
      Novoline.getInstance().getScriptManager().setNovoline(Novoline.getInstance());

      for (Script script : Novoline.getInstance().getScriptManager().getScripts()) {
         this.scriptEntries.add(new ScriptEntry(script));
      }
   }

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
         .handleCustomFontRenderer2(IconFont2Font.FAMILY.ofSize(48), "B", this.x + 5.5, this.y - 1.0, 16777215, true);
      this.clickGuiScreen
         .handleCustomFontRenderer2(
            SfBoldFont.FAMILY.ofSize(25),
            "Scripts",
            this.x + 33.0,
            this.y + 4.0,
            RenderUtils.interpolateColor(Color.WHITE.darker(), Color.WHITE, (float)this.hoverAnimation),
            true
         );
      if (this.expanded) {
         double d = this.height;
         double d2 = this.height;
         double d3 = this.scriptEntries.size() * 20;
         double d4 = d2 / d3 * d;
         double d5 = d - d4;
         double d6 = d3 - d;
         double d7 = d6 / d5;
         this.scrollTarget = (int)(this.scrollbarPosition * d7);
         this.smoothScroll = this.smoothScroll + (this.scrollTarget - this.smoothScroll) * 0.1;
         StencilUtil.beginWrite(false);
         RenderUtils.drawRect(this.x, this.y + 20.0, this.x + 130.0, this.y + 20.0 + this.height, -1);
         StencilUtil.beginRead(true);
         double opacity = clickGUI.getOpacity();
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0,
               this.x + 130.0,
               this.y + 20.0 + this.height,
               new Color(55, 55, 55).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0,
               this.x + 125.0,
               this.y + 20.0 + this.height,
               new Color(0, 0, 0, (int)(180.0 * opacity)).getRGB()
            );
         }

         double d9 = this.y + 20.0;

         for (ScriptEntry scriptEntry : this.scriptEntries) {
            scriptEntry.handleClickGuiScreen(this.clickGuiScreen, n, n2, this.x, d9 - this.smoothScroll, new Color(n3));
            d9 += 20.0;
         }

         GL11.glDisable(2960);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0 + this.height,
               this.x + 130.0,
               this.y + 20.0 + this.height + 40.0,
               new Color(45, 45, 45).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0 + this.height,
               this.x + 125.0,
               this.y + 20.0 + this.height + 40.0,
               new Color(0, 0, 0, (int)(170.0 * opacity)).getRGB()
            );
         }

         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            this.actionButton2.handleClickGuiScreen(this.clickGuiScreen, n, n2, this.x + 2.0, this.y + 20.0 + this.height + 2.0);
            this.actionButton.handleClickGuiScreen(this.clickGuiScreen, n, n2, this.x + 2.0, this.y + 20.0 + this.height + 22.0);
            this.actionButton3
               .handleClickGuiScreen(this.clickGuiScreen, n, n2, this.x + 65.5, this.y + 20.0 + this.height + 22.0);
         } else {
            this.actionButton2
               .handleClickGuiScreen(
                  this.clickGuiScreen,
                  n,
                  n2,
                  this.x + 2.0,
                  this.y + 19.5 + this.height + 2.0,
                  new Color(0, 0, 0, 50).getRGB(),
                  new Color(0, 0, 0, 70).getRGB()
               );
            this.actionButton
               .handleClickGuiScreen(
                  this.clickGuiScreen,
                  n,
                  n2,
                  this.x + 2.0,
                  this.y + 19.5 + this.height + 22.0,
                  new Color(0, 0, 0, 50).getRGB(),
                  new Color(0, 0, 0, 70).getRGB()
               );
            this.actionButton3
               .handleClickGuiScreen(
                  this.clickGuiScreen,
                  n,
                  n2,
                  this.x + 65.5,
                  this.y + 19.5 + this.height + 22.0,
                  new Color(0, 0, 0, 50).getRGB(),
                  new Color(0, 0, 0, 70).getRGB()
               );
         }

         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRoundedRectF(
               (float)this.x + 125.0F, (float)(this.y + 20.0), 5.0F, (float)this.height, 0.0F, new Color(45, 45, 45).getRGB()
            );
         } else {
            RenderUtils.drawRoundedRectF(
               (float)this.x + 125.0F,
               (float)(this.y + 20.0),
               5.0F,
               (float)this.height + 40.0F,
               0.0F,
               new Color(0, 0, 0, (int)(200.0 * opacity)).getRGB()
            );
         }

         if (d3 > d2) {
            if (clickGUI.getDropdownDesign().checkText2("Basic")) {
               RenderUtils.drawRoundedRectF(
                  (float)(this.x + 130.0 - 4.0),
                  (float)(this.y + 20.0 + this.scrollbarPosition),
                  3.0F,
                  (float)d4 - 1.0F,
                  0.0F,
                  new Color(50, 50, 50, 255).getRGB()
               );
            } else {
               RenderUtils.drawRoundedRectF(
                  (float)(this.x + 130.0 - 4.0),
                  (float)(this.y + 20.0 + this.scrollbarPosition),
                  3.0F,
                  (float)d4 - 1.0F,
                  0.0F,
                  new Color(0, 0, 0, (int)(100.0 * opacity)).getRGB()
               );
            }

            if (n >= this.x
               && n <= this.x + 130.0
               && n2 >= this.y + 20.0
               && n2 <= this.y + 20.0 + this.height) {
               int dWheel = Mouse.getDWheel();
               if (dWheel < 0) {
                  this.scrollbarPosition += 10.0;
               } else {
                  this.scrollbarPosition -= 10.0;
               }

               this.scrollbarPosition = (int)MathHelper.clamp_double(this.scrollbarPosition, 0.0, d - d4);
            }
         } else {
            this.scrollTarget = 0.0;
            this.scrollbarPosition = 0.0;
         }

         if (this.draggingScrollbar && n2 - this.lastMouseY != 0.0) {
            this.scrollbarPosition = this.scrollbarPosition + (n2 - this.lastMouseY);
            this.scrollbarPosition = (int)MathHelper.clamp_double(this.scrollbarPosition, 0.0, d - d4);
            this.lastMouseY = n2;
         }

         double d10 = this.height;
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0 + d10 + 40.0,
               this.x + 130.0,
               this.y + 20.0 + d10 + 45.0,
               new Color(37, 37, 37).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.x,
               this.y + 20.0 + d10 + 40.0,
               this.x + 130.0,
               this.y + 20.0 + d10 + 45.0,
               new Color(0, 0, 0, (int)(200.0 * opacity)).getRGB()
            );
         }

         float f2 = (float)(this.x + 130.0 - 3.2F);
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawString("◢", f2, (float)(this.y + 20.0 + d10 + 40.0) - 2.5F, new Color(80, 80, 80, 150).getRGB());
         if (this.resizing) {
            this.height = (int)MathHelper.clamp_double(n2 - 40 - (this.y + 20.0), 10.0, 9999.0);
            this.scrollbarPosition = 0.0;
            this.scrollTarget = 0.0;
         }
      }
   }

   @Override
   public void setHeight(double d) {
      this.height = d;
   }

   public ScriptsPanel(ClickGuiScreen clickGuiScreen, int x, int y) {
      super(clickGuiScreen, null, x, y);
      this.scriptEntries = new CopyOnWriteArrayList();
      this.x = x;
      this.y = y;
      this.clickGuiScreen = clickGuiScreen;
      this.actionButton2 = new ActionButton("Load/Unload", string -> {
         if (this.getScriptEntry() != null) {
            if (this.getScriptEntry().getScript().isEnabled()) {
               clickGuiScreen.setModule(this.getScriptEntry().getScript().getModule());
               this.getScriptEntry().getScript().setState(false);
               this.reloadScripts();
            } else {
               Novoline.getInstance().getScriptManager().enableScript(this.getScriptEntry().getScript().getName());
               this.reloadScripts();
               clickGuiScreen.run2();
            }
         }
      }, 121.0, 18.0);
      this.actionButton = new ActionButton("Refresh", string2 -> {
         this.reloadScripts();
         clickGuiScreen.run2();
      }, 57.5, 18.0);
      this.actionButton3 = new ActionButton("Delete", string3 -> {
         if (this.getScriptEntry() != null) {
            if (this.getScriptEntry().getScript().isEnabled()) {
               this.getScriptEntry().getScript().setState(false);
            }

            Novoline.getInstance().getScriptManager().deleteScriptFile(this.getScriptEntry().getScript().getName());
            clickGuiScreen.setModule(this.getScriptEntry().getScript().getModule());
         }

         this.reloadScripts();
      }, 57.5, 18.0);
      this.reloadScripts();
   }

   public ScriptEntry getScriptEntry() {
      return (ScriptEntry)this.scriptEntries.stream().filter(ScriptEntry::isEnabled).findFirst().orElse(null);
   }

   @Override
   public void setExpanded(boolean flag) {
      this.expanded = flag;
   }

   @Override
   public void setY(double d) {
      this.y = d;
   }

   @Override
   public double getX() {
      return this.x;
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      this.dragging = false;
      this.draggingScrollbar = false;
      this.resizing = false;
   }

   @Override
   public void setX(double d) {
      this.x = d;
   }

   @Override
   public double getY() {
      return this.y;
   }
}
