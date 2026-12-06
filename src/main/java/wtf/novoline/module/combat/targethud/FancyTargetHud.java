/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.combat.targethud;

import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.event.EventTarget;
import cc.novoline.synthetic.TargetHudAccess;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.render.GlowShaderHolder;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RoundedRectShaderHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.font.PoppinsMediumFont;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.font.PoppinsRegularFont;
import wtf.novoline.utils.render.ParticleSystem;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.module.Modules;
import cc.novoline.synthetic.HudDrawStringCall;
import wtf.novoline.utils.render.RenderUtils;
import cc.novoline.synthetic.AnimationRenderCall;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.event.EventBus;
import java.awt.Color;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.combat.TargetHUD;
import wtf.novoline.module.visuals.HUD;

public class FancyTargetHud {
    private Stopwatch stopwatch;
    private boolean dragging;
    private double centerX;
    private double width;
    private double centerY;
    public final TargetHUD targetHUD;
    private ScaleAnimation scaleAnimation;
    private int lastTargetId;
    private double dragOffsetX;
    private EntityPlayer target;
    private ParticleSystem particleSystem;
    private float displayedHealth;
    private double height;
    private double dragOffsetY;

    public void drawTarget(EntityPlayer entityPlayer) {
        double d = GuiScaleUtil.getInverseScale(true);
        this.draw(entityPlayer);
        GuiScaleUtil.undoScale(d);
    }

