/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.RotationUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.render.StencilUtil;
import wtf.novoline.event.BlurMaskRenderEvent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;

public final class Radar
extends Module {
    private static final Map MAP = new HashMap(13);
    @ConfigKey(value="background-smoothness")
    private IntegerValue backgroundSmoothness;
    @ConfigKey(value="radar-scale")
    private DoubleValue radarScale;
    @ConfigKey(value="radar-alpha")
    private IntegerValue radarAlpha;
    @ConfigKey(value="hide-on-debug")
    private BooleanValue hideOnDebug;
    public int dragOffsetX;
    @ConfigKey(value="radar-y-position")
    private final IntegerValue radarYPosition;
    @ConfigKey(value="radar-background")
    private StringValue radarBackground;
    @ConfigKey(value="blur")
    private BooleanValue blur;
    public boolean dragging;
    public int dragOffsetY;
    @ConfigKey(value="radar-x-position")
    private final IntegerValue radarXPosition;
    private final Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    private int halfScreenWidth = (int)(this.screenSize.getWidth() / 2.0);
    @ConfigKey(value="radar-size")
    private DoubleValue radarSize;
    private int halfScreenHeight = (int)(this.screenSize.getHeight() / 2.0);
    @ConfigKey(value="background-roundness")
    private DoubleValue backgroundRoundness;

    @EventTarget
    public void onGuiScreen(GuiScreenEvent guiScreenHolder) {
        if (guiScreenHolder.getGuiScreen() instanceof GuiChat && this.isShownWithDebug((Boolean)this.hideOnDebug.getValue())) {
            int n = GuiScaleUtil.scaleXInt(guiScreenHolder.getNumber2());
            int n2 = GuiScaleUtil.scaleYInt(guiScreenHolder.getNumber3());
            int n3 = (Integer)this.radarXPosition.getValue();
            int n4 = (Integer)this.radarYPosition.getValue();
            if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                if (this.isInside(n3, n4, n, n2) && guiScreenHolder.getNumber() == 0) {
                    this.dragOffsetX = n3 - n;
                    this.dragOffsetY = n4 - n2;
                    this.dragging = true;
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                if (this.dragging) {
                    this.radarXPosition.setValue(MathHelper.clamp_int(this.dragOffsetX + n, (Integer)this.radarXPosition.getMin(), (Integer)this.radarXPosition.getMax()));
                    this.radarYPosition.setValue(MathHelper.clamp_int(this.dragOffsetY + n2, (Integer)this.radarYPosition.getMin(), (Integer)this.radarYPosition.getMax()));
                }
                if (this.isInside(n3, n4, n, n2)) {
                    GL11.glPushMatrix();
                    GuiScaleUtil.getInverseScale(true);
                    int n5 = Colors.withAlpha(Colors.BLACK.getColor(), 100);
                    RenderUtils.drawRoundedRectWithOutline((double)n3, (double)n4, (double)((Double)this.radarSize.getValue()), (double)((Double)this.radarSize.getValue()), this.radarBackground.checkText2("Basic") ? (Double)this.backgroundRoundness.getValue() / 2.0 : (Double)this.radarSize.getValue() / 2.0, 2.5f, n5, Colors.WHITE.getColor());
                    GL11.glPopMatrix();
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RELEASE && guiScreenHolder.getNumber() == 0) {
                this.dragging = false;
            }
        }
    }

    public void setRender2DEvent(Render2DEvent marker19Impl22) {
        double d = ((Integer)this.radarXPosition.getValue()).intValue();
        double d2 = ((Integer)this.radarYPosition.getValue()).intValue();
        Color color = new Color(0, 0, 0, (Integer)this.radarAlpha.getValue());
        if (this.radarBackground.checkText2("Basic")) {
            MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2, (double)((Double)this.radarSize.getValue()), (double)((Double)this.radarSize.getValue()), (double)((Double)this.backgroundRoundness.getValue()), (double)((Integer)this.backgroundSmoothness.getValue()).intValue(), color, true);
        } else {
            MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d + (Double)this.radarSize.getValue() / 2.0, d2 + (Double)this.radarSize.getValue() / 2.0, (Double)this.radarSize.getValue(), ((Integer)this.backgroundSmoothness.getValue()).intValue(), color, true);
        }
        int n = Colors.getHudColor(0L);
        double d3 = 4.25;
        RenderUtils.drawRect(d + (Double)this.radarSize.getValue() / 2.0 - 0.25, d2 + (Double)this.radarSize.getValue() / 2.0 - d3, d + (Double)this.radarSize.getValue() / 2.0 + 0.25, (double)((float)(d2 + (Double)this.radarSize.getValue() / 2.0 + d3)), n);
        RenderUtils.drawRect(d + (Double)this.radarSize.getValue() / 2.0 - d3, d2 + (Double)this.radarSize.getValue() / 2.0 - 0.25, d + (Double)this.radarSize.getValue() / 2.0 + d3, d2 + (Double)this.radarSize.getValue() / 2.0 + 0.25, n);
        StencilUtil.beginWrite(false);
        RenderUtils.drawRoundedRect(d, d2, (Double)this.radarSize.getValue(), (Double)this.radarSize.getValue(), (Double)this.backgroundRoundness.getValue() / 2.0, Colors.BLACK.getColor());
        StencilUtil.beginRead(true);
        this.drawPlayers(n);
        GL11.glDisable(2960);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
    }

    private boolean isShownWithDebug(boolean bl) {
        return !bl || !this.minecraft.gameSettings.showDebugInfo;
    }

    private void drawPlayers(int n) {
        for (EntityPlayer entityPlayer2 : this.minecraft.theWorld.getPlayerEntities().stream().filter(entityPlayer -> entityPlayer != this.minecraft.thePlayer && entityPlayer != null).collect(Collectors.toList())) {
            float f = RotationUtils.getInterpolatedYawTo(entityPlayer2.posX, entityPlayer2.posZ);
            float f2 = -(f - this.minecraft.thePlayer.rotationYaw + 180.0f);
            double d = Math.toRadians(f2);
            double d2 = Math.abs(this.minecraft.thePlayer.posX - entityPlayer2.posX);
            double d3 = Math.abs(this.minecraft.thePlayer.posZ - entityPlayer2.posZ);
            double d4 = Math.sqrt(d2 * d2 + d3 * d3) / (Double)this.radarScale.getValue();
            double d5 = Math.sin(d);
            double d6 = Math.cos(d);
            double d7 = (Double)this.radarSize.getValue() * 1.05;
            if (!(d5 > 0.0 && d6 < 0.0 && d5 * d4 < d7 / 2.0 && -d6 * d4 < d7 / 2.0 || d5 < 0.0 && d6 < 0.0 && -d5 * d4 < d7 / 2.0 && -d6 * d4 < d7 / 2.0 || d5 > 0.0 && d6 > 0.0 && d5 * d4 < d7 / 2.0 && d6 * d4 < d7 / 2.0) && (!(d5 < 0.0) || !(d6 > 0.0) || !(-d5 * d4 < d7 / 2.0) || !(d6 * d4 < d7 / 2.0))) continue;
            MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)((Integer)this.radarXPosition.getValue()).intValue() + Math.sin(d) * d4 - 1.0 + (Double)this.radarSize.getValue() / 2.0, (double)((Integer)this.radarYPosition.getValue()).intValue() + Math.cos(d) * d4 - 1.0 + (Double)this.radarSize.getValue() / 2.0, 1.5 + 1.5 * (1.0 - 0.0625 * (double)((Integer)this.backgroundSmoothness.getValue()).intValue()), 0.1875 * (double)((Integer)this.backgroundSmoothness.getValue()).intValue(), new Color(n), true);
        }
    }

    private boolean isInside(int n, int n2, int n3, int n4) {
        double d = this.computeBounds(n, n2)[2];
        double d2 = this.computeBounds(n, n2)[3];
        return n3 >= n && (double)n3 < d && n4 >= n2 && (double)n4 < d2;
    }

    public Radar(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
        super(moduleManager, moduleCategory, displayName);
        this.radarScale = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.85).minimum(0.25)).maximum(5.0);
        this.radarSize = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(120.0).minimum(50.0)).maximum(200.0);
        this.radarAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(120).minimum(100)).maximum(200);
        this.radarBackground = StringValue.createStringValue("Circle").computeStringValue("Basic", "Circle");
        this.blur = BooleanValue.createBooleanValue(false);
        this.hideOnDebug = BooleanValue.createBooleanValue(false);
        this.backgroundRoundness = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(12.0).minimum(0.0)).maximum(48.0);
        this.backgroundSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(1).minimum(0)).maximum(16);
        this.radarXPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(5).minimum(1)).maximum(this.halfScreenWidth);
        this.radarYPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(152).minimum(1)).maximum(this.halfScreenHeight);
        ModuleSettings.register(new ModuleSetting("RADAR_SIZE", "Size", SettingType.SLIDER, (Module)this, this.radarSize, 5.0));
        ModuleSettings.register(new ModuleSetting("RADAR_SCALE", "Scale", SettingType.SLIDER, (Module)this, this.radarScale, 0.05));
        ModuleSettings.register(new ModuleSetting("RADAR_BACKGROUND", "Background", SettingType.COMBOBOX, (Module)this, this.radarBackground));
        ModuleSettings.register(new ModuleSetting("RADAR_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.radarAlpha, 5.0));
        ModuleSettings.register(new ModuleSetting("RADAR_ROUNDNESS", "Roundness", SettingType.SLIDER, (Module)this, this.backgroundRoundness, 1.0, () -> this.radarBackground.checkText2("Basic")));
        ModuleSettings.register(new ModuleSetting("RADAR_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.backgroundSmoothness, 1.0));
        ModuleSettings.register(new ModuleSetting("RADAR_BLUR", "Blur", SettingType.CHECKBOX, (Module)this, this.blur));
        ModuleSettings.register(new ModuleSetting("RADAR_HIDE_ON_DEBUG", "F3 Hide", SettingType.CHECKBOX, (Module)this, this.hideOnDebug));
    }

    private double[] computeBounds(int n, int n2) {
        double d = (double)n + (Double)this.radarSize.getValue();
        double d2 = (double)n2 + (Double)this.radarSize.getValue();
        return new double[]{n, n2, d, d2};
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        if (this.isShownWithDebug((Boolean)this.hideOnDebug.getValue())) {
            double d = GuiScaleUtil.getInverseScale(true);
            this.setRender2DEvent(marker19Impl22);
            GuiScaleUtil.undoScale(d);
        }
    }

    @EventTarget
    public void onBlurMaskRender(BlurMaskRenderEvent util63) {
        if (((Boolean)this.blur.getValue()).booleanValue() && this.isShownWithDebug((Boolean)this.hideOnDebug.getValue())) {
            double d = GuiScaleUtil.getInverseScale(true);
            double d2 = ((Integer)this.radarXPosition.getValue()).intValue();
            double d3 = ((Integer)this.radarYPosition.getValue()).intValue();
            RenderUtils.drawRoundedRect(d2, d3, (Double)this.radarSize.getValue(), (Double)this.radarSize.getValue(), this.radarBackground.checkText2("Basic") ? (Double)this.backgroundRoundness.getValue() / 2.0 : (Double)this.radarSize.getValue() / 2.0, Colors.BLACK.getColor());
            GuiScaleUtil.undoScale(d);
        }
    }
}

