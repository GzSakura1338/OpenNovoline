package wtf.novoline.module.visuals;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.network.play.server.S45PacketTitle;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.StringValue;

public class CustomTitle extends Module {
   private static final Map MAP = new HashMap(13);
   private ScaleAnimation scaleAnimation;
   private int intValue;
   @ConfigKey("style")
   private StringValue style = StringValue.createStringValue("Custom").computeStringValue("Custom", "Vanilla");
   @ConfigKey("no-render")
   private BooleanValue noRender = BooleanValue.createBooleanValue(false);
   private String text;
   private Stopwatch stopwatch;
   private String text2;

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
      this.text = null;
      this.text2 = null;
   }

   public CustomTitle(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.scaleAnimation = new ScaleAnimation();
      this.stopwatch = new Stopwatch();
      this.text = null;
      this.text2 = null;
      ModuleSettings.register(new ModuleSetting("CT_STYLE", "Style", SettingType.COMBOBOX, this, this.style, () -> !this.noRender.getValue()));
      ModuleSettings.register(new ModuleSetting("CT_NO_RENDER", "No Render", SettingType.CHECKBOX, this, this.noRender));
   }

   @Override
   public void onDisable() {
      this.text = null;
      this.text2 = null;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof S45PacketTitle) {
         S45PacketTitle s45PacketTitle = (S45PacketTitle)packetEvent.getPacket();
         if (this.style.checkText2("Custom")) {
            if (s45PacketTitle.getType() == S45PacketTitle.Type.TITLE) {
               this.text = s45PacketTitle.getMessage().getFormattedText();
            } else if (s45PacketTitle.getType() == S45PacketTitle.Type.SUBTITLE) {
               this.text2 = s45PacketTitle.getMessage().getFormattedText();
            }

            this.stopwatch.reset();
            this.scaleAnimation.start(0.0);
            this.intValue = 255;
         }

         if (this.style.checkText2("Custom") || this.noRender.getValue()) {
            packetEvent.setCancelled(true);
         }
      }
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (this.style.checkText2("Custom")) {
         ScaledResolution scaledResolution = render2DEvent.getScaledResolution();
         CustomFontRenderer customFontRenderer = SfBoldFont.FAMILY.ofSize(46);
         CustomFontRenderer customFontRenderer2 = SfBoldFont.FAMILY.ofSize(38);
         int n = Colors.rgba(255, 255, 255, this.intValue);
         double d = scaledResolution.getScaledWidth_double() / 2.0;
         double d2 = 114.0;
         this.scaleAnimation.render(d, d2, 0.1, () -> {
            if (this.text != null && !this.text.isEmpty()) {
               customFontRenderer.drawString(this.text, scaledResolution.getScaledWidth_double() / 2.0 - customFontRenderer.getStringWidth(this.text) / 2, 100.0, n, true, true);
            }

            if (this.text2 != null && !this.text2.isEmpty()) {
               customFontRenderer2.drawString(this.text2, scaledResolution.getScaledWidth_double() / 2.0 - customFontRenderer2.getStringWidth(this.text2) / 2, 125.0, n, true, true);
            }
         }, 300L);
         this.intValue = (int)(255.0 - this.stopwatch.progress(4000L, 255.0));
         if (this.intValue <= 40) {
            this.text = null;
            this.text2 = null;
         }
      }
   }
}
