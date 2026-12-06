package wtf.novoline.utils.notification;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.NotifIconsFont;
import wtf.novoline.font.NotificationIconsOldFont;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class Notification {
   public double doubleValue;
   public double doubleValue2;
   public NotificationType notificationType;
   private double doubleValue3;
   public String message;
   private Stopwatch stopwatch = new Stopwatch();
   private boolean closing;
   public double doubleValue4;
   public double doubleValue5;
   public double doubleValue6;
   private Timer timer = new Timer();
   public double doubleValue7;
   private Minecraft minecraft;
   public double doubleValue8;
   public long duration;
   private NotificationManager notificationManager;
   public String title;
   public CustomFontRenderer customFontRenderer;
   private double doubleValue9;
   private double doubleValue10;
   public double doubleValue11;
   private CustomFontRenderer customFontRenderer2;
   public ScaleAnimation scaleAnimation;

   public void updatePosition() {
      new ScaledResolution(this.minecraft);
      double d = 42 * (this.notificationManager.getNotifications().indexOf(this) + 1) - 24;
      double d2 = 2000 / this.minecraft.getRightClickDelayTimer();
      if (this.doubleValue2 > d) {
         this.doubleValue2 = MathHelper.clamp_double(this.doubleValue2 - 0.125 * d2, d, 999.0);
      } else if (this.doubleValue2 < d) {
         this.doubleValue2 = MathHelper.clamp_double(this.doubleValue2 + 0.125 * d2, 0.0, d);
      }

      double d3 = 32.0;
      this.scaleAnimation
         .render(
            this.doubleValue8,
            this.scaleAnimation.isPulsing() ? this.doubleValue2 + d3 / 2.0 : 0.0,
            0.1,
            () -> {
               CustomFontRenderer customFontRenderer = NotifIconsFont.FAMILY.ofSize(50);
               int n = customFontRenderer.getStringWidth(this.getIcon());
               double d4 = Math.max(150, this.customFontRenderer.getStringWidth(this.message) + n + 5);
               Color color = this.getColor();
               MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
                  .draw(
                     this.doubleValue8 - d4 / 2.0 - 6.0,
                     this.doubleValue2,
                     d4 + 12.0,
                     d3,
                     d3 - 2.0,
                     5.0,
                     new Color(color.getRed(), color.getGreen(), color.getBlue(), 190),
                     true
                  );
               this.handleText2(
                  this.title,
                  this.doubleValue8 - this.customFontRenderer2.getStringWidth(this.title) / 2,
                  this.doubleValue2 + d3 / 2.0 - this.customFontRenderer2.getHeight() - 1.0
               );
               customFontRenderer.drawString(
                  this.getIcon(), this.doubleValue8 - d4 / 2.0, this.doubleValue2 + d3 / 2.0 - customFontRenderer.getHeight() / 2, 16777215, true
               );
               this.handleText(
                  this.message,
                  this.doubleValue8 - this.customFontRenderer.getStringWidth(this.message) / 2 + n / 2 - 1.0,
                  this.doubleValue2 + d3 - this.customFontRenderer.getHeight() - 5.0
               );
            },
            300L
         );
      if (this.timer.hasElapsed(this.duration) && !this.closing) {
         this.scaleAnimation.pulse();
         this.closing = true;
      } else if (this.timer.hasElapsed(this.duration + 600L)) {
         this.notificationManager.getNotifications().remove(this);
      }
   }

   public Timer getTimer() {
      return this.timer;
   }

   public double getDurationAsDouble() {
      return this.duration;
   }

   public Color getColor() {
      switch (this.notificationType) {
         case WARNING:
            return new Color(255, 182, 0);
         case SUCCESS:
            return new Color(85, 255, 53);
         case ERROR:
            return new Color(255, 72, 72);
         default:
            return new Color(0, 120, 200);
      }
   }

   public String getIconAlt() {
      String string = "A";
      boolean flag = false;
      switch (this.notificationType) {
         case WARNING:
            string = ",";
            break;
         case SUCCESS:
            string = "!";
            break;
         case ERROR:
            string = "\"";
            break;
         case INFO:
            string = "'";
      }

      return string;
   }

   public NotificationType getNotificationType() {
      return this.notificationType;
   }

   private void handleText(String string, double d, double d2) {
      HUD module = Modules.HUD.getModule();
      int n = 83;
      if (module.getNotificationFont().checkText2("Default")) {
         this.customFontRenderer.drawString(string, d, d2, 16777215, true);
      } else {
         this.minecraft.fontRendererObj.drawString(string, (float)d, (float)d2, 16777215, true);
      }
   }

   public void render() {
      GL11.glPushMatrix();
      ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
      HUD module = Modules.HUD.getModule();
      boolean flag2 = this.notificationType == NotificationType.WARNING;
      boolean flag3 = module.getNotificationFont().checkText2("Default");
      boolean flag = module.getNotificationShowDelay().getValue();
      boolean flag5 = module.getNotificationAccentColor().checkText2("Synced");
      CustomFontRenderer customFontRenderer3 = NotificationIconsOldFont.FAMILY.ofSize(72);
      CustomFontRenderer customFontRenderer = SfMediumFont.FAMILY.ofSize(20);
      CustomFontRenderer customFontRenderer5 = SfBoldFont.FAMILY.ofSize(20);
      String iconAlt = this.getIconAlt();
      Color color = this.getColor();
      float[] fArray = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), new float[3]);
      int n = flag5 ? Colors.getHudColor(0L) : Color.getHSBColor(fArray[0], 0.55F, fArray[2]).getRGB();
      double d = MathHelper.calculateAmount3((this.duration - this.timer.getElapsed()) * 0.001, 1);
      String string = flag ? " " + EnumChatFormatting.GRAY + String.format("(%.1fs)", d).replace(",", ".") + EnumChatFormatting.RESET : "";
      int n2 = flag3 ? customFontRenderer.getStringWidth(this.message) : this.minecraft.standardGalacticFontRenderer.calculateNumber(this.message);
      int n3 = customFontRenderer3.getStringWidth(iconAlt);
      double d2 = (this.title + string).length() * 4.25;
      double d3 = Math.max(n2 + (flag ? 0 : 4), d2);
      double d4 = this.doubleValue8 - d3 - 6.0;
      double d5 = d3 + n3 + 14.0;
      double d6 = d4 - n3 - 8.0;
      double d7 = scaledResolution.getNumber2() - 48 * (this.notificationManager.getNotifications().indexOf(this) + 1);
      double d8 = 2000 / this.minecraft.getRightClickDelayTimer();
      if (this.doubleValue2 > d7) {
         this.doubleValue2 = MathHelper.clamp_double(this.doubleValue2 - 0.125 * d8, d7, 999.0);
      } else if (this.doubleValue2 < d7) {
         this.doubleValue2 = MathHelper.clamp_double(this.doubleValue2 + 0.125 * d8, 0.0, d7);
      }

      double d9 = scaledResolution.getAmount2() - d6;
      if (d > 0.0) {
         this.doubleValue = this.stopwatch.progress(200L, d9);
      } else if (d == 0.0) {
         this.stopwatch.reset();
      } else {
         this.doubleValue = d9 - this.stopwatch.progress(200L, d9);
      }

      GL11.glTranslated(d9 - this.doubleValue, 0.0, 0.0);
      RenderUtils.drawRect(d6, this.doubleValue2 - 22.0, d6 + d5, this.doubleValue2 + 17.0, Colors.rgba(0, 0, 0, 100));
      RenderUtils.drawRect(d6, this.doubleValue2 + 15.0, d6 + d5 / this.duration * this.timer.getElapsed(), this.doubleValue2 + 17.0, n);
      if (flag3) {
         customFontRenderer5.drawString(this.title + string, (float)d4, (float)(this.doubleValue2 - 14.0), 16777215, true);
         customFontRenderer.drawString(this.message, (float)d4, (float)(this.doubleValue2 + 1.0), Colors.rgba(225, 225, 225, 255), true);
      } else {
         this.minecraft.standardGalacticFontRenderer.drawString(this.title + string, (float)d4, (float)(this.doubleValue2 - 14.0), 16777215, true);
         this.minecraft
            .standardGalacticFontRenderer
            .drawString(this.message, (float)d4, (float)(this.doubleValue2 + 1.0), Colors.rgba(225, 225, 225, 255), true);
      }

      customFontRenderer3.drawString(iconAlt, d4 - 36.0 - (flag2 ? 1.5 : 0.0), this.doubleValue2 - 16.0, n, false);
      if (this.doubleValue <= 0.0 && this.timer.hasElapsed(10L)) {
         this.notificationManager.getNotifications().remove(this);
      }

      GL11.glPopMatrix();
   }

   public Notification(Notification notification, NotificationManager notificationManager) {
      this(notification.notificationType, notification.title, notification.message, notification.duration);
      this.notificationManager = notificationManager;
      this.scaleAnimation.start(0.05);
   }

   public String getMessage() {
      return this.message;
   }

   public Notification(NotificationType notificationType, String title, String message, long duration) {
      this.notificationType = notificationType;
      this.title = title;
      this.message = message;
      this.timer.reset();
      this.duration = duration;
      this.scaleAnimation = new ScaleAnimation();
      this.minecraft = Minecraft.getMinecraft();
      HUD module = Modules.HUD.getModule();
      if (module.getNotificationStyle().checkText2("Basic")) {
         this.customFontRenderer = SfBoldFont.FAMILY.ofSize(19);
         this.customFontRenderer2 = SfBoldFont.FAMILY.ofSize(22);
      } else {
         this.customFontRenderer = SfBoldFont.FAMILY.ofSize(22);
         this.customFontRenderer2 = SfBoldFont.FAMILY.ofSize(25);
      }

      this.stopwatch.reset();
      this.doubleValue = 0.0;
   }

   public void renderWithTimer() {
      double d = Math.min(this.duration, this.timer.getElapsed());
      double d2 = MathHelper.calculateAmount3(d / 1000.0, 1);
      HUD module = Modules.HUD.getModule();
      String string = module.getNotificationShowDelay().getValue() ? " (" + d2 + "s)" : "";
      String string2 = this.message + string;
      CustomFontRenderer customFontRenderer = NotifIconsFont.FAMILY.ofSize(50);
      String icon = this.getIcon();
      int n = customFontRenderer.getStringWidth(icon) + 3;
      double d3 = this.getStringWidth(this.message + (module.getNotificationShowDelay().getValue() ? " (8.8s)" : "")) + n;
      double d4 = 32.0;
      double d5 = this.doubleValue8 - d3;
      ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
      double d6 = scaledResolution.getNumber2() - 42 * (this.notificationManager.getNotifications().indexOf(this) + 1) - 6;
      double d7 = 2000 / this.minecraft.getRightClickDelayTimer();
      if (this.doubleValue2 > d6) {
         this.doubleValue2 = MathHelper.clamp_double(this.doubleValue2 - 0.125 * d7, d6, 999.0);
      } else if (this.doubleValue2 < d6) {
         this.doubleValue2 = MathHelper.clamp_double(this.doubleValue2 + 0.125 * d7, 0.0, d6);
      }

      this.doubleValue = d5 + d3 / 2.0;
      this.doubleValue11 = this.doubleValue2 + d4 / 2.0;
      this.doubleValue4 = d5 - 4.0;
      this.doubleValue6 = this.doubleValue2;
      this.doubleValue5 = d3 + 8.0;
      this.doubleValue7 = d4;
      this.scaleAnimation
         .render(
            this.doubleValue,
            this.doubleValue11,
            0.05,
            () -> {
               Color color = module.getNotificationBgColor().checkText2("Grey") ? new Color(65, 65, 65, 255) : new Color(0, 0, 0, module.getNotificationAlpha().getValue());
               MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
                  .draw(
                     this.doubleValue4,
                     this.doubleValue6,
                     this.doubleValue5,
                     this.doubleValue7,
                     0.0,
                     module.getNotificationShader().contains("Shadow") ? 3.0 : 0.0,
                     color,
                     true
                  );
               customFontRenderer.drawString(icon, d5, this.doubleValue2 + d4 / 2.0 - customFontRenderer.getHeight() / 2, 16777215, true);
               this.handleText2(this.title, d5 + n, this.doubleValue2 + 5.0);
               this.handleText(string2, d5 + n, this.doubleValue2 + 18.5);
               double d8 = (d3 + 4.0) / this.duration * d;
               if (module.getNotificationAccentColor().checkText2("Synced")) {
                  StringValue colorEffect = module.getColorEffect();
                  if (colorEffect.checkText2("Brightness")) {
                     RenderUtils.drawArc(d5 + n / 2 - 1.0, this.doubleValue2 + d4 / 2.0 - 1.0, 11.0, 3.0F, 360, Colors.breath(0));
                  } else {
                     RenderUtils.drawRainbowArc(d5 + n / 2 - 1.0, this.doubleValue2 + d4 / 2.0 - 1.0, 11.0, 3.0F, 360, 12L);
                  }

                  if (colorEffect.checkText2("Fade")) {
                     RenderUtils.drawSideGradientRect(
                        d5 - 4.0,
                        this.doubleValue2 + d4 - 2.0,
                        d8,
                        2.0,
                        module.getFadeBeginColor().getValue(),
                        module.getFadeEndColor().getValue()
                     );
                  } else if (colorEffect.checkText2("Rainbow")) {
                     RenderUtils.drawHueGradientBar(d5 - 4.0, this.doubleValue2 + d4 - 2.0, d5 + d8, this.doubleValue2 + d4);
                  } else if (colorEffect.checkText2("Brightness")) {
                     RenderUtils.drawRect(
                        d5 - 4.0, this.doubleValue2 + d4 - 2.0, d5 + d8, this.doubleValue2 + d4, Colors.breath(0)
                     );
                  } else {
                     RenderUtils.drawRect(
                        d5 - 4.0, this.doubleValue2 + d4 - 2.0, d5 + d8, this.doubleValue2 + d4, module.getColor().getValue()
                     );
                  }
               } else {
                  RenderUtils.drawArc(d5 + n / 2 - 1.0, this.doubleValue2 + d4 / 2.0 - 1.0, 11.0, 3.0F, 360, this.getColor().getRGB());
                  RenderUtils.drawRect(d5 - 4.0, this.doubleValue2 + d4 - 2.0, d5 + d8, this.doubleValue2 + d4, this.getColor().getRGB());
               }
            },
            200L
         );
      if (this.timer.hasElapsed(this.duration) && !this.closing) {
         this.scaleAnimation.pulse();
         this.closing = true;
      } else if (this.timer.hasElapsed(this.duration + 400L)) {
         this.notificationManager.getNotifications().remove(this);
      }
   }

   public String getIcon() {
      String string = "A";
      boolean flag = false;
      switch (this.notificationType) {
         case WARNING:
            string = "D";
            break;
         case SUCCESS:
            string = "A";
            break;
         case ERROR:
            string = "B";
            break;
         case INFO:
            string = "C";
      }

      return string;
   }

   public String getTitle() {
      return this.title;
   }

   private void handleText2(String string, double d, double d2) {
      HUD module = Modules.HUD.getModule();
      boolean flag = false;
      if (module.getNotificationFont().checkText2("Default")) {
         this.customFontRenderer2.drawString(string, d, d2, 16777215, true);
      } else {
         this.minecraft.fontRendererObj.drawString(string, (float)d, (float)d2, 16777215, true);
      }
   }

   private int getStringWidth(String string) {
      HUD module = Modules.HUD.getModule();
      boolean flag = false;
      return module.getNotificationFont().checkText2("Default") ? this.customFontRenderer.getStringWidth(string) : this.minecraft.fontRendererObj.calculateNumber(string);
   }
}
