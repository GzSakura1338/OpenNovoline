package wtf.novoline.module.misc;

import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.font.SfRegularFont;
import wtf.novoline.module.Modules;
import com.google.common.collect.Lists;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.player.BedBreaker;

public class Debug extends Module {
   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
   }

   @Override
   public void onEnable() {
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      try {
         CustomFontRenderer customFontRenderer = SfRegularFont.FAMILY.ofSize(20);
         float f = 150.0F;
         BedBreaker module = Modules.BEDBREAKER.getModule();

         for (Object object : Lists.newArrayList(module.getBreakProgress() > 0.0F)) {
            customFontRenderer.drawString(String.valueOf(object), 40.0, f, 16777215, true);
            f += customFontRenderer.getHeight() + 1;
         }
      } catch (NullPointerException nullPointerException) {
      }
   }

   public Debug(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
   }
}
