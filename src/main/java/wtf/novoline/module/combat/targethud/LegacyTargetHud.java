package wtf.novoline.module.combat.targethud;

import java.awt.Color;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.combat.TargetHUD;
import wtf.novoline.module.visuals.HUD;
import cc.novoline.synthetic.TargetHudAccess;
import wtf.novoline.event.EventBus;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.render.ParticleSystem;
import wtf.novoline.utils.render.RenderUtils;

public class LegacyTargetHud {
   private ParticleSystem particleSystem;
   private EntityPlayer target;
   private double height;
   private boolean dragging;
   private double dragOffsetY;
   private double centerX;
   private ScaleAnimation scaleAnimation;
   private double width;
   private double centerY;
   private double dragOffsetX;
   private int lastTargetId;
   private Stopwatch stopwatch;
   public final TargetHUD targetHUD;
   private float displayedHealth;

   private void drawHead(EntityPlayer entityPlayer, double d, double d2, double d3, double d4) {
      NetworkPlayerInfo networkPlayerInfo = NetHandlerPlayClient.getPlayerInfo(entityPlayer.getUUID());
      ResourceLocation resourceLocation;
      if (networkPlayerInfo == null) {
         resourceLocation = DefaultPlayerSkin.getDefaultSkin(entityPlayer.getUUID());
      } else {
         resourceLocation = networkPlayerInfo.getLocationSkin();
      }

      d -= d3 * 0.5;
      d2 -= d3 * 0.5;
      TargetHUD.minecraftOf11(this.targetHUD).getTextureManager().bindTexture(resourceLocation);
      GlStateManager.enableBlend();
      GlStateManager.alphaFunc(516, 0.0F);
      GL11.glColor4d(1.0, 1.0, 1.0, d4);
      Gui.handleAmount(d, d2, 8.0F, 8.0F, 8, 8, d3, d3, 64.0F, 64.0F);
      RenderUtils.drawRect(d, d2, d + d3, d2 + d3, Colors.rgba(255, 0, 0, 10 * entityPlayer.hurtTime));
   }

   private double fadeAlpha(double d) {
      boolean pulsing = this.scaleAnimation.isPulsing();
      double d2 = this.stopwatch.progress(800L, 1.0);
      return MathHelper.clamp_double(d * (pulsing ? 1.0 - d2 : d2), 0.05, 1.0);
   }

   public static ScaleAnimation scaleAnimationOf(LegacyTargetHud legacyTargetHud) {
      return legacyTargetHud.scaleAnimation;
   }

   private float fadeAlpha(float f) {
      boolean pulsing = this.scaleAnimation.isPulsing();
      double d = this.stopwatch.progress(800L, 1.0);
      return MathHelper.clamp_float((float)(f * (pulsing ? 1.0 - d : d)), 0.05F, 1.0F);
   }

