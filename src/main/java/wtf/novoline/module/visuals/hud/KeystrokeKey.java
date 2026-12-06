package wtf.novoline.module.visuals.hud;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class KeystrokeKey {
   private double y;
   private String label;
   public final HUD hUD;
   private double x;
   private double height;
   private double width;
   private List<KeystrokeRipple> ripples;
   private KeyBinding keyBinding;

   public void drawBackground(boolean flag, Color color) {
      if (flag) {
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw(
               this.x,
               this.y,
               this.width,
               this.height,
               HUD.keyStrokesRadiusOf(this.hUD).getValue(),
               HUD.keyStrokesSmoothnessOf(this.hUD).getValue().intValue(),
               color,
               true
            );
      } else {
         RenderUtils.drawRoundedRectWithOutline(
            this.x, this.y, this.width, this.height, HUD.keyStrokesRadiusOf(this.hUD).getValue() / 2.0, 1.0F, color.getRGB(), 0
         );
      }
   }

   public static KeyBinding createKeyBinding(KeystrokeKey keystrokeKey) {
      return keystrokeKey.keyBinding;
   }

   public KeystrokeKey(HUD hud, String text, double doubleValue2, double doubleValue, double doubleValue4, double doubleValue3) {
      this.hUD = hud;
      this.ripples = new ArrayList();
      this.x = doubleValue2;
      this.y = doubleValue;
      this.width = doubleValue4;
      this.height = doubleValue3;
      this.label = text;
      this.keyBinding = this.label.equals("LMB") ? HUD.minecraftOf(hud).gameSettings.keyBindAttack : HUD.minecraftOf2(hud).gameSettings.keyBindUseItem;
   }

   public void addRipple() {
      this.ripples.add(new KeystrokeRipple(this, HUD.keyStrokesAlphaOf(this.hUD).getValue()));
   }

   public void draw() {
      CustomFontRenderer customFontRenderer = HUD.fontFamily10Of(this.hUD).ofSize(23);
      this.drawBackground(true, new Color(0, 0, 0, HUD.keyStrokesAlphaOf(this.hUD).getValue()));
      customFontRenderer.drawString(
         this.label,
         this.x + this.width / 2.0 - customFontRenderer.getStringWidth(this.label) / 2 - 0.5,
         this.y + this.height / 2.0 - customFontRenderer.getHeight() / 2,
         16777215,
         true
      );
      StencilUtil.beginWrite(false);
      this.drawBackground(false, Color.BLACK);
      StencilUtil.beginRead(true);
      this.ripples
         .forEach(
            helper47 -> helper47.draw(
               this.x + this.width / 2.0, this.y + this.height / 2.0, Colors.getHudColor(0L)
            )
         );
      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      this.ripples.removeIf(helper472 -> KeystrokeRipple.alphaOf(helper472) <= 0);
   }

   public KeystrokeKey(HUD hUD, KeyBinding keyBinding, double doubleValue2, double doubleValue, double doubleValue4, double doubleValue3) {
      this.hUD = hUD;
      this.ripples = new ArrayList();
      this.keyBinding = keyBinding;
      this.x = doubleValue2;
      this.y = doubleValue;
      this.width = doubleValue4;
      this.height = doubleValue3;
      this.label = Keyboard.getKeyName(keyBinding.getKeyCode());
   }

   public static List ripplesOf(KeystrokeKey keystrokeKey) {
      return keystrokeKey.ripples;
   }
}
