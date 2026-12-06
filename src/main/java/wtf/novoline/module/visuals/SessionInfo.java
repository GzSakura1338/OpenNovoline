/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.utils.render.GlowShader;
import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.font.SessionIconsFont;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.event.BlurMaskRenderEvent;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.module.visuals.HUD;

public class SessionInfo
extends Module {
    private static final Map MAP = new HashMap(13);
    private Runnable blurMaskDrawer;
    @ConfigKey(value="pos-y")
    private DoubleValue posY;
    @ConfigKey(value="debug-hide")
    private BooleanValue debugHide;
    @ConfigKey(value="glow-alpha")
    private IntegerValue glowAlpha;
    private double halfScreenHeight;
    @ConfigKey(value="glow-radius")
    private IntegerValue glowRadius;
    private double dragOffsetX;
    @ConfigKey(value="shaders")
    private MultiSelectValue<String> shaders;
    @ConfigKey(value="ban-type")
    private BooleanValue banType;
    private SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss");
    private boolean dragging;
    private double dragOffsetY;
    @ConfigKey(value="smoothness")
    private IntegerValue smoothness;
    private GlowShader glowShader;
    @ConfigKey(value="padding")
    private DoubleValue padding;
    @ConfigKey(value="draw-icons")
    private BooleanValue drawIcons;
    @ConfigKey(value="roundess")
    private IntegerValue roundess;
    private double height;
    @ConfigKey(value="pos-x")
    private DoubleValue posX;
    private double width;
    @ConfigKey(value="alpha")
    private IntegerValue alpha;
    @ConfigKey(value="outline-width")
    private FloatValue outlineWidth;
    @ConfigKey(value="background-type")
    private StringValue backgroundType;
    private Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    @ConfigKey(value="font-size")
    private IntegerValue fontSize;
    private double halfScreenWidth = this.screenSize.getWidth() * 0.5;
    @ConfigKey(value="elements")
    private MultiSelectValue<String> elements;

    @EventTarget
    public void onGuiScreen(GuiScreenEvent guiScreenHolder) {
        if (!(!(guiScreenHolder.getGuiScreen() instanceof GuiChat) || ((Boolean)this.debugHide.getValue()).booleanValue() && this.minecraft.gameSettings.showDebugInfo)) {
            boolean bl;
            double d = GuiScaleUtil.scaleXInt(guiScreenHolder.getNumber2());
            double d2 = GuiScaleUtil.scaleYInt(guiScreenHolder.getNumber3());
            double d3 = (Double)this.posX.getValue();
            double d4 = (Double)this.posY.getValue();
            boolean bl2 = bl = d > d3 && d <= d3 + this.width && d2 > d4 && d2 <= d4 + this.height;
            if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                if (guiScreenHolder.getNumber() == 0 && bl) {
                    this.dragOffsetX = d3 - d;
                    this.dragOffsetY = d4 - d2;
                    this.dragging = true;
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                if (this.dragging) {
                    this.posX.setValue(MathHelper.clamp_double(this.dragOffsetX + d, (Double)this.posX.getMin(), (Double)this.posX.getMax()));
                    this.posY.setValue(MathHelper.clamp_double(this.dragOffsetY + d2, (Double)this.posY.getMin(), (Double)this.posY.getMax()));
                }
                if (bl) {
                    double d5 = GuiScaleUtil.getInverseScale(true);
                    RenderUtils.drawRoundedRectWithOutline(d3, d4, this.width, this.height, this.backgroundType.checkText2("Bar") ? 0.0 : (double)((Integer)this.roundess.getValue()).intValue(), this.backgroundType.checkText2("Outlined") ? Math.max(2.5f, ((Float)this.outlineWidth.getValue()).floatValue()) : 2.5f, Colors.rgba(0, 0, 0, 100), Colors.WHITE.getColor());
                    GuiScaleUtil.undoScale(d5);
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RELEASE && guiScreenHolder.getNumber() == 0) {
                this.dragging = false;
            }
        }
    }

    public SimpleDateFormat getSimpleDateFormat() {
        return this.simpleDateFormat;
    }

    public String getIconGlyph(String string) {
        String string2 = string;
        boolean bl = false;
        int n = -1;
        switch (string2.hashCode()) {
            case 67316793: {
                if (!string2.equals("Play Time")) break;
                n = 0;
                break;
            }
            case 72499381: {
                if (!string2.equals("Kills")) break;
                n = 1;
                break;
            }
            case 2696247: {
                if (!string2.equals("Wins")) break;
                n = 2;
            }
        }
        switch (n) {
            case 0: {
                return "B";
            }
            case 1: {
                return "C";
            }
            case 2: {
                return "D";
            }
        }
        return "A";
    }

    private List<String> buildLines() {
        ArrayList<String> arrayList = Lists.newArrayList();
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        Integer n = clickGUI.getInteger4();
        Integer n2 = clickGUI.getInteger();
        Integer n3 = clickGUI.getInteger3();
        Integer n4 = clickGUI.getInteger2();
        long l = System.currentTimeMillis() - clickGUI.getSessionStart() - clickGUI.getPlayTimeHoursOffset();
        String string = this.simpleDateFormat.format(new Date(l));
        boolean bl = false;
        arrayList.add("Session Info| ");
        arrayList.add("Play Time|" + string);
        if (this.elements.contains("Kills")) {
            arrayList.add("Kills|" + n2);
        }
        if (this.elements.contains("Wins")) {
            arrayList.add("Wins|" + n);
        }
        if (this.elements.contains("Bans")) {
            arrayList.add("Bans" + ((Boolean)this.banType.getValue() != false ? " staff/wd" : "") + "|" + n3 + "/" + n4);
        }
        return arrayList;
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        if (((Boolean)this.debugHide.getValue()).booleanValue() && this.minecraft.gameSettings.showDebugInfo) {
            return;
        }
        double d = GuiScaleUtil.getInverseScale(true);
        HUD hUD = (HUD)Modules.HUD.getModule();
        List<String> list = this.buildLines();
        boolean bl = hUD.getFont().checkText2("Vanilla");
        int n = bl ? 20 : (Integer)this.fontSize.getValue();
        double d2 = hUD.getFontHeight(n);
        double d3 = (Double)this.posX.getValue();
        double d4 = (Double)this.posY.getValue();
        double d5 = d3;
        double d6 = d4;
        Color color = new Color(0, 0, 0, (Integer)this.alpha.getValue());
        double d7 = 4.0 + (!this.backgroundType.checkText2("Bar") ? 0.08333333333333333 * (double)((Integer)this.roundess.getValue()).intValue() : 0.0);
        list.stream().max(Comparator.comparing(string -> hUD.getStringWidth(n, (String)string))).get();
        this.width = 6.5 * (double)n + d7 * 2.0 + (double)((Boolean)this.drawIcons.getValue() != false ? 8 : 0);
        this.height = (double)list.size() * (d2 + (Double)this.padding.getValue()) + d7 * 2.0;
        if (this.backgroundType.checkText2("Bar")) {
            RenderUtils.drawAccentPanel(d3, d4, this.width, this.height, color.getRGB(), 6, this.shaders.contains("Glow") ? this.glowShader : null, (Integer)this.glowRadius.getValue(), (Integer)this.glowAlpha.getValue());
        } else if (this.backgroundType.checkText2("Smooth")) {
            MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d3, d4, this.width, this.height, (double)((Integer)this.roundess.getValue() * 2), (double)((Integer)this.smoothness.getValue()).intValue(), color, true);
        } else if (this.backgroundType.checkText2("Outlined")) {
            RenderUtils.drawRoundedPanelWithShadow(d3, d4, this.width, this.height, ((Integer)this.roundess.getValue()).intValue(), ((Float)this.outlineWidth.getValue()).floatValue(), color.getRGB(), 6, this.shaders.contains("Glow") ? this.glowShader : null, (Integer)this.glowRadius.getValue(), (Integer)this.glowAlpha.getValue());
        } else if (this.backgroundType.checkText2("Basic")) {
            RenderUtils.drawRoundedRect(d3, d4, this.width, this.height, ((Integer)this.roundess.getValue()).intValue(), color.getRGB());
        }
        if (this.shaders.contains("Blur") && !this.backgroundType.checkText2("Smooth")) {
            this.blurMaskDrawer = () -> RenderUtils.drawRoundedRect(d5, d6, this.width, this.height, this.backgroundType.checkText2("Bar") ? 0.0 : (double)((Integer)this.roundess.getValue()).intValue(), Colors.BLACK.getColor());
        }
        d3 += d7;
        d4 += d7 + 1.0 + (Double)this.padding.getValue() * 0.5;
        CustomFontRenderer hasNumber3 = SessionIconsFont.FAMILY.ofSize(n + 10);
        for (int i = 0; i < list.size(); ++i) {
            String string2 = list.get(i);
            String[] stringArray = string2.split("\\|");
            String string3 = stringArray[0];
            String string4 = stringArray[1];
            String string5 = this.getIconGlyph(string3);
            if (i == 0) {
                hUD.drawCenteredString(n, string3, d3 + this.width * 0.5 - d7, d4 - 1.0, 0xFFFFFF);
            } else {
                if (((Boolean)this.drawIcons.getValue()).booleanValue()) {
                    hasNumber3.drawString((CharSequence)string5, d3, d4 + (bl ? 0.0 : d2 * 0.15), 0xFFFFFF, true);
                }
                hUD.drawStringWithShadow(n, string3, d3 + ((Boolean)this.drawIcons.getValue() != false ? 0.7 * (double)n + 2.0 : 0.0), d4 + (double)(!bl ? 1 : 0), 0xFFFFFF);
                hUD.drawStringWithShadow(n, string4, d3 + this.width - (double)hUD.getStringWidth(n, string4) - d7 * 2.0, d4 + (double)(!bl ? 1 : 0), 0xFFFFFF);
            }
            d4 += d2 + (Double)this.padding.getValue();
        }
        GuiScaleUtil.undoScale(d);
    }

    public SessionInfo(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
        super(moduleManager, moduleCategory, name, displayName);
        this.halfScreenHeight = this.screenSize.getHeight() * 0.5;
        this.posX = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(10.0).minimum(0.0)).maximum(this.halfScreenWidth);
        this.posY = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(80.0).minimum(0.0)).maximum(this.halfScreenHeight);
        this.elements = MultiSelectValue.of("Kills", "Wins").withAcceptableValues((String[])new String[]{"Kills", "Wins", "Bans"});
        this.banType = BooleanValue.createBooleanValue(true);
        this.drawIcons = BooleanValue.createBooleanValue(true);
        this.fontSize = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(18).minimum(15)).maximum(40);
        this.padding = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.0).minimum(0.0)).maximum(6.0);
        this.backgroundType = StringValue.createStringValue("Basic").computeStringValue("Bar", "Basic", "Outlined", "Smooth");
        this.alpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(150).minimum(50)).maximum(255);
        this.roundess = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(0).minimum(0)).maximum(12);
        this.smoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(0).minimum(0)).maximum(12);
        this.outlineWidth = (FloatValue)((FloatValue)FloatValue.createFloatValue(Float.valueOf(2.0f)).minimum(Float.valueOf(2.0f))).maximum(Float.valueOf(4.0f));
        this.shaders = MultiSelectValue.of("Glow").withAcceptableValues((String[])new String[]{"Blur", "Glow"});
        this.glowRadius = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(12).minimum(5)).maximum(30);
        this.glowAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(50)).maximum(255);
        this.debugHide = BooleanValue.createBooleanValue(true);
        this.glowShader = new GlowShader();
        ModuleSettings.register(new ModuleSetting("SI_ELEMENTS", "Elements", SettingType.SELECTBOX, (Module)this, this.elements));
        ModuleSettings.register(new ModuleSetting("SI_BAN_TYPE", "Ban Type", SettingType.CHECKBOX, (Module)this, this.banType, () -> this.elements.contains("Bans")));
        ModuleSettings.register(new ModuleSetting("SI_DRAW_ICONS", "Draw Icons", SettingType.CHECKBOX, (Module)this, this.drawIcons));
        ModuleSettings.register(new ModuleSetting("SI_FONT_SIZE", "Font Size", SettingType.SLIDER, (Module)this, this.fontSize, 1.0));
        ModuleSettings.register(new ModuleSetting("SI_PADDING", "Padding", SettingType.SLIDER, (Module)this, this.padding, 0.1));
        ModuleSettings.register(new ModuleSetting("SI_BACKGROUND_TYPE", "Background Type", SettingType.COMBOBOX, (Module)this, this.backgroundType));
        ModuleSettings.register(new ModuleSetting("SI_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.alpha, 5.0));
        ModuleSettings.register(new ModuleSetting("SI_ROUNDESS", "Roundness", SettingType.SLIDER, (Module)this, this.roundess, 1.0, () -> !this.backgroundType.checkText2("Bar")));
        ModuleSettings.register(new ModuleSetting("SI_OUTLINE_WIDTH", "Outline Width", SettingType.SLIDER, (Module)this, this.outlineWidth, 0.2, () -> this.backgroundType.checkText2("Outlined")));
        ModuleSettings.register(new ModuleSetting("SI_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.smoothness, 1.0, () -> this.backgroundType.checkText2("Smooth")));
        ModuleSettings.register(new ModuleSetting("SI_SHADERS", "Shaders", SettingType.SELECTBOX, (Module)this, this.shaders, () -> !this.backgroundType.checkText2("Smooth")));
        ModuleSettings.register(new ModuleSetting("SI_GLOW_RADIUS", "Glow Radius", SettingType.SLIDER, (Module)this, this.glowRadius, 1.0, () -> this.shaders.contains("Glow") && (this.backgroundType.checkText2("Bar") || this.backgroundType.checkText2("Outlined"))));
        ModuleSettings.register(new ModuleSetting("SI_GLOW_ALPHA", "Glow Alpha", SettingType.SLIDER, (Module)this, this.glowAlpha, 5.0, () -> this.shaders.contains("Glow") && (this.backgroundType.checkText2("Bar") || this.backgroundType.checkText2("Outlined"))));
        ModuleSettings.register(new ModuleSetting("SI_DEBUG_HIDE", "F3 Hide", SettingType.CHECKBOX, (Module)this, this.debugHide));
    }

    @Override
    public void onEnable() {
        this.glowShader = new GlowShader();
    }

    @EventTarget
    public void onBlurMaskRender(BlurMaskRenderEvent util63) {
        if (((Boolean)this.debugHide.getValue()).booleanValue() && this.minecraft.gameSettings.showDebugInfo) {
            return;
        }
        if (this.shaders.contains("Blur") && !this.backgroundType.checkText2("Smooth")) {
            double d = GuiScaleUtil.getInverseScale(true);
            this.blurMaskDrawer.run();
            GuiScaleUtil.undoScale(d);
        }
    }
}