   public void configureParticles() {
      if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Breath")) {
         this.particleSystem.draw(false, TargetHUD.colorOf(this.targetHUD).getValue(), true);
      } else {
         this.particleSystem.draw(false, true);
      }
   }

   public void renderScaled(Runnable runnable) {
      this.scaleAnimation.render(this.centerX, this.centerY, 0.1, runnable, 200L, 300L);
   }

   public void drawCurrentTarget() {
      if (this.target != null) {
         double d = GuiScaleUtil.getInverseScale(true);
         this.draw(this.target);
         GuiScaleUtil.undoScale(d);
      }
   }

   public void startShow() {
      this.scaleAnimation.start(0.2);
      this.stopwatch.reset();
      this.lastTargetId = -1;
      EventBus.unregister(this);
   }

   private void drawHealthBar(EntityPlayer entityPlayer, HUD hud, double d, double d2, double d3, double d4, int n, int n2, int n3) {
      float health = entityPlayer.getHealth();
      float maxHealth = entityPlayer.getMaxHealth();
      float f = 2000 / TargetHUD.minecraftOf8(this.targetHUD).getRightClickDelayTimer();
      if (this.lastTargetId != entityPlayer.getEntityId()) {
         this.displayedHealth = health;
         this.lastTargetId = entityPlayer.getEntityId();
      } else if (this.displayedHealth > health) {
         this.displayedHealth = MathHelper.clamp_float(this.displayedHealth - 0.00625F * f, health, 999.0F);
      } else if (this.displayedHealth < health) {
         this.displayedHealth = MathHelper.clamp_float(this.displayedHealth + 0.00625F * f, 0.0F, health);
      }

      RenderUtils.drawRect(d - 1.0, d2 - 1.0, d + d3 + 1.0, d2 + d4 + 1.0, Colors.rgba(50, 50, 50, this.fadeAlpha(255)));
      double d5 = d3 / maxHealth * this.displayedHealth;
      Color color = new Color(n);
      Color color2 = new Color(n2);
      Color color3 = new Color(n3);
      if (this.stopwatch.getElapsed() > 800L) {
         if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
            RenderUtils.drawSideGradientRect(d, d2, d5, d4, color2.darker().getRGB(), color3.darker().getRGB());
         } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Static")) {
            RenderUtils.drawRect(d, d2, d + d5, d2 + d4, color.darker().getRGB());
         } else {
            RenderUtils.drawRect(d, d2, d + d5, d2 + d4, new Color(Colors.breath(n)).darker().getRGB());
         }
      }

      d5 = d3 / maxHealth * health;
      if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
         RenderUtils.drawSideGradientRect(d, d2, d5, d4, n2, n3);
      } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Static")) {
         RenderUtils.drawRect(d, d2, d + d5, d2 + d4, n);
      } else {
         RenderUtils.drawRect(d, d2, d + d5, d2 + d4, Colors.breath(n));
      }

      String string = MathHelper.calculateAmount3(100.0 / maxHealth * this.displayedHealth, 1) + "%";
      TargetHUD.minecraftOf7(this.targetHUD)
         .standardGalacticFontRenderer
         .handleText(
            string,
            d + d3 * 0.5 - TargetHUD.minecraftOf10(this.targetHUD).standardGalacticFontRenderer.calculateNumber(string) / 2,
            d2 + 1.0,
            Colors.withAlpha(16777215, this.fadeAlpha(255)),
            true
         );
   }

   public void setTarget(EntityPlayer entityPlayer) {
      this.target = entityPlayer;
      if (TargetHUD.drawDropEffectOf(this.targetHUD).getValue() && this.target != null && this.target.hurtTime == 9) {
         if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
            this.particleSystem
               .spawn(
                  TargetHUD.colorBeginOf(this.targetHUD).getValue(),
                  TargetHUD.colorEndOf(this.targetHUD).getValue(),
                  20.0,
                  TargetHUD.dropEffectQuantityOf(this.targetHUD).getValue()
               );
         } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Static")) {
            this.particleSystem
               .spawn(TargetHUD.colorOf(this.targetHUD).getValue(), 20.0, TargetHUD.dropEffectQuantityOf(this.targetHUD).getValue());
         } else {
            this.particleSystem.spawn(20.0, TargetHUD.dropEffectQuantityOf(this.targetHUD).getValue());
         }
      }
   }

   private void draw(EntityPlayer entityPlayer) {
      HUD module = Modules.HUD.getModule();
      FontRenderer fontRenderer = TargetHUD.minecraftOf3(this.targetHUD).standardGalacticFontRenderer;
      double d = TargetHUD.currentXOf(this.targetHUD);
      double d2 = TargetHUD.currentYOf(this.targetHUD);
      this.width = Math.max(92, 44 + fontRenderer.calculateNumber(entityPlayer.getName()));
      this.height = 42.0;
      this.centerX = d + this.width * 0.5;
      this.centerY = d2 + this.height * 0.5;
      int n = Colors.withAlpha(TargetHUD.colorOf(this.targetHUD).getValue(), this.fadeAlpha(255));
      int n2 = Colors.withAlpha(TargetHUD.colorBeginOf(this.targetHUD).getValue(), this.fadeAlpha(255));
      int n3 = Colors.withAlpha(TargetHUD.colorEndOf(this.targetHUD).getValue(), this.fadeAlpha(255));
      this.renderScaled(
         () -> {
            RenderUtils.drawRect(
               d, d2, d + this.width, d2 + this.height, Colors.rgba(50, 50, 50, this.fadeAlpha(255))
            );
            RenderUtils.drawRect(
               d + 1.0,
               d2 + 1.0,
               d + this.width - 1.0,
               d2 + this.height - 1.0,
               Colors.rgba(60, 60, 60, this.fadeAlpha(255))
            );
         }
      );
      this.particleSystem.spawnX = d + 21.0;
      this.particleSystem.spawnY = d2 + 21.0;
      this.configureParticles();
      this.renderScaled(
         () -> {
            this.drawHead(entityPlayer, d + 21.0, d2 + 21.0, 38.0 - 0.2 * entityPlayer.hurtTime, this.fadeAlpha(1.0));
            fontRenderer.handleText(
               entityPlayer.getName(), d + 42.0, d2 + this.height * 0.5 - 12.0, Colors.withAlpha(16777215, this.fadeAlpha(255)), true
            );
            this.drawHealthBar(entityPlayer, module, d + 42.0, d2 + this.height * 0.5, this.width - 45.0, 10.0, n, n2, n3);
         }
      );
   }

   public void drawTarget(EntityPlayer entityPlayer) {
      double d = GuiScaleUtil.getInverseScale(true);
      this.draw(entityPlayer);
      GuiScaleUtil.undoScale(d);
   }

   public void onGuiScreenEvent(GuiScreenEvent guiScreenEvent) {
      if (guiScreenEvent.getGuiScreen() instanceof GuiChat) {
         double d = GuiScaleUtil.scaleXInt(guiScreenEvent.getNumber2());
         double d2 = GuiScaleUtil.scaleYInt(guiScreenEvent.getNumber3());
         double d3 = TargetHUD.posXOf(this.targetHUD).getValue();
         double d4 = TargetHUD.posYOf(this.targetHUD).getValue();
         boolean flag = d > d3 && d <= d3 + this.width && d2 > d4 && d2 <= d4 + this.height;
         if (guiScreenEvent.getAction() == GuiScreenAction.CLICK) {
            if (guiScreenEvent.getNumber() == 0 && flag) {
               this.dragOffsetX = d3 - d;
               this.dragOffsetY = d4 - d2;
               this.dragging = true;
            }
         } else if (guiScreenEvent.getAction() == GuiScreenAction.RENDER) {
            if (this.dragging) {
               TargetHUD.posXOf(this.targetHUD)
                  .setValue(
                     MathHelper.clamp_double(
                        this.dragOffsetX + d,
                        TargetHUD.posXOf(this.targetHUD).getMin(),
                        TargetHUD.posXOf(this.targetHUD).getMax()
                     )
                  );
               TargetHUD.posYOf(this.targetHUD)
                  .setValue(
                     MathHelper.clamp_double(
                        this.dragOffsetY + d2,
                        TargetHUD.posYOf(this.targetHUD).getMin(),
                        TargetHUD.posYOf(this.targetHUD).getMax()
                     )
                  );
            }

            if (!TargetHUD.hasTargetOf(this.targetHUD)) {
               this.drawTarget(this.target = TargetHUD.minecraftOf13(this.targetHUD).thePlayer);
            }

            if (flag) {
               double d5 = GuiScaleUtil.getInverseScale(true);
               RenderUtils.drawRoundedRectWithOutline(
                  d3, d4, this.width, this.height, 0.0, 2.5F, Colors.rgba(0, 0, 0, 100), Colors.WHITE.getColor()
               );
               GuiScaleUtil.undoScale(d5);
            }
         } else if (guiScreenEvent.getAction() == GuiScreenAction.RELEASE && guiScreenEvent.getNumber() == 0) {
            this.dragging = false;
         } else if (guiScreenEvent.getAction() == GuiScreenAction.INITIAL && !TargetHUD.hasTargetOf(this.targetHUD)) {
            this.startShow();
         } else if (guiScreenEvent.getAction() == GuiScreenAction.CLOSE && !TargetHUD.isVisibleOf(this.targetHUD)) {
            this.startHide();
         }
      }
   }

   public LegacyTargetHud(TargetHUD targetHUD, TargetHudAccess targetHudAccess) {
      this(targetHUD);
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (this.scaleAnimation.getScale() <= 0.05) {
         EventBus.unregister(this);
      } else {
         this.drawCurrentTarget();
      }
   }

   private int fadeAlpha(int n) {
      boolean pulsing = this.scaleAnimation.isPulsing();
      double d = this.stopwatch.progress(800L, 1.0);
      return MathHelper.clamp_int((int)(n * (pulsing ? 1.0 - d : d)), 35, 255);
   }

   public void startHide() {
      this.scaleAnimation.pulse();
      this.stopwatch.reset();
      EventBus.register(this);
   }

   private LegacyTargetHud(TargetHUD targetHUD) {
      this.targetHUD = targetHUD;
      this.scaleAnimation = new ScaleAnimation();
      this.stopwatch = new Stopwatch();
      this.particleSystem = new ParticleSystem();
   }
}
