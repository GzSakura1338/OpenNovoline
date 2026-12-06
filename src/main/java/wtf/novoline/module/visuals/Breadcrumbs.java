package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public class Breadcrumbs extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("color")
   private final ColorValue color;
   @ConfigKey("color-mode")
   private final StringValue colorMode;
   private List<BreadcrumbPoint> list = new CopyOnWriteArrayList();

   public Breadcrumbs(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.colorMode = StringValue.createStringValue("Client").computeStringValue("Client", "Custom");
      this.color = ColorValue.createColorValue(new Color(200, 200, 200).getRGB());
      ModuleSettings.register(new ModuleSetting("BC_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, this, this.colorMode));
      ModuleSettings.register(
         new ModuleSetting("BC_COLOR", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> this.colorMode.checkText2("Custom"))
      );
   }

   public int calculateNumber(int n, int n2) {
      double d = Math.ceil(System.currentTimeMillis() - (long)n * n2) / 11.0;
      d %= 360.0;
      Color color = Color.getHSBColor((float)(d / 360.0), 1.0F, 0.7F);
      return new Color(color.getRed(), color.getGreen(), color.getBlue()).getRGB();
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.minecraft.thePlayer.isMoving()) {
         this.list
            .add(
               new BreadcrumbPoint(
                  this.minecraft.getRenderManager().renderPosX,
                  this.minecraft.getRenderManager().renderPosY + 0.1,
                  this.minecraft.getRenderManager().renderPosZ
               )
            );
      }

      long l = 0L;
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glLineWidth(2.0F);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(2881);
      GL11.glEnable(2848);
      GL11.glBegin(3);

      for (BreadcrumbPoint breadcrumbPoint : this.list) {
         breadcrumbPoint.setNumber(breadcrumbPoint.getNumber() + 1);
         if (breadcrumbPoint.getNumber() > 250) {
            this.list.remove(breadcrumbPoint);
         }

         RenderUtils.glColor(this.computeColor(l).getRGB());
         GL11.glVertex3d(
            breadcrumbPoint.getAmount2() - this.minecraft.getRenderManager().renderPosX,
            breadcrumbPoint.getAmount3() - this.minecraft.getRenderManager().renderPosY,
            breadcrumbPoint.getAmount() - this.minecraft.getRenderManager().renderPosZ
         );
         l -= 40L;
      }

      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glDisable(2848);
      GL11.glDisable(2881);
      GL11.glPopMatrix();
   }

   private Color computeColor(long l) {
      return this.colorMode.checkText2("Custom") ? this.color.getColor() : new Color(Colors.getHudColor(l));
   }
}
