package cc.novoline.synthetic;

import wtf.novoline.module.visuals.HUD;
import wtf.novoline.font.CustomFontRenderer;

public class HudDrawStringCall {
   public static void handleHUD(HUD hud, CustomFontRenderer customFontRenderer, String string, double d, double d2, boolean flag, boolean flag2, int n, int n2) {
      hud.handleCustomFontRenderer(customFontRenderer, string, d, d2, flag, n, n2);
   }
}