    public void configureParticles() {
        if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Breath")) {
            this.particleSystem.draw(TargetHUD.shadersOf(this.targetHUD).contains("Glow"), TargetHUD.colorOf(this.targetHUD).getValue(), TargetHUD.dropEffectModeOf(this.targetHUD).checkText2("Square"));
        } else {
            this.particleSystem.draw(TargetHUD.shadersOf(this.targetHUD).contains("Glow"), TargetHUD.dropEffectModeOf(this.targetHUD).checkText2("Square"));
        }
    }

    public void renderScaled(Runnable runnable) {
        this.scaleAnimation.render(this.centerX, this.centerY, 0.1, runnable, 200L, 300L);
    }

    public FancyTargetHud(TargetHUD targetHUD, TargetHudAccess helper16) {
        this(targetHUD);
    }

    public void startShow() {
        this.scaleAnimation.start(0.2);
        this.stopwatch.reset();
        this.lastTargetId = -1;
        EventBus.unregister(this);
    }

    private void draw(EntityPlayer entityPlayer) {
        HUD hUD = (HUD)Modules.HUD.getModule();
        CustomFontRenderer hasNumber3 = PoppinsRegularFont.FAMILY.ofSize(19);
        CustomFontRenderer hasNumber32 = PoppinsMediumFont.FAMILY.ofSize(19);
        boolean bl = this.scaleAnimation.getScale() != 1.0;
        String string = "Name: ";
        String name = entityPlayer.getName();
        double d = TargetHUD.currentXOf(this.targetHUD);
        double d2 = TargetHUD.currentYOf(this.targetHUD);
        this.width = Math.max(98, 91 + hasNumber32.getStringWidth(name));
        this.height = 44.0;
        this.centerX = d + this.width * 0.5;
        this.centerY = d2 + this.height * 0.5;
        int n = Colors.withAlpha((int)TargetHUD.colorOf(this.targetHUD).getValue(), this.fadeAlpha(255));
        int n2 = Colors.withAlpha((int)TargetHUD.colorBeginOf(this.targetHUD).getValue(), this.fadeAlpha(255));
        int n3 = Colors.withAlpha((int)TargetHUD.colorEndOf(this.targetHUD).getValue(), this.fadeAlpha(255));
        double d3 = Math.max((Integer)TargetHUD.roundnessOf(this.targetHUD).getValue(), 4);
        this.renderScaled(() -> MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2, this.width, this.height, d3 * 2.0, 2.0, new Color(0, 0, 0, this.fadeAlpha((Integer)TargetHUD.alphaOf(this.targetHUD).getValue())), true));
        this.particleSystem.spawnX = d + 22.0;
        this.particleSystem.spawnY = d2 + 22.0;
        this.configureParticles();
        this.renderScaled(() -> {
            hasNumber3.drawString((CharSequence)string, d + 44.0, d2 + 11.0, Colors.withAlpha(0xFFFFFF, this.fadeAlpha(255)), true, bl);
            if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
                HudDrawStringCall.handleHUD(hUD, hasNumber32, name, d + 44.0 + (double)hasNumber3.getStringWidth(string), d2 + 11.0, true, bl, n2, n3);
            } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Breath")) {
                hasNumber32.drawString((CharSequence)name, d + 44.0 + (double)hasNumber3.getStringWidth(string), d2 + 11.0, Colors.breath(n), true, bl);
            } else {
                hasNumber32.drawString((CharSequence)name, d + 44.0 + (double)hasNumber3.getStringWidth(string), d2 + 11.0, n, true, bl);
            }
        });
        this.drawHealthBar(entityPlayer, hUD, d + 44.0, d2 + 28.0, this.width - (double)((Boolean)TargetHUD.showHealthValueOf(this.targetHUD).getValue() != false ? 68 : 54), 8.0, 8.0, n, n2, n3, bl);
        double scale = this.scaleAnimation.getScale();
        double d5 = Math.abs(d + 22.0 - this.centerX);
        this.drawHead(entityPlayer, d + 22.0 + (d5 - d5 * scale), d2 + 22.0, 34.0 * scale - 0.2 * (double)entityPlayer.hurtTime, d3 * 2.0 * scale);
    }

    public void startHide() {
        this.scaleAnimation.pulse();
        this.stopwatch.reset();
        EventBus.register(this);
    }

    private void drawHead(EntityPlayer entityPlayer, double d, double d2, double d3, double d4) {
        NetworkPlayerInfo networkPlayerInfo = NetHandlerPlayClient.getPlayerInfo(entityPlayer.getUUID());
        ResourceLocation resourceLocation = networkPlayerInfo == null ? DefaultPlayerSkin.getDefaultSkin(entityPlayer.getUUID()) : networkPlayerInfo.getLocationSkin();
        double d5 = d -= d3 * 0.5;
        double d6 = d2 -= d3 * 0.5;
        AnimationRenderCall.handleRoundedRectShader(RoundedRectShaderHolder.get(RoundedRectShaderHolder.INSTANCE), d, d2, d3, d3, d4, 2.0, 0.96f, () -> {
            TargetHUD.minecraftOf5(this.targetHUD).getTextureManager().bindTexture(resourceLocation);
            GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
            Gui.handleAmount(d5, d6, 8.0f, 8.0f, 8, 8, d3, d3, 64.0f, 64.0f);
        }, this.fadeAlpha(1.0f));
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2, d3, d3, d4, 2.0, new Color(255, 0, 0, 18 * entityPlayer.hurtTime), 0.96f, true);
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        if (this.scaleAnimation.getScale() <= 0.05) {
            EventBus.unregister(this);
        } else {
            this.drawCurrentTarget();
        }
    }

    public void drawBackgroundMask() {
        if (this.target != null) {
            double d = GuiScaleUtil.getInverseScale(true);
            this.renderScaled(() -> RenderUtils.drawRoundedRect(TargetHUD.currentXOf(this.targetHUD), TargetHUD.currentYOf(this.targetHUD), this.width, this.height, 12.0, Colors.BLACK.getColor()));
            GuiScaleUtil.undoScale(d);
        }
    }

    private float fadeAlpha(float f) {
        boolean bl = this.scaleAnimation.isPulsing();
        double d = this.stopwatch.progress(bl ? 800L : 500L, 1.0);
        return MathHelper.clamp_float((float)((double)f * (bl ? 1.0 - d : d)), 0.05f, 1.0f);
    }

    private void drawHealthBar(EntityPlayer entityPlayer, HUD hUD, double d, double d2, double d3, double d4, double d5, int n, int n2, int n3, boolean bl) {
        float health = entityPlayer.getHealth();
        float maxHealth = entityPlayer.getMaxHealth();
        float f = 2000 / TargetHUD.minecraftOf4(this.targetHUD).getRightClickDelayTimer();
        if (this.lastTargetId != entityPlayer.getEntityId()) {
            this.displayedHealth = health;
            this.lastTargetId = entityPlayer.getEntityId();
        } else if (this.displayedHealth > health) {
            this.displayedHealth = MathHelper.clamp_float(this.displayedHealth - 0.00625f * f, health, 999.0f);
        } else if (this.displayedHealth < health) {
            this.displayedHealth = MathHelper.clamp_float(this.displayedHealth + 0.00625f * f, 0.0f, health);
        }
        double d6 = Math.max(10.0, d3 / (double)maxHealth * (double)this.displayedHealth);
        double d7 = 1.5 / d3 * d6;
        if (TargetHUD.shadersOf(this.targetHUD).contains("Glow")) {
            GlowShaderHolder.get(GlowShaderHolder.INSTANCE).handleNumber(12, this.fadeAlpha(255), true, () -> this.renderScaled(() -> {
                if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
                    RenderUtils.drawGradientRoundedRect(d + d7, d2, d6 - d7 * 2.0, d4, d4 * 0.5, n2, n3);
                } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Static")) {
                    RenderUtils.drawRoundedRect(d + d7, d2, d6 - d7 * 2.0, d4, d4 * 0.5, n);
                } else {
                    RenderUtils.drawRoundedRect(d + d7, d2, d6 - d7 * 2.0, d4, d4 * 0.5, Colors.breath(n));
                }
            }), null);
        }
        double scale = this.scaleAnimation.getScale();
        double d9 = this.centerX - d;
        double d10 = this.centerY - d2;
        this.drawSolidBar(d + (d9 - d9 * scale), d2 + (d10 - d10 * scale), d3 * scale, d4 * scale, d5 * scale, Color.BLACK.getRGB(), this.fadeAlpha(0.4f));
        if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
            this.drawGradientBar(d + (d9 - d9 * scale), d2 + (d10 - d10 * scale), d6 * scale, d4 * scale, d5 * scale, n2, n3, this.fadeAlpha(1.0f));
        } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Static")) {
            this.drawSolidBar(d + (d9 - d9 * scale), d2 + (d10 - d10 * scale), d6 * scale, d4 * scale, d5 * scale, n, this.fadeAlpha(1.0f));
        } else {
            this.drawSolidBar(d + (d9 - d9 * scale), d2 + (d10 - d10 * scale), d6 * scale, d4 * scale, d5 * scale, Colors.breath(n), this.fadeAlpha(1.0f));
        }
        if (((Boolean)TargetHUD.showHealthValueOf(this.targetHUD).getValue()).booleanValue()) {
            this.renderScaled(() -> {
                CustomFontRenderer hasNumber3 = SfBoldFont.FAMILY.ofSize(16);
                if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
                    HudDrawStringCall.handleHUD(hUD, hasNumber3, String.valueOf(MathHelper.calculateAmount3(this.displayedHealth, 1)), d + d3 + 2.0, d2 + 1.5, true, bl, n2, n3);
                } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Static")) {
                    hasNumber3.drawString((CharSequence)String.valueOf(MathHelper.calculateAmount3(this.displayedHealth, 1)), d + d3 + 2.0, d2 + 1.5, n, true, bl);
                } else {
                    hasNumber3.drawString((CharSequence)String.valueOf(MathHelper.calculateAmount3(this.displayedHealth, 1)), d + d3 + 2.0, d2 + 1.5, Colors.breath(n), true, bl);
                }
            });
        }
    }

    private void drawGradientBar(double d, double d2, double d3, double d4, double d5, int n, int n2, float f) {
        AnimationRenderCall.handleRoundedRectShader(RoundedRectShaderHolder.get(RoundedRectShaderHolder.INSTANCE), d, d2, d3, d4, d5, 2.0, 0.96f, () -> RenderUtils.drawHorizontalGradientRect(d, d2, d3, d4, n, n2), f);
    }

    public static ScaleAnimation scaleAnimationOf(FancyTargetHud targetHUDHolder) {
        return targetHUDHolder.scaleAnimation;
    }

    private FancyTargetHud(TargetHUD targetHUD) {
        this.targetHUD = targetHUD;
        this.scaleAnimation = new ScaleAnimation();
        this.stopwatch = new Stopwatch();
        this.particleSystem = new ParticleSystem();
    }

    public void setTarget(EntityPlayer entityPlayer) {
        this.target = entityPlayer;
        if (((Boolean)TargetHUD.drawDropEffectOf(this.targetHUD).getValue()).booleanValue() && this.target != null && this.target.hurtTime == 9) {
            if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Fade")) {
                this.particleSystem.spawn(TargetHUD.colorBeginOf(this.targetHUD).getValue(), TargetHUD.colorEndOf(this.targetHUD).getValue(), 20.0, (Integer)TargetHUD.dropEffectQuantityOf(this.targetHUD).getValue());
            } else if (TargetHUD.colorTypeOf(this.targetHUD).checkText2("Static")) {
                this.particleSystem.spawn(TargetHUD.colorOf(this.targetHUD).getValue(), 20.0, (Integer)TargetHUD.dropEffectQuantityOf(this.targetHUD).getValue());
            } else {
                this.particleSystem.spawn(20.0, (Integer)TargetHUD.dropEffectQuantityOf(this.targetHUD).getValue());
            }
        }
    }

    private int fadeAlpha(int n) {
        boolean bl = this.scaleAnimation.isPulsing();
        double d = this.stopwatch.progress(bl ? 800L : 500L, 1.0);
        return MathHelper.clamp_int((int)((double)n * (bl ? 1.0 - d : d)), 35, 255);
    }

    public void onGuiScreenEvent(GuiScreenEvent guiScreenHolder) {
        if (guiScreenHolder.getGuiScreen() instanceof GuiChat) {
            boolean bl;
            double d = GuiScaleUtil.scaleXInt(guiScreenHolder.getNumber2());
            double d2 = GuiScaleUtil.scaleYInt(guiScreenHolder.getNumber3());
            double d3 = (Double)TargetHUD.posXOf(this.targetHUD).getValue();
            double d4 = (Double)TargetHUD.posYOf(this.targetHUD).getValue();
            boolean bl2 = bl = d > d3 && d <= d3 + this.width && d2 > d4 && d2 <= d4 + this.height;
            if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                if (guiScreenHolder.getNumber() == 0 && bl) {
                    this.dragOffsetX = d3 - d;
                    this.dragOffsetY = d4 - d2;
                    this.dragging = true;
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                if (this.dragging) {
                    TargetHUD.posXOf(this.targetHUD).setValue(MathHelper.clamp_double(this.dragOffsetX + d, (Double)TargetHUD.posXOf(this.targetHUD).getMin(), (Double)TargetHUD.posXOf(this.targetHUD).getMax()));
                    TargetHUD.posYOf(this.targetHUD).setValue(MathHelper.clamp_double(this.dragOffsetY + d2, (Double)TargetHUD.posYOf(this.targetHUD).getMin(), (Double)TargetHUD.posYOf(this.targetHUD).getMax()));
                }
                if (!TargetHUD.hasTargetOf(this.targetHUD)) {
                    this.target = TargetHUD.minecraftOf6((TargetHUD)this.targetHUD).thePlayer;
                    this.drawTarget(this.target);
                }
                if (bl) {
                    double d5 = GuiScaleUtil.getInverseScale(true);
                    RenderUtils.drawRoundedRectWithOutline(d3, d4, this.width, this.height, (double)Math.max(4, (Integer)TargetHUD.roundnessOf(this.targetHUD).getValue()), 2.5f, Colors.rgba(0, 0, 0, 100), Colors.WHITE.getColor());
                    GuiScaleUtil.undoScale(d5);
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RELEASE && guiScreenHolder.getNumber() == 0) {
                this.dragging = false;
            } else if (guiScreenHolder.getAction() == GuiScreenAction.INITIAL && !TargetHUD.hasTargetOf(this.targetHUD)) {
                this.startShow();
            } else if (guiScreenHolder.getAction() == GuiScreenAction.CLOSE && !TargetHUD.isVisibleOf(this.targetHUD)) {
                this.startHide();
            }
        }
    }

    private void drawSolidBar(double d, double d2, double d3, double d4, double d5, int n, float f) {
        AnimationRenderCall.handleRoundedRectShader(RoundedRectShaderHolder.get(RoundedRectShaderHolder.INSTANCE), d, d2, d3, d4, d5, 2.0, 0.96f, () -> RenderUtils.drawRectSized(d, d2, d3, d4, n), f);
    }

    public void drawCurrentTarget() {
        if (this.target != null) {
            double d = GuiScaleUtil.getInverseScale(true);
            this.draw(this.target);
            GuiScaleUtil.undoScale(d);
        }
    }
}

