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
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.event.JumpEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public class JumpCircle extends Module {
   private static final Map MAP = new HashMap(13);
   private boolean flag;
   @ConfigKey("radius")
   private final FloatValue radius;
   @ConfigKey("color")
   private final ColorValue color;
   private List<JumpCircleRing> list = new CopyOnWriteArrayList();
   @ConfigKey("color-mode")
   private final StringValue colorMode = StringValue.createStringValue("Client").computeStringValue("Client", "Custom");

   public JumpCircle(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.color = ColorValue.createColorValue(new Color(200, 200, 200).getRGB());
      this.radius = FloatValue.createFloatValue(1.0F).minimum(0.5F).maximum(2.0F);
      ModuleSettings.register(new ModuleSetting("JC_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, this, this.colorMode));
      ModuleSettings.register(
         new ModuleSetting("JC_COLOR", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> this.colorMode.checkText2("Custom"))
      );
      ModuleSettings.register(new ModuleSetting("JC_RADIUS", "Radius", SettingType.SLIDER, this, this.radius, 0.1));
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(3553);
      GlStateManager.disableDepth();
      GL11.glEnable(2848);
      GL11.glDisable(2896);
      GL11.glDepthMask(false);
      GL11.glHint(3154, 4354);
      GL11.glLineWidth(5.0F);
      GL11.glShadeModel(7425);
      boolean flag = false;

      for (JumpCircleRing jumpCircleRing : this.list) {
         double d = jumpCircleRing.getAmount();
         double d2 = jumpCircleRing.getAmount2();
         double d3 = JumpCircleRing.vec3dOf(jumpCircleRing).getAmount3() - this.minecraft.getRenderManager().renderPosX;
         double d4 = JumpCircleRing.vec3dOf(jumpCircleRing).getAmount2() - this.minecraft.getRenderManager().renderPosY;
         double d5 = JumpCircleRing.vec3dOf(jumpCircleRing).getAmount() - this.minecraft.getRenderManager().renderPosZ;
         GL11.glBegin(5);

         for (int i = 0; i < 361; i++) {
            double d6 = d * Math.cos(i * Math.PI / 180.0);
            double d7 = d * Math.sin(i * Math.PI / 180.0);
            double d8 = (d - Math.min(0.2, d)) * Math.cos(i * Math.PI / 180.0);
            double d9 = (d - Math.min(0.2, d)) * Math.sin(i * Math.PI / 180.0);
            RenderUtils.glColor(new Color(this.getColor().getRed(), this.getColor().getGreen(), this.getColor().getBlue(), (int)d2));
            GL11.glVertex3d(d3 + d6, d4, d5 + d7);
            RenderUtils.glColor(new Color(this.getColor().getRed(), this.getColor().getGreen(), this.getColor().getBlue(), 0));
            GL11.glVertex3d(d3 + d8, d4, d5 + d9);
         }

         GL11.glEnd();
         GL11.glBegin(5);

         for (int j = 0; j < 361; j++) {
            double d10 = d * 1.2 * Math.cos(j * Math.PI / 180.0);
            double d11 = d * 1.2 * Math.sin(j * Math.PI / 180.0);
            double d12 = d * Math.cos(j * Math.PI / 180.0);
            double d13 = d * Math.sin(j * Math.PI / 180.0);
            RenderUtils.glColor(new Color(this.getColor().getRed(), this.getColor().getGreen(), this.getColor().getBlue(), 0));
            GL11.glVertex3d(d3 + d10, d4, d5 + d11);
            RenderUtils.glColor(new Color(this.getColor().getRed(), this.getColor().getGreen(), this.getColor().getBlue(), (int)d2 / 2));
            GL11.glVertex3d(d3 + d12, d4, d5 + d13);
         }

         GL11.glEnd();
         if (jumpCircleRing.getAmount() >= this.radius.getValue().floatValue() - 0.05) {
            jumpCircleRing.setAmount(MathHelper.clamp_float(jumpCircleRing.getAmount2() - 1.0F, 0.0F, 255.0F));
         }

         jumpCircleRing.setAmount2(MathHelper.clamp_float((float)(jumpCircleRing.getAmount() + 0.005), 0.0F, this.radius.getValue()));
         if (JumpCircleRing.calculateAmount(jumpCircleRing) <= 0.0F) {
            this.list.remove(jumpCircleRing);
         }
      }

      GL11.glDepthMask(true);
      GlStateManager.enableDepth();
      GL11.glDisable(2848);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   private Color getColor() {
      return this.colorMode.checkText2("Custom") ? this.color.getColor() : new Color(Colors.getHudColor(0L));
   }

   public static Minecraft minecraftOf(JumpCircle jumpCircle) {
      return jumpCircle.minecraft;
   }

   public static Minecraft minecraftOf2(JumpCircle jumpCircle) {
      return jumpCircle.minecraft;
   }

   public static Minecraft minecraftOf3(JumpCircle jumpCircle) {
      return jumpCircle.minecraft;
   }

   @EventTarget
   public void onJump(JumpEvent jumpEvent) {
      this.run();
   }

   public void run() {
      if (this.isEnabled()) {
         this.list.add(new JumpCircleRing(this));
      }
   }
}
