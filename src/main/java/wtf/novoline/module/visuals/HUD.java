/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.event.KeyPressEvent;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.utils.render.GlitchShader;
import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.gui.FontSelectorScreen;
import wtf.novoline.module.visuals.hud.KeystrokeKey;
import wtf.novoline.module.visuals.hud.HotbarSlot;
import wtf.novoline.font.FontFamily;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.value.Keybind;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.GlowShaderHolder;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.font.SizedFontFamily;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.font.InterMediumFont;
import wtf.novoline.font.PoppinsMediumFont;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.font.VolteBoldFont;
import wtf.novoline.font.MinecraftFont;
import wtf.novoline.event.ModuleToggleEvent;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.MouseClickEvent;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.font.VolteMediumFont;
import wtf.novoline.font.SfRegularFont;
import wtf.novoline.font.WexIconsFont;
import wtf.novoline.font.InterBoldFont;
import wtf.novoline.font.PoppinsRegularFont;
import wtf.novoline.font.JetBrainsMediumFont;
import wtf.novoline.font.PoppinsBoldFont;
import wtf.novoline.font.InterRegularFont;
import wtf.novoline.font.JetBrainsBoldFont;
import wtf.novoline.font.VolteRegularFont;
import wtf.novoline.font.JetBrainsRegularFont;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.task.HudModuleListInitTask;
import wtf.novoline.utils.task.HudModuleListRefreshTask;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.chat.ColorCodes;
import wtf.novoline.event.BlurMaskRenderEvent;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Toolkit;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.skidunion.UserInfo;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.module.visuals.ClickGUI;

