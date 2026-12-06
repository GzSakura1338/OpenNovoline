/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.RotationUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.TeamUtils;
import java.awt.Color;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.enums.RelationType;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;

public final class Arrows
extends Module {
    private static final Map MAP = new HashMap(13);
    private static double doubleValue2 = 0.03;
    @ConfigKey(value="radius")
    private final IntegerValue radius;
    @ConfigKey(value="targets")
    private final MultiSelectValue<String> targets;
    private static final float CONSTANT_360_0 = 360.0f;
    private boolean flag;
    private static final int CONSTANT_90 = 90;
    @ConfigKey(value="alpha-type")
    private final StringValue alphaType;
    @ConfigKey(value="alpha")
    private final IntegerValue alpha;
    @ConfigKey(value="only_invisible")
    private final BooleanValue onlyInvisible = BooleanValue.createBooleanValue(true);
    @ConfigKey(value="color")
    private final ColorValue color;
    @ConfigKey(value="color-type")
    private final StringValue colorType;
    private static final float CONSTANT_255_0 = 255.0f;
    @ConfigKey(value="rainbow-type")
    private final StringValue rainbowType;
    @ConfigKey(value="targets-only")
    private final BooleanValue targetsOnly;
    private int intValue = 1;
    @ConfigKey(value="filters")
    private final MultiSelectValue<String> filters;

    public Arrows(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
        super(moduleManager, moduleCategory, displayName);
        this.radius = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(150).minimum(55)).maximum(165);
        this.color = ColorValue.createColorValue(-16776961);
        this.targets = MultiSelectValue.of("Players").withAcceptableValues((String[])new String[]{"Players", "Animals", "Mobs"});
        this.filters = MultiSelectValue.of("Teams").withAcceptableValues((String[])new String[]{"Teams"});
        this.targetsOnly = BooleanValue.createBooleanValue(false);
        this.colorType = StringValue.createStringValue("Static").computeStringValue("Static", "Team", "Client");
        this.rainbowType = StringValue.createStringValue("Static").computeStringValue("Static", "Cycle");
        this.alphaType = StringValue.createStringValue("Distance").computeStringValue("Distance", "Pulse", "Static");
        this.alpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(255).minimum(0)).maximum(255);
        ModuleSettings.register(new ModuleSetting("ARROWS_ONLY_VISIBLES", "Not in FOV only", SettingType.CHECKBOX, (Module)this, this.onlyInvisible));
        ModuleSettings.register(new ModuleSetting("ARROWS_TARGETS_ONLY", "Targets Only", SettingType.CHECKBOX, (Module)this, this.targetsOnly));
        ModuleSettings.register(new ModuleSetting("ARROWS_RADIUS", "Radius", SettingType.SLIDER, (Module)this, this.radius, 5.0));
        ModuleSettings.register(new ModuleSetting("ARROWS_TARGETS", "Targets", SettingType.SELECTBOX, (Module)this, this.targets));
        ModuleSettings.register(new ModuleSetting("ARROWS_FILTER", "Filters", SettingType.SELECTBOX, (Module)this, this.filters, () -> this.targets.contains("Players")));
        ModuleSettings.register(new ModuleSetting("ARROWS_COLORTYPE", "Color Type", SettingType.COMBOBOX, (Module)this, this.colorType));
        ModuleSettings.register(new ModuleSetting("ARROWS_RAINBOWTYPE", "Color State", SettingType.COMBOBOX, (Module)this, this.rainbowType, () -> this.colorType.checkText2("Client")));
        ModuleSettings.register(new ModuleSetting("ARROWS_COLOR", "Color", SettingType.COLOR_PICKER, (Module)this, this.color, null));
        ModuleSettings.register(new ModuleSetting("ARROWS_ALPHA", "Alpha Type", SettingType.COMBOBOX, (Module)this, this.alphaType));
        ModuleSettings.register(new ModuleSetting("ARROWS_ALPHA_SLIDER", "Alpha", SettingType.SLIDER, (Module)this, this.alpha, 5.0, () -> this.alphaType.checkText2("Static")));
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        Minecraft minecraft = this.minecraft;
        EntityPlayerSP abstractClientPlayerSub = minecraft.thePlayer;
        float f = abstractClientPlayerSub.rotationYaw;
        doubleValue2 = 0.03 * (135.0 / ((Integer)this.radius.getValue()).doubleValue());
        ScaledResolution scaledResolution = marker19Impl22.getScaledResolution();
        double d = scaledResolution.getNumber();
        double d2 = scaledResolution.getNumber2();
        double d3 = d / 2.0;
        double d4 = d2 / 2.0;
        boolean bl = (Boolean)this.onlyInvisible.getValue();
        int n = (Integer)this.radius.getValue();
        ColorValue numberValueSubSub = this.color;
        long l = 0L;
        for (Entity entity2 : minecraft.theWorld.getLoadedEntityList().stream().sorted(Comparator.comparingDouble(entity -> Math.toRadians(((RotationUtils.getInterpolatedYawTo(entity.posX, entity.posZ) + 360.0f) % 360.0f - f + 360.0f) % 360.0f - 90.0f))).collect(Collectors.toList())) {
            if (!this.checkEntity(entity2) || RenderUtils.isInView(entity2) && bl || ((Boolean)this.targetsOnly.getValue()).booleanValue() && !this.novoline.getRelationManager().checkText2(entity2.getName(), RelationType.TARGET)) continue;
            double d5 = entity2.getDistanceToEntity(abstractClientPlayerSub);
            GL11.glEnable(3042);
            GL11.glDisable(3553);
            GL11.glEnable(2848);
            GL11.glPushMatrix();
            GuiScaleUtil.getInverseScale(true);
            GL11.glLineWidth(2.0f);
            float f2 = 0.0f;
            switch ((String)this.alphaType.getValue()) {
                case "Static": {
                    f2 = (float)((Integer)this.alpha.getValue()).intValue() / 255.0f;
                    break;
                }
                case "Distance": {
                    f2 = 1.0f - MathHelper.clamp_float((float)numberValueSubSub.getAlpha() / 255.0f * (float)d5 * 3.0f, 0.0f, 255.0f) / 255.0f;
                    break;
                }
                case "Pulse": {
                    f2 = (float)this.intValue / 255.0f;
                }
            }
            Object object = new Color(102, 201, 255, 255);
            if (entity2 instanceof EntityPlayer && this.novoline.getRelationManager().checkText2(entity2.getName(), RelationType.TARGET)) {
                object = this.red;
            } else if (entity2 instanceof EntityPlayer && this.novoline.getRelationManager().checkText2(entity2.getName(), RelationType.FRIEND)) {
                object = this.cyan;
            } else if (this.colorType.checkText2("Static")) {
                object = numberValueSubSub.getColor();
            } else if (this.colorType.checkText2("Client")) {
                object = new Color(Colors.withAlpha(Colors.getHudColor(this.rainbowType.checkText2("Static") ? 0L : l), 255));
            } else if (entity2 instanceof EntityPlayer && this.colorType.checkText2("Team")) {
                object = TeamUtils.getTeamColor(entity2);
            }
            float f3 = (float)(((Color)object).getRGB() >> 16 & 0xFF) / 255.0f;
            float f4 = (float)(((Color)object).getRGB() >> 8 & 0xFF) / 255.0f;
            float f5 = (float)(((Color)object).getRGB() & 0xFF) / 255.0f;
            GL11.glColor4f(f3, f4, f5, f2);
            GL11.glEnable(2881);
            GL11.glBegin(5);
            float f6 = (RotationUtils.getInterpolatedYawTo(entity2.lastTickPosX + (entity2.posX - entity2.lastTickPosX) * (double)this.minecraft.timer.elapsedPartialTicks, entity2.lastTickPosZ + (entity2.posZ - entity2.lastTickPosZ) * (double)this.minecraft.timer.elapsedPartialTicks) + 360.0f) % 360.0f;
            float f7 = (f6 - f + 360.0f) % 360.0f - 90.0f;
            double d6 = Math.toRadians(f7);
            GL11.glVertex2d(d3 + (double)(MathHelper.calculateAmount2(d6) * (float)n), d4 + (double)(MathHelper.calculateAmount(d6) * (float)n));
            GL11.glVertex2d(d3 + (double)MathHelper.calculateAmount2(d6 + doubleValue2) * ((double)n - 5.0), d4 + (double)MathHelper.calculateAmount(d6 + doubleValue2) * ((double)n - 5.0));
            GL11.glVertex2d(d3 + (double)MathHelper.calculateAmount2(d6 - doubleValue2) * ((double)n - 5.0), d4 + (double)MathHelper.calculateAmount(d6 - doubleValue2) * ((double)n - 5.0));
            GL11.glVertex2d(d3 + (double)(MathHelper.calculateAmount2(d6) * (float)n), d4 + (double)(MathHelper.calculateAmount(d6) * (float)n));
            GL11.glEnd();
            GL11.glDisable(2881);
            GL11.glPopMatrix();
            GL11.glEnable(3553);
            GL11.glDisable(3042);
            GL11.glDisable(2848);
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            l -= 240L;
        }
        if (!this.flag && this.intValue < 255) {
            ++this.intValue;
        } else {
            this.flag = true;
        }
        if (this.flag && this.intValue > 0) {
            --this.intValue;
        } else {
            this.flag = false;
        }
    }

    public boolean checkEntity(Entity entity) {
        if (entity.isEntityAlive() && this.minecraft.thePlayer.getHealth() > 0.0f && !this.novoline.getRelationManager().checkText2(entity.getName(), RelationType.FRIEND)) {
            if (entity instanceof EntityMob || entity instanceof EntitySlime || entity instanceof EntityGolem) {
                return this.targets.contains("Mobs") && (!entity.isInvisible() || this.targets.contains("Invisibles"));
            }
            if (entity instanceof EntityAnimal || entity instanceof EntityVillager) {
                return this.targets.contains("Animals") && (!entity.isInvisible() || this.targets.contains("Invisibles"));
            }
            if (entity instanceof EntityPlayer) {
                return !(!this.targets.contains("Players") || entity == this.minecraft.thePlayer || this.filters.contains("Teams") && TeamUtils.isTeammate(entity) || entity.isInvisible() && !this.targets.contains("Invisibles") || this.checkICommandSender(entity));
            }
        }
        return false;
    }

    private boolean checkICommandSender(ICommandSender iCommandSender) {
        IChatComponent displayName = iCommandSender.getDisplayName();
        boolean bl = true;
        String formattedText = displayName.getFormattedText();
        String unformattedText = displayName.getUnformattedText();
        boolean bl2 = !formattedText.substring(0, formattedText.length() - 2).contains("\u00a7");
        boolean bl3 = formattedText.substring(formattedText.length() - 2).contains("\u00a7");
        return ServerUtils.isOnHypixel() && ServerUtils.isPlaying(HypixelGame.BW) && bl2 && bl3;
    }
}

