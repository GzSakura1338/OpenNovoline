/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.RenderNameTagEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.RoundedBorderShaderHolder;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.Novoline;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.event.PlayerModelPoseEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.TeamUtils;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import wtf.novoline.enums.RelationType;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.module.visuals.Chams;
import wtf.novoline.module.visuals.HUD;

public class PlayerESP
extends Module {
    private static final Map MAP = new HashMap(13);
    @ConfigKey(value="pESP-hColor-1")
    private final ColorValue pESPHColor1;
    @ConfigKey(value="pESP-box_style")
    private final StringValue pESPBoxStyle;
    @ConfigKey(value="pESP-hColor-2")
    private final ColorValue pESPHColor2;
    private final FloatBuffer floatBuffer;
    private int intValue = 0;
    @ConfigKey(value="font")
    private StringValue font;
    @ConfigKey(value="pESP-box_mode")
    private final StringValue pESPBoxMode;
    @ConfigKey(value="pESP-box-color-state")
    private final StringValue pESPBoxColorState;
    @ConfigKey(value="pESP-box_color_mode")
    private final StringValue pESPBoxColorMode;
    private List<String> list;
    private boolean flag;
    private final FloatBuffer floatBuffer2;
    @ConfigKey(value="pESP-boxColor")
    private final ColorValue pESPBoxColor;
    @ConfigKey(value="pESP-filter")
    private final MultiSelectValue<String> pESPFilter;
    private final Color color4 = new Color(255, 255, 255);
    private final Color color5 = new Color(0, 0, 0, 100);
    @ConfigKey(value="pESP-health-mode")
    private final StringValue pESPHealthMode;
    @ConfigKey(value="pESP-health-gradient-length")
    private final StringValue pESPHealthGradientLength;
    @ConfigKey(value="pESP-onlyTargets")
    private final BooleanValue pESPOnlyTargets;
    @ConfigKey(value="pESP-name-color-type")
    private final StringValue pESPNameColorType;
    private Timer timer = new Timer();
    @ConfigKey(value="pESP-health-color-mode")
    private final StringValue pESPHealthColorMode;
    private final IntBuffer intBuffer;
    private final WeakHashMap<EntityPlayer, float[][]> weakHashMap = new WeakHashMap();
    @ConfigKey(value="hat-alpha")
    private final IntegerValue hatAlpha;
    @ConfigKey(value="pESP-nameColor")
    private final ColorValue pESPNameColor;
    private double doubleValue;
    @ConfigKey(value="bg-transparency")
    private final IntegerValue bgTransparency;
    @ConfigKey(value="hat-size")
    private final DoubleValue hatSize;
    @ConfigKey(value="pESP-hurtTime")
    private final BooleanValue pESPHurtTime;
    private final FloatBuffer floatBuffer3;

    private void drawHealthBar(float f, float f2, float f3, float f4, float f5, EntityPlayer entityPlayer) {
        Object object;
        float f6;
        double maxHealth = entityPlayer.getMaxHealth();
        double d = 100.0 / maxHealth;
        double d3 = f4 / 100.0f;
        float health = entityPlayer.getHealth();
        if ((double)health > maxHealth) {
            health = (float)((double)health * (maxHealth / (double)health));
        }
        int n = (int)((double)health * d);
        float f8 = f - 3.0f;
        float f9 = f - 2.0f;
        float f10 = f9 - f8;
        float f11 = f3 - f2;
        Color color = Color.BLACK;
        if (((String)this.pESPHealthColorMode.getValue()).equals("HP Based")) {
            RoundedBorderShaderHolder.get(RoundedBorderShaderHolder.INSTANCE).draw((double)f8, (double)f2, (double)(f10 + 1.0f), (double)f11, 0.0, 0.0, 5.0, new Color(0, 0, 0, 0), color);
            f6 = f11 - 1.0f;
            float f12 = f6 * ((float)n / 100.0f);
            object = new Color(RenderUtils.getHealthColor(entityPlayer));
            MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)(f8 + 0.5f), (double)(f2 + f11 - 0.5f - f12), 1.0, (double)f12, 0.0, 0.0, (Color)object, true);
        } else {
            GL11.glDisable(3553);
            GL11.glColor4f(0.0f, 0.0f, 0.0f, 1.0f);
            GL11.glBegin(7);
            GL11.glVertex2f(f8 + 2.0f, f2);
            GL11.glVertex2f(f8, f2);
            GL11.glVertex2f(f8, f3);
            GL11.glVertex2f(f8 + 2.0f, f3);
            GL11.glEnd();
            GL11.glShadeModel(7425);
            f6 = (f3 - 0.5f - (f2 + 0.5f)) * ((float)n / 100.0f);
            GL11.glBegin(7);
            if (((String)this.pESPHealthGradientLength.getValue()).equalsIgnoreCase("absolute")) {
                RenderUtils.glColor(RenderUtils.interpolateColor(this.pESPHColor2.getColor(), this.pESPHColor1.getColor(), (float)n / 100.0f));
            } else if (((String)this.pESPHealthGradientLength.getValue()).equalsIgnoreCase("relative")) {
                RenderUtils.glColor(this.pESPHColor1.getColor());
            }
            GL11.glVertex2f(f8 + 1.5f, f3 - 0.5f - f6);
            GL11.glVertex2f(f8 + 0.5f, f3 - 0.5f - f6);
            RenderUtils.glColor(this.pESPHColor2.getColor());
            GL11.glVertex2f(f8 + 0.5f, f3 - 0.5f);
            GL11.glVertex2f(f8 + 1.5f, f3 - 0.5f);
            GL11.glEnd();
            GL11.glEnable(3553);
        }
        double[] dArray = GuiScaleUtil.scaleMouse(f, (double)f3 - (double)n * d3);
        double[] dArray2 = new double[]{dArray[0] * 1.0 / 0.48, dArray[1] * 1.0 / 0.48};
        object = "";
        switch ((String)this.pESPHealthMode.getValue()) {
            case "Hearts": {
                object = String.format("%.1f", Float.valueOf(entityPlayer.getHealth() / 2.0f)) + "" + (Object)((Object)EnumChatFormatting.RED) + "\u2764";
                break;
            }
            case "HP": {
                object = (int)entityPlayer.getHealth() + " HP";
                break;
            }
            case "Percentage": {
                object = n + "%";
            }
        }
        if (entityPlayer.getHealth() != entityPlayer.getMaxHealth()) {
            float f13 = 0.48f * f5;
            GL11.glScalef(f13, f13, f13);
            PosteramaFont.FAMILY.ofSize(20).drawOutlinedString((CharSequence)("" + (String)object), (double)((float)dArray2[0] - (float)PosteramaFont.FAMILY.ofSize(20).getStringWidth("a!" + (String)object)), (double)((float)dArray2[1]), -1, 1.5f);
            GL11.glScaled(1.0f / f13, 1.0f / f13, 1.0f / f13);
        }
    }

    private void drawHeldItem(double[] dArray, float f, EntityPlayer entityPlayer) {
        if (entityPlayer.getHeldItem() != null) {
            float f2 = 0.5f * f;
            GL11.glScalef(f2, f2, f2);
            float f3 = (float)(this.getFontHeight() * 2) - (float)(this.getFontHeight() / 2);
            double d = Math.abs(dArray[2] - dArray[0]);
            RenderUtils.drawRect((double)((float)(dArray[0] + d / 2.0 - (double)(this.getStringWidth(entityPlayer.getHeldItem().getDisplayName()) / 2)) - 2.0f), (double)((float)dArray[3] + f3 / 3.0f - 2.0f), (double)((float)(dArray[0] + d / 2.0 - (double)(this.getStringWidth(entityPlayer.getHeldItem().getDisplayName()) / 2)) + (float)this.getStringWidth(entityPlayer.getHeldItem().getDisplayName()) + 1.0f), dArray[3] + (double)(f3 / 3.0f) + (double)this.getFontHeight() + 1.0, new Color(0, 0, 0, 255 - (Integer)this.bgTransparency.getValue()).getRGB());
            this.drawString(entityPlayer.getHeldItem().getDisplayName(), (float)(dArray[0] + d / 2.0 - (double)(this.getStringWidth(entityPlayer.getHeldItem().getDisplayName()) / 2)), (float)dArray[3] + f3 / 3.0f, -1);
            GL11.glScalef(1.0f / f2, 1.0f / f2, 1.0f / f2);
        }
    }

    @EventTarget
    public void onRenderNameTag(RenderNameTagEvent baseSub23) {
        if (this.pESPFilter.contains("Name") && baseSub23.getEntity() instanceof EntityPlayer) {
            baseSub23.setCancelled(true);
        }
    }

    public MultiSelectValue<String> getPESPFilter() {
        return this.pESPFilter;
    }

    private int getStringWidth(String string) {
        return this.font.checkText2("Client") ? PosteramaFont.FAMILY.ofSize(25).getStringWidth(string) : this.minecraft.standardGalacticFontRenderer.calculateNumber(string);
    }

    private List<EntityPlayer> getList() {
        ArrayList<EntityPlayer> arrayList = new ArrayList<EntityPlayer>();
        boolean bl0 = false;
        List list = this.minecraft.theWorld.getLoadedEntityList().stream().filter(entity -> entity instanceof EntityPlayer).filter(entity -> !entity.isInvisible()).collect(Collectors.toList());
        for (Entity entity2 : (Iterable<Entity>) (list)) {
            EntityPlayer entityPlayer = (EntityPlayer)entity2;
            if (entity2.equals(this.minecraft.thePlayer)) continue;
            arrayList.add(entityPlayer);
        }
        return arrayList;
    }

    @EventTarget
    public void onRender3D(Render3DEvent marker19Impl7) {
        GL11.glPushMatrix();
        if (this.pESPFilter.contains("China Hat")) {
            this.setRender3DEvent(marker19Impl7);
        }
        if (((List)this.pESPFilter.getValue()).contains("Skeleton")) {
            this.setupGl(true);
            GL11.glEnable(2903);
            GL11.glDisable(2848);
            this.weakHashMap.keySet().removeIf(this::isNotInWorldList);
            WeakHashMap<EntityPlayer, float[][]> weakHashMap = this.weakHashMap;
            this.minecraft.theWorld.getPlayerEntities();
            Object[] objectArray = weakHashMap.keySet().toArray();
            int cfr_ignored_0 = objectArray.length;
            for (Object object : objectArray) {
                EntityPlayer entityPlayer = (EntityPlayer)object;
                float[][] fArray = (float[][])weakHashMap.get(entityPlayer);
                if (fArray == null || entityPlayer.getEntityId() == -1488 || !entityPlayer.isEntityAlive() || !RenderUtils.isInView(entityPlayer) || entityPlayer.isDead || entityPlayer == this.minecraft.thePlayer || entityPlayer.isPlayerSleeping() || entityPlayer.isInvisible()) continue;
                GL11.glPushMatrix();
                float[][] fArray2 = (float[][])weakHashMap.get(entityPlayer);
                GL11.glLineWidth(1.2f);
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                double d = PlayerESP.interpolate(entityPlayer.posX, entityPlayer.lastTickPosX, marker19Impl7.getPartialTicks()) - this.minecraft.getRenderManager().renderPosX;
                double d2 = PlayerESP.interpolate(entityPlayer.posY, entityPlayer.lastTickPosY, marker19Impl7.getPartialTicks()) - this.minecraft.getRenderManager().renderPosY;
                double d3 = PlayerESP.interpolate(entityPlayer.posZ, entityPlayer.lastTickPosZ, marker19Impl7.getPartialTicks()) - this.minecraft.getRenderManager().renderPosZ;
                GL11.glTranslated(d, d2, d3);
                float f = entityPlayer.prevRenderYawOffset + (entityPlayer.renderYawOffset - entityPlayer.prevRenderYawOffset) * this.minecraft.timer.renderPartialTicks;
                GL11.glRotatef(-f, 0.0f, 1.0f, 0.0f);
                GL11.glTranslated(0.0, 0.0, entityPlayer.isSneaking() ? -0.235 : 0.0);
                float f2 = entityPlayer.isSneaking() ? 0.6f : 0.75f;
                GL11.glPushMatrix();
                GL11.glTranslated(-0.125, f2, 0.0);
                if (fArray2[3][0] != 0.0f) {
                    GL11.glRotatef(fArray2[3][0] * 57.29578f, 1.0f, 0.0f, 0.0f);
                }
                if (fArray2[3][1] != 0.0f) {
                    GL11.glRotatef(fArray2[3][1] * 57.29578f, 0.0f, 1.0f, 0.0f);
                }
                if (fArray2[3][2] != 0.0f) {
                    GL11.glRotatef(fArray2[3][2] * 57.29578f, 0.0f, 0.0f, 1.0f);
                }
                GL11.glBegin(3);
                GL11.glVertex3d(0.0, 0.0, 0.0);
                GL11.glVertex3d(0.0, -f2, 0.0);
                GL11.glEnd();
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glTranslated(0.125, f2, 0.0);
                if (fArray2[4][0] != 0.0f) {
                    GL11.glRotatef(fArray2[4][0] * 57.29578f, 1.0f, 0.0f, 0.0f);
                }
                if (fArray2[4][1] != 0.0f) {
                    GL11.glRotatef(fArray2[4][1] * 57.29578f, 0.0f, 1.0f, 0.0f);
                }
                if (fArray2[4][2] != 0.0f) {
                    GL11.glRotatef(fArray2[4][2] * 57.29578f, 0.0f, 0.0f, 1.0f);
                }
                GL11.glBegin(3);
                GL11.glVertex3d(0.0, 0.0, 0.0);
                GL11.glVertex3d(0.0, -f2, 0.0);
                GL11.glEnd();
                GL11.glPopMatrix();
                GL11.glTranslated(0.0, 0.0, entityPlayer.isSneaking() ? 0.25 : 0.0);
                GL11.glPushMatrix();
                GL11.glTranslated(0.0, entityPlayer.isSneaking() ? -0.05 : 0.0, entityPlayer.isSneaking() ? -0.01725 : 0.0);
                GL11.glPushMatrix();
                GL11.glTranslated(-0.375, (double)f2 + 0.55, 0.0);
                if (fArray2[1][0] != 0.0f) {
                    GL11.glRotatef(fArray2[1][0] * 57.29578f, 1.0f, 0.0f, 0.0f);
                }
                if (fArray2[1][1] != 0.0f) {
                    GL11.glRotatef(fArray2[1][1] * 57.29578f, 0.0f, 1.0f, 0.0f);
                }
                if (fArray2[1][2] != 0.0f) {
                    GL11.glRotatef(-fArray2[1][2] * 57.29578f, 0.0f, 0.0f, 1.0f);
                }
                GL11.glBegin(3);
                GL11.glVertex3d(0.0, 0.0, 0.0);
                GL11.glVertex3d(0.0, -0.5, 0.0);
                GL11.glEnd();
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glTranslated(0.375, (double)f2 + 0.55, 0.0);
                if (fArray2[2][0] != 0.0f) {
                    GL11.glRotatef(fArray2[2][0] * 57.29578f, 1.0f, 0.0f, 0.0f);
                }
                if (fArray2[2][1] != 0.0f) {
                    GL11.glRotatef(fArray2[2][1] * 57.29578f, 0.0f, 1.0f, 0.0f);
                }
                if (fArray2[2][2] != 0.0f) {
                    GL11.glRotatef(-fArray2[2][2] * 57.29578f, 0.0f, 0.0f, 1.0f);
                }
                GL11.glBegin(3);
                GL11.glVertex3d(0.0, 0.0, 0.0);
                GL11.glVertex3d(0.0, -0.5, 0.0);
                GL11.glEnd();
                GL11.glPopMatrix();
                GL11.glRotatef(f - entityPlayer.rotationYawHead, 0.0f, 1.0f, 0.0f);
                GL11.glPushMatrix();
                GL11.glTranslated(0.0, (double)f2 + 0.55, 0.0);
                if (fArray2[0][0] != 0.0f) {
                    GL11.glRotatef(fArray2[0][0] * 57.29578f, 1.0f, 0.0f, 0.0f);
                }
                GL11.glBegin(3);
                GL11.glVertex3d(0.0, 0.0, 0.0);
                GL11.glVertex3d(0.0, 0.3, 0.0);
                GL11.glEnd();
                GL11.glPopMatrix();
                GL11.glPopMatrix();
                GL11.glRotatef(entityPlayer.isSneaking() ? 25.0f : 0.0f, 1.0f, 0.0f, 0.0f);
                GL11.glTranslated(0.0, entityPlayer.isSneaking() ? -0.16175 : 0.0, entityPlayer.isSneaking() ? -0.48025 : 0.0);
                GL11.glPushMatrix();
                GL11.glTranslated(0.0, f2, 0.0);
                GL11.glBegin(3);
                GL11.glVertex3d(-0.125, 0.0, 0.0);
                GL11.glVertex3d(0.125, 0.0, 0.0);
                GL11.glEnd();
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glTranslated(0.0, f2, 0.0);
                GL11.glBegin(3);
                GL11.glVertex3d(0.0, 0.0, 0.0);
                GL11.glVertex3d(0.0, 0.55, 0.0);
                GL11.glEnd();
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glTranslated(0.0, (double)f2 + 0.55, 0.0);
                GL11.glBegin(3);
                GL11.glVertex3d(-0.375, 0.0, 0.0);
                GL11.glVertex3d(0.375, 0.0, 0.0);
                GL11.glEnd();
                GL11.glPopMatrix();
                GL11.glPopMatrix();
            }
            this.setupGl(false);
        }
        GL11.glPopMatrix();
    }

    private void setRender3DEvent(Render3DEvent marker19Impl7) {
        HUD cfr_ignored_0 = (HUD)Modules.HUD.getModule();
        Chams chams = (Chams)Modules.CHAMS.getModule();
        chams.getChamsHand().getColor().getRGB();
        for (EntityPlayer entityPlayer : this.getList()) {
            double d;
            double d2;
            Color color;
            int n;
            GL11.glPushMatrix();
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glShadeModel(7425);
            GL11.glDisable(3553);
            GL11.glEnable(2848);
            GL11.glDisable(2929);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            GL11.glHint(3154, 4354);
            if (this.minecraft.gameSettings.getNumber() == 0 && entityPlayer == this.minecraft.thePlayer) continue;
            GL11.glEnable(2929);
            GlStateManager.disableCull();
            GL11.glDisable(3553);
            GL11.glShadeModel(7425);
            GL11.glTranslated(-this.minecraft.getRenderManager().renderPosX, -this.minecraft.getRenderManager().renderPosY, -this.minecraft.getRenderManager().renderPosZ);
            double d3 = RenderUtils.interpolate(entityPlayer.posX, entityPlayer.lastTickPosX, marker19Impl7.getPartialTicks());
            double d4 = RenderUtils.interpolate(entityPlayer.posY, entityPlayer.lastTickPosY, marker19Impl7.getPartialTicks()) + (double)entityPlayer.height + (double)0.1f - (entityPlayer.isSneaking() ? 0.2 : 0.0);
            double d5 = RenderUtils.interpolate(entityPlayer.posZ, entityPlayer.lastTickPosZ, marker19Impl7.getPartialTicks());
            float f = entityPlayer.rotationPitch;
            GL11.glTranslated(d3, d4, d5);
            GL11.glRotatef(entityPlayer.getRotationYawHead(), 0.0f, -1.0f, 0.0f);
            GL11.glRotatef(f / 3.0f, 1.0f, 0.0f, 0.0f);
            GL11.glTranslated(0.0, 0.0, f / 270.0f);
            GL11.glEnable(2848);
            GL11.glLineWidth(1.0f);
            GL11.glBegin(2);
            long l = 0L;
            int n2 = 1;
            for (n = 0; n <= 360; n += n2) {
                color = new Color(Colors.getHudColor(l));
                RenderUtils.glColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 255));
                d2 = (Double)this.hatSize.getValue() * Math.cos((double)n * Math.PI / 180.0);
                d = (Double)this.hatSize.getValue() * Math.sin((double)n * Math.PI / 180.0);
                GL11.glVertex3d(d2, 0.0, d);
            }
            GL11.glEnd();
            GL11.glDisable(2848);
            GL11.glBegin(5);
            for (n = 0; n <= 360; n += n2) {
                color = new Color(Colors.getHudColor(l));
                RenderUtils.glColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (Integer)this.hatAlpha.getValue()));
                d2 = (Double)this.hatSize.getValue() * Math.cos((double)n * Math.PI / 180.0);
                d = (Double)this.hatSize.getValue() * Math.sin((double)n * Math.PI / 180.0);
                GL11.glVertex3d(d2, 0.0, d);
                GL11.glVertex3d(0.0, 0.3f, 0.0);
                l -= 20L;
            }
            GL11.glEnd();
            GL11.glTranslated(this.minecraft.getRenderManager().renderPosX, this.minecraft.getRenderManager().renderPosY, this.minecraft.getRenderManager().renderPosZ);
            GL11.glShadeModel(7424);
            GlStateManager.enableCull();
            GL11.glDisable(2929);
            GL11.glDepthMask(true);
            GL11.glEnable(2929);
            GL11.glDisable(2848);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        GL11.glPushMatrix();
        long l = 0L;
        for (EntityPlayer entityPlayer : this.getList()) {
            double d = RenderUtils.interpolate(entityPlayer.posX, entityPlayer.lastTickPosX, marker19Impl22.getPartialTicks());
            double d2 = RenderUtils.interpolate(entityPlayer.posY, entityPlayer.lastTickPosY, marker19Impl22.getPartialTicks());
            double d3 = RenderUtils.interpolate(entityPlayer.posZ, entityPlayer.lastTickPosZ, marker19Impl22.getPartialTicks());
            double d4 = entityPlayer.width / 1.5f;
            double d5 = (double)entityPlayer.height + 0.3;
            AxisAlignedBB axisAlignedBB = new AxisAlignedBB(d - d4, d2, d3 - d4, d + d4, d2 + d5, d3 + d4);
            List<Vector3d> list = Arrays.asList(new Vector3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ));
            this.minecraft.entityRenderer.setupCameraTransform(marker19Impl22.getPartialTicks(), 0);
            Vector4d vector4d = null;
            for (Vector3d vector3d : list) {
                vector3d = this.projectToScreen(marker19Impl22.getScaledResolution(), vector3d.x - this.minecraft.getRenderManager().viewerPosX, vector3d.y - this.minecraft.getRenderManager().viewerPosY, vector3d.z - this.minecraft.getRenderManager().viewerPosZ);
                if (vector3d == null || !(vector3d.z >= 0.0) || !(vector3d.z < 1.0)) continue;
                if (vector4d == null) {
                    vector4d = new Vector4d(vector3d.x, vector3d.y, vector3d.z, 0.0);
                }
                vector4d.x = Math.min(vector3d.x, vector4d.x);
                vector4d.y = Math.min(vector3d.y, vector4d.y);
                vector4d.z = Math.max(vector3d.x, vector4d.z);
                vector4d.w = Math.max(vector3d.y, vector4d.w);
            }
            this.minecraft.entityRenderer.setupOverlayRendering();
            if (vector4d != null) {
                float f = (float)vector4d.x;
                float f2 = (float)vector4d.y;
                float f3 = (float)vector4d.z;
                float f4 = (float)vector4d.w;
                float f5 = Math.abs(f4 - f2);
                float f6 = 1.0f;
                switch (this.minecraft.gameSettings.guiScale) {
                    case 0: {
                        f6 = 0.5f;
                        break;
                    }
                    case 1: {
                        f6 = 2.0f;
                        break;
                    }
                    case 3: {
                        f6 = 0.6666667f;
                    }
                }
                double[] dArray = GuiScaleUtil.scaleMouse(f, f2);
                double[] dArray2 = GuiScaleUtil.scaleMouse(f3, f4);
                double[] dArray3 = new double[]{dArray[0] * 2.0, dArray[1] * 2.0, dArray2[0] * 2.0, dArray2[1] * 2.0};
                if (this.pESPFilter.contains("Name")) {
                    this.drawNameTag(f6, dArray3, entityPlayer, l);
                }
                if (this.pESPFilter.contains("Box")) {
                    if (this.pESPBoxColorMode.checkText2("Static")) {
                        if (this.pESPBoxStyle.checkText2("Corner")) {
                            RenderUtils.draw2DBox((double)f, (double)f2, (double)f3, (double)f4, 2.0f, true, this.pESPBoxMode.checkText2("Bordered"), (int)this.pESPBoxColor.getValue());
                        } else {
                            this.drawBox(f, f2, f3, f4, this.pESPBoxColor.getColor(), this.pESPBoxMode.checkText2("Bordered"));
                        }
                    } else if (this.pESPBoxColorMode.checkText2("Team")) {
                        RenderUtils.draw2DBox((double)f, (double)f2, (double)f3, (double)f4, 2.0f, this.pESPBoxStyle.checkText2("Corner"), this.pESPBoxMode.checkText2("Bordered"), TeamUtils.getTeamColor(entityPlayer).getRGB());
                    } else if (this.pESPBoxColorMode.checkText2("Synced")) {
                        if (this.pESPBoxColorState.checkText2("Static")) {
                            RenderUtils.draw2DBox((double)f, (double)f2, (double)f3, (double)f4, 2.0f, this.pESPBoxStyle.checkText2("Corner"), this.pESPBoxMode.checkText2("Bordered"), Colors.getHudColor(l));
                        } else {
                            RenderUtils.draw2DBox((double)f, (double)f2, (double)f3, (double)f4, 2.0f, this.pESPBoxStyle.checkText2("Corner"), this.pESPBoxMode.checkText2("Bordered"));
                        }
                    }
                }
                if (this.pESPFilter.contains("Health")) {
                    this.drawHealthBar(f, f2, f4, f5, f6, entityPlayer);
                }
                if (this.pESPFilter.contains("Armor")) {
                    this.drawArmor(dArray3, f6, entityPlayer);
                }
                if (this.pESPFilter.contains("Held Item")) {
                    this.drawHeldItem(dArray3, f6, entityPlayer);
                }
            }
            l -= 360L;
        }
        this.doubleValue = this.minecraft.gameSettings.getNumber();
        GL11.glPopMatrix();
    }

    private void drawNameTag(float f, double[] dArray, EntityPlayer entityPlayer, long l) {
        float f2 = 0.5f * f;
        GL11.glScalef(f2, f2, f2);
        double d = Math.abs(dArray[2] - dArray[0]);
        int rgb = this.color4.getRGB();
        if (this.novoline.getRelationManager().checkText2(entityPlayer.getName().toLowerCase(), RelationType.TARGET)) {
            rgb = this.red.getRGB();
        } else if (this.novoline.getRelationManager().checkText2(entityPlayer.getName().toLowerCase(), RelationType.FRIEND)) {
            rgb = this.cyan.getRGB();
        } else if (this.pESPNameColorType.checkText2("Team")) {
            rgb = TeamUtils.getTeamColor(entityPlayer).getRGB();
        } else if (this.pESPNameColorType.checkText2("Static")) {
            rgb = this.pESPNameColor.getColor().getRGB();
        } else if (this.pESPNameColorType.checkText2("Synced")) {
            rgb = Colors.getHudColor(l);
        }
        StringBuilder stringBuilder = new StringBuilder(entityPlayer.getName());
        if (Novoline.getInstance().isUnusedState()) {
            for (String string : this.list) {
                String[] stringArray = string.split(":");
                if (stringArray.length <= 1) continue;
                String string2 = stringArray[0];
                String string3 = stringArray[1];
                if (!entityPlayer.getName().equals(string3)) continue;
                stringBuilder.append(" \u00a77(\u00a7b").append(string2).append("\u00a77)\u00a7r");
            }
        }
        float f3 = (float)(this.getFontHeight() * 2) - (float)(this.getFontHeight() / 2);
        float f4 = (float)(dArray[0] + d / 2.0 - (double)(this.getStringWidth(stringBuilder.toString()) / 2));
        double d2 = f4 - 2.0f;
        double d3 = (float)dArray[1] - f3 - 2.0f;
        double d4 = f4 + (float)this.getStringWidth(stringBuilder.toString()) + 1.0f;
        double d5 = dArray[1] - (double)f3 + (double)this.getFontHeight() + 1.0;
        int n2 = this.minecraft.displayWidth / 2;
        int n3 = this.minecraft.displayHeight / 2;
        if (this.minecraft.gameSettings.guiScale == 3 && !this.minecraft.isFullScreen()) {
            n2 = (int)((double)n2 * 1.5);
            n3 = (int)((double)n3 * 1.5);
        }
        if (ServerUtils.isPlaying(HypixelGame.UHC) && dArray[0] < (double)n2 && dArray[2] > (double)n2 && dArray[1] < (double)n3 && dArray[3] > (double)n3) {
            String string = "Click for Teleport";
            int n = this.getStringWidth(string);
            int n5 = this.getStringWidth(stringBuilder.toString());
            this.drawString(string + "", f4 + (float)((n5 - n) / 2), (float)(dArray[1] - (double)f3 - 12.0), 0xFFFFFF);
            if (Mouse.isButtonDown(2)) {
                if (!this.flag) {
                    this.minecraft.thePlayer.handleChatInput(".tp " + entityPlayer.getName());
                    this.flag = true;
                }
            } else {
                this.flag = false;
            }
        }
        if ((Integer)this.bgTransparency.getValue() < 255) {
            RenderUtils.drawRect(d2, d3, d4, d5, new Color(0, 0, 0, 255 - (Integer)this.bgTransparency.getValue()).getRGB());
        }
        this.drawString(stringBuilder.toString(), f4, (float)dArray[1] - f3, rgb);
        GL11.glScaled(1.0f / f2, 1.0f / f2, 1.0f / f2);
    }

    private void drawString(String string, double d, double d2, int n) {
        if (this.font.checkText2("Client")) {
            PosteramaFont.FAMILY.ofSize(25).drawOutlinedString((CharSequence)string, d, d2, n, 1.5f);
        } else {
            this.minecraft.standardGalacticFontRenderer.drawString(string, (float)d, (float)d2, n, true);
        }
    }

    private void drawArmor(double[] dArray, float f, EntityPlayer entityPlayer) {
        if (entityPlayer.inventory.armorInventory[0] != null || entityPlayer.inventory.armorInventory[1] != null || entityPlayer.inventory.armorInventory[2] != null || entityPlayer.inventory.armorInventory[3] != null) {
            float f2 = 0.0f;
            if (this.minecraft.theWorld != null) {
                GL11.glPushMatrix();
                GL11.glRotatef(-30.0f, 0.0f, 1.0f, 0.0f);
                GL11.glRotatef(165.0f, 1.0f, 0.0f, 0.0f);
                RenderHelper.enableStandardItemLighting();
                GL11.glPopMatrix();
            }
            ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
            for (ItemStack itemStack : entityPlayer.inventory.armorInventory) {
                if (itemStack == null) continue;
                arrayList.add(itemStack);
            }
            Collections.reverse(arrayList);
            GlStateManager.disableAlpha();
            GlStateManager.clear(256);
            GlStateManager.enableBlend();
            this.minecraft.getRenderItem().zLevel = -150.0f;
            GL11.glScalef(0.5f * f, 0.5f * f, 0.5f * f);
            for (ItemStack itemStack : arrayList) {
                this.minecraft.getRenderItem().handleItemStack(itemStack, (float)dArray[2] + 2.0f, (float)dArray[1] + f2 - this.minecraft.thePlayer.getDistanceToEntity(entityPlayer) * 0.053f);
                f2 = (float)((double)f2 + Math.abs(dArray[3] - dArray[1]) / 4.0);
            }
            GlStateManager.disableDepth();
            GlStateManager.disableLighting();
            GlStateManager.enableDepth();
            GL11.glScalef(1.0f / (0.5f * f), 1.0f / (0.5f * f), 1.0f / (0.5f * f));
            this.minecraft.getRenderItem().zLevel = 0.0f;
            GlStateManager.enableBlend();
            GlStateManager.enableAlpha();
        }
    }

    @EventTarget
    public void onPlayerModelPose(PlayerModelPoseEvent modelPlayerHolder) {
        if (((List)this.pESPFilter.getValue()).contains("Skeleton")) {
            ModelPlayer modelPlayer = modelPlayerHolder.getModelPlayer();
            this.weakHashMap.put((EntityPlayer)modelPlayerHolder.getEntity(), new float[][]{{modelPlayer.bipedHead.rotateAngleX, modelPlayer.bipedHead.rotateAngleY, modelPlayer.bipedHead.rotateAngleZ}, {modelPlayer.bipedRightArm.rotateAngleX, modelPlayer.bipedRightArm.rotateAngleY, modelPlayer.bipedRightArm.rotateAngleZ}, {modelPlayer.bipedLeftArm.rotateAngleX, modelPlayer.bipedLeftArm.rotateAngleY, modelPlayer.bipedLeftArm.rotateAngleZ}, {modelPlayer.bipedRightLeg.rotateAngleX, modelPlayer.bipedRightLeg.rotateAngleY, modelPlayer.bipedRightLeg.rotateAngleZ}, {modelPlayer.bipedLeftLeg.rotateAngleX, modelPlayer.bipedLeftLeg.rotateAngleY, modelPlayer.bipedLeftLeg.rotateAngleZ}});
        }
    }

    private int getFontHeight() {
        return this.font.checkText2("Client") ? PosteramaFont.FAMILY.ofSize(25).getHeight() : this.minecraft.standardGalacticFontRenderer.getHeight();
    }

    public ColorValue getPESPBoxColor() {
        return this.pESPBoxColor;
    }

    private Vector3d projectToScreen(ScaledResolution scaledResolution, double d, double d2, double d3) {
        GL11.glGetFloat(2982, this.floatBuffer2);
        GL11.glGetFloat(2983, this.floatBuffer3);
        GL11.glGetInteger(2978, this.intBuffer);
        if (GLU.gluProject((float)d, (float)d2, (float)d3, this.floatBuffer2, this.floatBuffer3, this.intBuffer, this.floatBuffer)) {
            return new Vector3d(this.floatBuffer.get(0) / (float)scaledResolution.getScaleFactor(), ((float)Display.getHeight() - this.floatBuffer.get(1)) / (float)scaledResolution.getScaleFactor(), this.floatBuffer.get(2));
        }
        return null;
    }

    private boolean isNotInWorldList(EntityPlayer entityPlayer) {
        return !this.minecraft.theWorld.getPlayerEntities().contains(entityPlayer);
    }

    private void setupGl(boolean bl) {
        if (bl) {
            GL11.glDisable(2848);
            GL11.glDisable(2929);
            GL11.glDisable(3553);
        } else {
            GL11.glEnable(3553);
            GL11.glEnable(2929);
        }
        GL11.glDepthMask(!bl);
    }

    public PlayerESP(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
        super(moduleManager, moduleCategory, name, displayName);
        this.intBuffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asIntBuffer();
        this.floatBuffer2 = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.floatBuffer3 = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.floatBuffer = ByteBuffer.allocateDirect(4 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.pESPFilter = MultiSelectValue.of("Health").withAcceptableValues((String[])new String[]{"Health", "Armor", "Box", "Name", "Skeleton", "Held Item", "China Hat"});
        this.pESPHurtTime = BooleanValue.createBooleanValue(false);
        this.pESPBoxColor = ColorValue.createColorValue(-7697665);
        this.pESPNameColor = ColorValue.createColorValue(new Color(245, 255, 94).getRGB());
        this.pESPHColor1 = ColorValue.createColorValue(new Color(18, 255, 93).getRGB());
        this.pESPHColor2 = ColorValue.createColorValue(new Color(241, 42, 42).getRGB());
        this.pESPBoxMode = StringValue.createStringValue("Bordered").computeStringValue("Basic", "Bordered");
        this.pESPBoxColorMode = StringValue.createStringValue("Static").computeStringValue("Team", "Static", "Synced");
        this.pESPBoxColorState = StringValue.createStringValue("Static").computeStringValue("Static", "Dynamic");
        this.pESPBoxStyle = StringValue.createStringValue("Full").computeStringValue("Full", "Corner");
        this.pESPHealthMode = StringValue.createStringValue("Hearts").computeStringValue("Hearts", "HP", "Percentage");
        this.pESPHealthColorMode = StringValue.createStringValue("HP Based").computeStringValue("HP Based", "Gradient");
        this.pESPHealthGradientLength = StringValue.createStringValue("Absolute").computeStringValue("Absolute", "Relative");
        this.pESPNameColorType = StringValue.createStringValue("Team").computeStringValue("Team", "Static", "Synced");
        this.pESPOnlyTargets = BooleanValue.createBooleanValue(false);
        this.bgTransparency = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(0)).maximum(255);
        this.hatAlpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(150).minimum(50)).maximum(255);
        this.hatSize = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(0.6).minimum(0.6)).maximum(2.0);
        this.font = StringValue.createStringValue("Vanilla").computeStringValue("Vanilla", "Client");
        this.doubleValue = this.minecraft.gameSettings.getNumber();
        ModuleSettings.register(new ModuleSetting("PESP_FILTER", "Filter", SettingType.SELECTBOX, (Module)this, this.pESPFilter));
        ModuleSettings.register(new ModuleSetting("PESP_FONT", "Font", SettingType.COMBOBOX, (Module)this, this.font, () -> this.pESPFilter.contains("Name") || this.pESPFilter.contains("Held Item")));
        ModuleSettings.register(new ModuleSetting("PESP_HAT_ALPHA", "Hat Alpha", SettingType.SLIDER, (Module)this, this.hatAlpha, 5.0, () -> this.pESPFilter.contains("China Hat")));
        ModuleSettings.register(new ModuleSetting("PESP_HAT_SIZE", "Hat Size", SettingType.SLIDER, (Module)this, this.hatSize, 0.1, () -> this.pESPFilter.contains("China Hat")));
        ModuleSettings.register(new ModuleSetting("HEALTH_DISPLAY_MODE", "Health", SettingType.COMBOBOX, (Module)this, this.pESPHealthMode, () -> ((List)this.pESPFilter.getValue()).contains("Health")));
        ModuleSettings.register(new ModuleSetting("HEALTH_COLOR_MODE", "Health Color", SettingType.COMBOBOX, (Module)this, this.pESPHealthColorMode, () -> ((List)this.pESPFilter.getValue()).contains("Health")));
        ModuleSettings.register(new ModuleSetting("HEALTH_GRADIENT_LENGTH", "Gradient Length", SettingType.COMBOBOX, (Module)this, this.pESPHealthGradientLength, () -> ((String)this.pESPHealthColorMode.getValue()).contains("Gradient")));
        ModuleSettings.register(new ModuleSetting("HEALTH_COLOR_ONE", "Color One", SettingType.COLOR_PICKER, (Module)this, this.pESPHColor1, null, () -> ((List)this.pESPFilter.getValue()).contains("Health") && ((String)this.pESPHealthColorMode.getValue()).equals("Gradient")));
        ModuleSettings.register(new ModuleSetting("HEALTH_COLOR_TWO", "Color Two", SettingType.COLOR_PICKER, (Module)this, this.pESPHColor2, null, () -> ((List)this.pESPFilter.getValue()).contains("Health") && ((String)this.pESPHealthColorMode.getValue()).equals("Gradient")));
        ModuleSettings.register(new ModuleSetting("BOX_MODE", "Box mode", SettingType.COMBOBOX, (Module)this, this.pESPBoxMode, () -> ((List)this.pESPFilter.getValue()).contains("Box")));
        ModuleSettings.register(new ModuleSetting("BOX_MODE", "Box Style", SettingType.COMBOBOX, (Module)this, this.pESPBoxStyle, () -> ((List)this.pESPFilter.getValue()).contains("Box")));
        ModuleSettings.register(new ModuleSetting("BOX_COLOR_MODE", "Box Color", SettingType.COMBOBOX, (Module)this, this.pESPBoxColorMode, () -> ((List)this.pESPFilter.getValue()).contains("Box")));
        ModuleSettings.register(new ModuleSetting("BOX_COLOR_STATE", "Box Color State", SettingType.COMBOBOX, (Module)this, this.pESPBoxColorState, () -> ((List)this.pESPFilter.getValue()).contains("Box") && this.pESPBoxColorMode.checkText2("Synced")));
        ModuleSettings.register(new ModuleSetting("BOX_COLOR", "Color", SettingType.COLOR_PICKER, (Module)this, this.pESPBoxColor, null, () -> ((List)this.pESPFilter.getValue()).contains("Box") && !this.pESPBoxColorMode.checkText2("Team")));
        ModuleSettings.register(new ModuleSetting("PESP-ONLYTARGETS", "Targets Only", SettingType.CHECKBOX, (Module)this, this.pESPOnlyTargets));
        ModuleSettings.register(new ModuleSetting("PESP-HT", "HurtTime Check", SettingType.CHECKBOX, (Module)this, this.pESPHurtTime, () -> ((List)this.pESPFilter.getValue()).contains("Box")));
        ModuleSettings.register(new ModuleSetting("PEST-TRANSPARENCY", "Transparency", SettingType.SLIDER, (Module)this, this.bgTransparency, 5.0, () -> ((List)this.pESPFilter.getValue()).contains("Name")));
        ModuleSettings.register(new ModuleSetting("NAME_COLOR_MODE", "Name Color", SettingType.COMBOBOX, (Module)this, this.pESPNameColorType, () -> ((List)this.pESPFilter.getValue()).contains("Name")));
        ModuleSettings.register(new ModuleSetting("NAME_COLOR", "Color", SettingType.COLOR_PICKER, (Module)this, this.pESPNameColor, null, () -> ((List)this.pESPFilter.getValue()).contains("Name") && ((String)this.pESPNameColorType.getValue()).equals("Static")));
    }

    public static double interpolate(double d, double d2, double d3) {
        return d2 + (d - d2) * d3;
    }

    private void drawBox(float f, float f2, float f3, float f4, Color color, boolean bl) {
        float f5 = f3 - f;
        float f6 = f4 - f2;
        RoundedBorderShaderHolder.get(RoundedBorderShaderHolder.INSTANCE).draw((double)f, (double)f2, (double)f5, (double)f6, 0.0, 0.0, 4.0, new Color(0, 0, 0, 0), new Color(0, 0, 0, color.getAlpha()));
        RoundedBorderShaderHolder.get(RoundedBorderShaderHolder.INSTANCE).draw((double)(f + 0.5f), (double)(f2 + 0.5f), (double)(f5 - 1.0f), (double)(f6 - 1.0f), 0.0, 0.0, 2.0, new Color(0, 0, 0, 0), color);
    }
}

