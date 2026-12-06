package wtf.novoline.module.combat.targethud;

import java.awt.Color;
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
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.SfRegularFont;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.GlowShaderHolder;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.ParticleSystem;
import wtf.novoline.utils.render.RenderUtils;

public class BasicTargetHud {
   private int lastTargetId;
   private boolean dragging;
   private double dragOffsetX;
   private double centerY;
   private ScaleAnimation scaleAnimation;
   private double height;
   private double dragOffsetY;
   private EntityPlayer target;
   private float displayedHealth;
   private ParticleSystem particleSystem;
   private Stopwatch stopwatch;
   private double centerX;
   public final TargetHUD targetHUD;
   private double width;

   public void startShow() {
      this.scaleAnimation.start(0.2);
      this.stopwatch.reset();
      this.lastTargetId = -1;
      EventBus.unregister(this);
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

   private int fadeAlpha(int n) {
      boolean pulsing = this.scaleAnimation.isPulsing();
      double d = this.stopwatch.progress(pulsing ? 800L : 500L, 1.0);
      return MathHelper.clamp_int((int)(n * (pulsing ? 1.0 - d : d)), 35, 255);
   }

   private double fadeAlpha(double d) {
      boolean pulsing = this.scaleAnimation.isPulsing();
      double d2 = this.stopwatch.progress(pulsing ? 800L : 500L, 1.0);
      return MathHelper.clamp_double(d * (pulsing ? 1.0 - d2 : d2), 0.05, 1.0);
   }

   public void drawCurrentTarget() {
      if (this.target != null) {
         double d = GuiScaleUtil.getInverseScale(true);
         this.draw(this.target);
         GuiScaleUtil.undoScale(d);
      }
   }

   private BasicTargetHud(TargetHUD targetHUD) {
      this.targetHUD = targetHUD;
      this.scaleAnimation = new ScaleAnimation();
      this.stopwatch = new Stopwatch();
      this.particleSystem = new ParticleSystem();
   }

   private void drawHealthBar(
      EntityPlayer entityPlayer, HUD hud, double d, double d2, double d3, double d4, double d5, int n, int n2, int n3
   ) {
      float health = entityPlayer.getHealth();
      float maxHealth = entityPlayer.getMaxHealth();
      float f = 2000 / TargetHUD.minecraftOf2(this.targetHUD).getRightClickDelayTimer();
      if (this.lastTargetId != entityPlayer.getEntityId()) {
         this.displayedHealth = health;
         this.lastTargetId = entityPlayer.getEntityId();
      } else if (this.displayedHealth > health) {
         this.displayedHealth = MathHelper.clamp_float(this.displayedHealth - 0.00625F * f, health, 999.0F);
      } else if (this.displayedHealth < health) {
         this.displayedHealth = MathHelper.clamp_float(this.displayedHealth + 0.00625F * f, 0.0F, health);
      }

      RenderUtils.drawRoundedRect(d, d2, d3, d4, d5, Colors.rgba(0, 0, 0, this.fadeAlpha(50)));
      double d6 = d3 / maxHealth * this.displayedHealth;
      if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
         RenderUtils.drawGradientRoundedRect(d, d2, d6, d4, d5, n2, n3);
      } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Static")) {
         RenderUtils.drawRoundedRect(d, d2, d6, d4, d5, n);
      } else {
         RenderUtils.drawRoundedRect(d, d2, d6, d4, d5, Colors.withAlpha(Colors.breath(n), this.fadeAlpha(255)));
      }
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (this.scaleAnimation.getScale() <= 0.05) {
         EventBus.unregister(this);
      } else {
         this.drawCurrentTarget();
      }
   }

   public void drawTarget(EntityPlayer entityPlayer) {
      double d = GuiScaleUtil.getInverseScale(true);
      this.draw(entityPlayer);
      GuiScaleUtil.undoScale(d);
   }

   public void configureParticles() {
      if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Breath")) {
         this.particleSystem
            .draw(
               TargetHUD.shadersOf(this.targetHUD).contains("Glow"),
               TargetHUD.colorOf(this.targetHUD).getValue(),
               TargetHUD.dropEffectModeOf(this.targetHUD).checkText2("Square")
            );
      } else {
         this.particleSystem
            .draw(TargetHUD.shadersOf(this.targetHUD).contains("Glow"), TargetHUD.dropEffectModeOf(this.targetHUD).checkText2("Square"));
      }
   }

   private float fadeAlpha(float f) {
      boolean pulsing = this.scaleAnimation.isPulsing();
      double d = this.stopwatch.progress(pulsing ? 800L : 500L, 1.0);
      return MathHelper.clamp_float((float)(f * (pulsing ? 1.0 - d : d)), 0.05F, 1.0F);
   }

   public void renderScaled(Runnable runnable) {
      this.scaleAnimation.render(this.centerX, this.centerY, 0.1, runnable, 200L, 300L);
   }

   public BasicTargetHud(TargetHUD targetHUD, TargetHudAccess targetHudAccess) {
      this(targetHUD);
   }

   private void draw(EntityPlayer entityPlayer) {
      HUD module = Modules.HUD.getModule();
      CustomFontRenderer customFontRenderer = SfRegularFont.FAMILY.ofSize(19);
      double[] dArray = new double[]{TargetHUD.currentXOf(this.targetHUD)};
      double[] dArray2 = new double[]{TargetHUD.currentYOf(this.targetHUD)};
      this.width = Math.max(105, 78 + customFontRenderer.getStringWidth(entityPlayer.getName()));
      this.height = 50.0;
      this.centerX = dArray[0] + this.width * 0.5;
      this.centerY = dArray2[0] + this.height * 0.5;
      int n = Colors.withAlpha(TargetHUD.colorOf(this.targetHUD).getValue(), this.fadeAlpha(255));
      int n2 = Colors.withAlpha(TargetHUD.colorBeginOf(this.targetHUD).getValue(), this.fadeAlpha(255));
      int n3 = Colors.withAlpha(TargetHUD.colorEndOf(this.targetHUD).getValue(), this.fadeAlpha(255));
      this.renderScaled(
         () -> MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw(
               dArray[0],
               dArray2[0],
               this.width,
               this.height,
               TargetHUD.roundnessOf(this.targetHUD).getValue().intValue(),
               TargetHUD.smoothnessOf(this.targetHUD).getValue().intValue(),
               new Color(0, 0, 0, this.fadeAlpha(TargetHUD.alphaOf(this.targetHUD).getValue())),
               true
            )
      );
      this.particleSystem.spawnX = dArray[0] + 21.0;
      this.particleSystem.spawnY = dArray2[0] + 21.0;
      this.configureParticles();
      this.renderScaled(
         () -> {
            this.drawHead(entityPlayer, dArray[0] + 21.0, dArray2[0] + 21.0, 32.0 - 0.2 * entityPlayer.hurtTime, this.fadeAlpha(1.0));
            String name = entityPlayer.getName();
            String string = "Name: ";
            boolean flag = this.scaleAnimation.getScale() != 1.0;
            customFontRenderer.drawString(string, dArray[0] + 41.0, dArray2[0] + 7.0, Colors.withAlpha(268435455, this.fadeAlpha(255)), true, flag);
            customFontRenderer.drawString(
               name,
               dArray[0] + 41.0 + customFontRenderer.getStringWidth(string),
               dArray2[0] + 7.0,
               Colors.withAlpha(268435455, this.fadeAlpha(255)),
               true,
               flag
            );
            customFontRenderer.drawString(
               "Disance: " + MathHelper.calculateAmount3(TargetHUD.minecraftOf12(this.targetHUD).thePlayer.getDistanceToEntity(entityPlayer), 1),
               dArray[0] + 41.0,
               dArray2[0] + 18.0,
               Colors.withAlpha(268435455, this.fadeAlpha(255)),
               true,
               flag
            );
            customFontRenderer.drawString(
               "Health: " + MathHelper.calculateAmount3(entityPlayer.getHealth(), 1),
               dArray[0] + 41.0,
               dArray2[0] + 29.0,
               Colors.withAlpha(268435455, this.fadeAlpha(255)),
               true,
               flag
            );
         }
      );
      if (TargetHUD.shadersOf(this.targetHUD).contains("Glow")) {
         GlowShaderHolder.get(GlowShaderHolder.INSTANCE)
            .handleNumber(
               12,
               this.fadeAlpha(255),
               true,
               () -> this.renderScaled(
                  () -> this.drawHealthBar(
                     entityPlayer, module, dArray[0] + 5.0, dArray2[0] + this.height - 9.0, this.width - 10.0, 5.0, 0.0, n, n2, n3
                  )
               ),
               null
            );
      }

      this.renderScaled(
         () -> this.drawHealthBar(entityPlayer, module, dArray[0] + 5.0, dArray2[0] + this.height - 9.0, this.width - 10.0, 5.0, 0.0, n, n2, n3)
      );
   }

   public void startHide() {
      this.scaleAnimation.pulse();
      this.stopwatch.reset();
      EventBus.register(this);
   }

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
      TargetHUD.minecraftOf(this.targetHUD).getTextureManager().bindTexture(resourceLocation);
      GlStateManager.enableBlend();
      GlStateManager.alphaFunc(516, 0.0F);
      GL11.glColor4d(1.0, 1.0, 1.0, d4);
      Gui.handleAmount(d, d2, 8.0F, 8.0F, 8, 8, d3, d3, 64.0F, 64.0F);
      RenderUtils.drawRect(d, d2, d + d3, d2 + d3, Colors.rgba(255, 0, 0, 10 * entityPlayer.hurtTime));
   }

   public void drawBackgroundMask() {
      if (this.target != null) {
         double d = GuiScaleUtil.getInverseScale(true);
         this.renderScaled(
            () -> RenderUtils.drawRoundedRect(
               TargetHUD.currentXOf(this.targetHUD),
               TargetHUD.currentYOf(this.targetHUD),
               this.width,
               this.height,
               TargetHUD.roundnessOf(this.targetHUD).getValue().intValue() * 0.5,
               Colors.BLACK.getColor()
            )
         );
         GuiScaleUtil.undoScale(d);
      }
   }

   public static ScaleAnimation scaleAnimationOf(BasicTargetHud basicTargetHud) {
      return basicTargetHud.scaleAnimation;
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
               this.drawTarget(this.target = TargetHUD.minecraftOf9(this.targetHUD).thePlayer);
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
}
