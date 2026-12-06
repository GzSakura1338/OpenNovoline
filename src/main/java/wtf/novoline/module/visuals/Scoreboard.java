/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.GlowShaderHolder;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.chat.ColorCodes;
import wtf.novoline.event.BlurMaskRenderEvent;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.viaversion.viaversion.libs.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.module.visuals.HUD;

public class Scoreboard
extends Module {
    private static final Map MAP = new HashMap(13);
    @ConfigKey(value="background-type")
    private StringValue backgroundType;
    private boolean dragging;
    @ConfigKey(value="outline-width")
    private FloatValue outlineWidth;
    private double halfScreenWidth;
    @ConfigKey(value="pos-x")
    private DoubleValue posX;
    @ConfigKey(value="glow-radius")
    private IntegerValue glowRadius;
    @ConfigKey(value="smoothness")
    private IntegerValue smoothness;
    private Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    @ConfigKey(value="font-size")
    private IntegerValue fontSize;
    @ConfigKey(value="alpha")
    private IntegerValue alpha;
    private double halfScreenHeight;
    private Runnable blurMaskDrawer;
    private double width;
    @ConfigKey(value="glow-alpha")
    private IntegerValue glowAlpha;
    @ConfigKey(value="roundess")
    private IntegerValue roundess;
    @ConfigKey(value="padding")
    private DoubleValue padding;
    private double dragOffsetY;
    @ConfigKey(value="pos-y")
    private DoubleValue posY;
    @ConfigKey(value="shaders")
    private MultiSelectValue<String> shaders;
    private double height;
    private double dragOffsetX;

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        if (this.minecraft.ingameGUI.getScoreObjective() == null) {
            return;
        }
        List<String> list = this.buildLines(this.minecraft.ingameGUI.getScoreObjective());
        if (list.size() < 2) {
            return;
        }
        double d = GuiScaleUtil.getInverseScale(true);
        HUD hUD = (HUD)Modules.HUD.getModule();
        int n = (Integer)this.fontSize.getValue();
        double d2 = (Double)this.posX.getValue();
        double d3 = (Double)this.posY.getValue();
        double d4 = hUD.getFontHeight(n);
        String string2 = list.stream().max(Comparator.comparing(string -> hUD.getStringWidth(n, (String)string))).get();
        Color color = new Color(0, 0, 0, (Integer)this.alpha.getValue());
        double d5 = 4.0 + (!this.backgroundType.checkText2("Basic") ? 0.08333333333333333 * (double)((Integer)this.roundess.getValue()).intValue() : 0.0);
        this.width = (double)Math.max(hUD.getStringWidth(n, "www.novoline.lol"), hUD.getStringWidth(n, string2)) + d5 * 2.0;
        this.height = (double)list.size() * (d4 + (Double)this.padding.getValue()) + d5 * 2.0;
        double d6 = d2 -= this.width;
        double d7 = d3;
        if (this.backgroundType.checkText2("Bar")) {
            RenderUtils.drawAccentPanel(d2, d3, this.width, this.height, color.getRGB(), 6, this.shaders.contains("Glow") ? GlowShaderHolder.get(GlowShaderHolder.INSTANCE) : null, (Integer)this.glowRadius.getValue(), (Integer)this.glowAlpha.getValue());
        } else if (this.backgroundType.checkText2("Basic")) {
            RenderUtils.drawRoundedRect(d2, d3, this.width, this.height, ((Integer)this.roundess.getValue()).intValue(), color.getRGB());
        } else if (this.backgroundType.checkText2("Smooth")) {
            MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d2, d3, this.width, this.height, (double)((Integer)this.roundess.getValue() * 2), (double)((Integer)this.smoothness.getValue()).intValue(), color, true);
        } else if (this.backgroundType.checkText2("Outlined")) {
            RenderUtils.drawRoundedPanelWithShadow(d2, d3, this.width, this.height, ((Integer)this.roundess.getValue()).intValue(), ((Float)this.outlineWidth.getValue()).floatValue(), color.getRGB(), 6, this.shaders.contains("Glow") ? GlowShaderHolder.get(GlowShaderHolder.INSTANCE) : null, (Integer)this.glowRadius.getValue(), (Integer)this.glowAlpha.getValue());
        }
        if (this.shaders.contains("Blur") && !this.backgroundType.checkText2("Smooth")) {
            this.blurMaskDrawer = () -> RenderUtils.drawRoundedRect(d6, d7, this.width, this.height, this.backgroundType.checkText2("Bar") ? 0.0 : (double)((Integer)this.roundess.getValue()).intValue(), Colors.BLACK.getColor());
        }
        d2 += d5;
        d3 += d5 + 1.0 + (Double)this.padding.getValue() * 0.5;
        for (int i = 0; i < list.size(); ++i) {
            if (i == list.size() - 1) {
                hUD.drawRainbowString(n, "www.novoline.lol", d2 + this.width * 0.5 - (double)hUD.getStringWidth(n, "www.novoline.lol") * 0.5 - d5, d3);
            } else {
                String string3 = list.get(i);
                if (i == 0) {
                    hUD.drawCenteredString(n, string3, d2 + this.width * 0.5 - d5, d3 - 1.5, 0xDDDDDD);
                } else {
                    hUD.drawStringWithShadow(n, string3, d2, d3, 0xFFFFFF);
                }
            }
            d3 += d4 + (Double)this.padding.getValue();
        }
        GuiScaleUtil.undoScale(d);
    }

    public Scoreboard(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
        super(moduleManager, moduleCategory, displayName);
        this.halfScreenWidth = this.screenSize.getWidth() * 0.5;
        this.halfScreenHeight = this.screenSize.getHeight() * 0.5;
        this.posX = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(this.halfScreenWidth - 10.0).minimum(0.0)).maximum(this.halfScreenWidth);
        this.posY = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(this.halfScreenHeight * 0.5 + 100.0).minimum(0.0)).maximum(this.halfScreenHeight);
        this.fontSize = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(18).minimum(15)).maximum(40);
        this.padding = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.0).minimum(0.0)).maximum(4.0);
        this.backgroundType = StringValue.createStringValue("Outlined").computeStringValue("Bar", "Basic", "Smooth", "Outlined");
        this.alpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(150).minimum(50)).maximum(255);
        this.roundess = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(0).minimum(0)).maximum(12);
        this.smoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(0).minimum(0)).maximum(12);
        this.outlineWidth = (FloatValue)((FloatValue)FloatValue.createFloatValue(Float.valueOf(2.0f)).minimum(Float.valueOf(2.0f))).maximum(Float.valueOf(4.0f));
        this.shaders = MultiSelectValue.of("Glow").withAcceptableValues((String[])new String[]{"Blur", "Glow"});
        this.glowRadius = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(12).minimum(5)).maximum(30);
        this.glowAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(50)).maximum(255);
        ModuleSettings.register(new ModuleSetting("SB_FONT_SIZE", "Font Size", SettingType.SLIDER, (Module)this, this.fontSize, 1.0));
        ModuleSettings.register(new ModuleSetting("SB_PADDING", "Padding", SettingType.SLIDER, (Module)this, this.padding, 0.1));
        ModuleSettings.register(new ModuleSetting("SB_BACKGROUND_TYPE", "Background Type", SettingType.COMBOBOX, (Module)this, this.backgroundType));
        ModuleSettings.register(new ModuleSetting("SB_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.alpha, 5.0));
        ModuleSettings.register(new ModuleSetting("SB_ROUNDESS", "Roundness", SettingType.SLIDER, (Module)this, this.roundess, 1.0, () -> !this.backgroundType.checkText2("Bar")));
        ModuleSettings.register(new ModuleSetting("SB_OUTLINE_WIDTH", "Outline Width", SettingType.SLIDER, (Module)this, this.outlineWidth, 0.2, () -> this.backgroundType.checkText2("Outlined")));
        ModuleSettings.register(new ModuleSetting("SB_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.smoothness, 1.0, () -> this.backgroundType.checkText2("Smooth")));
        ModuleSettings.register(new ModuleSetting("SB_SHADERS", "Shaders", SettingType.SELECTBOX, (Module)this, this.shaders, () -> !this.backgroundType.checkText2("Smooth")));
        ModuleSettings.register(new ModuleSetting("SB_GLOW_RADIUS", "Glow Radius", SettingType.SLIDER, (Module)this, this.glowRadius, 1.0, () -> this.shaders.contains("Glow") && (this.backgroundType.checkText2("Bar") || this.backgroundType.checkText2("Outlined"))));
        ModuleSettings.register(new ModuleSetting("SB_GLOW_ALPHA", "Glow Alpha", SettingType.SLIDER, (Module)this, this.glowAlpha, 5.0, () -> this.shaders.contains("Glow") && (this.backgroundType.checkText2("Bar") || this.backgroundType.checkText2("Outlined"))));
    }

    @EventTarget
    public void onBlurMaskRender(BlurMaskRenderEvent util63) {
        if (this.shaders.contains("Blur") && !this.backgroundType.checkText2("Smooth")) {
            double d = GuiScaleUtil.getInverseScale(true);
            this.blurMaskDrawer.run();
            GuiScaleUtil.undoScale(d);
        }
    }

    @EventTarget
    public void onGuiScreen(GuiScreenEvent guiScreenHolder) {
        if (guiScreenHolder.getGuiScreen() instanceof GuiChat && this.minecraft.ingameGUI.getScoreObjective() != null) {
            boolean bl;
            double d = GuiScaleUtil.scaleXInt(guiScreenHolder.getNumber2());
            double d2 = GuiScaleUtil.scaleYInt(guiScreenHolder.getNumber3());
            double d3 = (Double)this.posX.getValue();
            double d4 = (Double)this.posY.getValue();
            boolean bl2 = bl = d > (d3 -= this.width) && d <= d3 + this.width && d2 > d4 && d2 <= d4 + this.height;
            if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                if (guiScreenHolder.getNumber() == 0 && bl) {
                    this.dragOffsetX = d3 - d;
                    this.dragOffsetY = d4 - d2;
                    this.dragging = true;
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                if (this.dragging) {
                    this.posX.setValue(MathHelper.clamp_double(this.dragOffsetX + d + this.width, (Double)this.posX.getMin(), (Double)this.posX.getMax()));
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

    @Override
    public void onEnable() {
    }

    private List<String> buildLines(ScoreObjective scoreObjective) {
        net.minecraft.scoreboard.Scoreboard scoreboard = scoreObjective.getScoreboard();
        Collection<Score> collection = scoreboard.getSortedScores(scoreObjective);
        List<Score> list = collection.stream().filter(score -> score.getPlayerName() != null && !score.getPlayerName().startsWith("#")).collect(Collectors.toCollection(ObjectArrayList::new));
        ArrayList<Score> arrayList = list.size() > 15 ? Lists.newArrayList(Iterables.skip(list, collection.size() - 15)) : new ArrayList<Score>(list);
        List<String> list2 = arrayList.stream().map(score -> ScorePlayerTeam.formatPlayerName(scoreboard.getPlayersTeam(score.getPlayerName()), score.getPlayerName())).collect(Collectors.toList());
        list2.add(ColorCodes.createText(scoreObjective.getDisplayName()));
        List<String> list3 = list2.stream().map(string -> string.replace("\u25a0", "+").replace("\u2713", "+").replace("\u2717", "-")).collect(Collectors.toList());
        Collections.reverse(list3);
        return list3;
    }
}