public class HUD
extends Module {
    private static final Map MAP = new HashMap(13);
    @ConfigKey(value="shadow-offset")
    private static FloatValue shadowOffset = (FloatValue)((FloatValue)FloatValue.createFloatValue(Float.valueOf(2.0f)).minimum(Float.valueOf(1.0f))).maximum(Float.valueOf(3.0f));
    private double armorBoxTop;
    private FontFamily fontFamily;
    @ConfigKey(value="name-hide-on-debug")
    private BooleanValue nameHideOnDebug;
    private GlitchShader glitchShader;
    @ConfigKey(value="watermark-background-type")
    private StringValue watermarkBackgroundType;
    @ConfigKey(value="notification-style")
    private StringValue notificationStyle;
    @ConfigKey(value="chat-roundness")
    private DoubleValue chatRoundness;
    @ConfigKey(value="keybinds-pos-x")
    private IntegerValue keybindsPosX;
    private int moduleListDragOffsetY;
    @ConfigKey(value="potions-blur")
    private BooleanValue potionsBlur;
    private double keyStrokeHeight = 26.0;
    private FontFamily fontFamily2;
    @ConfigKey(value="notification-font")
    private StringValue notificationFont;
    private Runnable watermarkTextDrawer;
    private double armorBoxRight;
    @ConfigKey(value="module-list-y-position")
    private IntegerValue moduleListYPosition;
    private List<ItemStack> previewItems = Lists.newArrayList(new ItemStack(Items.diamond_sword), new ItemStack(Items.diamond_helmet), new ItemStack(Items.diamond_chestplate), new ItemStack(Items.diamond_leggings), new ItemStack(Items.diamond_boots));
    private Dimension screenSize;
    private double watermarkWidth;
    @ConfigKey(value="potion-alpha")
    private IntegerValue potionAlpha;
    @ConfigKey(value="ram-x-position")
    private IntegerValue ramXPosition;
    @ConfigKey(value="client-font")
    private StringValue clientFont;
    @ConfigKey(value="watermark-pos-y")
    private DoubleValue watermarkPosY;
    private FontFamily fontFamily3;
    @ConfigKey(value="tps-x-position")
    private IntegerValue tpsXPosition;
    @ConfigKey(value="information-padding")
    private DoubleValue informationPadding;
    @ConfigKey(value="chat-alpha")
    private IntegerValue chatAlpha;
    private FontFamily fontFamily4;
    @ConfigKey(value="armor-background-alpha")
    private IntegerValue armorBackgroundAlpha;
    @ConfigKey(value="module-list-bar-aligment")
    private StringValue moduleListBarAligment;
    @ConfigKey(value="show-hotbar-settings")
    private BooleanValue showHotbarSettings;
    private Timer timer;
    private FontFamily fontFamily5;
    @ConfigKey(value="font")
    private StringValue font;
    @ConfigKey(value="armor-align")
    private StringValue armorAlign;
    @ConfigKey(value="watermark-outline-width")
    private FloatValue watermarkOutlineWidth;
    private double mouseKeyWidth = 28.0;
    @ConfigKey(value="module-list-aligment")
    private StringValue moduleListAligment;
    @ConfigKey(value="key-strokes-smoothness")
    private IntegerValue keyStrokesSmoothness;
    @ConfigKey(value="hud-module-list")
    private BooleanValue hudModuleList;
    private int keybindsDragOffsetX;
    @ConfigKey(value="module-list-glow-radius")
    private IntegerValue moduleListGlowRadius;
    @ConfigKey(value="key-strokes-pos-x")
    private IntegerValue keyStrokesPosX;
    @ConfigKey(value="show-time")
    private BooleanValue showTime;
    @ConfigKey(value="name-type")
    private StringValue nameType;
    private boolean draggingRam;
    private double watermarkDragOffsetY;
    @ConfigKey(value="armor-blur")
    private BooleanValue armorBlur;
    @ConfigKey(value="chat-smoothness")
    private IntegerValue chatSmoothness;
    private int rainbowOffset;
    @ConfigKey(value="armor-background-roundness")
    private DoubleValue armorBackgroundRoundness;
    private FontFamily fontFamily6;
    private int armorDragOffsetY;
    private FontFamily fontFamily7;
    @ConfigKey(value="potion-icon")
    private BooleanValue potionIcon;
    @ConfigKey(value="watermark-shaders")
    private MultiSelectValue<String> watermarkShaders;
    private FontFamily fontFamily8;
    @ConfigKey(value="notification-show-delay")
    private BooleanValue notificationShowDelay;
    @ConfigKey(value="tps-ram-blur")
    private BooleanValue tpsRamBlur;
    @ConfigKey(value="name-scale")
    private DoubleValue nameScale;
    @ConfigKey(value="hud-keybinds")
    private BooleanValue hudKeybinds;
    @ConfigKey(value="module-list-shaders")
    private MultiSelectValue moduleListShaders;
    private int keybindsDragOffsetY;
    private double armorBoxBottom;
    private double keybindsRight;
    @ConfigKey(value="keystrokes-blur")
    private BooleanValue keystrokesBlur;
    @ConfigKey(value="potion-style")
    private StringValue potionStyle;
    private List<KeystrokeKey> keyStrokes;
    @ConfigKey(value="name-glow-radius")
    private IntegerValue nameGlowRadius;
    private List<PotionEffect> previewPotions = Lists.newArrayList(new PotionEffect(1, 4800), new PotionEffect(10, 4800), new PotionEffect(11, 4800), new PotionEffect(12, 4800));
    private boolean draggingKeybinds;
    @ConfigKey(value="chat-size")
    public IntegerValue chatSize;
    @ConfigKey(value="module-list-glow-alpha")
    private IntegerValue moduleListGlowAlpha;
    @ConfigKey(value="watermark-name-color")
    private StringValue watermarkNameColor;
    private boolean draggingArmor;
    private int intValue8;
    @ConfigKey(value="keybinds-blur")
    private BooleanValue keybindsBlur;
    @ConfigKey(value="hud-keyStrokes")
    private BooleanValue hudKeyStrokes;
    private int moduleListDragOffsetX;
    private double hotbarSelectorX;
    @ConfigKey(value="module-list-padding")
    private DoubleValue moduleListPadding;
    @ConfigKey(value="hud-name")
    private BooleanValue hudName;
    private double bpsOverride;
    @ConfigKey(value="ram-y-position")
    private IntegerValue ramYPosition;
    @ConfigKey(value="show-inventory-settings")
    private BooleanValue showInventorySettings;
    @ConfigKey(value="inventory-animation")
    private StringValue inventoryAnimation;
    @ConfigKey(value="name-position-x")
    private IntegerValue namePositionX;
    @ConfigKey(value="tps-y-position")
    private IntegerValue tpsYPosition;
    @ConfigKey(value="keybinds-smoothness")
    private IntegerValue keybindsSmoothness;
    private double keyStrokeWidth = 26.0;
    private boolean draggingTps;
    @ConfigKey(value="show-potion-settings")
    private BooleanValue showPotionSettings;
    @ConfigKey(value="module-list-background-alpha")
    private IntegerValue moduleListBackgroundAlpha;
    @ConfigKey(value="font-outline")
    private BooleanValue fontOutline;
    private FontFamily fontFamily9 = null;
    private List<Module> arrayListModules;
    @ConfigKey(value="notification-bg-color")
    private StringValue notificationBgColor;
    @ConfigKey(value="hotbar-style")
    private StringValue hotbarStyle;
    @ConfigKey(value="module-list-background")
    private StringValue moduleListBackground;
    private int intValue10;
    @ConfigKey(value="key-strokes-radius")
    private DoubleValue keyStrokesRadius;
    @ConfigKey(value="show-keybinds-settings")
    private BooleanValue showKeybindsSettings;
    @ConfigKey(value="potion-length-sorting")
    private BooleanValue potionLengthSorting;
    @ConfigKey(value="watermark-alpha")
    private IntegerValue watermarkAlpha;
    @ConfigKey(value="potion-smoothness")
    private IntegerValue potionSmoothness;
    private double keybindsBottom;
    private Runnable watermarkBackgroundDrawer;
    @ConfigKey(value="armor-background-smoothness")
    private IntegerValue armorBackgroundSmoothness;
    @ConfigKey(value="module-list-width-offset")
    private DoubleValue moduleListWidthOffset;
    @ConfigKey(value="module-list-background-color")
    private StringValue moduleListBackgroundColor;
    private double armorBoxLeft;
    @ConfigKey(value="hotbar-smoothness")
    private IntegerValue hotbarSmoothness;
    private String customFontPath;
    @ConfigKey(value="hotbar-alpha")
    private IntegerValue hotbarAlpha;
    @ConfigKey(value="module-list-name-case")
    private StringValue moduleListNameCase;
    private int potionsDragOffsetY;
    private FontFamily fontFamily10;
    @ConfigKey(value="potion-background")
    private BooleanValue potionBackground;
    @ConfigKey(value="potions-y-position")
    private IntegerValue potionsYPosition;
    @ConfigKey(value="fade-begin-color")
    private ColorValue fadeBeginColor;
    @ConfigKey(value="show-version")
    private BooleanValue showVersion;
    private int ramDragOffsetY;
    @ConfigKey(value="watermark-roundess")
    private IntegerValue watermarkRoundess;
    private FontFamily fontFamily11;
    private int tpsDragOffsetX;
    @ConfigKey(value="potions-x-position")
    private IntegerValue potionsXPosition;
    @ConfigKey(value="name-font-size")
    private IntegerValue nameFontSize;
    @ConfigKey(value="show-armor-settings")
    private BooleanValue showArmorSettings;
    private int armorDragOffsetX;
    @ConfigKey(value="potion-roundness")
    private DoubleValue potionRoundness;
    private FontFamily fontFamily12;
    @ConfigKey(value="module-list-x-position")
    private IntegerValue moduleListXPosition;
    private FontFamily fontFamily13;
    @ConfigKey(value="hotbar-blur")
    private BooleanValue hotbarBlur;
    private int lastHotbarSlot;
    private double halfScreenWidth;
    @ConfigKey(value="armor-x-position")
    private IntegerValue armorXPosition;
    @ConfigKey(value="show-name-settings")
    private BooleanValue showNameSettings;
    @ConfigKey(value="module-list-glow-type")
    private StringValue moduleListGlowType;
    @ConfigKey(value="watermark-pos-x")
    private DoubleValue watermarkPosX;
    private FontFamily fontFamily14;
    @ConfigKey(value="watermark-name-effect")
    private StringValue watermarkNameEffect;
    private double halfScreenHeight;
    @ConfigKey(value="hud-hotbar")
    private BooleanValue hudHotbar;
    private FontFamily fontFamily15;
    @ConfigKey(value="show-information-settings")
    private BooleanValue showInformationSettings;
    @ConfigKey(value="show-notification-settings")
    private BooleanValue showNotificationSettings;
    @ConfigKey(value="watermark-smoothness")
    private IntegerValue watermarkSmoothness;
    @ConfigKey(value="keybinds-alpha")
    private IntegerValue keybindsAlpha;
    @ConfigKey(value="notification-alpha")
    private IntegerValue notificationAlpha;
    @ConfigKey(value="key-strokes-pos-y")
    private IntegerValue keyStrokesPosY;
    private int keyStrokesDragOffsetX;
    @ConfigKey(value="armor-background")
    private BooleanValue armorBackground;
    @ConfigKey(value="name-glow")
    private BooleanValue nameGlow;
    @ConfigKey(value="module-list-name-height")
    private DoubleValue moduleListNameHeight;
    private boolean draggingKeyStrokes;
    private int potionsDragOffsetX;
    @ConfigKey(value="module-list-suffixes")
    private StringValue moduleListSuffixes;
    @ConfigKey(value="module-list-glow-mode")
    private StringValue moduleListGlowMode;
    @ConfigKey(value="fade-end-color")
    private ColorValue fadeEndColor;
    @ConfigKey(value="tps-ram-alpha")
    private IntegerValue tpsRamAlpha;
    @ConfigKey(value="armor-y-position")
    private IntegerValue armorYPosition;
    @ConfigKey(value="module-list-sorting")
    private StringValue moduleListSorting;
    @ConfigKey(value="information-elements")
    private MultiSelectValue<String> informationElements;
    @ConfigKey(value="watermark-addons")
    private MultiSelectValue<String> watermarkAddons;
    @ConfigKey(value="show-keystrokes-settings")
    private BooleanValue showKeystrokesSettings;
    private boolean draggingWatermark;
    private int ramDragOffsetX;
    @ConfigKey(value="color-effect")
    private StringValue colorEffect;
    @ConfigKey(value="name-client-name")
    private StringValue nameClientName;
    @ConfigKey(value="time-format")
    private StringValue timeFormat;
    @ConfigKey(value="key-strokes-alpha")
    private IntegerValue keyStrokesAlpha;
    @ConfigKey(value="notification-shader")
    private MultiSelectValue<String> notificationShader;
    private boolean draggingPotions;
    @ConfigKey(value="watermark-style")
    private StringValue watermarkStyle;
    @ConfigKey(value="notification-accent-color")
    private StringValue notificationAccentColor;
    @ConfigKey(value="font-size")
    private IntegerValue fontSize;
    private int tpsDragOffsetY;
    @ConfigKey(value="name-position-y")
    private IntegerValue namePositionY;
    @ConfigKey(value="keybinds-hide-on-debug")
    private BooleanValue keybindsHideOnDebug;
    @ConfigKey(value="font-type")
    private StringValue fontType;
    @ConfigKey(value="outline-width")
    private FloatValue outlineWidth;
    @ConfigKey(value="modulelist-hide-on-debug")
    private BooleanValue modulelistHideOnDebug;
    @ConfigKey(value="keybinds-pos-y")
    private IntegerValue keybindsPosY;
    private boolean draggingModuleList;
    private List<HotbarSlot> hotbarSlots;
    @ConfigKey(value="chat-height")
    private IntegerValue chatHeight;
    private FontFamily fontFamily16;
    @ConfigKey(value="chat-font")
    private StringValue chatFont;
    @ConfigKey(value="hud-information")
    private BooleanValue hudInformation;
    private FontFamily fontFamily17;
    @ConfigKey(value="name-glow-alpha")
    private IntegerValue nameGlowAlpha;
    @ConfigKey(value="keybinds-bar-color")
    private StringValue keybindsBarColor;
    @ConfigKey(value="keystrokes-hide-on-debug")
    private BooleanValue keystrokesHideOnDebug;
    private double watermarkHeight;
    @ConfigKey(value="show-module-list-settings")
    private BooleanValue showModuleListSettings;
    @ConfigKey(value="show-tps-ram-settings")
    private BooleanValue showTpsRamSettings;
    @ConfigKey(value="color")
    private ColorValue color;
    private GlitchShader glitchShader2;
    private int keyStrokesDragOffsetY;
    private double watermarkDragOffsetX;
    @ConfigKey(value="show-chat-settings")
    private BooleanValue showChatSettings;
    @ConfigKey(value="tpr-ram-smoothness")
    private IntegerValue tprRamSmoothness;

    public StringValue getNotificationAccentColor() {
        return this.notificationAccentColor;
    }

    public MultiSelectValue<String> getNotificationShader() {
        return this.notificationShader;
    }

    @EventTarget
    public void onBlurMaskRender(BlurMaskRenderEvent util63) {
        double d;
        double d2;
        double d3;
        if (this.shouldDrawModuleList() && this.moduleListShaders.contains("Blur")) {
            d3 = GuiScaleUtil.getInverseScale(true);
            this.arrayListModules.stream().filter(module -> module.getScaleAnimation2().getScale() > 0.0).forEach(module -> module.renderArrayListScaled(() -> module.runnable4.run()));
            GuiScaleUtil.undoScale(d3);
        }
        if (this.shouldDrawKeybinds() && ((Boolean)this.keybindsBlur.getValue()).booleanValue()) {
            d3 = GuiScaleUtil.getInverseScale(true);
            int n = (Integer)this.keybindsPosX.getValue();
            int n2 = (Integer)this.keybindsPosY.getValue();
            RenderUtils.drawRect((double)(n - 3), (double)n2 - 21.5, this.keybindsRight + 1.0, this.keybindsBottom - 0.5, Colors.BLACK.getColor());
            GuiScaleUtil.undoScale(d3);
        }
        if (this.shouldDrawName() && this.nameType.checkText2("Watermark") && this.watermarkStyle.checkText2("Basic") && this.watermarkShaders.contains("Blur")) {
            d3 = GuiScaleUtil.getInverseScale(true);
            this.watermarkBackgroundDrawer.run();
            GuiScaleUtil.undoScale(d3);
        }
        if (this.shouldDrawKeyStrokes() && ((Boolean)this.keystrokesBlur.getValue()).booleanValue()) {
            d3 = GuiScaleUtil.getInverseScale(true);
            this.keyStrokes.forEach(hUDHolder -> hUDHolder.drawBackground(false, Color.BLACK));
            GL11.glScaled(1.0 / d3, 1.0 / d3, 1.0 / d3);
        }
        if (((Boolean)this.hudHotbar.getValue()).booleanValue() && ((Boolean)this.hotbarBlur.getValue()).booleanValue() && this.hotbarStyle.checkText2("Basic")) {
            ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
            double d4 = scaledResolution.getScaledWidth() / 2;
            double scaledHeight = scaledResolution.getScaledHeight();
            RenderUtils.drawRect(d4 - 90.5, scaledHeight - 22.5, d4 + 90.5, scaledHeight, Colors.BLACK.getColor());
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("TPS") && ((Boolean)this.tpsRamBlur.getValue()).booleanValue()) {
            int n = (Integer)this.tpsXPosition.getValue();
            int n3 = (Integer)this.tpsYPosition.getValue();
            double d6 = GuiScaleUtil.getInverseScale(true);
            d2 = 42.0;
            d = 47.0;
            RenderUtils.drawRect((double)n, (double)n3, (double)n + d2, (double)n3 + d, Colors.BLACK.getColor());
            GL11.glScaled(1.0 / d6, 1.0 / d6, 1.0 / d6);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("RAM") && ((Boolean)this.tpsRamBlur.getValue()).booleanValue()) {
            int n = (Integer)this.ramXPosition.getValue();
            int n4 = (Integer)this.ramYPosition.getValue();
            double d7 = GuiScaleUtil.getInverseScale(true);
            d2 = 42.0;
            d = 47.0;
            RenderUtils.drawRect((double)n, (double)n4, (double)n + d2, (double)n4 + d, Colors.BLACK.getColor());
            GuiScaleUtil.undoScale(d7);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("Potions") && this.potionStyle.checkText2("New") && ((Boolean)this.potionBackground.getValue()).booleanValue() && ((Boolean)this.potionsBlur.getValue()).booleanValue()) {
            double d8 = GuiScaleUtil.getInverseScale(true);
            this.getDisplayedPotions().forEach(potionEffect -> RenderUtils.drawRoundedRectWithOutline(potionEffect.doubleValue4, potionEffect.doubleValue3, potionEffect.doubleValue - potionEffect.doubleValue4, potionEffect.doubleValue2 - potionEffect.doubleValue3, (Double)this.potionRoundness.getValue() / 2.0, 1.0f, Colors.BLACK.getColor(), 0));
            GuiScaleUtil.undoScale(d8);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("Armor") && ((Boolean)this.armorBackground.getValue()).booleanValue() && ((Boolean)this.armorBlur.getValue()).booleanValue()) {
            double d9 = GuiScaleUtil.getInverseScale(true);
            this.drawArmor(false, Color.BLACK);
            GuiScaleUtil.undoScale(d9);
        }
    }

    public double getLineHeight(int n) {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.getAmount() : this.computeCustomFontRenderer(n).getExactHeight();
    }

    public int getStringWidth(CustomFontRenderer hasNumber3, String string) {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.calculateNumber(string) : hasNumber3.getStringWidth(string);
    }

    public void drawRainbowString(String string, double d, double d2) {
        int n = 0;
        for (char c : string.toCharArray()) {
            this.drawStringWithShadow(String.valueOf(c), d, d2, Colors.getHudColor((long)n));
            d += this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : this.getCustomFontRenderer().getCharWidth(c);
            n -= 120;
        }
    }

    private String getFormattedTime() {
        boolean bl = ((String)this.timeFormat.getValue()).contains("12H");
        boolean bl2 = true;
        boolean bl3 = ((String)this.timeFormat.getValue()).contains("Seconds");
        String string = (bl ? "hh" : "HH") + ":mm" + (bl3 ? ":ss" : "") + (bl ? " a" : "");
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(string);
        return simpleDateFormat.format(System.currentTimeMillis());
    }

    public void handleCustomFontRenderer(CustomFontRenderer hasNumber3, String string, double d, double d2, boolean bl, boolean bl2) {
        int n = 0;
        for (char c : string.toCharArray()) {
            this.handleCustomFontRenderer(hasNumber3, String.valueOf(c), d, d2, Colors.getHudColor((long)n), bl);
            d += this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : hasNumber3.getCharWidth(c);
            n -= 120;
        }
    }

    public void drawCenteredString(String string, double d, double d2, int n) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.handleText2(string, d - (double)this.getStringWidth(string) * 0.5, d2, n, true);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.getCustomFontRenderer().drawOutlinedString((CharSequence)string, d - (double)this.getStringWidth(string) * 0.5, d2, n, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            this.getCustomFontRenderer().drawString((CharSequence)string, d - (double)this.getStringWidth(string) * 0.5, d2, n, true);
        }
    }

    public HUD(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
        super(moduleManager, moduleCategory, displayName);
        this.screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        this.halfScreenWidth = this.screenSize.getWidth() * 0.5;
        this.halfScreenHeight = this.screenSize.getHeight() * 0.5;
        this.customFontPath = this.novoline.getDataDirectoryPath() + "custom_font.novo";
        this.fontFamily4 = SfRegularFont.FAMILY;
        this.fontFamily13 = SfMediumFont.FAMILY;
        this.fontFamily3 = SfBoldFont.FAMILY;
        this.fontFamily2 = PoppinsRegularFont.FAMILY;
        this.fontFamily17 = PoppinsMediumFont.FAMILY;
        this.fontFamily12 = PoppinsBoldFont.FAMILY;
        this.fontFamily7 = VolteRegularFont.FAMILY;
        this.fontFamily11 = VolteMediumFont.FAMILY;
        this.fontFamily = VolteBoldFont.FAMILY;
        this.fontFamily8 = InterRegularFont.FAMILY;
        this.fontFamily6 = InterMediumFont.FAMILY;
        this.fontFamily5 = InterBoldFont.FAMILY;
        this.fontFamily15 = JetBrainsRegularFont.FAMILY;
        this.fontFamily14 = JetBrainsMediumFont.FAMILY;
        this.fontFamily10 = JetBrainsBoldFont.FAMILY;
        this.fontFamily16 = MinecraftFont.FAMILY;
        this.font = StringValue.createStringValue("Client").computeStringValue("Vanilla", "Client", "Custom");
        this.fontOutline = BooleanValue.createBooleanValue(false);
        this.outlineWidth = (FloatValue)((FloatValue)FloatValue.createFloatValue(Float.valueOf(1.5f)).minimum(Float.valueOf(0.5f))).maximum(Float.valueOf(1.5f));
        this.clientFont = StringValue.createStringValue("Poppin").computeStringValue("Inter", "Volte", "Poppin", "Jetbrains", "San Francisco");
        this.fontType = StringValue.createStringValue("Medium").computeStringValue("Regular", "Medium", "Bold");
        this.fontSize = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(17).minimum(15)).maximum(40);
        this.colorEffect = StringValue.createStringValue("Fade").computeStringValue("Fade", "Static", "Breath", "Rainbow", "Brightness");
        this.color = ColorValue.createColorValue(new Color(0, 100, 255).getRGB());
        this.fadeBeginColor = ColorValue.createColorValue(new Color(-13790475).getRGB());
        this.fadeEndColor = ColorValue.createColorValue(new Color(-3126795).getRGB());
        this.hudName = BooleanValue.createBooleanValue(true);
        this.hudHotbar = BooleanValue.createBooleanValue(true);
        this.hudKeybinds = BooleanValue.createBooleanValue(false);
        this.hudKeyStrokes = BooleanValue.createBooleanValue(false);
        this.hudModuleList = BooleanValue.createBooleanValue(true);
        this.hudInformation = BooleanValue.createBooleanValue(true);
        this.nameClientName = StringValue.createStringValue("Novoline");
        this.namePositionX = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(5).minimum(1)).maximum((int)this.halfScreenWidth);
        this.namePositionY = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(6).minimum(1)).maximum((int)this.halfScreenHeight);
        this.moduleListNameCase = StringValue.createStringValue("Lower").computeStringValue("Basic", "Lower", "Upper");
        this.moduleListSuffixes = StringValue.createStringValue("Basic").computeStringValue("None", "Basic", "Dash", "Bracket");
        this.moduleListPadding = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(4.5).minimum(0.0)).maximum(7.0);
        this.moduleListNameHeight = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.5).minimum(0.0)).maximum(2.0);
        this.moduleListAligment = StringValue.createStringValue("Right").computeStringValue("Left", "Right");
        this.moduleListSorting = StringValue.createStringValue("Up").computeStringValue("Up", "Down");
        this.moduleListBackground = StringValue.createStringValue("Stripe").computeStringValue("None", "Basic", "Bar", "Stripe", "Outlined");
        this.moduleListBarAligment = StringValue.createStringValue("Both").computeStringValue("Both", "Vertical", "Horizontal");
        this.moduleListBackgroundColor = StringValue.createStringValue("Dependant").computeStringValue("Black", "Dependant");
        this.moduleListBackgroundAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(50).minimum(50)).maximum(255);
        this.moduleListXPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue((int)this.halfScreenWidth - 6).minimum(1)).maximum((int)this.halfScreenWidth);
        this.moduleListYPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(12).minimum(1)).maximum((int)this.halfScreenHeight);
        this.informationElements = MultiSelectValue.of("Coordinates", "UserInfo").withAcceptableValues((String[])new String[]{"Coordinates", "UserInfo", "FPS", "BPS", "Ping", "Potions", "Armor", "TPS", "RAM"});
        this.informationPadding = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(2.0).minimum(0.0)).maximum(4.0);
        this.chatFont = StringValue.createStringValue("Vanilla").computeStringValue("Synced", "Vanilla");
        this.chatAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(120).minimum(100)).maximum(200);
        this.chatRoundness = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.0).minimum(0.0)).maximum(10.0);
        this.chatSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(4).minimum(0)).maximum(10);
        this.chatHeight = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(0).minimum(0)).maximum(60);
        this.chatSize = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(100)).maximum(300);
        this.inventoryAnimation = StringValue.createStringValue("None").computeStringValue("None", "Slide", "Scale");
        this.keybindsPosX = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(10).minimum(1)).maximum((int)this.halfScreenWidth);
        this.keybindsPosY = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue((int)this.halfScreenHeight / 2).minimum(1)).maximum((int)this.halfScreenHeight);
        this.keybindsBarColor = StringValue.createStringValue("White").computeStringValue("White", "Colored");
        this.keybindsAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(100)).maximum(200);
        this.keybindsSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(2).minimum(0)).maximum(16);
        this.keybindsBlur = BooleanValue.createBooleanValue(false);
        this.keyStrokesPosX = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue((int)this.halfScreenWidth / 4).minimum(1)).maximum((int)this.halfScreenWidth);
        this.keyStrokesPosY = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(30).minimum(1)).maximum((int)this.halfScreenHeight);
        this.keyStrokesAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(100)).maximum(200);
        this.keyStrokesRadius = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.0).minimum(0.0)).maximum(26.0);
        this.keyStrokesSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(2).minimum(0)).maximum(8);
        this.glitchShader = new GlitchShader();
        this.glitchShader2 = new GlitchShader();
        this.nameHideOnDebug = BooleanValue.createBooleanValue(false);
        this.modulelistHideOnDebug = BooleanValue.createBooleanValue(false);
        this.keybindsHideOnDebug = BooleanValue.createBooleanValue(false);
        this.keystrokesHideOnDebug = BooleanValue.createBooleanValue(false);
        this.tpsXPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(250).minimum(1)).maximum((int)this.halfScreenWidth);
        this.tpsYPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue((int)this.halfScreenHeight / 2).minimum(1)).maximum((int)this.halfScreenHeight);
        this.ramXPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(200).minimum(1)).maximum((int)this.halfScreenWidth);
        this.ramYPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue((int)this.halfScreenHeight / 2).minimum(1)).maximum((int)this.halfScreenHeight);
        this.tpsRamAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(120).maximum(200)).minimum(100);
        this.tprRamSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(2).minimum(1)).maximum(16);
        this.hotbarStyle = StringValue.createStringValue("New").computeStringValue("New", "Basic");
        this.notificationStyle = StringValue.createStringValue("Old").computeStringValue("Old", "Basic", "OnePlus");
        this.notificationFont = StringValue.createStringValue("Default").computeStringValue("Default", "Vanilla");
        this.notificationAccentColor = StringValue.createStringValue("Synced").computeStringValue("Type", "Synced");
        this.notificationBgColor = StringValue.createStringValue("Black").computeStringValue("Grey", "Black");
        this.notificationAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(150).minimum(50)).maximum(200);
        this.notificationShader = MultiSelectValue.of("Blur").withAcceptableValues((String[])new String[]{"Blur", "Shadow"});
        this.notificationShowDelay = BooleanValue.createBooleanValue(false);
        this.potionsXPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(10).minimum(1)).maximum((int)this.halfScreenWidth);
        this.potionsYPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue((int)this.halfScreenHeight / 2).minimum(1)).maximum((int)this.halfScreenHeight);
        this.potionStyle = StringValue.createStringValue("Basic").computeStringValue("Basic", "New");
        this.potionBackground = BooleanValue.createBooleanValue(true);
        this.potionIcon = BooleanValue.createBooleanValue(true);
        this.potionAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(100)).maximum(200);
        this.potionRoundness = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.0).minimum(0.0)).maximum(16.0);
        this.potionSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(2).minimum(0)).maximum(16);
        this.potionLengthSorting = BooleanValue.createBooleanValue(true);
        this.armorXPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue((int)this.halfScreenWidth / 2).minimum(1)).maximum((int)this.halfScreenWidth);
        this.armorYPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue((int)this.halfScreenHeight - 35).minimum(1)).maximum((int)this.halfScreenHeight);
        this.armorAlign = StringValue.createStringValue("Horizontal").computeStringValue("Horizontal", "Vertical");
        this.armorBackground = BooleanValue.createBooleanValue(true);
        this.armorBackgroundAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(150).minimum(100)).maximum(200);
        this.armorBackgroundRoundness = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.0).minimum(0.0)).maximum(12.0);
        this.armorBackgroundSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(6).minimum(0)).maximum(16);
        this.hotbarAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(100)).maximum(200);
        this.hotbarSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(2).minimum(0)).maximum(8);
        this.showNameSettings = BooleanValue.createBooleanValue(true);
        this.showModuleListSettings = BooleanValue.createBooleanValue(true);
        this.showInformationSettings = BooleanValue.createBooleanValue(true);
        this.showPotionSettings = BooleanValue.createBooleanValue(true);
        this.showArmorSettings = BooleanValue.createBooleanValue(true);
        this.showTpsRamSettings = BooleanValue.createBooleanValue(true);
        this.showHotbarSettings = BooleanValue.createBooleanValue(true);
        this.showNotificationSettings = BooleanValue.createBooleanValue(true);
        this.showChatSettings = BooleanValue.createBooleanValue(true);
        this.showInventorySettings = BooleanValue.createBooleanValue(true);
        this.showKeybindsSettings = BooleanValue.createBooleanValue(true);
        this.showKeystrokesSettings = BooleanValue.createBooleanValue(true);
        this.keystrokesBlur = BooleanValue.createBooleanValue(false);
        this.hotbarBlur = BooleanValue.createBooleanValue(false);
        this.tpsRamBlur = BooleanValue.createBooleanValue(false);
        this.potionsBlur = BooleanValue.createBooleanValue(false);
        this.armorBlur = BooleanValue.createBooleanValue(false);
        this.moduleListWidthOffset = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.5).minimum(0.0)).maximum(3.0);
        this.moduleListShaders = MultiSelectValue.of("Blur").withAcceptableValues((String[])new String[]{"Glow", "Blur"});
        this.moduleListGlowMode = StringValue.createStringValue("Background").computeStringValue("Font", "Background");
        this.moduleListGlowType = StringValue.createStringValue("Colorful").computeStringValue("Colorful", "Shadow");
        this.moduleListGlowRadius = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(5).minimum(5)).maximum(25);
        this.moduleListGlowAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(180).minimum(50)).maximum(255);
        this.nameFontSize = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(22).minimum(18)).maximum(40);
        this.nameScale = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(1.0).minimum(1.0)).maximum(3.0);
        this.nameType = StringValue.createStringValue("Watermark").computeStringValue("Basic", "Old", "Watermark");
        this.showVersion = BooleanValue.createBooleanValue(true);
        this.showTime = BooleanValue.createBooleanValue(true);
        this.timeFormat = StringValue.createStringValue("24H").computeStringValue("12H", "24H", "12H, Seconds", "24H, Seconds");
        this.nameGlow = BooleanValue.createBooleanValue(false);
        this.nameGlowRadius = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(12).minimum(5)).maximum(20);
        this.nameGlowAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(160).minimum(50)).maximum(255);
        this.watermarkPosX = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(6.0).minimum(0.0)).maximum(this.halfScreenWidth);
        this.watermarkPosY = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(6.0).minimum(0.0)).maximum(this.halfScreenHeight);
        this.watermarkAddons = MultiSelectValue.of("Version", "Username", "Ping", "Server").withAcceptableValues("Version", "Username", "FPS", "Ping", "Server", "Time");
        this.watermarkStyle = StringValue.createStringValue("Neverlose").computeStringValue("Basic", "Neverlose");
        this.watermarkBackgroundType = StringValue.createStringValue("Basic").computeStringValue("Bar", "Basic", "Outlined");
        this.watermarkAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(180).minimum(50)).maximum(255);
        this.watermarkRoundess = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(0).minimum(0)).maximum(12);
        this.watermarkSmoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(6).minimum(0)).maximum(12);
        this.watermarkOutlineWidth = (FloatValue)((FloatValue)FloatValue.createFloatValue(Float.valueOf(2.0f)).minimum(Float.valueOf(2.0f))).maximum(Float.valueOf(4.0f));
        this.watermarkShaders = MultiSelectValue.of("Glow").withAcceptableValues((String[])new String[]{"Blur", "Glow"});
        this.watermarkNameColor = StringValue.createStringValue("White").computeStringValue("White", "Synced");
        this.watermarkNameEffect = StringValue.createStringValue("Glitch").computeStringValue("Glow", "Glitch", "None");
        this.timer = new Timer();
        this.arrayListModules = new ArrayList<Module>();
        this.hotbarSlots = Lists.newArrayList(new HotbarSlot(this, 0), new HotbarSlot(this, 1), new HotbarSlot(this, 2), new HotbarSlot(this, 3), new HotbarSlot(this, 4), new HotbarSlot(this, 5), new HotbarSlot(this, 6), new HotbarSlot(this, 7), new HotbarSlot(this, 8));
        this.keyStrokes = new ArrayList<KeystrokeKey>();
        ModuleSettings.register(new ModuleSetting("HUD_FONT_REPOSITORY", "Font Repository", SettingType.BUTTON, (Module)this, string -> this.minecraft.displayGuiScreen(new FontSelectorScreen())));
        ModuleSettings.register(new ModuleSetting("HUD_FONT_SEPARATOR", "Font Settings", SettingType.SEPARATOR, this));
        ModuleSettings.register(new ModuleSetting("HUD_FONT", "Font", SettingType.COMBOBOX, (Module)this, this.font));
        ModuleSettings.register(new ModuleSetting("HUD_FONT_CLIENT", "Client Font", SettingType.COMBOBOX, (Module)this, this.clientFont, () -> this.font.checkText2("Client")));
        ModuleSettings.register(new ModuleSetting("HUD_FONT_TYPE", "Font Type", SettingType.COMBOBOX, (Module)this, this.fontType, () -> this.font.checkText2("Client")));
        ModuleSettings.register(new ModuleSetting("HUD_FONT_SIZE", "Font Size", SettingType.SLIDER, (Module)this, this.fontSize, 1.0, () -> !this.font.checkText2("Vanilla")));
        ModuleSettings.register(new ModuleSetting("HUD_FONT_SHADOW_OFFSET", "Shadow Offset", SettingType.SLIDER, (Module)this, shadowOffset, 0.1, () -> !this.font.checkText2("Vanilla")));
        ModuleSettings.register(new ModuleSetting("HUD_FONT_OUTLINE", "Font Outline", SettingType.CHECKBOX, (Module)this, this.fontOutline, () -> !this.font.checkText2("Vanilla")));
        ModuleSettings.register(new ModuleSetting("HUD_FONT_OUTLINE_WIDTH", "Outline Width", SettingType.SLIDER, (Module)this, this.outlineWidth, 0.1, () -> (Boolean)this.fontOutline.getValue() != false && !this.font.checkText2("Vanilla")));
        ModuleSettings.register(new ModuleSetting("HUD_COLOR_SEPARATOR", "Color Settings", SettingType.SEPARATOR, this));
        ModuleSettings.register(new ModuleSetting("HUD_COLOR_EFFECT", "Color Effect", SettingType.COMBOBOX, (Module)this, this.colorEffect));
        ModuleSettings.register(new ModuleSetting("HUD_COLOR", "Color", SettingType.COLOR_PICKER, (Module)this, this.color, null, () -> !this.colorEffect.checkText2("Fade")));
        ModuleSettings.register(new ModuleSetting("HUD_FADE_BEGIN_COLOR", "Fade Begin Color", SettingType.COLOR_PICKER, (Module)this, this.fadeBeginColor, null, () -> this.colorEffect.checkText2("Fade")));
        ModuleSettings.register(new ModuleSetting("HUD_FADE_END_COLOR", "Fade End Color", SettingType.COLOR_PICKER, (Module)this, this.fadeEndColor, null, () -> this.colorEffect.checkText2("Fade")));
        ModuleSettings.register(new ModuleSetting("HUD_ELEMENTS", "Elements", SettingType.SEPARATOR, this));
        ModuleSettings.register(new ModuleSetting("HUD_NAME", "Name", SettingType.CHECKBOX, (Module)this, this.hudName));
        ModuleSettings.register(new ModuleSetting("HUD_HOTBAR", "Hotbar", SettingType.CHECKBOX, (Module)this, this.hudHotbar));
        ModuleSettings.register(new ModuleSetting("HUD_KEYBINDS", "Keybinds", SettingType.CHECKBOX, (Module)this, this.hudKeybinds));
        ModuleSettings.register(new ModuleSetting("HUD_KEYSTROKES", "KeyStrokes", SettingType.CHECKBOX, (Module)this, this.hudKeyStrokes));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST", "ModuleList", SettingType.CHECKBOX, (Module)this, this.hudModuleList));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION", "Information", SettingType.CHECKBOX, (Module)this, this.hudInformation));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_SEPARATOR", "Name Settings", this, this.showNameSettings, () -> (Boolean)this.hudName.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_CLIENT_NAME", "Client Name", SettingType.TEXTBOX, (Module)this, "Client Name", this.nameClientName, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_FONT_SIZE", "Font Size", SettingType.SLIDER, (Module)this, this.nameFontSize, 2.0, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && !this.font.checkText2("Vanilla")));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_SCALE", "Scale", SettingType.SLIDER, (Module)this, this.nameScale, 0.5, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.font.checkText2("Vanilla")));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_TYPE", "Name Type", SettingType.COMBOBOX, (Module)this, this.nameType, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_ADDONS", "Addons", SettingType.SELECTBOX, (Module)this, this.watermarkAddons, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark")));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_SHOW_VERSION", "Show Version", SettingType.CHECKBOX, (Module)this, this.showVersion, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && !this.nameType.checkText2("Watermark")));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_SHOW_TIME", "Show Time", SettingType.CHECKBOX, (Module)this, this.showTime, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && !this.nameType.checkText2("Watermark")));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_TIME_FORMAT", "Time Format", SettingType.COMBOBOX, (Module)this, this.timeFormat, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && (Boolean)this.showTime.getValue() != false && (!this.nameType.checkText2("Watermark") || this.watermarkAddons.contains("Time"))));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_WATERMARK_STYLE", "Style", SettingType.COMBOBOX, (Module)this, this.watermarkStyle, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark")));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_BACKGROUND_TYPE", "Background Type", SettingType.COMBOBOX, (Module)this, this.watermarkBackgroundType, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark") && this.watermarkStyle.checkText2("Basic")));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_ALPHA", "Background Alpha", SettingType.SLIDER, (Module)this, this.watermarkAlpha, 5.0, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark")));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_ROUNDNESS", "Roundness", SettingType.SLIDER, (Module)this, this.watermarkRoundess, 1.0, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark") && (!this.watermarkBackgroundType.checkText2("Bar") || this.watermarkStyle.checkText2("Neverlose"))));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_OUTLINE_WIDTH", "Outline Width", SettingType.SLIDER, (Module)this, this.watermarkOutlineWidth, 0.1, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark") && this.watermarkStyle.checkText2("Basic") && this.watermarkBackgroundType.checkText2("Outlined")));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.watermarkSmoothness, 1.0, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark") && this.watermarkStyle.checkText2("Neverlose")));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_SHADERS", "Shaders", SettingType.SELECTBOX, (Module)this, this.watermarkShaders, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark") && this.watermarkStyle.checkText2("Basic")));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_NAME_COLOR", "Name Color", SettingType.COMBOBOX, (Module)this, this.watermarkNameColor, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark") && this.watermarkStyle.checkText2("Neverlose") && !this.watermarkNameEffect.checkText2("Glitch")));
        ModuleSettings.register(new ModuleSetting("HUD_WATERMARK_NAME_EFFECT", "Name Effect", SettingType.COMBOBOX, (Module)this, this.watermarkNameEffect, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Watermark") && this.watermarkStyle.checkText2("Neverlose")));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_GLOW", "Glow", SettingType.CHECKBOX, (Module)this, this.nameGlow, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && this.nameType.checkText2("Basic")));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_GLOW_RADIUS", "Glow Radius", SettingType.SLIDER, (Module)this, this.nameGlowRadius, 1.0, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && (this.nameType.checkText2("Basic") && (Boolean)this.nameGlow.getValue() != false || this.nameType.checkText2("Watermark") && (this.watermarkStyle.checkText2("Basic") && this.watermarkShaders.contains("Glow") && (this.watermarkBackgroundType.checkText2("Bar") || this.watermarkBackgroundType.checkText2("Outlined")) || this.watermarkStyle.checkText2("Neverlose") && this.watermarkNameEffect.checkText2("Glow")))));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_GLOW_ALPHA", "Glow Alpha", SettingType.SLIDER, (Module)this, this.nameGlowAlpha, 5.0, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false && (this.nameType.checkText2("Basic") && (Boolean)this.nameGlow.getValue() != false || this.nameType.checkText2("Watermark") && (this.watermarkStyle.checkText2("Basic") && this.watermarkShaders.contains("Glow") && (this.watermarkBackgroundType.checkText2("Bar") || this.watermarkBackgroundType.checkText2("Outlined")) || this.watermarkStyle.checkText2("Neverlose") && this.watermarkNameEffect.checkText2("Glow")))));
        ModuleSettings.register(new ModuleSetting("HUD_NAME_HIDE_ON_DEBUG", "F3 Hide", SettingType.CHECKBOX, (Module)this, this.nameHideOnDebug, () -> (Boolean)this.hudName.getValue() != false && (Boolean)this.showNameSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULELIST_SEPARATOR", "ModuleList Settings", this, this.showModuleListSettings, () -> (Boolean)this.hudModuleList.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_NAME_CASE", "Names Case", SettingType.COMBOBOX, (Module)this, this.moduleListNameCase, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_SUFFIXES", "Suffixes Style", SettingType.COMBOBOX, (Module)this, this.moduleListSuffixes, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_PADDING", "Padding", SettingType.SLIDER, (Module)this, this.moduleListPadding, 0.5, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_LINE_OFFSET", "Line Offset", SettingType.SLIDER, (Module)this, this.moduleListNameHeight, 0.05, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_ALIGMENT", "Align", SettingType.COMBOBOX, (Module)this, this.moduleListAligment, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_SORTING", "Sorting", SettingType.COMBOBOX, (Module)this, this.moduleListSorting, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_BACKGROUND", "Background Type", SettingType.COMBOBOX, (Module)this, this.moduleListBackground, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_BACKGROUND_BAR_ALIGMENT", "Bar Align", SettingType.COMBOBOX, (Module)this, this.moduleListBarAligment, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false && this.moduleListBackground.checkText2("Bar")));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_BACKGROUND_COLOR", "Background Color", SettingType.COMBOBOX, (Module)this, this.moduleListBackgroundColor, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false && !this.moduleListBackground.checkText2("None")));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_SIDE_OFFSETS", "Side Offsets", SettingType.SLIDER, (Module)this, this.moduleListWidthOffset, 0.1, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_BACKGROUND_ALPHA", "Background Alpha", SettingType.SLIDER, (Module)this, this.moduleListBackgroundAlpha, 5.0, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false && !this.moduleListBackground.checkText2("None")));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_SHADERS", "Shaders", SettingType.SELECTBOX, (Module)this, this.moduleListShaders, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_GLOW_MODE", "Glow Mode", SettingType.COMBOBOX, (Module)this, this.moduleListGlowMode, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false && this.moduleListShaders.contains("Glow")));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_GLOW_TYPE", "Glow Type", SettingType.COMBOBOX, (Module)this, this.moduleListGlowType, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false && this.moduleListShaders.contains("Glow") && !this.moduleListGlowMode.checkText2("Font") && !this.moduleListBackground.checkText2("Stripe")));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_GLOW_RADIUS", "Glow Radius", SettingType.SLIDER, (Module)this, this.moduleListGlowRadius, 1.0, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false && this.moduleListShaders.contains("Glow")));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_GLOW_ALPHA", "Glow Alpha", SettingType.SLIDER, (Module)this, this.moduleListGlowAlpha, 5.0, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false && this.moduleListShaders.contains("Glow")));
        ModuleSettings.register(new ModuleSetting("HUD_MODULE_LIST_HIDE_ON_DEBUG", "F3 Hide", SettingType.CHECKBOX, (Module)this, this.modulelistHideOnDebug, () -> (Boolean)this.hudModuleList.getValue() != false && (Boolean)this.showModuleListSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_SEPARATOR", "Information Settings", this, this.showInformationSettings, () -> (Boolean)this.hudInformation.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_ELEMENTS", "Elements", SettingType.SELECTBOX, (Module)this, this.informationElements, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_PADDING", "Padding", SettingType.SLIDER, (Module)this, this.informationPadding, 0.1, () -> (Boolean)this.hudInformation.getValue() != false && !this.informationElements.isEmpty() && (Boolean)this.showInformationSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_SEPARATOR", "Potions Settings", this, this.showPotionSettings, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_STYLE", "Style", SettingType.COMBOBOX, (Module)this, this.potionStyle, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showPotionSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_ICONS", "Icons", SettingType.CHECKBOX, (Module)this, this.potionIcon, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showPotionSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions") && this.potionStyle.checkText2("New")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_BACKGROUND", "Background", SettingType.CHECKBOX, (Module)this, this.potionBackground, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showPotionSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions") && this.potionStyle.checkText2("New")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.potionAlpha, 5.0, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showPotionSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions") && this.potionStyle.checkText2("New") && (Boolean)this.potionBackground.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_ROUNDNESS", "Roundness", SettingType.SLIDER, (Module)this, this.potionRoundness, 1.0, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showPotionSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions") && this.potionStyle.checkText2("New") && (Boolean)this.potionBackground.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.potionSmoothness, 1.0, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showPotionSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions") && this.potionStyle.checkText2("New") && (Boolean)this.potionBackground.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_LENGTH_SORT", "Length Sorting", SettingType.CHECKBOX, (Module)this, this.potionLengthSorting, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showPotionSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_POTION_BLUR", "Blur", SettingType.CHECKBOX, (Module)this, this.potionsBlur, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showPotionSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Potions") && this.potionStyle.checkText2("New")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_ARMOR_SEPARATOR", "Armor Settings", this, this.showArmorSettings, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Armor")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_ARMOR_ALIGN", "Aligment", SettingType.COMBOBOX, (Module)this, this.armorAlign, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showArmorSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Armor")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_ARMOR_BACKGROUND", "Background", SettingType.CHECKBOX, (Module)this, this.armorBackground, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showArmorSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Armor")));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_ARMOR_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.armorBackgroundAlpha, 5.0, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showArmorSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Armor") && (Boolean)this.armorBackground.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_ARMOR_ROUNDNESS", "Roundness", SettingType.SLIDER, (Module)this, this.armorBackgroundRoundness, 1.0, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showArmorSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Armor") && (Boolean)this.armorBackground.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_ARMOR_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.armorBackgroundSmoothness, 1.0, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showArmorSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Armor") && (Boolean)this.armorBackground.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_ARMOR_BLUR", "Blur", SettingType.CHECKBOX, (Module)this, this.armorBlur, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showArmorSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && this.informationElements.contains("Armor") && (Boolean)this.armorBackground.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_TPS_RAM_SETTINGS", "TPS/RAM Settings", this, this.showTpsRamSettings, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && (this.informationElements.contains("TPS") || this.informationElements.contains("RAM"))));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_TPS_RAM_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.tpsRamAlpha, 5.0, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showTpsRamSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && (this.informationElements.contains("TPS") || this.informationElements.contains("RAM"))));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_TPS_RAM_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.tprRamSmoothness, 1.0, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showTpsRamSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && (this.informationElements.contains("TPS") || this.informationElements.contains("RAM"))));
        ModuleSettings.register(new ModuleSetting("HUD_INFORMATION_TPS_RAM_BLUR", "Blur", SettingType.CHECKBOX, (Module)this, this.tpsRamBlur, () -> (Boolean)this.hudInformation.getValue() != false && (Boolean)this.showTpsRamSettings.getValue() != false && (Boolean)this.showInformationSettings.getValue() != false && (this.informationElements.contains("TPS") || this.informationElements.contains("RAM"))));
        ModuleSettings.register(new ModuleSetting("HUD_KEYBNINDS_SEPARATOR", "Keybinds Settings", this, this.showKeybindsSettings, () -> (Boolean)this.hudKeybinds.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_KEYBINDS_BAR_COLOR", "Bar Color", SettingType.COMBOBOX, (Module)this, this.keybindsBarColor, () -> (Boolean)this.hudKeybinds.getValue() != false && (Boolean)this.showKeybindsSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYBINDS_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.keybindsAlpha, 5.0, () -> (Boolean)this.hudKeybinds.getValue() != false && (Boolean)this.showKeybindsSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYBINDS_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.keybindsSmoothness, 1.0, () -> (Boolean)this.hudKeybinds.getValue() != false && (Boolean)this.showKeybindsSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYBINDS_BLUR", "Blur", SettingType.CHECKBOX, (Module)this, this.keybindsBlur, () -> (Boolean)this.hudKeybinds.getValue() != false && (Boolean)this.showKeybindsSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYBINDS_HIDE_ON_DEBUG", "F3 Hide", SettingType.CHECKBOX, (Module)this, this.keybindsHideOnDebug, () -> (Boolean)this.hudKeybinds.getValue() != false && (Boolean)this.showKeybindsSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYSTROKES_SEPARATOR", "KeyStrokes Settings", this, this.showKeystrokesSettings, () -> (Boolean)this.hudKeyStrokes.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_KEYSTROKES_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.keyStrokesAlpha, 5.0, () -> (Boolean)this.hudKeyStrokes.getValue() != false && (Boolean)this.showKeystrokesSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYSTROKES_RADIUS", "Roundness", SettingType.SLIDER, (Module)this, this.keyStrokesRadius, 1.0, () -> (Boolean)this.hudKeyStrokes.getValue() != false && (Boolean)this.showKeystrokesSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYSTROKES_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.keyStrokesSmoothness, 1.0, () -> (Boolean)this.hudKeyStrokes.getValue() != false && (Boolean)this.showKeystrokesSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYSTROKES_HIDE_ON_DEBUG", "F3 Hide", SettingType.CHECKBOX, (Module)this, this.keystrokesHideOnDebug, () -> (Boolean)this.hudKeyStrokes.getValue() != false && (Boolean)this.showKeystrokesSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_KEYSTROKES_BLUR", "Blur", SettingType.CHECKBOX, (Module)this, this.keystrokesBlur, () -> (Boolean)this.hudKeyStrokes.getValue() != false && (Boolean)this.showKeystrokesSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_HOTBAR_SEPARATOR", "Hotbar Settings", this, this.showHotbarSettings, () -> (Boolean)this.hudHotbar.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_HOTBAR_STYLE", "Style", SettingType.COMBOBOX, (Module)this, this.hotbarStyle, () -> (Boolean)this.hudHotbar.getValue() != false && (Boolean)this.showHotbarSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_HOTBAR_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.hotbarAlpha, 5.0, () -> this.hotbarStyle.checkText2("Basic") && (Boolean)this.hudHotbar.getValue() != false && (Boolean)this.showHotbarSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_HOTBAR_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.hotbarSmoothness, 1.0, () -> this.hotbarStyle.checkText2("Basic") && (Boolean)this.hudHotbar.getValue() != false && (Boolean)this.showHotbarSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_HOTBAR_BLUR", "Blur", SettingType.CHECKBOX, (Module)this, this.hotbarBlur, () -> this.hotbarStyle.checkText2("Basic") && (Boolean)this.hudHotbar.getValue() != false && (Boolean)this.showHotbarSettings.getValue() != false));
        ModuleSettings.register(new ModuleSetting("HUD_NOTIFICATION_SEPARATOR", "Notification Settings", this, this.showNotificationSettings));
        ModuleSettings.register(new ModuleSetting("HUD_NOTIFICATION_STYLE", "Style", SettingType.COMBOBOX, (Module)this, this.notificationStyle, this.showNotificationSettings::getValue));
        ModuleSettings.register(new ModuleSetting("HUD_NOTIFICATION_FONT", "Font", SettingType.COMBOBOX, (Module)this, this.notificationFont, () -> (Boolean)this.showNotificationSettings.getValue() != false && (this.notificationStyle.checkText2("Basic") || this.notificationStyle.checkText2("Old"))));
        ModuleSettings.register(new ModuleSetting("HUD_NOTIFICATION_ACCENT_COLOR", "Accent Color", SettingType.COMBOBOX, (Module)this, this.notificationAccentColor, () -> (Boolean)this.showNotificationSettings.getValue() != false && (this.notificationStyle.checkText2("Basic") || this.notificationStyle.checkText2("Old"))));
        ModuleSettings.register(new ModuleSetting("HUD_NOTIFICATION_BACKGROUND_COLOR", "Background Color", SettingType.COMBOBOX, (Module)this, this.notificationBgColor, () -> (Boolean)this.showNotificationSettings.getValue() != false && this.notificationStyle.checkText2("Basic")));
        ModuleSettings.register(new ModuleSetting("HUD_NOTIFICATION_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.notificationAlpha, 5.0, () -> this.notificationBgColor.checkText2("Black") && (Boolean)this.showNotificationSettings.getValue() != false && this.notificationStyle.checkText2("Basic")));
        ModuleSettings.register(new ModuleSetting("HUD_NOTIFICATION_SHADER", "Shaders", SettingType.SELECTBOX, (Module)this, this.notificationShader, () -> this.notificationBgColor.checkText2("Black") && (Boolean)this.showNotificationSettings.getValue() != false && this.notificationStyle.checkText2("Basic")));
        ModuleSettings.register(new ModuleSetting("HUD_NOTIFICATION_SHOW_DELAY", "Show Delay", SettingType.CHECKBOX, (Module)this, this.notificationShowDelay, () -> (Boolean)this.showNotificationSettings.getValue() != false && (this.notificationStyle.checkText2("Basic") || this.notificationStyle.checkText2("Old"))));
        ModuleSettings.register(new ModuleSetting("HUD_CHAT_SEPARATOR", "Chat Settings", this, this.showChatSettings));
        ModuleSettings.register(new ModuleSetting("HUD_CHAT_FONT", "Font", SettingType.COMBOBOX, (Module)this, this.chatFont, () -> (Boolean)this.showChatSettings.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_CHAT_FONT", "Alpha", SettingType.SLIDER, (Module)this, this.chatAlpha, 5.0, () -> (Boolean)this.showChatSettings.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_CHAT_ROUNDESS", "Roundess", SettingType.SLIDER, (Module)this, this.chatRoundness, 1.0, () -> (Boolean)this.showChatSettings.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_CHAT_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.chatSmoothness, 1.0, () -> (Boolean)this.showChatSettings.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_CHAT_FONT", "Height", SettingType.SLIDER, (Module)this, this.chatHeight, 1.0, () -> (Boolean)this.showChatSettings.getValue()));
        ModuleSettings.register(new ModuleSetting("OM_CHAT_SIZE", "Chat Size", SettingType.SLIDER, this, this.chatSize, 5.0, "lines", () -> (Boolean)this.showChatSettings.getValue()));
        ModuleSettings.register(new ModuleSetting("HUD_INVENTORY_SEPARATOR", "Inventory Settings", this, this.showInventorySettings));
        ModuleSettings.register(new ModuleSetting("HUD_INVENTORY_ANIMATION", "Animation", SettingType.COMBOBOX, (Module)this, this.inventoryAnimation, () -> (Boolean)this.showInventorySettings.getValue()));
        if (Files.exists(Paths.get(this.customFontPath, new String[0]), new LinkOption[0])) {
            try {
                for (String string3 : Files.readAllLines(Paths.get(this.customFontPath, new String[0]))) {
                    this.loadCustomFont(string3);
                }
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
    }

    public int getStringWidth(String string, int n, String string2) {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.calculateNumber(string2) : this.computeCustomFontRenderer(string, n).getStringWidth(string2);
    }

    public StringValue getNotificationBgColor() {
        return this.notificationBgColor;
    }

    public StringValue getColorEffect() {
        return this.colorEffect;
    }

    private int getModuleColor(Module module) {
        return module.isEnabled() ? Colors.WHITE.getColor() : Colors.GREY.brighterBy(0.65);
    }

    private List<Module> getBoundModules() {
        return this.moduleManager.getModules().values().stream().filter(cloneableImpl -> cloneableImpl.getModule() != Modules.CLICKGUI.getModule() && ((Keybind)((Module)cloneableImpl.getModule()).getBind().getValue()).getKey() != 0).map(ModuleHolder::getModule).collect(Collectors.toList());
    }

    public StringValue getChatFont() {
        return this.chatFont;
    }

    private boolean shouldDrawName() {
        return (Boolean)this.hudName.getValue() != false && this.isShownWithF3((Boolean)this.nameHideOnDebug.getValue());
    }

    private String getPotionName(PotionEffect potionEffect) {
        return I18n.format(Potion.potionTypes[potionEffect.getPotionID()].getName(), new Object[0]);
    }

    public StringValue getModuleListNameCase() {
        return this.moduleListNameCase;
    }

    public double getLineHeight(CustomFontRenderer hasNumber3) {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.getAmount() : hasNumber3.getExactHeight();
    }

    private void setRender2DEvent8(Render2DEvent marker19Impl22) {
        CustomFontRenderer hasNumber3 = SfBoldFont.FAMILY.ofSize(17);
        long l = Runtime.getRuntime().maxMemory();
        long l2 = Runtime.getRuntime().totalMemory();
        long l3 = Runtime.getRuntime().freeMemory();
        long l4 = l2 - l3;
        long l5 = this.toMegabytes(l);
        long l6 = this.toMegabytes(l4);
        int n = (Integer)this.ramXPosition.getValue();
        int n2 = (Integer)this.ramYPosition.getValue();
        double d = 42.0;
        double d2 = 47.0;
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)n, (double)n2, d, d2, 0.0, (double)((Integer)this.tprRamSmoothness.getValue()).intValue(), new Color(0, 0, 0, (Integer)this.tpsRamAlpha.getValue()), true);
        RenderUtils.drawArc((double)n + d / 2.0 + 0.25, (double)(n2 + 18), 0.0, 360.0 / (double)l5 * (double)l6, 13.25, 4.5f, Colors.rgba(0, 0, 0, 50));
        GlowShaderHolder.get(GlowShaderHolder.INSTANCE).handleNumber(8, 280, true, () -> RenderUtils.drawRainbowArc((double)n + d / 2.0 + 0.25, (double)(n2 + 18), 0.0, 360.0 / (double)l5 * (double)l6, 13.25, 4.5f, 22L), null);
        RenderUtils.drawRainbowArc((double)n + d / 2.0 + 0.25, (double)(n2 + 18), 0.0, 360.0 / (double)l5 * (double)l6, 13.25, 4.5f, 22L);
        hasNumber3.drawCenteredString((CharSequence)"RAM", (double)n + d / 2.0, (double)(n2 + 16), 0xFFFFFF, true);
        String string = MathHelper.calculateAmount3(100.0 / (double)l5 * (double)l6, 1) + "%";
        hasNumber3.drawCenteredString((CharSequence)string, (double)n + d / 2.0, (double)n2 + 37.5, 0xFFFFFF, true);
    }

    private FontFamily getFontFamily() {
        if (this.font.checkText2("Client")) {
            switch ((String)this.clientFont.getValue()) {
                case "Inter": {
                    switch ((String)this.fontType.getValue()) {
                        case "Regular": {
                            return this.fontFamily8;
                        }
                        case "Medium": {
                            return this.fontFamily6;
                        }
                        case "Bold": {
                            return this.fontFamily5;
                        }
                    }
                }
                case "Volte": {
                    switch ((String)this.fontType.getValue()) {
                        case "Regular": {
                            return this.fontFamily7;
                        }
                        case "Medium": {
                            return this.fontFamily11;
                        }
                        case "Bold": {
                            return this.fontFamily;
                        }
                    }
                }
                case "Poppin": {
                    switch ((String)this.fontType.getValue()) {
                        case "Regular": {
                            return this.fontFamily2;
                        }
                        case "Medium": {
                            return this.fontFamily17;
                        }
                        case "Bold": {
                            return this.fontFamily12;
                        }
                    }
                }
                case "Jetbrains": {
                    switch ((String)this.fontType.getValue()) {
                        case "Regular": {
                            return this.fontFamily15;
                        }
                        case "Medium": {
                            return this.fontFamily14;
                        }
                        case "Bold": {
                            return this.fontFamily10;
                        }
                    }
                }
                case "San Francisco": {
                    switch ((String)this.fontType.getValue()) {
                        case "Regular": {
                            return this.fontFamily4;
                        }
                        case "Medium": {
                            return this.fontFamily13;
                        }
                        case "Bold": {
                            return this.fontFamily3;
                        }
                    }
                }
            }
        } else if (this.font.checkText2("Custom")) {
            if (this.fontFamily9 == null) {
                this.font.setValue("Vanilla");
                return this.fontFamily16;
            }
            return this.fontFamily9;
        }
        return this.fontFamily16;
    }

    public boolean isHotbarEnabled() {
        return (Boolean)this.hudHotbar.getValue();
    }

    private boolean isShownWithF3(boolean bl) {
        return !bl || !this.minecraft.gameSettings.showDebugInfo;
    }

    public int getChatSize() {
        return (Integer)this.chatSize.getMin();
    }

    public StringValue getFont() {
        return this.font;
    }

    public static Minecraft minecraftOf(HUD hUD) {
        return hUD.minecraft;
    }

    private String getNameWithKey(Module module) {
        String name = module.getName();
        String string = "(" + Keyboard.getKeyName(((Keybind)module.getBind().getValue()).getKey()) + ")";
        return name + " " + string;
    }

    private void setRender2DEvent(Render2DEvent marker19Impl22) {
        ScaledResolution scaledResolution = marker19Impl22.getScaledResolution();
        int n = scaledResolution.getNumber();
        int n2 = scaledResolution.getNumber2();
        boolean bl = false;
        String string = UserInfo.username;
        String string2 = this.padToFourDigits(UserInfo.rank);
        String string3 = this.novoline.getVersion() + " " + (this.novoline.alwaysFalse() ? "[Beta]" : (this.novoline.isUnusedState2() ? "[Dev]" : "[Public]"));
        String string4 = string + " (" + string2 + ") - " + string3;
        double d = this.getStringWidth(string4) + 2;
        this.drawRainbowString(string4, (double)n - d, (double)(n2 - this.getFontHeight()) - 1.5);
    }

    public int getFontHeight(CustomFontRenderer hasNumber3) {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.getHeight() : hasNumber3.getHeight();
    }

    private void setRender2DEvent11(Render2DEvent marker19Impl22) {
        int n = (Integer)this.keybindsPosX.getValue();
        int n2 = (Integer)this.keybindsPosY.getValue();
        int n3 = this.getFontHeight(18);
        this.keybindsRight = n + this.getKeybindsWidth() + 37;
        this.keybindsBottom = n2 + this.getBoundModules().size() * (n3 + 3);
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)(n - 3), (double)n2 - 21.5, this.keybindsRight - (double)n + 4.0, this.keybindsBottom - (double)n2 + 21.0, 0.0, (double)((Integer)this.keybindsSmoothness.getValue()).intValue(), new Color(0, 0, 0, (Integer)this.keybindsAlpha.getValue()), true);
        if (this.keybindsBarColor.checkText2("White")) {
            RenderUtils.drawRect((double)(n + 1), (double)n2 - 5.5, this.keybindsRight - 3.0, (double)(n2 - 4), Colors.withAlpha(Colors.WHITE.getColor(), 180));
        } else {
            int n4 = 0;
            for (double d = (double)(n + 1); d < this.keybindsRight - 3.0; d += 0.5) {
                RenderUtils.drawRect(d, (double)n2 - 5.5, d + 0.5, (double)(n2 - 4), Colors.withAlpha(Colors.getHudColor((long)n4), 180));
                n4 -= 15;
            }
        }
        String string = "Keybinds";
        WexIconsFont.FAMILY.ofSize(60).drawString((CharSequence)"M", (double)n, (double)n2 - 24.5, 0xFFFFFF, true);
        this.drawStringWithShadow(21, string, n + 27, (double)n2 - ((this.font.checkText2("Vanilla") ? 8.0 : 9.5) + (double)n3), 0xFFFFFF);
        for (Module module : this.getBoundModules()) {
            this.drawStringWithShadow(18, this.getNameWithKey(module), n, n2, 0xFFFFFF);
            this.drawStringWithShadow(18, this.getStateText(module), this.keybindsRight - (double)this.getStringWidth(18, this.getStateText(module)) - 1.0, n2, this.getModuleColor(module));
            n2 += n3 + 3;
        }
    }

    private String getPotionLine(PotionEffect potionEffect) {
        String string = this.getPotionName(potionEffect);
        String string2 = this.getAmplifierText(potionEffect);
        String string3 = this.getDurationText(potionEffect);
        return this.potionStyle.checkText2("Basic") ? string + " " + string2 + " " + string3 : string + " " + string2;
    }

    private List<PotionEffect> getDisplayedPotions() {
        if (this.minecraft.currentScreen instanceof GuiChat) {
            if (((Boolean)this.potionLengthSorting.getValue()).booleanValue()) {
                return this.reversed(this.previewPotions.stream().sorted(Comparator.comparingInt(potionEffect -> this.getStringWidth(this.getPotionLine((PotionEffect)potionEffect)))).collect(Collectors.toList()));
            }
            return this.previewPotions;
        }
        ArrayList<PotionEffect> arrayList = new ArrayList<PotionEffect>(this.minecraft.thePlayer.getActivePotionEffects());
        if (((Boolean)this.potionLengthSorting.getValue()).booleanValue()) {
            List<PotionEffect> list = arrayList.stream().sorted(Comparator.comparingInt(potionEffect -> this.getStringWidth(this.getPotionLine((PotionEffect)potionEffect)))).collect(Collectors.toList());
            Collections.reverse(list);
            return list;
        }
        return arrayList;
    }

    private boolean shouldDrawModuleList() {
        return (Boolean)this.hudModuleList.getValue() != false && this.isShownWithF3((Boolean)this.modulelistHideOnDebug.getValue());
    }

    public void drawString(int n, String string, double d, double d2, int n2, boolean bl, boolean bl2) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.drawString(string, (float)d, (float)d2, n2, bl);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.computeCustomFontRenderer(n).drawOutlinedString((CharSequence)string, d, d2, n2, ((Float)this.outlineWidth.getValue()).floatValue(), bl2);
        } else {
            this.computeCustomFontRenderer(n).drawString((CharSequence)string, d, d2, n2, bl, bl2);
        }
    }

    public void drawRainbowString(int n, String string, double d, double d2) {
        int n2 = 0;
        for (char c : string.toCharArray()) {
            this.drawStringWithShadow(n, String.valueOf(c), d, d2, Colors.getHudColor((long)n2));
            d += this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : this.computeCustomFontRenderer(n).getCharWidth(c);
            n2 -= 120;
        }
    }

    public void drawString(String string, double d, double d2, int n, boolean bl) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.drawString(string, (float)d, (float)d2, n, bl);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.getCustomFontRenderer().drawOutlinedString((CharSequence)string, d, d2, n, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            this.getCustomFontRenderer().drawString((CharSequence)string, d, d2, n, bl);
        }
    }

    public IntegerValue getChatAlpha() {
        return this.chatAlpha;
    }

    public double getCharWidth(String string, int n, char c) {
        return this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : this.computeCustomFontRenderer(string, n).getCharWidth(c);
    }

    @EventTarget
    public void onSettingChange(SettingChangeEvent marker19Impl20) {
        String string;
        this.novoline.getTaskScheduler().schedule(new HudModuleListRefreshTask(this, 50, TaskTiming.TICK));
        switch (string = marker19Impl20.getSettingKey()) {
            case "HUD_KEYSTROKES_SMOOTHNESS": {
                this.createKeyStrokes();
                break;
            }
            case "HUD_MODULE_LIST_SORTING": {
                this.timer.reset();
                break;
            }
            case "HUD_KEYSTROKES_ALPHA": {
                this.keyStrokes.forEach(hUDHolder -> KeystrokeKey.ripplesOf(hUDHolder).clear());
            }
        }
    }

    public String getHotbarStyleName() {
        return (String)this.hotbarStyle.getValue();
    }

    public BooleanValue getNotificationShowDelay() {
        return this.notificationShowDelay;
    }

    private void setRender2DEvent2(Render2DEvent marker19Impl22) {
        if (this.hotbarStyle.checkText2("New")) {
            double d = 32.0;
            double d2 = marker19Impl22.getScaledResolution().getScaledWidth() / 2 - 137;
            double d3 = marker19Impl22.getScaledResolution().getScaledHeight() - 24;
            double d4 = 2000 / this.minecraft.getRightClickDelayTimer();
            double d5 = d2;
            int n = 0;
            for (HotbarSlot hUDHolder2 : this.hotbarSlots) {
                boolean bl;
                HotbarSlot.calculateAmount2(hUDHolder2, d5 + 6.0);
                HotbarSlot.calculateAmount3(hUDHolder2, d3 + 4.5);
                HotbarSlot.createItemStack(hUDHolder2, this.minecraft.thePlayer.inventory.getStackInSlot(HotbarSlot.calculateNumber(hUDHolder2)));
                boolean bl2 = bl = HotbarSlot.calculateNumber(hUDHolder2) == this.minecraft.thePlayer.inventory.currentItem;
                if (bl) {
                    HotbarSlot.calculateAmount(hUDHolder2, MathHelper.clamp_double(HotbarSlot.calculateAmount(hUDHolder2) + 0.00125 * d4, 0.0, 1.5));
                } else {
                    HotbarSlot.calculateAmount(hUDHolder2, MathHelper.clamp_double(HotbarSlot.calculateAmount(hUDHolder2) - 0.00125 * d4, 1.0, 999.0));
                }
                Color color = new Color(Colors.getHudColor((long)n));
                hUDHolder2.handleRender2DEvent(marker19Impl22, bl ? color.brighter().getRGB() : color.getRGB());
                n -= 120;
                d5 += d;
            }
        } else {
            double d = marker19Impl22.getScaledResolution().getScaledWidth() / 2;
            double scaledHeight = marker19Impl22.getScaledResolution().getScaledHeight();
            MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d - 90.5, scaledHeight - 22.5, 181.0, 22.5, 0.0, (double)((Integer)this.hotbarSmoothness.getValue()).intValue(), new Color(0, 0, 0, (Integer)this.hotbarAlpha.getValue()), true);
            int n = 0;
            int n2 = this.minecraft.thePlayer.inventory.currentItem;
            double d7 = 2000 / this.minecraft.getRightClickDelayTimer();
            double d8 = 20 * n2;
            if (this.lastHotbarSlot != n2) {
                if (Math.abs(n2 - this.lastHotbarSlot) > 7) {
                    this.hotbarSelectorX = d8;
                }
                this.lastHotbarSlot = n2;
            }
            if (this.hotbarSelectorX < d8) {
                this.hotbarSelectorX = MathHelper.clamp_double(this.hotbarSelectorX + 0.125 * d7, 0.0, d8);
            } else if (this.hotbarSelectorX > d8) {
                this.hotbarSelectorX = MathHelper.clamp_double(this.hotbarSelectorX - 0.125 * d7, d8, 999.0);
            }
            MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d - 90.0 + this.hotbarSelectorX - 0.5, scaledHeight - 22.5, 20.5, 22.5, 0.0, (double)((Integer)this.hotbarSmoothness.getValue()).intValue(), new Color(0, 0, 0, (Integer)this.hotbarAlpha.getValue()), true);
            for (int i = 0; i < 9; ++i) {
                ItemStack itemStack = this.minecraft.thePlayer.inventory.getStackInSlot(i);
                if (itemStack != null) {
                    RenderUtils.renderItem(itemStack, (float)(d - 90.0 + (double)(20 * i) + 2.0), (float)(scaledHeight - 20.5));
                    if (itemStack.stackSize > 1) {
                        String string = String.valueOf(itemStack.stackSize);
                        int n3 = string.length();
                        int n4 = 0;
                        if (n3 == 2) {
                            n4 = 4;
                        } else if (n3 == 1) {
                            n4 = 9;
                        }
                        GlStateManager.disableDepth();
                        this.drawString(18, String.valueOf(itemStack.stackSize), d - 90.0 + (double)(20 * i) + 4.0 + (double)n4, scaledHeight - 10.0, 0xFFFFFF, true, false);
                        GlStateManager.enableDepth();
                    }
                }
                RenderUtils.drawRect(d - 90.0 + (double)(20 * i) + 1.0, scaledHeight - 2.0, d - 90.0 + (double)(20 * (i + 1)) - 1.0, scaledHeight - 1.0, Colors.getHudColor((long)n));
                n -= 180;
            }
        }
    }

    public double getCharWidth(int n, char c) {
        return this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : this.computeCustomFontRenderer(n).getCharWidth(c);
    }

    public void drawCenteredString(int n, String string, double d, double d2, int n2) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.handleText2(string, d - (double)this.getStringWidth(string) * 0.5, d2, n2, true);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.computeCustomFontRenderer(n).drawOutlinedString((CharSequence)string, d - (double)this.getStringWidth(n, string) * 0.5, d2, n2, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            this.computeCustomFontRenderer(n).drawString((CharSequence)string, d - (double)this.getStringWidth(n, string) * 0.5, d2, n2, true);
        }
    }

    private void setRender2DEvent10(Render2DEvent marker19Impl22) {
        this.keyStrokes.forEach(KeystrokeKey::draw);
    }

    public double getLineHeight() {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.getAmount() : this.getCustomFontRenderer().getExactHeight();
    }

    public void handleCustomFontRenderer(CustomFontRenderer hasNumber3, String string, double d, double d2, boolean bl, int n, int n2) {
        int n3 = 0;
        for (char c : string.toCharArray()) {
            hasNumber3.drawString((CharSequence)String.valueOf(c), d, d2, Colors.fade(n, n2, n3), bl);
            d += hasNumber3.getCharWidth(c);
            n3 -= 90;
        }
    }

    public static IntegerValue keyStrokesSmoothnessOf(HUD hUD) {
        return hUD.keyStrokesSmoothness;
    }

    private FontFamily computeFontFamily(String string) {
        if (this.font.checkText2("Client")) {
            switch ((String)this.clientFont.getValue()) {
                case "Inter": {
                    switch (string) {
                        case "Regular": {
                            return this.fontFamily8;
                        }
                        case "Medium": {
                            return this.fontFamily6;
                        }
                        case "Bold": {
                            return this.fontFamily5;
                        }
                    }
                }
                case "Volte": {
                    switch (string) {
                        case "Regular": {
                            return this.fontFamily7;
                        }
                        case "Medium": {
                            return this.fontFamily11;
                        }
                        case "Bold": {
                            return this.fontFamily;
                        }
                    }
                }
                case "Poppin": {
                    switch (string) {
                        case "Regular": {
                            return this.fontFamily2;
                        }
                        case "Medium": {
                            return this.fontFamily17;
                        }
                        case "Bold": {
                            return this.fontFamily12;
                        }
                    }
                }
                case "Jetbrains": {
                    switch (string) {
                        case "Regular": {
                            return this.fontFamily15;
                        }
                        case "Medium": {
                            return this.fontFamily14;
                        }
                        case "Bold": {
                            return this.fontFamily10;
                        }
                    }
                }
                case "San Francisco": {
                    switch (string) {
                        case "Regular": {
                            return this.fontFamily4;
                        }
                        case "Medium": {
                            return this.fontFamily13;
                        }
                        case "Bold": {
                            return this.fontFamily3;
                        }
                    }
                }
            }
        } else if (this.font.checkText2("Custom")) {
            if (this.fontFamily9 == null) {
                this.font.setValue("Vanilla");
                return this.fontFamily16;
            }
            return this.fontFamily9;
        }
        return this.fontFamily16;
    }

    public void refreshArrayList() {
        this.arrayListModules = this.collectArrayListModules();
    }

    public double getCharWidth(char c) {
        return this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : this.getCustomFontRenderer().getCharWidth(c);
    }

    public int getStringWidth(String string) {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.calculateNumber(string) : this.getCustomFontRenderer().getStringWidth(string);
    }

    private void setRender2DEvent6(Render2DEvent marker19Impl22) {
        if (this.arrayListModules == null || this.arrayListModules.isEmpty() || this.minecraft.thePlayer != null && this.minecraft.thePlayer.ticksExisted < 5) {
            this.refreshArrayList();
        } else if (this.novoline.getModuleManager().getConfigManager().loaded) {
            this.refreshArrayList();
            this.novoline.getModuleManager().getConfigManager().loaded = false;
        }
        ScaledResolution scaledResolution = marker19Impl22.getScaledResolution();
        scaledResolution.getNumber2();
        scaledResolution.getNumber();
        int fontHeight = this.getFontHeight();
        double d = ((Integer)this.moduleListXPosition.getValue()).intValue();
        double[] dArray = new double[]{((Integer)this.moduleListYPosition.getValue()).intValue()};
        int[] nArray = new int[]{0};
        List<Module> list = this.arrayListModules.stream().filter(module -> module.getScaleAnimation2().getScale() > 0.0).collect(Collectors.toList());
        int n2 = 0;
        while (n2 < list.size()) {
            Module module2 = (Module)list.get(n2);
            boolean bl = this.moduleListAligment.checkText2("Right");
            boolean bl2 = this.moduleListAligment.checkText2("Left");
            module2.arrayListCenterX = d - (double)(this.getCustomFontRenderer().getStringWidth(module2.getArrayListText()) / 2 * (bl2 ? -1 : 1));
            module2.arrayListCenterY = module2.getArrayListY() + (double)(this.getCustomFontRenderer().getHeight() / 2);
            int index = n2++;
            module2.renderArrayListScaled(() -> {
                double d2 = 2000 / this.minecraft.getRightClickDelayTimer();
                if (!this.timer.hasElapsed(50L) || this.minecraft.currentScreen instanceof GuiChat || module2.getArrayListY() == 0.0) {
                    module2.setArrayListY(dArray[0]);
                } else if (module2.getArrayListY() > dArray[0]) {
                    module2.setArrayListY(MathHelper.clamp_double(module2.getArrayListY() - 0.0625 * d2, dArray[0], 999.0));
                } else if (module2.getArrayListY() < dArray[0]) {
                    module2.setArrayListY(MathHelper.clamp_double(module2.getArrayListY() + 0.0625 * d2, 0.0, dArray[0]));
                }
                String arrayListText = module2.getArrayListText();
                int n3 = this.getStringWidth(arrayListText);
                double d3 = d;
                double arrayListY = module2.getArrayListY();
                d3 -= this.moduleListAligment.checkText2("Right") ? (double)n3 : 0.0;
                double d5 = (Double)this.moduleListPadding.getValue() * 0.5;
                int n = Colors.getHudColor((long)nArray[0]);
                double d6 = (Double)this.moduleListWidthOffset.getValue();
                double d7 = bl ? 1.0 + d6 : 0.0;
                double d8 = bl2 ? 1.0 + d6 : 0.0;
                double d9 = d3;
                module2.runnable4 = () -> RenderUtils.drawRect(d9 - 2.0 - d6, arrayListY - d5, d9 + (double)n3 + 2.0 + d7 + d8, arrayListY + (double)fontHeight + d5, n);
                if (!this.moduleListBackground.checkText2("None")) {
                    int n5 = Colors.withAlpha(this.moduleListBackgroundColor.checkText2("Black") ? Colors.BLACK.getColor() : n, (Integer)this.moduleListBackgroundAlpha.getValue());
                    RenderUtils.drawRect(d3 - 2.0 - d6, arrayListY - d5, d3 + (double)n3 + 2.0 + d7 + d8, arrayListY + (double)fontHeight + d5, n5);
                    String string2 = (String)this.moduleListBackground.getValue();
                    String string = (String)this.moduleListBarAligment.getValue();
                    boolean bl3 = string2.equals("Outlined");
                    boolean bl4 = bl3 || string2.equals("Bar") && (string.equals("Vertical") || string.equals("Both"));
                    boolean bl5 = bl3 || string2.equals("Bar") && (string.equals("Horizontal") || string.equals("Both"));
                    boolean bl6 = this.moduleListSorting.checkText2("Up");
                    boolean bl7 = string2.equals("Stripe");
                    if (bl7) {
                        RenderUtils.drawRect(d9 + (double)n3 + 2.0 + d7, arrayListY - d5 + 1.0, d9 + (double)n3 + 3.5 + d7, arrayListY + (double)fontHeight + d5 - 1.0, n);
                    }
                    if (bl5 && index == 0) {
                        if (bl6) {
                            RenderUtils.drawRect(d3 - (double)((bl3 || bl2) && bl4 ? 3 : 2) - d6, arrayListY - d5 - 1.0, d3 + (double)n3 + (double)((bl3 || bl) && bl4 ? 3 : 2) + d7 + d8, arrayListY - d5, n);
                        } else {
                            RenderUtils.drawRect(d3 - (double)((bl3 || bl2) && bl4 ? 3 : 2) - d6, arrayListY + (double)fontHeight + d5, d3 + (double)n3 + (double)((bl3 || bl) && bl4 ? 3 : 2) + d7 + d8, arrayListY + (double)fontHeight + d5 + 1.0, n);
                        }
                    }
                    if (bl4) {
                        if (bl) {
                            RenderUtils.drawRect(d3 + (double)n3 + 2.0 + d7, arrayListY - d5, d3 + (double)n3 + 3.0 + d7, arrayListY + (double)fontHeight + d5, n);
                        } else {
                            RenderUtils.drawRect(d3 - 3.0 - d6, arrayListY - d5, d3 - 2.0 - d6, arrayListY + (double)fontHeight + d5, n);
                        }
                    }
                    if (bl3) {
                        if (bl) {
                            RenderUtils.drawRect(d3 - 3.0 - d6, arrayListY - d5, d3 - 2.0 - d6, arrayListY + (double)fontHeight + d5, n);
                        } else {
                            RenderUtils.drawRect(d3 + (double)n3 + 2.0 + d8, arrayListY - d5, d3 + (double)n3 + 3.0 + d8, arrayListY + (double)fontHeight + d5, n);
                        }
                        if (bl) {
                            if (bl6) {
                                if (index < list.size() - 1) {
                                    RenderUtils.drawRect(d3 - 3.0 - d6, arrayListY + (double)fontHeight + d5, d3 + (double)n3 - (double)this.getStringWidth(((Module)list.get(index + 1)).getArrayListText()) - 3.0 - d6, arrayListY + (double)fontHeight + d5 + 1.0, n);
                                } else {
                                    RenderUtils.drawRect(d3 - 3.0 - d6, arrayListY + (double)fontHeight + d5, d3 + (double)n3 + 3.0 + d7, arrayListY + (double)fontHeight + d5 + 1.0, n);
                                }
                            } else if (index < list.size() - 1) {
                                RenderUtils.drawRect(d3 - 3.0 - d6, arrayListY - d5 - 1.0, d3 + (double)n3 - (double)this.getStringWidth(((Module)list.get(index + 1)).getArrayListText()) - 3.0 - d6, arrayListY - d5, n);
                            } else {
                                RenderUtils.drawRect(d3 - 3.0 - d6, arrayListY - d5 - 1.0, d3 + (double)n3 + 3.0 + d7, arrayListY - d5, n);
                            }
                        } else if (bl6) {
                            if (index < list.size() - 1) {
                                RenderUtils.drawRect(d3 + (double)this.getStringWidth(((Module)list.get(index + 1)).getArrayListText()) + 3.0 + d8, arrayListY + (double)fontHeight + d5, d3 + (double)n3 + 3.0 + d8, arrayListY + (double)fontHeight + d5 + 1.0, n);
                            } else {
                                RenderUtils.drawRect(d3 - 3.0 - d6, arrayListY + (double)fontHeight + d5, d3 + (double)n3 + 3.0 + d8, arrayListY + (double)fontHeight + d5 + 1.0, n);
                            }
                        } else if (index < list.size() - 1) {
                            RenderUtils.drawRect(d3 + (double)this.getStringWidth(((Module)list.get(index + 1)).getArrayListText()) + 3.0 + d8, arrayListY - d5 - 1.0, d3 + (double)n3 + 3.0 + d8, arrayListY - d5, n);
                        } else {
                            RenderUtils.drawRect(d3 - 3.0 - d6, arrayListY - d5 - 1.0, d3 + (double)n3 + 3.0 + d8, arrayListY - d5, n);
                        }
                    }
                }
                module2.runnable6 = () -> {
                    if (this.font.checkText2("Vanilla")) {
                        this.drawString(arrayListText, d9 + 0.5, arrayListY + (Double)this.moduleListNameHeight.getValue(), n, false);
                    } else {
                        this.drawString(arrayListText, d9, arrayListY + (Double)this.moduleListNameHeight.getValue(), n, false);
                    }
                };
                if (this.font.checkText2("Vanilla")) {
                    this.drawStringWithShadow(arrayListText, d9 + 0.5, arrayListY + (Double)this.moduleListNameHeight.getValue(), n);
                } else {
                    this.drawStringWithShadow(arrayListText, d9, arrayListY + (Double)this.moduleListNameHeight.getValue(), n);
                }
                if (this.moduleListSorting.checkText2("Down")) {
                    dArray[0] = dArray[0] - ((double)fontHeight + (Double)this.moduleListPadding.getValue());
                } else if (this.moduleListSorting.checkText2("Up")) {
                    dArray[0] = dArray[0] + ((double)fontHeight + (Double)this.moduleListPadding.getValue());
                }
                nArray[0] = nArray[0] - 180;
            });
        }
        if (this.moduleListShaders.contains("Glow")) {
            GlowShaderHolder.get(GlowShaderHolder.INSTANCE).handleNumber((Integer)this.moduleListGlowRadius.getValue(), (Integer)this.moduleListGlowAlpha.getValue(), true, () -> {
                if (this.moduleListGlowMode.checkText2("Font")) {
                    list.forEach(module -> module.renderArrayListScaled(() -> module.runnable6.run()));
                } else {
                    list.forEach(module -> module.renderArrayListScaled(() -> module.runnable4.run()));
                }
            }, this.moduleListGlowMode.checkText2("Background") && this.moduleListGlowType.checkText2("Shadow") ? Color.BLACK : null);
        }
    }

    public void handleCustomFontRenderer(CustomFontRenderer hasNumber3, String string, double d, double d2, int n) {
        if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            hasNumber3.drawOutlinedString((CharSequence)string, d, d2, n, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            hasNumber3.drawString((CharSequence)string, d, d2, n, true);
        }
    }

    public void drawRainbowString(int n, String string, double d, double d2, boolean bl) {
        int n2 = 0;
        for (char c : string.toCharArray()) {
            this.drawString(n, String.valueOf(c), d, d2, Colors.getHudColor((long)n2), bl);
            d += this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : this.computeCustomFontRenderer(n).getCharWidth(c);
            n2 -= 120;
        }
    }

    private double[] computeModuleListBounds(int n, int n2) {
        double d;
        double d2;
        double d3;
        double d4;
        List<Module> list = this.arrayListModules.stream().filter(module -> module.getScaleAnimation2().getScale() > 0.0).collect(Collectors.toList());
        int n3 = this.getStringWidth(((Module)list.get(0)).getArrayListText());
        double d5 = (double)n2 - (Double)this.moduleListPadding.getValue() / 2.0;
        double fontHeight = this.getFontHeight();
        double d7 = (double)list.size() * (fontHeight + (Double)this.moduleListPadding.getValue());
        boolean bl = this.moduleListAligment.checkText2("Right");
        boolean bl2 = this.moduleListSorting.checkText2("Up");
        if (bl) {
            d4 = n - n3 - 4;
            if (bl2) {
                d3 = d5 - 2.5;
                d2 = (double)n + 4.5;
                d = d5 + d7 + 1.5;
            } else {
                d3 = d5 - d7 + fontHeight + (Double)this.moduleListPadding.getValue() - 2.5;
                d2 = (double)n + 4.5;
                d = d5 + fontHeight + (Double)this.moduleListPadding.getValue() + 1.5;
            }
        } else {
            d4 = n - 4;
            if (bl2) {
                d3 = d5 - 2.5;
                d2 = (double)(n + n3) + 4.5;
                d = d5 + d7 + 1.5;
            } else {
                d3 = d5 - d7 + fontHeight + (Double)this.moduleListPadding.getValue() - 2.5;
                d2 = (double)(n + n3) + 4.5;
                d = d5 + fontHeight + (Double)this.moduleListPadding.getValue() + 1.5;
            }
        }
        return new double[]{d4, d3, d2, d};
    }

    public StringValue getNotificationStyle() {
        return this.notificationStyle;
    }

    public double getRoundness() {
        return (Double)this.chatRoundness.getValue();
    }

    private void drawRainbowStringContinued(int n, String string, double d, double d2) {
        for (char c : string.toCharArray()) {
            this.drawString(n, String.valueOf(c), d, d2, Colors.getHudColor((long)this.rainbowOffset), true);
            d += this.getCharWidth(n, c);
            this.rainbowOffset -= 120;
        }
    }

    public CustomFontRenderer computeCustomFontRenderer(String string, int n) {
        return this.computeFontFamily(string).ofSize(n);
    }

    private void setRender2DEvent9(Render2DEvent marker19Impl22) {
        ScaledResolution scaledResolution = marker19Impl22.getScaledResolution();
        ClickGUI cfr_ignored_0 = (ClickGUI)Modules.CLICKGUI.getModule();
        scaledResolution.getNumber();
        int n = scaledResolution.getNumber2();
        ArrayList<String> arrayList = new ArrayList<String>();
        if (this.informationElements.contains("Coordinates")) {
            Entity renderViewEntity = this.minecraft.getRenderViewEntity();
            arrayList.add(String.format("XYZ: %.0f %.0f %.0f", renderViewEntity.posX, renderViewEntity.posY, renderViewEntity.posZ));
        }
        if (this.informationElements.contains("Ping")) {
            arrayList.add("Ping: " + this.novoline.getChatCommandListener().getNumber());
        }
        if (this.informationElements.contains("BPS")) {
            double d = this.bpsOverride == 0.0 ? this.minecraft.thePlayer.getHorizontalMovement() : this.bpsOverride;
            String string = String.format("BPS: %.2f", d * 20.0 * (double)this.minecraft.timer.timerSpeed);
            arrayList.add(string.replace(",", "."));
        }
        if (this.informationElements.contains("FPS")) {
            arrayList.add("FPS: " + this.minecraft.getRightClickDelayTimer());
        }
        double d = (Double)this.informationPadding.getValue() - 1.0;
        double d2 = n;
        double d3 = this.font.checkText2("Vanilla") ? 2.0 : 1.0;
        for (String string : arrayList) {
            String[] stringArray = string.split(":");
            String string2 = stringArray[0];
            String string3 = stringArray[1];
            this.drawRainbowString(string2 + ":", d3, (d2 -= (double)this.getFontHeight() + d) + d / 2.0);
            this.drawStringWithShadow(string3, d3 + 3.0 + (double)this.getStringWidth(string2), d2 + d / 2.0, Colors.WHITE.getColor());
        }
    }

    public StringValue getClientFont() {
        return this.clientFont;
    }

    public void drawStringWithShadow(String string, double d, double d2, int n) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.drawString(string, (float)d, (float)d2, n, true);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.getCustomFontRenderer().drawOutlinedString((CharSequence)string, d, d2, n, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            this.getCustomFontRenderer().drawString((CharSequence)string, d, d2, n, true);
        }
    }

    public void drawString(int n, String string, String string2, double d, double d2, int n2, boolean bl) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.drawString(string2, (float)d, (float)d2, n2, bl);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.computeCustomFontRenderer(string, n).drawOutlinedString((CharSequence)string2, d, d2, n2, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            this.computeCustomFontRenderer(string, n).drawString((CharSequence)string2, d, d2, n2, bl);
        }
    }

    public ColorValue getColor() {
        return this.color;
    }

    public void handleCustomFontRenderer(CustomFontRenderer hasNumber3, String string, double d, double d2, boolean bl) {
        int n = 0;
        for (char c : string.toCharArray()) {
            this.handleCustomFontRenderer(hasNumber3, String.valueOf(c), d, d2, Colors.getHudColor((long)n), bl);
            d += this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : hasNumber3.getCharWidth(c);
            n -= 120;
        }
    }

    public static Minecraft minecraftOf2(HUD hUD) {
        return hUD.minecraft;
    }

    @EventTarget
    public void onGuiScreen(GuiScreenEvent guiScreenHolder) {
        if (guiScreenHolder.getGuiScreen() instanceof GuiChat) {
            double d;
            int n;
            double d2;
            int n2;
            int n3 = GuiScaleUtil.scaleXInt(guiScreenHolder.getNumber2());
            int n4 = GuiScaleUtil.scaleYInt(guiScreenHolder.getNumber3());
            if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("TPS")) {
                boolean bl;
                int n5;
                if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                    n5 = (Integer)this.tpsXPosition.getValue();
                    n2 = (Integer)this.tpsYPosition.getValue();
                    boolean bl2 = bl = n3 > n5 && n3 <= n5 + 42 && n4 > n2 && n4 <= n2 + 47;
                    if (bl && guiScreenHolder.getNumber() == 0) {
                        this.tpsDragOffsetX = n5 - n3;
                        this.tpsDragOffsetY = n2 - n4;
                        this.draggingTps = true;
                    }
                } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                    if (this.draggingTps) {
                        this.tpsXPosition.setValue(MathHelper.clamp_int(this.tpsDragOffsetX + n3, (Integer)this.tpsXPosition.getMin(), (Integer)this.tpsXPosition.getMax()));
                        this.tpsYPosition.setValue(MathHelper.clamp_int(this.tpsDragOffsetY + n4, (Integer)this.tpsYPosition.getMin(), (Integer)this.tpsYPosition.getMax()));
                    }
                    n5 = (Integer)this.tpsXPosition.getValue();
                    n2 = (Integer)this.tpsYPosition.getValue();
                    boolean bl3 = bl = n3 > n5 && n3 <= n5 + 42 && n4 > n2 && n4 <= n2 + 47;
                    if (bl) {
                        d2 = GuiScaleUtil.getInverseScale(true);
                        RenderUtils.drawBorderedRect((float)n5, (float)n2, (float)(n5 + 42), (float)(n2 + 47), 2.5f, Colors.WHITE.getColor(), Colors.withAlpha(Colors.BLACK.getColor(), 100));
                        GuiScaleUtil.undoScale(d2);
                    }
                }
            }
            if (this.shouldDrawName() && this.nameType.checkText2("Watermark")) {
                double d3 = (Double)this.watermarkPosX.getValue();
                double d4 = (Double)this.watermarkPosY.getValue();
                int n6 = n = (double)n3 > d3 && (double)n3 < d3 + this.watermarkWidth && (double)n4 > d4 && (double)n4 < d4 + this.watermarkHeight ? 1 : 0;
                if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                    if (guiScreenHolder.getNumber() == 0 && n != 0) {
                        this.watermarkDragOffsetX = d3 - (double)n3;
                        this.watermarkDragOffsetY = d4 - (double)n4;
                        this.draggingWatermark = true;
                    }
                } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                    if (this.draggingWatermark) {
                        this.watermarkPosX.setValue(MathHelper.clamp_double(this.watermarkDragOffsetX + (double)n3, (Double)this.watermarkPosX.getMin(), (Double)this.watermarkPosX.getMax()));
                        this.watermarkPosY.setValue(MathHelper.clamp_double(this.watermarkDragOffsetY + (double)n4, (Double)this.watermarkPosY.getMin(), (Double)this.watermarkPosY.getMax()));
                    }
                    if (n != 0) {
                        d = GuiScaleUtil.getInverseScale(true);
                        double d5 = this.watermarkHeight * 0.5 * (0.08333333333333333 * (double)((Integer)this.watermarkRoundess.getValue()).intValue());
                        RenderUtils.drawRoundedRectWithOutline(d3, d4, this.watermarkWidth, this.watermarkHeight, d5, this.watermarkBackgroundType.checkText2("Outlined") ? Math.max(2.5f, ((Float)this.watermarkOutlineWidth.getValue()).floatValue()) : 2.5f, Colors.rgba(0, 0, 0, 150), Colors.WHITE.getColor());
                        GuiScaleUtil.undoScale(d);
                    }
                }
            }
            if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("RAM")) {
                if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                    boolean bl;
                    int n7 = (Integer)this.ramXPosition.getValue();
                    n2 = (Integer)this.ramYPosition.getValue();
                    boolean bl4 = bl = n3 > n7 && n3 <= n7 + 42 && n4 > n2 && n4 <= n2 + 47;
                    if (bl && guiScreenHolder.getNumber() == 0) {
                        this.ramDragOffsetX = n7 - n3;
                        this.ramDragOffsetY = n2 - n4;
                        this.draggingRam = true;
                    }
                } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                    boolean bl;
                    if (this.draggingRam) {
                        this.ramXPosition.setValue(MathHelper.clamp_int(this.ramDragOffsetX + n3, (Integer)this.ramXPosition.getMin(), (Integer)this.ramXPosition.getMax()));
                        this.ramYPosition.setValue(MathHelper.clamp_int(this.ramDragOffsetY + n4, (Integer)this.ramYPosition.getMin(), (Integer)this.ramYPosition.getMax()));
                    }
                    int n8 = (Integer)this.ramXPosition.getValue();
                    n2 = (Integer)this.ramYPosition.getValue();
                    boolean bl5 = bl = n3 > n8 && n3 <= n8 + 42 && n4 > n2 && n4 <= n2 + 47;
                    if (bl) {
                        d2 = GuiScaleUtil.getInverseScale(true);
                        RenderUtils.drawBorderedRect((float)n8, (float)n2, (float)(n8 + 42), (float)(n2 + 47), 2.5f, Colors.WHITE.getColor(), Colors.withAlpha(Colors.BLACK.getColor(), 100));
                        GuiScaleUtil.undoScale(d2);
                    }
                }
            }
            if (this.shouldDrawModuleList()) {
                int n9 = (Integer)this.moduleListXPosition.getValue();
                n2 = (Integer)this.moduleListYPosition.getValue();
                if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                    if (this.isOverModuleList(n9, n2, n3, n4) && guiScreenHolder.getNumber() == 0) {
                        this.moduleListDragOffsetX = n9 - n3;
                        this.moduleListDragOffsetY = n2 - n4;
                        this.draggingModuleList = true;
                    }
                } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                    if (this.draggingModuleList) {
                        this.moduleListXPosition.setValue(MathHelper.clamp_int(this.moduleListDragOffsetX + n3, (Integer)this.moduleListXPosition.getMin(), (Integer)this.moduleListXPosition.getMax()));
                        this.moduleListYPosition.setValue(MathHelper.clamp_int(this.moduleListDragOffsetY + n4, (Integer)this.moduleListYPosition.getMin(), (Integer)this.moduleListYPosition.getMax()));
                    }
                    if (this.isOverModuleList(n9, n2, n3, n4)) {
                        double d6 = this.computeModuleListBounds(n9, n2)[0];
                        double d7 = this.computeModuleListBounds(n9, n2)[1];
                        double d8 = this.computeModuleListBounds(n9, n2)[2];
                        double d9 = this.computeModuleListBounds(n9, n2)[3];
                        double d10 = GuiScaleUtil.getInverseScale(true);
                        RenderUtils.drawBorderedRect(d6, d7, d8, d9, 2.5f, Colors.WHITE.getColor(), Colors.withAlpha(Colors.BLACK.getColor(), 100));
                        GuiScaleUtil.undoScale(d10);
                    }
                }
            }
            if (this.shouldDrawKeybinds()) {
                int n10 = (Integer)this.keybindsPosX.getValue();
                n2 = (Integer)this.keybindsPosY.getValue();
                if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                    if (n3 > n10 - 3 && (double)n3 <= this.keybindsRight + 1.0 && (double)n4 > (double)n2 - 21.5 && (double)n4 <= this.keybindsBottom - 0.5 && guiScreenHolder.getNumber() == 0) {
                        this.keybindsDragOffsetX = n10 - n3;
                        this.keybindsDragOffsetY = n2 - n4;
                        this.draggingKeybinds = true;
                    }
                } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                    if (this.draggingKeybinds) {
                        this.keybindsPosX.setValue(MathHelper.clamp_int(this.keybindsDragOffsetX + n3, (Integer)this.keybindsPosX.getMin(), (Integer)this.keybindsPosX.getMax()));
                        this.keybindsPosY.setValue(MathHelper.clamp_int(this.keybindsDragOffsetY + n4, (Integer)this.keybindsPosY.getMin(), (Integer)this.keybindsPosY.getMax()));
                    }
                    if (n3 > n10 - 3 && (double)n3 <= this.keybindsRight + 1.0 && (double)n4 > (double)n2 - 21.5 && (double)n4 <= this.keybindsBottom - 0.5) {
                        double d11 = GuiScaleUtil.getInverseScale(true);
                        RenderUtils.drawBorderedRect((double)(n10 - 3), (double)n2 - 21.5, this.keybindsRight + 1.0, this.keybindsBottom - 0.5, 2.5f, Colors.WHITE.getColor(), Colors.withAlpha(Colors.BLACK.getColor(), 100));
                        GuiScaleUtil.undoScale(d11);
                    }
                }
            }
            if (this.shouldDrawKeyStrokes()) {
                int n11 = (Integer)this.keyStrokesPosX.getValue();
                n2 = (Integer)this.keyStrokesPosY.getValue();
                if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                    if (n3 > n11 - 6 && n3 <= n11 + 84 && n4 > n2 - 6 && n4 <= n2 + 84 && guiScreenHolder.getNumber() == 0) {
                        this.keyStrokesDragOffsetX = n11 - n3;
                        this.keyStrokesDragOffsetY = n2 - n4;
                        this.draggingKeyStrokes = true;
                    }
                } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                    if (this.draggingKeyStrokes) {
                        this.keyStrokesPosX.setValue(MathHelper.clamp_int(this.keyStrokesDragOffsetX + n3, (Integer)this.keyStrokesPosX.getMin(), (Integer)this.keyStrokesPosX.getMax()));
                        this.keyStrokesPosY.setValue(MathHelper.clamp_int(this.keyStrokesDragOffsetY + n4, (Integer)this.keyStrokesPosY.getMin(), (Integer)this.keyStrokesPosY.getMax()));
                        this.createKeyStrokes();
                    }
                    if (n3 > n11 - 6 && n3 <= n11 + 84 && n4 > n2 - 6 && n4 <= n2 + 84) {
                        double d12 = GuiScaleUtil.getInverseScale(true);
                        RenderUtils.drawBorderedRect((float)(n11 - 6), (float)(n2 - 6), (float)(n11 + 84), (float)(n2 + 84), 2.5f, Colors.WHITE.getColor(), Colors.withAlpha(Colors.BLACK.getColor(), 100));
                        GuiScaleUtil.undoScale(d12);
                    }
                }
            }
            if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("Potions")) {
                for (PotionEffect potionEffect : this.getDisplayedPotions()) {
                    boolean bl = (double)n3 > potionEffect.doubleValue4 && (double)n3 <= potionEffect.doubleValue && (double)n4 > potionEffect.doubleValue3 && (double)n4 <= potionEffect.doubleValue2;
                    int n12 = (Integer)this.potionsXPosition.getValue();
                    n = (Integer)this.potionsYPosition.getValue();
                    if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                        if (!bl) continue;
                        this.potionsDragOffsetX = n12 - n3;
                        this.potionsDragOffsetY = n - n4;
                        this.draggingPotions = true;
                        continue;
                    }
                    if (guiScreenHolder.getAction() != GuiScreenAction.RENDER) continue;
                    if (this.draggingPotions) {
                        this.potionsXPosition.setValue(MathHelper.clamp_int(this.potionsDragOffsetX + n3, (Integer)this.potionsXPosition.getMin(), (Integer)this.potionsXPosition.getMax()));
                        this.potionsYPosition.setValue(MathHelper.clamp_int(this.potionsDragOffsetY + n4, (Integer)this.potionsYPosition.getMin(), (Integer)this.potionsYPosition.getMax()));
                    }
                    if (!bl) continue;
                    d = GuiScaleUtil.getInverseScale(true);
                    RenderUtils.drawRoundedRectWithOutline(potionEffect.doubleValue4, potionEffect.doubleValue3, potionEffect.doubleValue - potionEffect.doubleValue4, potionEffect.doubleValue2 - potionEffect.doubleValue3, (Double)this.potionRoundness.getValue() / 2.0, 2.5f, Colors.rgba(0, 0, 0, 100), Colors.WHITE.getColor());
                    GuiScaleUtil.undoScale(d);
                }
            }
            if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("Armor") && this.getArmorItems().stream().anyMatch(Objects::nonNull)) {
                boolean bl = (double)n3 > this.armorBoxLeft && (double)n3 <= this.armorBoxRight && (double)n4 > this.armorBoxTop && (double)n4 <= this.armorBoxBottom;
                n2 = (Integer)this.armorXPosition.getValue();
                int n13 = (Integer)this.armorYPosition.getValue();
                if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                    if (bl) {
                        this.armorDragOffsetX = n2 - n3;
                        this.armorDragOffsetY = n13 - n4;
                        this.draggingArmor = true;
                    }
                } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                    if (this.draggingArmor) {
                        this.armorXPosition.setValue(MathHelper.clamp_int(this.armorDragOffsetX + n3, (Integer)this.armorXPosition.getMin(), (Integer)this.armorXPosition.getMax()));
                        this.armorYPosition.setValue(MathHelper.clamp_int(this.armorDragOffsetY + n4, (Integer)this.armorYPosition.getMin(), (Integer)this.armorYPosition.getMax()));
                    }
                    if (bl) {
                        d2 = GuiScaleUtil.getInverseScale(true);
                        RenderUtils.drawRoundedRectWithOutline(this.armorBoxLeft, this.armorBoxTop, this.armorBoxRight - this.armorBoxLeft, this.armorBoxBottom - this.armorBoxTop, (Double)this.armorBackgroundRoundness.getValue() / 2.0, 2.5f, Colors.rgba(0, 0, 0, 100), Colors.WHITE.getColor());
                        GuiScaleUtil.undoScale(d2);
                    }
                }
            }
            if (guiScreenHolder.getAction().equals((Object)GuiScreenAction.RELEASE) && guiScreenHolder.getNumber() == 0) {
                this.draggingModuleList = false;
                this.draggingKeyStrokes = false;
                this.draggingWatermark = false;
                this.draggingKeybinds = false;
                this.draggingTps = false;
                this.draggingRam = false;
                this.draggingPotions = false;
                this.draggingArmor = false;
            }
        }
    }

    public void handleCustomFontRenderer(CustomFontRenderer hasNumber3, String string, double d, double d2, boolean bl, int n) {
        int n2 = 0;
        for (char c : string.toCharArray()) {
            this.handleCustomFontRenderer(hasNumber3, String.valueOf(c), d, d2, Colors.getHudColor((long)n2), bl);
            d += this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : hasNumber3.getCharWidth(c);
            n2 -= n;
        }
    }

    public int getFontHeight() {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.getHeight() : this.getCustomFontRenderer().getHeight();
    }

    private boolean shouldDrawKeybinds() {
        return (Boolean)this.hudKeybinds.getValue() != false && this.isShownWithF3((Boolean)this.keybindsHideOnDebug.getValue());
    }

    public int getChatSmoothness() {
        return (Integer)this.chatSmoothness.getValue();
    }

    private List<ItemStack> getArmorItems() {
        ItemStack[] itemStackArray = this.minecraft.thePlayer.inventory.armorInventory;
        boolean bl = true;
        return this.minecraft.currentScreen instanceof GuiChat ? this.previewItems : Lists.newArrayList(this.minecraft.thePlayer.getHeldItem(), itemStackArray[0], itemStackArray[1], itemStackArray[2], itemStackArray[3]);
    }

    private String getStateText(Module module) {
        return module.isEnabled() ? "[ON]" : "[OFF]";
    }

    public static IntegerValue keyStrokesAlphaOf(HUD hUD) {
        return hUD.keyStrokesAlpha;
    }

    public StringValue getNotificationFont() {
        return this.notificationFont;
    }

    private void setRender2DEvent12(Render2DEvent marker19Impl22) {
        CustomFontRenderer hasNumber3 = SfBoldFont.FAMILY.ofSize(17);
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        double serverTps = clickGUI.getServerTps();
        int n = (Integer)this.tpsXPosition.getValue();
        int n2 = (Integer)this.tpsYPosition.getValue();
        double d2 = 42.0;
        double d = 47.0;
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)n, (double)n2, d2, d, ((Integer)this.tprRamSmoothness.getValue()).intValue(), new Color(0, 0, 0, (Integer)this.tpsRamAlpha.getValue()), true);
        RenderUtils.drawArc((double)n + d2 / 2.0 + 0.25, (double)(n2 + 18), 0.0, 360.0, 13.25, 4.5f, Colors.rgba(0, 0, 0, 50));
        GlowShaderHolder.get(GlowShaderHolder.INSTANCE).handleNumber(8, 280, true, () -> RenderUtils.drawRainbowArc((double)n + d2 / 2.0 + 0.25, (double)(n2 + 18), 0.0, 18.0 * serverTps, 13.25, 4.5f, 22L), null);
        RenderUtils.drawRainbowArc((double)n + d2 / 2.0 + 0.25, (double)(n2 + 18), 0.0, 18.0 * serverTps, 13.25, 4.5f, 22L);
        hasNumber3.drawCenteredString((CharSequence)"TPS", (double)n + d2 / 2.0, (double)(n2 + 16), 0xFFFFFF, true);
        String string = MathHelper.calculateAmount3(5.0 * serverTps, 1) + "%";
        hasNumber3.drawCenteredString((CharSequence)string, (double)n + d2 / 2.0, (double)n2 + 37.5, 0xFFFFFF, true);
    }

    public ColorValue getFadeEndColor() {
        return this.fadeEndColor;
    }

    private void setRender2DEvent3(Render2DEvent marker19Impl22) {
        int n = (Integer)this.nameFontSize.getValue();
        if (this.nameType.checkText2("Watermark")) {
            String string = this.watermarkStyle.checkText2("Basic") ? (String)this.nameClientName.getValue() : ((String)this.nameClientName.getValue()).toUpperCase();
            String string2 = "";
            if (this.watermarkAddons.contains("Version")) {
                string2 = string2 + (Object)((Object)EnumChatFormatting.DARK_GRAY) + " | " + (Object)((Object)EnumChatFormatting.RESET) + this.novoline.getVersion();
            }
            if (this.watermarkAddons.contains("Username")) {
                string2 = string2 + (Object)((Object)EnumChatFormatting.DARK_GRAY) + " | " + (Object)((Object)EnumChatFormatting.RESET) + UserInfo.username;
            }
            if (this.watermarkAddons.contains("Ping")) {
                string2 = string2 + (Object)((Object)EnumChatFormatting.DARK_GRAY) + " | " + (Object)((Object)EnumChatFormatting.RESET) + this.novoline.getChatCommandListener().getNumber() + " Ping";
            }
            if (this.watermarkAddons.contains("FPS")) {
                string2 = string2 + (Object)((Object)EnumChatFormatting.DARK_GRAY) + " | " + (Object)((Object)EnumChatFormatting.RESET) + this.minecraft.getRightClickDelayTimer() + " FPS";
            }
            if (this.watermarkAddons.contains("Time")) {
                string2 = string2 + (Object)((Object)EnumChatFormatting.DARK_GRAY) + " | " + (Object)((Object)EnumChatFormatting.RESET) + this.getFormattedTime();
            }
            if (this.watermarkAddons.contains("Server")) {
                string2 = string2 + (Object)((Object)EnumChatFormatting.DARK_GRAY) + " | " + (Object)((Object)EnumChatFormatting.RESET) + (ServerUtils.isOnHypixel() ? "mc.hypixel.net" : (this.minecraft.isSingleplayer() ? "singleplayer" : this.minecraft.getCurrentServerData().serverIP.toLowerCase()));
            }
            double d = (Double)this.watermarkPosX.getValue();
            double d2 = (Double)this.watermarkPosY.getValue();
            if (this.watermarkStyle.checkText2("Basic")) {
                double d3 = 4.0 + (!this.watermarkBackgroundType.checkText2("Bar") ? 0.08333333333333333 * (double)((Integer)this.watermarkRoundess.getValue()).intValue() : 0.0);
                this.watermarkWidth = (double)this.getStringWidth(n, string + string2) + d3 * 2.0;
                this.watermarkHeight = (double)this.getFontHeight(n) + d3 * 2.0;
                double d4 = this.watermarkHeight * 0.5 * (0.08333333333333333 * (double)((Integer)this.watermarkRoundess.getValue()).intValue());
                int n2 = Colors.rgba(0, 0, 0, (Integer)this.watermarkAlpha.getValue());
                if (this.watermarkBackgroundType.checkText2("Bar")) {
                    RenderUtils.drawAccentPanel(d, d2, this.watermarkWidth, this.watermarkHeight, n2, 6, this.watermarkShaders.contains("Glow") ? GlowShaderHolder.get(GlowShaderHolder.INSTANCE) : null, (Integer)this.nameGlowRadius.getValue(), (Integer)this.nameGlowAlpha.getValue());
                } else if (this.watermarkBackgroundType.checkText2("Basic")) {
                    RenderUtils.drawRoundedRect(d, d2, this.watermarkWidth, this.watermarkHeight, d4, n2);
                } else if (this.watermarkBackgroundType.checkText2("Outlined")) {
                    RenderUtils.drawRoundedPanelWithShadow(d, d2, this.watermarkWidth, this.watermarkHeight, d4, ((Float)this.watermarkOutlineWidth.getValue()).floatValue(), n2, 6, this.watermarkShaders.contains("Glow") ? GlowShaderHolder.get(GlowShaderHolder.INSTANCE) : null, (Integer)this.nameGlowRadius.getValue(), (Integer)this.nameGlowAlpha.getValue());
                }
                double d5 = d;
                double d6 = d2;
                this.watermarkBackgroundDrawer = () -> RenderUtils.drawRoundedRect(d5, d6, this.watermarkWidth, this.watermarkHeight, d4, Colors.BLACK.getColor());
                this.drawStringWithShadow(n, string + string2, d += d3, d2 += d3 + 0.5, 0xFFFFFF);
            } else if (this.watermarkStyle.checkText2("Neverlose")) {
                String string3 = "Bold";
                String string4 = "Medium";
                CustomFontRenderer hasNumber3 = this.computeCustomFontRenderer(string3, n);
                CustomFontRenderer hasNumber32 = this.computeCustomFontRenderer(string4, n - 4);
                Color color = new Color(0, 0, 0, (Integer)this.watermarkAlpha.getValue());
                double d7 = 3.0 + 0.08333333333333333 * (double)((Integer)this.watermarkRoundess.getValue()).intValue();
                this.watermarkWidth = (double)(this.getStringWidth(string3, n, string) + this.getStringWidth(string4, n - 4, string2)) + d7 * 2.0;
                this.watermarkHeight = (double)this.getFontHeight(n) + d7 * 2.0;
                double d8 = this.watermarkHeight * (0.08333333333333333 * (double)((Integer)this.watermarkRoundess.getValue()).intValue());
                MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2, this.watermarkWidth, this.watermarkHeight, d8, (double)((Integer)this.watermarkSmoothness.getValue()).intValue(), color, true);
                int n3 = Colors.rgba(225, 225, 225, 255);
                int n4 = Colors.rgba(210, 210, 210, 255);
                this.handleCustomFontRenderer(hasNumber32, string2, (d += d7) + (double)this.getStringWidth(string3, n, string), (d2 += d7 + 0.5) + (double)(this.getFontHeight(n) / 2) - (double)(this.getFontHeight(n - 4) / 2), n3, true);
                double d9 = d;
                double d10 = d2;
                this.watermarkTextDrawer = () -> this.handleCustomFontRenderer(hasNumber3, string, d9, d10, this.watermarkNameEffect.checkText2("None"));
                if (this.watermarkNameEffect.checkText2("Glow")) {
                    int n5 = (int)(1.5686274509803921 * (double)((Integer)this.nameGlowAlpha.getValue()).intValue());
                    GlowShaderHolder.get(GlowShaderHolder.INSTANCE).handleNumber((Integer)this.nameGlowRadius.getValue(), n5, true, this.watermarkTextDrawer, null);
                }
                if (this.watermarkNameEffect.checkText2("Glitch")) {
                    this.glitchShader.setRunnable(() -> this.handleCustomFontRenderer(hasNumber3, string, d9, d10, n4, false));
                } else if (this.watermarkNameColor.checkText2("White")) {
                    this.handleCustomFontRenderer(hasNumber3, string, d, d2, n4, this.watermarkNameEffect.checkText2("None"));
                } else {
                    this.watermarkTextDrawer.run();
                }
            }
        } else if (this.nameType.checkText2("Old")) {
            String string = (String)this.nameClientName.getValue();
            String string5 = (Boolean)this.showTime.getValue() != false ? (Object)((Object)EnumChatFormatting.GRAY) + "[" + (Object)((Object)EnumChatFormatting.RESET) + this.getFormattedTime() + (Object)((Object)EnumChatFormatting.GRAY) + "]" : "";
            String string6 = (Boolean)this.showVersion.getValue() != false ? this.novoline.getVersion() : "";
            double d = 3.0;
            double d11 = 4.0;
            if (this.font.checkText2("Vanilla")) {
                double d12 = (Double)this.nameScale.getValue();
                GL11.glPushMatrix();
                GL11.glTranslated(d, d11, 0.0);
                GL11.glScaled(d12, d12, d12);
                GL11.glTranslated(-d, -d11, 0.0);
            }
            this.drawStringWithShadow(n, string.substring(0, 1), d, d11, Colors.getHudColor(0L));
            this.drawStringWithShadow(n, string.substring(1), d + this.getCharWidth(n, string.toCharArray()[0]), d11, 0xFFFFFF);
            this.drawStringWithShadow(n, string6, d + 3.0 + (double)this.getStringWidth(n, string), d11, 0xDDDDDD);
            this.drawStringWithShadow(n, string5, d + (double)(string6.isEmpty() ? 3 : 5) + (double)this.getStringWidth(n, string + string6), d11, 0xDDDDDD);
            if (this.font.checkText2("Vanilla")) {
                GL11.glPopMatrix();
            }
        } else if (this.nameType.checkText2("Basic")) {
            String version = this.novoline.getVersion();
            String formattedTime = this.getFormattedTime();
            String string8 = (String)this.nameClientName.getValue();
            this.handleText(string8, version, formattedTime, n);
            if (((Boolean)this.nameGlow.getValue()).booleanValue()) {
                GlowShaderHolder.get(GlowShaderHolder.INSTANCE).handleNumber((Integer)this.nameGlowRadius.getValue(), (Integer)this.nameGlowAlpha.getValue(), true, () -> this.handleText(string8, version, formattedTime, n), null);
            }
        }
    }

    private void handleText(String string, String string2, String string3, int n) {
        this.rainbowOffset = 0;
        if (this.font.checkText2("Vanilla")) {
            double d = (Double)this.nameScale.getValue();
            double d2 = 3.0 + d;
            double d3 = 3.0 + d;
            GL11.glPushMatrix();
            GL11.glTranslated(d2, d3, 0.0);
            GL11.glScaled(d, d, d);
            GL11.glTranslated(-d2, -d3, 0.0);
            this.drawVanillaRainbowStringContinued(string, d2, d3);
            GL11.glScaled(0.5, 0.5, 0.5);
            if (((Boolean)this.showVersion.getValue()).booleanValue()) {
                this.drawVanillaRainbowStringContinued(string2, (d2 + (double)this.getStringWidth(string) + 1.0) * 2.0, (d3 - 1.0) * 2.0);
            } else if (((Boolean)this.showTime.getValue()).booleanValue()) {
                this.drawVanillaRainbowStringContinued(string3, (d2 + (double)this.getStringWidth(string) + 1.0) * 2.0, (d3 - 1.0) * 2.0);
            }
            if (((Boolean)this.showVersion.getValue()).booleanValue() && ((Boolean)this.showTime.getValue()).booleanValue()) {
                this.drawVanillaRainbowStringContinued(string3, (d2 + (double)this.getStringWidth(string) + 1.0) * 2.0, (d3 + (double)this.getFontHeight() * 0.5 - 0.5) * 2.0);
            }
            GL11.glScaled(2.0, 2.0, 2.0);
            GL11.glPopMatrix();
        } else {
            double d = 1.5 - 0.06818181818181818 * (double)(40 - n);
            this.drawRainbowStringContinued(n, string, 3.0, d + (double)this.getFontHeight(n) * 0.5 - 3.0);
            int n2 = n - 12;
            if (((Boolean)this.showVersion.getValue()).booleanValue()) {
                this.drawRainbowStringContinued(n2, string2, (double)(4 + this.getStringWidth(n, string)) + 1.0, 4.0);
            } else if (((Boolean)this.showTime.getValue()).booleanValue()) {
                this.drawRainbowStringContinued(n2, string3, (double)(4 + this.getStringWidth(n, string)) + 1.0, 4.0);
            }
            if (((Boolean)this.showVersion.getValue()).booleanValue() && ((Boolean)this.showTime.getValue()).booleanValue()) {
                this.drawRainbowStringContinued(n2, string3, (double)(4 + this.getStringWidth(n, string)) + 1.0, d + 4.0 + (double)this.getFontHeight(n) * 0.5);
            }
        }
    }

    public CustomFontRenderer computeCustomFontRenderer(int n) {
        return this.getFontFamily().ofSize(n);
    }

    @EventTarget
    public void onKeyPress(KeyPressEvent baseSub25) {
        Iterator<KeystrokeKey> iterator = this.keyStrokes.iterator();
        boolean bl = true;
        while (iterator.hasNext()) {
            KeystrokeKey hUDHolder = iterator.next();
            if (KeystrokeKey.createKeyBinding(hUDHolder).getKeyCode() != baseSub25.getKeyCode()) continue;
            hUDHolder.addRipple();
        }
    }

    public static FontFamily fontFamily10Of(HUD hUD) {
        return hUD.fontFamily10;
    }

    private boolean shouldDrawKeyStrokes() {
        return (Boolean)this.hudKeyStrokes.getValue() != false && this.isShownWithF3((Boolean)this.keystrokesHideOnDebug.getValue());
    }

    public void setBpsOverride(double d) {
        this.bpsOverride = this.novoline.isUnusedState2() ? 0.0 : d;
    }

    public void loadCustomFont(String string) {
        try {
            this.fontFamily9 = SizedFontFamily.create((wtf.novoline.font.FontType) null, Font.createFont(0, new FileInputStream(string)));
            Path path = Paths.get(this.customFontPath, new String[0]);
            if (!Files.exists(path, new LinkOption[0])) {
                Files.createFile(path, new FileAttribute[0]);
            }
            Files.write(path, string.getBytes(), StandardOpenOption.TRUNCATE_EXISTING);
        }
        catch (FontFormatException | IOException exception) {
            // empty catch block
        }
    }

    @Override
    public void onEnable() {
        this.glitchShader2 = new GlitchShader();
        this.glitchShader = new GlitchShader();
        this.novoline.getTaskScheduler().schedule(new HudModuleListInitTask(this, 60, TaskTiming.TICK));
    }

    private List reversed(List list) {
        Collections.reverse(list);
        return list;
    }

    public String padToFourDigits(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        boolean bl = false;
        for (int i = 0; i < 4 - string.length(); ++i) {
            stringBuilder.append("0");
        }
        stringBuilder.append(string);
        return stringBuilder.toString();
    }

    private void drawVanillaRainbowStringContinued(String string, double d, double d2) {
        for (char c : string.toCharArray()) {
            this.minecraft.fontRendererObj.handleText2(String.valueOf(c), d, d2, Colors.getHudColor((long)this.rainbowOffset), true);
            d += (double)this.minecraft.fontRendererObj.getCharWidth(c);
            this.rainbowOffset -= 120;
        }
    }

    public ColorValue getFadeBeginColor() {
        return this.fadeBeginColor;
    }

    private int getKeybindsWidth() {
        return this.getStringWidth(18, this.getNameWithKey(this.getBoundModules().stream().max(Comparator.comparingInt(module -> this.getStringWidth(18, this.getNameWithKey((Module)module)))).get()));
    }

    private void drawPotionIcon(PotionEffect potionEffect, double d, double d2) {
        Potion potion = Potion.potionTypes[potionEffect.getPotionID()];
        if (potion.hasStatusIcon()) {
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            int statusIconIndex = potion.getStatusIconIndex();
            this.minecraft.getTextureManager().bindTexture(GuiContainer.inventoryBackground);
            Gui.handleAmount(d, d2, statusIconIndex % 8 * 18, 198 + statusIconIndex / 8 * 18, 18, 18);
        }
    }

    public FontFamily getFontFamily9() {
        return this.fontFamily9;
    }

    public void handleCustomFontRenderer(CustomFontRenderer hasNumber3, String string, double d, double d2, int n, boolean bl) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.handleText2(string, d, d2, n, bl);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            hasNumber3.drawOutlinedString((CharSequence)string, d, d2, n, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            hasNumber3.drawString((CharSequence)string, d, d2, n, bl);
        }
    }

    private String getAmplifierText(PotionEffect potionEffect) {
        return ColorCodes.createText(potionEffect.getAmplifier() + 1);
    }

    private long toMegabytes(long l) {
        return l / 1024L / 1024L;
    }

    private void setRender2DEvent5(Render2DEvent marker19Impl22) {
        ScaledResolution scaledResolution = marker19Impl22.getScaledResolution();
        int n = (Integer)this.potionsXPosition.getValue();
        int n2 = (Integer)this.potionsYPosition.getValue();
        double d = n;
        double d2 = n2;
        int n3 = 0;
        boolean bl = n >= scaledResolution.getNumber() / 2;
        boolean bl2 = n2 >= scaledResolution.getNumber2() / 2;
        StringValue stringValue = this.potionStyle;
        boolean bl3 = (Boolean)this.potionBackground.getValue();
        int fontHeight = this.getFontHeight();
        double d3 = stringValue.checkText2("Basic") ? (double)fontHeight + (Double)this.informationPadding.getValue() : (double)(fontHeight * 2 + (bl3 ? 12 : 6)) + (double)((Integer)this.potionSmoothness.getValue()).intValue() / 1.75;
        List<PotionEffect> displayedPotions = this.getDisplayedPotions();
        for (PotionEffect potionEffect : displayedPotions) {
            String string = this.getPotionName(potionEffect);
            String string2 = this.getAmplifierText(potionEffect);
            String string3 = this.getDurationText(potionEffect);
            String string4 = ColorCodes.createText(string) + " \u00a77" + string2 + " " + string3;
            int n5 = Colors.getHudColor((long)n3);
            if (stringValue.checkText2("Basic")) {
                this.drawStringWithShadow(string4, bl ? d - (double)this.getStringWidth(string4) : d, d2, n5);
                potionEffect.doubleValue3 = d2 - 2.0;
                potionEffect.doubleValue2 = d2 + (double)fontHeight + 1.0;
                if (bl) {
                    potionEffect.doubleValue4 = d - (double)this.getStringWidth(string4) - 2.5;
                    potionEffect.doubleValue = d + 2.5;
                } else {
                    potionEffect.doubleValue4 = d - 2.0;
                    potionEffect.doubleValue = d + (double)this.getStringWidth(string4) + 2.5;
                }
            } else {
                String string5 = string + " \u00a77" + string2;
                boolean bl4 = (Boolean)this.potionIcon.getValue();
                potionEffect.doubleValue3 = d2 - 3.0;
                potionEffect.doubleValue2 = d2 + (double)(fontHeight * 2) + 3.0;
                if (bl) {
                    potionEffect.doubleValue4 = d - (double)this.getStringWidth(string5) - 6.5;
                    potionEffect.doubleValue = d + (double)(bl4 ? 20 : 0);
                } else {
                    potionEffect.doubleValue4 = d - 2.0;
                    potionEffect.doubleValue = d + (double)this.getStringWidth(string5) + (bl4 ? 23.0 : 2.5);
                }
                if (bl3) {
                    MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(potionEffect.doubleValue4, potionEffect.doubleValue3, potionEffect.doubleValue - potionEffect.doubleValue4, potionEffect.doubleValue2 - potionEffect.doubleValue3, (double)((Double)this.potionRoundness.getValue()), (double)((Integer)this.potionSmoothness.getValue()).intValue(), new Color(0, 0, 0, (Integer)this.potionAlpha.getValue()), true);
                }
                if (bl4) {
                    this.drawPotionIcon(potionEffect, d, d2 + (double)fontHeight - 8.5);
                }
                double d4 = d + (double)(bl ? -4 : (bl4 ? 20 : 0));
                this.drawStringWithShadow(string5, bl ? d4 - (double)this.getStringWidth(string5) : d4, d2, n5);
                this.drawStringWithShadow("\u00a77" + string3, bl ? d4 - (double)this.getStringWidth(string3) : d4, d2 + (double)fontHeight + 1.5, n5);
            }
            d2 = bl2 ? (d2 -= d3) : (d2 += d3);
            n3 -= 180;
        }
    }

    private boolean isOverModuleList(int n, int n2, int n3, int n4) {
        double d = this.computeModuleListBounds(n, n2)[0];
        double d2 = this.computeModuleListBounds(n, n2)[1];
        double d3 = this.computeModuleListBounds(n, n2)[2];
        double d4 = this.computeModuleListBounds(n, n2)[3];
        return (double)n3 >= d && (double)n3 < d3 && (double)n4 >= d2 && (double)n4 < d4;
    }

    public IntegerValue getNotificationAlpha() {
        return this.notificationAlpha;
    }

    public StringValue getModuleListSuffixes() {
        return this.moduleListSuffixes;
    }

    public void createKeyStrokes() {
        this.keyStrokes.clear();
        int n = (Integer)this.keyStrokesPosX.getValue();
        int n2 = (Integer)this.keyStrokesPosY.getValue();
        double d = 1 + (Integer)this.keyStrokesSmoothness.getValue();
        this.keyStrokes.add(new KeystrokeKey(this, this.minecraft.gameSettings.keyBindForward, (double)n + this.keyStrokeWidth, (double)n2 - d, this.keyStrokeWidth, this.keyStrokeHeight));
        this.keyStrokes.add(new KeystrokeKey(this, this.minecraft.gameSettings.keyBindLeft, (double)n - d, (double)n2 + this.keyStrokeHeight, this.keyStrokeWidth, this.keyStrokeHeight));
        this.keyStrokes.add(new KeystrokeKey(this, this.minecraft.gameSettings.keyBindBack, (double)n + this.keyStrokeWidth, (double)n2 + this.keyStrokeHeight, this.keyStrokeWidth, this.keyStrokeHeight));
        this.keyStrokes.add(new KeystrokeKey(this, this.minecraft.gameSettings.keyBindRight, (double)n + this.keyStrokeWidth * 2.0 + d, (double)n2 + this.keyStrokeHeight, this.keyStrokeWidth, this.keyStrokeHeight));
        this.keyStrokes.add(new KeystrokeKey(this, "LMB", (double)n + this.keyStrokeWidth / 2.0 - 2.0 - d / 2.0, (double)n2 + this.keyStrokeHeight * 2.0 + d, this.mouseKeyWidth, this.keyStrokeHeight));
        this.keyStrokes.add(new KeystrokeKey(this, "RMB", (double)n + this.keyStrokeWidth * 1.5 + d / 2.0, (double)n2 + this.keyStrokeHeight * 2.0 + d, this.mouseKeyWidth, this.keyStrokeHeight));
    }

    public static DoubleValue keyStrokesRadiusOf(HUD hUD) {
        return hUD.keyStrokesRadius;
    }

    @EventTarget
    private void onRender2D(Render2DEvent marker19Impl22) {
        double d = GuiScaleUtil.getInverseScale(true);
        if (this.shouldDrawName()) {
            this.setRender2DEvent3(marker19Impl22);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue()) {
            this.setRender2DEvent9(marker19Impl22);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("Potions")) {
            this.setRender2DEvent5(marker19Impl22);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("Armor")) {
            this.setRender2DEvent7(marker19Impl22);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("UserInfo")) {
            this.setRender2DEvent(marker19Impl22);
        }
        if (this.shouldDrawKeybinds()) {
            this.setRender2DEvent11(marker19Impl22);
        }
        if (this.shouldDrawKeyStrokes()) {
            this.setRender2DEvent10(marker19Impl22);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("TPS")) {
            this.setRender2DEvent12(marker19Impl22);
        }
        if (((Boolean)this.hudInformation.getValue()).booleanValue() && this.informationElements.contains("RAM")) {
            this.setRender2DEvent8(marker19Impl22);
        }
        GuiScaleUtil.undoScale(d);
        if (((Boolean)this.hudHotbar.getValue()).booleanValue()) {
            this.setRender2DEvent2(marker19Impl22);
        }
        if (this.shouldDrawModuleList()) {
            GuiScaleUtil.getInverseScale(true);
            this.setRender2DEvent6(marker19Impl22);
            GuiScaleUtil.undoScale(d);
        }
    }

    public List<Module> getArrayListModules() {
        return this.arrayListModules;
    }

    public void handleCustomFontRenderer(CustomFontRenderer hasNumber3, String string, double d, double d2, int n, boolean bl, boolean bl2) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.handleText2(string, d, d2, n, bl);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            hasNumber3.drawOutlinedString((CharSequence)string, d, d2, n, ((Float)this.outlineWidth.getValue()).floatValue(), bl2);
        } else {
            hasNumber3.drawString((CharSequence)string, d, d2, n, bl, bl2);
        }
    }

    public double getCharWidth(CustomFontRenderer hasNumber3, char c) {
        return this.font.checkText2("Vanilla") ? (double)this.minecraft.fontRendererObj.getCharWidth(c) : hasNumber3.getCharWidth(c);
    }

    public CustomFontRenderer computeCustomFontRenderer(String string) {
        return this.computeFontFamily(string).ofSize((Integer)this.fontSize.getValue());
    }

    @EventTarget
    public void onMouseClick(MouseClickEvent marker19Impl9) {
        Iterator<KeystrokeKey> iterator = this.keyStrokes.iterator();
        boolean bl = true;
        while (iterator.hasNext()) {
            KeystrokeKey hUDHolder = iterator.next();
            if ((KeystrokeKey.createKeyBinding(hUDHolder).getKeyCode() != -100 || marker19Impl9.getButton() != 0) && (KeystrokeKey.createKeyBinding(hUDHolder).getKeyCode() != -99 || marker19Impl9.getButton() != 1)) continue;
            hUDHolder.addRipple();
        }
    }

    public int getStringWidth(int n, String string) {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.calculateNumber(string) : this.computeCustomFontRenderer(n).getStringWidth(string);
    }

    private void setRender2DEvent7(Render2DEvent marker19Impl22) {
        int n = (Integer)this.armorXPosition.getValue();
        int n2 = (Integer)this.armorYPosition.getValue();
        List list = this.getArmorItems().stream().filter(Objects::nonNull).collect(Collectors.toList());
        this.drawArmor(true, new Color(0, 0, 0, (Integer)this.armorBackgroundAlpha.getValue()));
        int n3 = 0;
        for (ItemStack itemStack : (Iterable<ItemStack>) (list)) {
            int n4 = Colors.getHudColor((long)n3);
            RenderUtils.renderItem(itemStack, n, n2);
            String string = this.getItemCountText(itemStack);
            CustomFontRenderer hasNumber3 = this.fontFamily3.ofSize(11);
            this.handleCustomFontRenderer(hasNumber3, string, (double)n + 7.5 - (double)(hasNumber3.getStringWidth(string) / 2), (double)n2 + 18.5, n4);
            double d = 15.0 / (double)(itemStack.isStackable() && itemStack.stackSize > 1 ? 64 : itemStack.getMaxDamage()) * (double)Integer.parseInt(string);
            if (((Boolean)this.armorBackground.getValue()).booleanValue()) {
                RenderUtils.drawRect((double)n + 0.5, (double)(n2 + 23), (double)n + 15.5, (double)(n2 + 24), Colors.BLACK.getColor());
                RenderUtils.drawRect((double)n + 0.5, (double)(n2 + 23), (double)n + 0.5 + d, (double)(n2 + 24), n4);
            }
            if (this.armorAlign.checkText2("Horizontal")) {
                n += 17;
            } else {
                n2 += 26;
            }
            n3 -= 240;
        }
    }

    private String getItemCountText(ItemStack itemStack) {
        int n;
        int n2 = itemStack.isStackable() && itemStack.stackSize > 1 ? itemStack.stackSize : ((n = itemStack.getMaxDamage() - itemStack.getItemDamage()) < 0 ? 1 : n);
        return Integer.toString(n2);
    }

    private String getDurationText(PotionEffect potionEffect) {
        return Potion.getDurationString(potionEffect);
    }

    private List<Module> collectArrayListModules() {
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        List<Module> list = this.moduleManager.getModules().values().stream().map(ModuleHolder::getModule).filter(module -> module != clickGUI && !module.isHidden()).sorted(Comparator.comparing(module -> this.getStringWidth(module.getArrayListText()))).collect(Collectors.toList());
        Collections.reverse(list);
        return list;
    }

    private void drawArmor(boolean bl, Color color) {
        int n = (Integer)this.armorXPosition.getValue();
        int n2 = (Integer)this.armorYPosition.getValue();
        List list = this.getArmorItems().stream().filter(Objects::nonNull).collect(Collectors.toList());
        if (!list.isEmpty()) {
            if (this.armorAlign.checkText2("Horizontal")) {
                this.armorBoxLeft = n - 3;
                this.armorBoxTop = (double)n2 - 0.5;
                this.armorBoxRight = (double)(n + 17 * list.size()) + 1.5;
                this.armorBoxBottom = n2 + 27;
            } else {
                this.armorBoxLeft = (double)n - 2.5;
                this.armorBoxTop = (double)n2 - 0.5;
                this.armorBoxRight = (double)n + 18.5;
                this.armorBoxBottom = (double)(n2 + 26 * list.size()) + 1.5;
            }
            if (((Boolean)this.armorBackground.getValue()).booleanValue()) {
                if (bl) {
                    MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(this.armorBoxLeft, this.armorBoxTop, this.armorBoxRight - this.armorBoxLeft, this.armorBoxBottom - this.armorBoxTop, (double)((Double)this.armorBackgroundRoundness.getValue()), (double)((Integer)this.armorBackgroundSmoothness.getValue()).intValue(), color, true);
                } else {
                    RenderUtils.drawRoundedRectWithOutline(this.armorBoxLeft, this.armorBoxTop, this.armorBoxRight - this.armorBoxLeft, this.armorBoxBottom - this.armorBoxTop, (Double)this.armorBackgroundRoundness.getValue() / 2.0, 1.0f, color.getRGB(), 0);
                }
            }
        }
    }

    public static FloatValue getShadowOffset() {
        return shadowOffset;
    }

    public int getFontHeight(int n) {
        return this.font.checkText2("Vanilla") ? this.minecraft.fontRendererObj.getHeight() : this.computeCustomFontRenderer(n).getHeight();
    }

    public void drawString(int n, String string, double d, double d2, int n2, boolean bl) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.drawString(string, (float)d, (float)d2, n2, bl);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.computeCustomFontRenderer(n).drawOutlinedString((CharSequence)string, d, d2, n2, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            this.computeCustomFontRenderer(n).drawString((CharSequence)string, d, d2, n2, bl);
        }
    }

    public StringValue getInventoryAnimation() {
        return this.inventoryAnimation;
    }

    public void drawCenteredString(int n, String string, String string2, double d, double d2, int n2, boolean bl) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.handleText3(string2, d - (double)this.getStringWidth(string2) * 0.5, d2, n2, bl);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.computeCustomFontRenderer(string, n).drawOutlinedString((CharSequence)string2, d - (double)(this.getStringWidth(string, n, string2) / 2), d2, n2, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            this.computeCustomFontRenderer(string, n).drawString((CharSequence)string2, d - (double)(this.getStringWidth(string, n, string2) / 2), d2, n2, bl);
        }
    }

    @EventTarget
    public void onModuleToggle(ModuleToggleEvent marker19Impl19) {
        this.refreshArrayList();
    }

    public CustomFontRenderer getCustomFontRenderer() {
        return this.getFontFamily().ofSize((Integer)this.fontSize.getValue());
    }

    public IntegerValue getChatHeight() {
        return this.chatHeight;
    }

    public void drawStringWithShadow(int n, String string, double d, double d2, int n2) {
        if (this.font.checkText2("Vanilla")) {
            this.minecraft.fontRendererObj.handleText2(string, d, d2, n2, true);
        } else if (((Boolean)this.fontOutline.getValue()).booleanValue()) {
            this.computeCustomFontRenderer(n).drawOutlinedString((CharSequence)string, d, d2, n2, ((Float)this.outlineWidth.getValue()).floatValue());
        } else {
            this.computeCustomFontRenderer(n).drawString((CharSequence)string, d, d2, n2, true);
        }
    }
}

