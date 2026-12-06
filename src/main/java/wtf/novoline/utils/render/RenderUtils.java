/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.utils.render;

import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.Modules;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.Sys;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.visuals.HUD;

public final class RenderUtils {
    private static Minecraft minecraft = Minecraft.getMinecraft();
    private static final char[] OBFUSCATION_CHARS = new char[]{'a', '1', 'c', '3', 'e', '5', 'g', '7'};
    private static double ringHeight = 0.0;
    private static double ringTrailHeight = 0.0;
    private static int ringAlpha = 150;
    private static float animatedHealth = 0.0f;
    private static final Frustum FRUSTUM = new Frustum();
    private static final ResourceLocation BEACON_BEAM = new ResourceLocation("textures/entity/beacon_beam.png");
    private static boolean ringDescending;
    public static double doubleValue4;

    public static void drawChevron(double d, double d2, float f, int n, double d3, double d4) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GL11.glLineWidth(f);
        RenderUtils.glColor(new Color(n));
        GL11.glBegin(3);
        GL11.glVertex2d(d + -Math.sin(Math.toRadians(d4 - 90.0)) * (d3 / 2.0), d2 + Math.cos(Math.toRadians(d4 - 90.0)) * (d3 / 2.0));
        GL11.glVertex2d(d + -Math.sin(Math.toRadians(d4)) * (d3 / 2.0), d2 + Math.cos(Math.toRadians(d4)) * (d3 / 2.0));
        GL11.glVertex2d(d + -Math.sin(Math.toRadians(d4 + 90.0)) * (d3 / 2.0), d2 + Math.cos(Math.toRadians(d4 + 90.0)) * (d3 / 2.0));
        GL11.glEnd();
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawRoundedRect(double d, double d2, double d3, double d4, double d5, int n) {
        RenderUtils.drawRoundedRectWithOutline(d, d2, d3, d4, d5, 1.0f, n, 0);
    }

    public static int[] getChromaRgb(ColorValue numberValueSubSub) {
        double d = Math.ceil(System.currentTimeMillis() - 15L) / 20.0;
        int n = 80;
        float f = (double)((float)((d %= 360.0) / 360.0)) < 0.5 ? -((float)(d / 360.0)) : (float)(d / 360.0);
        float[] fArray = numberValueSubSub.toHsb();
        Color color = Color.getHSBColor(f, fArray[1], fArray[2]);
        return new int[]{color.getRed(), color.getGreen(), color.getBlue()};
    }

    public static void drawOutlinedCircle(double d, double d2, double d3, float f, int n, int n2) {
        int n3;
        GL11.glPushMatrix();
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3553);
        RenderUtils.glColor(n);
        GL11.glBegin(6);
        for (n3 = 0; n3 <= 360; ++n3) {
            GL11.glVertex2d(d + (double)MathHelper.calculateAmount((double)n3 * Math.PI / 180.0) * d3, d2 + (double)MathHelper.calculateAmount2((double)n3 * Math.PI / 180.0) * d3);
        }
        GL11.glEnd();
        GL11.glLineWidth(f);
        GL11.glBegin(3);
        RenderUtils.glColor(n2);
        for (n3 = 0; n3 <= 360; ++n3) {
            GL11.glVertex2d(d - Math.sin((double)n3 * Math.PI / 180.0) * d3, d2 + Math.cos((double)n3 * Math.PI / 180.0) * d3);
        }
        GL11.glEnd();
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GlStateManager.disableBlend();
        GL11.glPopMatrix();
    }

    public static Vector4d getScreenBounds(Entity entity, int n) {
        float f = RenderUtils.minecraft.timer.renderPartialTicks;
        double d = RenderUtils.interpolate(entity.posX, entity.lastTickPosX, f);
        double d2 = RenderUtils.interpolate(entity.posY, entity.lastTickPosY, f);
        double d3 = RenderUtils.interpolate(entity.posZ, entity.lastTickPosZ, f);
        double d4 = ((double)entity.width + 0.2) * 0.5;
        double d5 = (double)entity.height + (entity.isSneaking() ? -0.3 : 0.2) + 0.05;
        AxisAlignedBB axisAlignedBB = new AxisAlignedBB(d - d4, d2, d3 - d4, d + d4, d2 + d5, d3 + d4);
        List<Vector3d> list = Arrays.asList(new Vector3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ));
        Vector4d vector4d = null;
        for (Vector3d vector3d : list) {
            vector3d = RenderUtils.projectToScreen(n, vector3d.x - RenderUtils.minecraft.getRenderManager().viewerPosX, vector3d.y - RenderUtils.minecraft.getRenderManager().viewerPosY, vector3d.z - RenderUtils.minecraft.getRenderManager().viewerPosZ);
            if (vector3d == null || !(vector3d.z >= 0.0) || !(vector3d.z < 1.0)) continue;
            if (vector4d == null) {
                vector4d = new Vector4d(vector3d.x, vector3d.y, vector3d.z, 0.0);
            }
            vector4d.x = Math.min(vector3d.x, vector4d.x);
            vector4d.y = Math.min(vector3d.y, vector4d.y);
            vector4d.z = Math.max(vector3d.x, vector4d.z);
            vector4d.w = Math.max(vector3d.y, vector4d.w);
        }
        return vector4d;
    }

    public static void drawGradientRoundedRectOutline(double d, double d2, double d3, double d4, double d5, float f, int[] nArray, long l) {
        int n;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glLineWidth(f);
        GL11.glBegin(3);
        HUD cfr_ignored_0 = (HUD)Modules.HUD.getModule();
        long l2 = 0L;
        for (n = 0; n <= 90; n += 3) {
            RenderUtils.glColor(Colors.fade(nArray[0], nArray[1], l2));
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * (d5 * -1.0));
            l2 -= l;
        }
        n = (int)(d2 + d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * (d5 * -1.0)) + 1;
        while ((double)n < d7 - d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * (d5 * -1.0)) {
            RenderUtils.glColor(Colors.fade(nArray[0], nArray[1], l2));
            GL11.glVertex2d(d, n);
            l2 -= l;
            ++n;
        }
        for (n = 90; n <= 180; n += 3) {
            RenderUtils.glColor(Colors.fade(nArray[0], nArray[1], l2));
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * (d5 * -1.0));
            l2 -= l;
        }
        n = (int)(d + d5 + (double)MathHelper.calculateAmount(Math.PI) * (d5 * -1.0)) + 1;
        while ((double)n < d6 - d5 + (double)MathHelper.calculateAmount(0.0) * d5) {
            RenderUtils.glColor(Colors.fade(nArray[0], nArray[1], l2));
            GL11.glVertex2d(n, d7);
            l2 -= l;
            ++n;
        }
        for (n = 0; n <= 90; n += 3) {
            RenderUtils.glColor(Colors.fade(nArray[0], nArray[1], l2));
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * d5);
            l2 += l;
        }
        n = (int)(d7 - d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * d5);
        while ((double)n > d2 + d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * d5) {
            RenderUtils.glColor(Colors.fade(nArray[0], nArray[1], l2));
            GL11.glVertex2d(d + d3, n);
            l2 += l;
            --n;
        }
        for (n = 90; n <= 180; n += 3) {
            RenderUtils.glColor(Colors.fade(nArray[0], nArray[1], l2));
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * d5);
            l2 += l;
        }
        n = (int)(d6 - d5 + (double)MathHelper.calculateAmount(Math.PI) * d5);
        while ((double)n > d + d5 + (double)MathHelper.sin(0.0f) * (d5 * -1.0) - 1.0) {
            RenderUtils.glColor(Colors.fade(nArray[0], nArray[1], l2));
            GL11.glVertex2d(n, d2);
            l2 += l;
            --n;
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawHorizontalGradient(float f, float f2, float f3, float f4, int n, int n2) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GL11.glShadeModel(7425);
        GL11.glBegin(7);
        RenderUtils.setColor(n);
        GL11.glVertex2f(f, f2);
        GL11.glVertex2f(f, f4);
        RenderUtils.setColor(n2);
        GL11.glVertex2f(f3, f4);
        GL11.glVertex2f(f3, f2);
        GL11.glEnd();
        GL11.glShadeModel(7424);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawRainbowArc(double d, double d2, double d3, float f, int n, long l) {
        GL11.glPushMatrix();
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3553);
        GL11.glLineWidth(f);
        GL11.glBegin(3);
        int n2 = 0;
        for (int i = 0; i <= n; ++i) {
            RenderUtils.glColor(Colors.getHudColor((long)n2));
            GL11.glVertex2d(d - Math.sin((double)i * Math.PI / 180.0) * d3, d2 + Math.cos((double)i * Math.PI / 180.0) * d3);
            n2 = (int)((long)n2 - l);
        }
        GL11.glEnd();
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GlStateManager.disableBlend();
        GL11.glPopMatrix();
    }

    public static void drawMicrosoftLogoWithBackground(double d, double d2, int n) {
        RenderUtils.drawRect(d, d2, d + (double)(n * 2) + 0.5, d2 + (double)(n * 2) + 0.5, Colors.WHITE.getColor());
        RenderUtils.drawRect(d, d2, d + (double)n, d2 + (double)n, Colors.rgba(242, 80, 35, 255));
        RenderUtils.drawRect(d + (double)n + 0.5, d2, d + (double)(n * 2) + 0.5, d2 + (double)n, Colors.rgba(124, 187, 0, 255));
        RenderUtils.drawRect(d, d2 + (double)n + 0.5, d + (double)n, d2 + (double)(n * 2) + 0.5, Colors.rgba(1, 163, 240, 255));
        RenderUtils.drawRect(d + (double)n + 0.5, d2 + (double)n + 0.5, d + (double)(n * 2) + 0.5, d2 + (double)(n * 2) + 0.5, Colors.rgba(255, 184, 2, 255));
    }

    public static void ellipseSectorVertices(double d, double d2, double d3, double d4, double d5, double d6) {
        double d7;
        if (d3 > d4) {
            d7 = d4;
            d4 = d3;
            d3 = d7;
        }
        GL11.glEnable(2848);
        GL11.glBegin(6);
        GL11.glVertex2d(d, d2);
        for (d7 = d4; d7 >= d3; d7 -= 4.0) {
            double d8 = Math.cos(d7 * Math.PI / 180.0) * d5;
            double d9 = Math.sin(d7 * Math.PI / 180.0) * d6;
            GL11.glVertex2d(d + d8, d2 + d9);
        }
        GL11.glVertex2d(d, d2);
        GL11.glEnd();
    }

    public static void drawTrapezoid(double d, double d2, double d3, double d4, Color color, double d5) {
        RenderUtils.glColor(color);
        GL11.glPushMatrix();
        GlStateManager.disableTexture2D();
        GL11.glEnable(2881);
        GL11.glPolygonMode(1032, 6914);
        GL11.glBegin(9);
        GL11.glVertex2d(d + d5, d2);
        GL11.glVertex2d(d, d2 + d4);
        GL11.glVertex2d(d + d3 - d5, d2 + d4);
        GL11.glVertex2d(d + d3, d2);
        GL11.glEnd();
        GL11.glDisable(2881);
        GlStateManager.enableTexture2D();
        GL11.glPopMatrix();
    }

    public static void drawArc(double d, double d2, double d3, float f, int n, int n2) {
        GL11.glPushMatrix();
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3553);
        GL11.glLineWidth(f);
        GL11.glBegin(3);
        RenderUtils.glColor(n2);
        for (int i = 0; i <= n; ++i) {
            GL11.glVertex2d(d - Math.sin((double)i * Math.PI / 180.0) * d3, d2 + Math.cos((double)i * Math.PI / 180.0) * d3);
        }
        GL11.glEnd();
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GlStateManager.disableBlend();
        GL11.glPopMatrix();
    }

    public static void drawBorderedRect(float f, float f2, float f3, float f4, float f5, int n, int n2) {
        RenderUtils.drawRect(f, f2, f3, f4, n2);
        float f6 = (float)(n >> 24 & 0xFF) / 255.0f;
        float f7 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f8 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f9 = (float)(n & 0xFF) / 255.0f;
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glBlendFunc(770, 771);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GL11.glColor4f(f7, f8, f9, f6);
        GL11.glLineWidth(f5);
        GL11.glBegin(1);
        GL11.glVertex2d(f, f2);
        GL11.glVertex2d(f, f4);
        GL11.glVertex2d(f3, f4);
        GL11.glVertex2d(f3, f2);
        GL11.glVertex2d(f, f2);
        GL11.glVertex2d(f3, f2);
        GL11.glVertex2d(f, f4);
        GL11.glVertex2d(f3, f4);
        GL11.glEnd();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glPopMatrix();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 255.0f);
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
    }

    public static void drawRoundedRectWithOutline(double d, double d2, double d3, double d4, double d5, float f, int n, int n2) {
        int n3;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        RenderUtils.glColor(n);
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glBegin(9);
        for (n3 = 0; n3 <= 90; ++n3) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n3 * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n3 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n3 = 90; n3 <= 180; ++n3) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n3 * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n3 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n3 = 0; n3 <= 90; ++n3) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n3 * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n3 * (Math.PI / 180)) * d5);
        }
        for (n3 = 90; n3 <= 180; ++n3) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n3 * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n3 * (Math.PI / 180)) * d5);
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        RenderUtils.drawRoundedRectOutline(d, d2, d3, d4, d5, f, n2);
    }

    public static void drawCircleSector(double d, double d2, double d3, double d4, double d5, int n) {
        RenderUtils.drawEllipseSector(d, d2, d3, d4, d5, d5, n);
    }

    public static void drawArc(double d, double d2, double d3, double d4, double d5, float f, int n) {
        double d6;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        RenderUtils.glColor(n);
        if (d3 > d4) {
            d6 = d4;
            d4 = d3;
            d3 = d6;
        }
        GL11.glLineWidth(f);
        GL11.glEnable(2848);
        GL11.glBegin(3);
        for (d6 = d3; d6 <= d4; d6 += 2.0) {
            double d7 = Math.cos(d6 * Math.PI / 180.0) * d5;
            double d8 = Math.sin(d6 * Math.PI / 180.0) * d5;
            GL11.glVertex2d(d + d7, d2 + d8);
        }
        GL11.glEnd();
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void renderItem(ItemStack itemStack, float f, float f2) {
        GL11.glPushMatrix();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld != null) {
            GL11.glPushMatrix();
            GL11.glRotatef(-30.0f, 0.0f, 1.0f, 0.0f);
            GL11.glRotatef(165.0f, 1.0f, 0.0f, 0.0f);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
        }
        GL11.glPushMatrix();
        GlStateManager.disableAlpha();
        GlStateManager.clear(256);
        minecraft.getRenderItem().zLevel = -150.0f;
        minecraft.getRenderItem().handleItemStack(itemStack, f, f2);
        minecraft.getRenderItem().zLevel = 0.0f;
        GlStateManager.enableBlend();
        float f3 = 0.5f;
        GL11.glScalef(f3, f3, f3);
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.enableDepth();
        GL11.glScalef(2.0f, 2.0f, 2.0f);
        GlStateManager.enableAlpha();
        GL11.glPopMatrix();
        GL11.glPopMatrix();
    }

    public static void drawRoundedRectWithGradientOutline(double d, double d2, double d3, double d4, double d5, float f, int n, int[] nArray, long l) {
        int n2;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        RenderUtils.glColor(n);
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glBegin(9);
        for (n2 = 0; n2 <= 90; ++n2) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n2 = 90; n2 <= 180; ++n2) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n2 = 0; n2 <= 90; ++n2) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * d5);
        }
        for (n2 = 90; n2 <= 180; ++n2) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * d5);
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        RenderUtils.drawGradientRoundedRectOutline(d, d2, d3, d4, d5, f, nArray, l);
    }

    public static void drawEllipseSector(double d, double d2, double d3, double d4, double d5, double d6, int n) {
        GlStateManager.color(0.0f, 0.0f, 0.0f, 1.0f);
        GL11.glColor4f(0.0f, 0.0f, 0.0f, 0.0f);
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        RenderUtils.setColor(n);
        RenderUtils.ellipseSectorVertices(d, d2, d3, d4, d5, d6);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawFilledCircleF(float f, float f2, float f3, int n) {
        float f4 = (float)(n >> 24 & 0xFF) / 255.0f;
        float f5 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f6 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f7 = (float)(n & 0xFF) / 255.0f;
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glBlendFunc(770, 771);
        GL11.glColor4f(f5, f6, f7, f4);
        GL11.glBegin(6);
        for (int i = 0; i <= 360; ++i) {
            GL11.glVertex2d(f + MathHelper.sin((float)i * (float)Math.PI / 180.0f) * f3, f2 + MathHelper.cos((float)i * (float)Math.PI / 180.0f) * f3);
        }
        GL11.glEnd();
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawAccentPanel(double d, double d2, double d3, double d4, int n, int n2, GlowShader framebufferHolder2, int n3, int n4) {
        if (framebufferHolder2 != null) {
            StencilUtil.beginWrite(false);
            RenderUtils.drawRect(d, d2, d + d3, d2 + d4, Colors.BLACK.getColor());
            StencilUtil.beginRead(false);
            framebufferHolder2.handleNumber(n3, (int)(1.5686274509803921 * (double)n4), true, () -> RenderUtils.drawRainbowBar(d, d2 - 1.5, d3, 3.0, n2), null);
            GL11.glDisable(2960);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
        }
        RenderUtils.drawRect(d, d2, d + d3, d2 + d4, n);
        RenderUtils.drawRainbowBar(d, d2 - 1.5, d3, 1.5, n2);
    }

    public static void drawBorderedRect(double d, double d2, double d3, double d4, float f, int n, int n2) {
        RenderUtils.drawRect(d, d2, d3, d4, n2);
        float f2 = (float)(n >> 24 & 0xFF) / 255.0f;
        float f3 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f4 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f5 = (float)(n & 0xFF) / 255.0f;
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glBlendFunc(770, 771);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GL11.glColor4f(f3, f4, f5, f2);
        GL11.glLineWidth(f);
        GL11.glBegin(1);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d, d4);
        GL11.glVertex2d(d3, d4);
        GL11.glVertex2d(d3, d2);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d3, d2);
        GL11.glVertex2d(d, d4);
        GL11.glVertex2d(d3, d4);
        GL11.glEnd();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glPopMatrix();
        GL11.glColor4f(255.0f, 1.0f, 1.0f, 255.0f);
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
    }

    public static void glColor(Color color) {
        float f = (float)(color.getRGB() >> 24 & 0xFF) / 255.0f;
        float f2 = (float)(color.getRGB() >> 16 & 0xFF) / 255.0f;
        float f3 = (float)(color.getRGB() >> 8 & 0xFF) / 255.0f;
        float f4 = (float)(color.getRGB() & 0xFF) / 255.0f;
        GL11.glColor4f(f2, f3, f4, f);
    }

    public static void drawTrapezoidOutline(double d, double d2, double d3, double d4, Color color) {
        double d5 = d3 / 4.0;
        RenderUtils.glColor(color);
        GL11.glPushMatrix();
        GlStateManager.disableTexture2D();
        GL11.glEnable(2881);
        GL11.glPolygonMode(1032, 6914);
        GL11.glLineWidth(2.0f);
        GL11.glBegin(3);
        GL11.glVertex2d(d + d5, d2);
        GL11.glVertex2d(d, d2 + d4);
        GL11.glVertex2d(d + d3 - d5, d2 + d4);
        GL11.glVertex2d(d + d3, d2);
        GL11.glVertex2d(d + d5, d2);
        GL11.glEnd();
        GL11.glDisable(2881);
        GlStateManager.enableTexture2D();
        GL11.glPopMatrix();
    }

    public static void drawCornerBrackets(double d, double d2, double d3, double d4, double d5, Color color) {
        double d6 = Math.abs(d3 - d);
        double d7 = Math.abs(d4 - d2);
        double d8 = d6 / 4.0;
        double d9 = d7 / 4.0;
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GL11.glLineWidth((float)d5);
        RenderUtils.glColor(color);
        GL11.glBegin(3);
        GL11.glVertex2d(d + d8, d2);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d, d2 + d9);
        GL11.glEnd();
        GL11.glBegin(3);
        GL11.glVertex2d(d, d2 + d7 - d9);
        GL11.glVertex2d(d, d2 + d7);
        GL11.glVertex2d(d + d8, d2 + d7);
        GL11.glEnd();
        GL11.glBegin(3);
        GL11.glVertex2d(d + d6 - d8, d2 + d7);
        GL11.glVertex2d(d + d6, d2 + d7);
        GL11.glVertex2d(d + d6, d2 + d7 - d9);
        GL11.glEnd();
        GL11.glBegin(3);
        GL11.glVertex2d(d + d6, d2 + d9);
        GL11.glVertex2d(d + d6, d2);
        GL11.glVertex2d(d + d6 - d8, d2);
        GL11.glEnd();
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void renderBeaconBeam(Render3DEvent marker19Impl7, BlockPos blockPos, int n, int n2) {
        int n3 = RenderUtils.minecraft.theWorld.getCombinedLight(blockPos, 0);
        int n4 = n3 % 65536;
        int n5 = n3 / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n4, n5);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        double d = TileEntityRendererDispatcher.staticPlayerX;
        double d2 = TileEntityRendererDispatcher.staticPlayerY;
        double d3 = TileEntityRendererDispatcher.staticPlayerZ;
        RenderUtils.renderBeaconBeam(marker19Impl7, (double)blockPos.getX() - d, (double)blockPos.getY() - d2, (double)blockPos.getZ() - d3, n, n2);
    }

    public static String obfuscateWord(String string, String string2) {
        String string3 = "";
        for (int i = 0; i < string.length(); ++i) {
            char c = OBFUSCATION_CHARS[MathHelper.calculateNumber(OBFUSCATION_CHARS.length - 1, 0)];
            string3 = string3.concat(String.valueOf(c));
        }
        if (string2.contains(string)) {
            return string2.replace(string, "\u00a7k" + string3 + "\u00a7r");
        }
        return null;
    }

    public static void renderItem(ItemStack itemStack, double d, double d2, double d3) {
        GL11.glPushMatrix();
        GlStateManager.disableLighting();
        if (RenderUtils.minecraft.theWorld != null) {
            GL11.glPushMatrix();
            GL11.glRotatef(-30.0f, 0.0f, 1.0f, 0.0f);
            GL11.glRotatef(165.0f, 1.0f, 0.0f, 0.0f);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
        }
        GL11.glPushMatrix();
        GlStateManager.disableAlpha();
        GlStateManager.clear(256);
        RenderUtils.minecraft.getRenderItem().zLevel = -150.0f;
        minecraft.getRenderItem().handleItemStack2(itemStack, (float)d, (float)d2, d3);
        RenderUtils.minecraft.getRenderItem().zLevel = 0.0f;
        GlStateManager.enableBlend();
        float f = 0.5f;
        GL11.glScalef(f, f, f);
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.enableDepth();
        GL11.glScalef(2.0f, 2.0f, 2.0f);
        GlStateManager.enableAlpha();
        GL11.glPopMatrix();
        GL11.glPopMatrix();
    }

    public static void drawImage(ResourceLocation resourceLocation, int n, int n2, int n3, int n4) {
        GL11.glDisable(2929);
        GL11.glEnable(3042);
        GL11.glDepthMask(false);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        minecraft.getTextureManager().bindTexture(resourceLocation);
        Gui.drawModalRectWithCustomSizedTexture(n, n2, 0.0f, 0.0f, n3, n4, n3, n4);
        GL11.glDepthMask(true);
        GL11.glDisable(3042);
        GL11.glEnable(2929);
    }

    public static float[] toRgbaFloats(int n) {
        return new float[]{(float)(n >> 16 & 0xFF) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f, (float)(n >> 24 & 0xFF) / 255.0f};
    }

    public static void drawRectSized(double d, double d2, double d3, double d4, int n) {
        double d5 = d + d3;
        double d6 = d2 + d4;
        GlStateManager.disableTexture2D();
        GL11.glLineWidth(1.0f);
        RenderUtils.glColor(n);
        GL11.glBegin(7);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d, d2 + (d6 - d2));
        GL11.glVertex2d(d + (d5 - d), d2 + (d6 - d2));
        GL11.glVertex2d(d + (d5 - d), d2);
        GL11.glEnd();
        GlStateManager.enableTexture2D();
    }

    public static void drawRect(double d, double d2, double d3, double d4, int n) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        RenderUtils.glColor(n);
        GL11.glBegin(7);
        GL11.glVertex2d(d3, d2);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d, d4);
        GL11.glVertex2d(d3, d4);
        GL11.glEnd();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
    }

    public static void renderItem(ItemStack itemStack, double d, double d2, int n) {
        GL11.glPushMatrix();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld != null) {
            GL11.glPushMatrix();
            GL11.glRotatef(-30.0f, 0.0f, 1.0f, 0.0f);
            GL11.glRotatef(165.0f, 1.0f, 0.0f, 0.0f);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
        }
        GL11.glPushMatrix();
        GlStateManager.disableAlpha();
        GlStateManager.clear(256);
        minecraft.getRenderItem().zLevel = -150.0f;
        minecraft.getRenderItem().handleItemStack2(itemStack, (float)d, (float)d2, n);
        minecraft.getRenderItem().zLevel = 0.0f;
        GlStateManager.enableBlend();
        float f = 0.5f;
        GL11.glScalef(f, f, f);
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.enableDepth();
        GL11.glScalef(2.0f, 2.0f, 2.0f);
        GlStateManager.enableAlpha();
        GL11.glPopMatrix();
        GL11.glPopMatrix();
    }

    public static void drawBoxEdges(@NotNull AxisAlignedBB axisAlignedBB) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        worldRenderer.begin(3, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        tessellator.draw();
        worldRenderer.begin(3, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        tessellator.draw();
        worldRenderer.begin(3, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        tessellator.draw();
        worldRenderer.begin(3, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
        tessellator.draw();
        worldRenderer.begin(3, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        tessellator.draw();
        worldRenderer.begin(3, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        int n = 80;
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
        tessellator.draw();
    }

    public static void drawTracer(Entity entity, double[] dArray, double d, double d2, double d3) {
        GL11.glEnable(2848);
        boolean bl = false;
        if (dArray.length >= 4) {
            if (dArray[3] <= 0.1) {
                return;
            }
            GL11.glColor4d(dArray[0], dArray[1], dArray[2], dArray[3]);
        } else {
            GL11.glColor3d(dArray[0], dArray[1], dArray[2]);
        }
        GL11.glLineWidth(1.5f);
        GL11.glBegin(1);
        GL11.glVertex3d(0.0, RenderUtils.minecraft.thePlayer.getEyeHeight(), 0.0);
        GL11.glVertex3d(d, d2, d3);
        GL11.glEnd();
        GL11.glDisable(2848);
    }

    @NotNull
    public static Color blendColors(@NotNull Color color, @NotNull Color color2, double d) {
        float f = (float)d;
        float f2 = 1.0f - f;
        float[] fArray = new float[3];
        float[] fArray2 = new float[3];
        color.getColorComponents(fArray);
        color2.getColorComponents(fArray2);
        return new Color(fArray[0] * f + fArray2[0] * f2, fArray[1] * f + fArray2[1] * f2, fArray[2] * f + fArray2[2] * f2);
    }

    public static void drawCircleOutline(float f, float f2, float f3, float f4, int n) {
        GL11.glPushMatrix();
        f *= 2.0f;
        f2 *= 2.0f;
        float f5 = (float)(n >> 24 & 0xFF) / 255.0f;
        float f6 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f7 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f8 = (float)(n & 0xFF) / 255.0f;
        float f9 = 6.283185f / f4;
        float f10 = MathHelper.cos(f9);
        float f11 = MathHelper.sin(f9);
        float f12 = f3 * 2.0f;
        float f13 = 0.0f;
        GL11.glScalef(0.5f, 0.5f, 0.5f);
        GL11.glColor4f(f6, f7, f8, f5);
        GL11.glBegin(2);
        int n2 = 0;
        while ((float)n2 < f4) {
            GL11.glVertex2f(f12 + f, f13 + f2);
            float f14 = f12;
            f12 = f10 * f12 - f11 * f13;
            f13 = f11 * f14 + f10 * f13;
            ++n2;
        }
        GL11.glEnd();
        GL11.glScalef(2.0f, 2.0f, 2.0f);
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glEnable(2929);
        GL11.glDisable(2848);
        GL11.glHint(3154, 4352);
        GL11.glHint(3155, 4352);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glPopMatrix();
    }

    public static void drawSelectionBox(AxisAlignedBB axisAlignedBB) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        worldRenderer.begin(3, DefaultVertexFormats.POSITION);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        tessellator.draw();
        worldRenderer.begin(3, DefaultVertexFormats.POSITION);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        tessellator.draw();
        worldRenderer.begin(1, DefaultVertexFormats.POSITION);
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        tessellator.draw();
    }

    public static void drawFilledBox(@NotNull AxisAlignedBB axisAlignedBB) {
        WorldRenderer worldRenderer = Tessellator.getInstance().getWorldRenderer();
        Tessellator tessellator = Tessellator.getInstance();
        worldRenderer.quadsToTriangles();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        tessellator.draw();
        worldRenderer.quadsToTriangles();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        tessellator.draw();
        worldRenderer.quadsToTriangles();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        tessellator.draw();
        worldRenderer.quadsToTriangles();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        tessellator.draw();
        worldRenderer.quadsToTriangles();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        tessellator.draw();
        worldRenderer.quadsToTriangles();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        worldRenderer.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        tessellator.draw();
    }

    public static void draw2DBox(double d, double d2, double d3, double d4, float f, boolean bl, boolean bl2, int n) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        if (bl) {
            double d5 = Math.abs(d3 - d);
            double d6 = Math.abs(d4 - d2);
            double d7 = d5 / 4.0;
            double d8 = d6 / 4.0;
            if (d5 != 0.0 && d6 != 0.0) {
                double d9;
                if (bl2) {
                    GL11.glLineWidth(2.5f);
                    RenderUtils.glColor(Color.BLACK);
                    GL11.glBegin(3);
                    GL11.glVertex2d(d + d7, d2);
                    GL11.glVertex2d(d, d2);
                    GL11.glVertex2d(d, d2 + d8);
                    GL11.glEnd();
                    GL11.glBegin(3);
                    GL11.glVertex2d(d, d2 + d6 - d8);
                    GL11.glVertex2d(d, d2 + d6);
                    GL11.glVertex2d(d + d7, d2 + d6);
                    GL11.glEnd();
                    GL11.glBegin(3);
                    GL11.glVertex2d(d + d5 - d7, d2 + d6);
                    GL11.glVertex2d(d + d5, d2 + d6);
                    GL11.glVertex2d(d + d5, d2 + d6 - d8);
                    GL11.glEnd();
                    GL11.glBegin(3);
                    GL11.glVertex2d(d + d5, d2 + d8);
                    GL11.glVertex2d(d + d5, d2);
                    GL11.glVertex2d(d + d5 - d7, d2);
                    GL11.glEnd();
                }
                GL11.glLineWidth(1.5f);
                GL11.glBegin(3);
                RenderUtils.glColor(n);
                for (d9 = 0.0; d9 <= d7; d9 += d7 / 8.0) {
                    GL11.glVertex2d(d + d7 - d9, d2);
                }
                for (d9 = 0.0; d9 <= d8; d9 += d8 / 8.0) {
                    GL11.glVertex2d(d, d2 + d9);
                }
                GL11.glEnd();
                GL11.glBegin(3);
                RenderUtils.glColor(n);
                for (d9 = 0.0; d9 <= d8; d9 += d8 / 8.0) {
                    GL11.glVertex2d(d, d2 + d6 - d8 + d9);
                }
                for (d9 = 0.0; d9 <= d7; d9 += d7 / 8.0) {
                    GL11.glVertex2d(d + d9, d2 + d6);
                }
                GL11.glEnd();
                GL11.glBegin(3);
                RenderUtils.glColor(n);
                for (d9 = 0.0; d9 <= d7; d9 += d7 / 8.0) {
                    GL11.glVertex2d(d + d5 - d7 + d9, d2 + d6);
                }
                for (d9 = 0.0; d9 <= d8; d9 += d8 / 8.0) {
                    GL11.glVertex2d(d + d5, d2 + d6 - d9);
                }
                GL11.glEnd();
                GL11.glBegin(3);
                RenderUtils.glColor(n);
                for (d9 = 0.0; d9 <= d8; d9 += d8 / 8.0) {
                    GL11.glVertex2d(d + d5, d2 + d8 - d9);
                }
                for (d9 = 0.0; d9 <= d7; d9 += d7 / 8.0) {
                    GL11.glVertex2d(d + d5 - d9, d2);
                }
                GL11.glEnd();
            }
        } else {
            GL11.glLineWidth(2.5f);
            double d10 = Math.abs(d3 - d);
            double d11 = Math.abs(d4 - d2);
            if (bl2) {
                RenderUtils.glColor(new Color(-16777216));
                GL11.glBegin(3);
                GL11.glVertex2d(d, d2);
                GL11.glVertex2d(d + (d3 - d), d2);
                GL11.glVertex2d(d + (d3 - d), d2 + (d4 - d2));
                GL11.glVertex2d(d, d2 + (d4 - d2));
                GL11.glVertex2d(d, d2);
                GL11.glEnd();
            }
            GL11.glLineWidth(1.5f);
            GL11.glBegin(3);
            RenderUtils.glColor(n);
            if (d11 != 0.0 && d10 != 0.0) {
                double d12;
                for (d12 = 0.0; d12 <= d11; d12 += d11 / 10.0) {
                    GL11.glVertex2d(d, d2 + d12);
                }
                for (d12 = 0.0; d12 <= d10; d12 += d10 / 10.0) {
                    GL11.glVertex2d(d + d12, d2 + d11);
                }
                for (d12 = 0.0; d12 <= d11; d12 += d11 / 10.0) {
                    GL11.glVertex2d(d + d10, d2 + d11 - d12);
                }
                for (d12 = 0.0; d12 <= d10; d12 += d10 / 10.0) {
                    GL11.glVertex2d(d + d10 - d12, d2);
                }
            }
            GL11.glVertex2d(d, d2);
            GL11.glEnd();
        }
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawFilledCircle(double d, double d2, double d3, int n) {
        RenderUtils.drawCircleSector(d, d2, 0.0, 360.0, d3 - 1.0, n);
    }

    public static void drawTrapezoid(double d, double d2, double d3, double d4, Color color) {
        double d5 = d3 / 4.0;
        RenderUtils.glColor(color);
        GL11.glPushMatrix();
        GlStateManager.disableTexture2D();
        GL11.glEnable(2881);
        GL11.glPolygonMode(1032, 6914);
        GL11.glBegin(9);
        GL11.glVertex2d(d + d5, d2);
        GL11.glVertex2d(d, d2 + d4);
        GL11.glVertex2d(d + d3 - d5, d2 + d4);
        GL11.glVertex2d(d + d3, d2);
        GL11.glEnd();
        GL11.glDisable(2881);
        GlStateManager.enableTexture2D();
        GL11.glPopMatrix();
    }

    public static void drawHorizontalGradientRect(double d, double d2, double d3, double d4, int n, int n2) {
        double d5 = d + d3;
        double d6 = d2 + d4;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GL11.glShadeModel(7425);
        GL11.glLineWidth(1.0f);
        GL11.glBegin(7);
        RenderUtils.glColor(n);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d, d2 + (d6 - d2));
        RenderUtils.glColor(n2);
        GL11.glVertex2d(d + (d5 - d), d2 + (d6 - d2));
        GL11.glVertex2d(d + (d5 - d), d2);
        GL11.glEnd();
        GL11.glShadeModel(7424);
        GlStateManager.enableTexture2D();
    }

    public static int[] getRainbowRgb(ColorValue numberValueSubSub) {
        float[] fArray = numberValueSubSub.toHsb();
        Color color = new Color(Colors.getHudColor(0L));
        float[] fArray2 = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), new float[3]);
        Color color2 = Color.getHSBColor(fArray2[0], fArray[1], fArray[2]);
        return new int[]{color2.getRed(), color2.getGreen(), color2.getBlue()};
    }

    public static void drawRainbowRoundedRectOutline(double d, double d2, double d3, double d4, double d5, float f, long l, boolean bl) {
        int n;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableBlend();
        if (bl) {
            GL11.glEnable(2848);
        }
        GL11.glLineWidth(f);
        GL11.glBegin(3);
        HUD cfr_ignored_0 = (HUD)Modules.HUD.getModule();
        long l2 = 0L;
        for (n = 0; n <= 90; n += 3) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * (d5 * -1.0));
            l2 -= l;
        }
        n = (int)(d2 + d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * (d5 * -1.0)) + 1;
        while ((double)n < d7 - d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * (d5 * -1.0)) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d, n);
            l2 -= l;
            ++n;
        }
        for (n = 90; n <= 180; n += 3) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * (d5 * -1.0));
            l2 -= l;
        }
        n = (int)(d + d5 + (double)MathHelper.calculateAmount(Math.PI) * (d5 * -1.0)) + 1;
        while ((double)n < d6 - d5 + (double)MathHelper.calculateAmount(0.0) * d5) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(n, d7);
            l2 -= l;
            ++n;
        }
        for (n = 0; n <= 90; n += 3) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * d5);
            l2 += l;
        }
        n = (int)(d7 - d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * d5);
        while ((double)n > d2 + d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * d5) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d + d3, n);
            l2 += l;
            --n;
        }
        for (n = 90; n <= 180; n += 3) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * d5);
            l2 += l;
        }
        n = (int)(d6 - d5 + (double)MathHelper.calculateAmount(Math.PI) * d5);
        while ((double)n > d + d5 + (double)MathHelper.sin(0.0f) * (d5 * -1.0) - 1.0) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(n, d2);
            l2 += l;
            --n;
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        if (bl) {
            GL11.glDisable(2848);
        }
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawGridIcon(double d, double d2, float f, float f2, double[] dArray) {
        float f3 = 2.0f;
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2, (double)f, (double)f, (double)(f / 4.0f), (double)f3, new Color(242, 80, 34), dArray, true);
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d + (double)f + (double)f2, d2, (double)f, (double)f, (double)(f / 4.0f), (double)f3, new Color(127, 186, 0), dArray, true);
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2 + (double)f + (double)f2, (double)f, (double)f, (double)(f / 4.0f), (double)f3, new Color(0, 164, 239), dArray, true);
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d + (double)f + (double)f2, d2 + (double)f + (double)f2, (double)f, (double)f, (double)(f / 4.0f), (double)f3, new Color(255, 185, 0), dArray, true);
    }

    public static Vector3d projectToScreen(int n, double d, double d2, double d3) {
        if (GLU.gluProject((float)d, (float)d2, (float)d3, ActiveRenderInfo.MODELVIEW, ActiveRenderInfo.PROJECTION, ActiveRenderInfo.VIEWPORT, ActiveRenderInfo.OBJECTCOORDS)) {
            return new Vector3d(ActiveRenderInfo.OBJECTCOORDS.get(0) / (float)n, ((float)Display.getHeight() - ActiveRenderInfo.OBJECTCOORDS.get(1)) / (float)n, ActiveRenderInfo.OBJECTCOORDS.get(2));
        }
        return null;
    }

    public static void drawBlockOutline(double d, double d2, double d3, int n) {
        double d4 = d - RenderUtils.minecraft.getRenderManager().renderPosX;
        double d5 = d2 - RenderUtils.minecraft.getRenderManager().renderPosY;
        double d6 = d3 - RenderUtils.minecraft.getRenderManager().renderPosZ;
        double d7 = RenderUtils.minecraft.theWorld.getBlockState(new BlockPos(d, d2, d3)).getBlock().getBlockBoundsMaxY() - RenderUtils.minecraft.theWorld.getBlockState(new BlockPos(d, d2, d3)).getBlock().getBlockBoundsMinY();
        float f = (float)(n >> 16 & 0xFF) / 255.0f;
        float f2 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f3 = (float)(n & 0xFF) / 255.0f;
        float f4 = (float)(n >> 24 & 0xFF) / 255.0f;
        GL11.glPushMatrix();
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3553);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glLineWidth(1.0f);
        GL11.glColor4f(f, f2, f3, f4);
        RenderUtils.drawSelectionBox(new AxisAlignedBB(d4, d5, d6, d4 + 1.0, d5 + d7, d6 + 1.0));
        GL11.glColor3f(1.0f, 1.0f, 1.0f);
        GL11.glEnable(3553);
        GL11.glEnable(2929);
        GL11.glDepthMask(true);
        GL11.glDisable(3042);
        GL11.glPopMatrix();
    }

    public static void drawRoundedRectF(float f, float f2, float f3, float f4, float f5, Color color) {
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)f, (double)(f2 + 2.0f), (double)f3, (double)(f4 - 4.0f), (double)(f5 * 2.0f), 4.0, color, true);
    }

    public static void drawBlockOutline(BlockPos blockPos, int n) {
        double d = (double)blockPos.getX() - RenderUtils.minecraft.getRenderManager().renderPosX;
        double d2 = (double)blockPos.getY() - RenderUtils.minecraft.getRenderManager().renderPosY;
        double d3 = (double)blockPos.getZ() - RenderUtils.minecraft.getRenderManager().renderPosZ;
        double d4 = RenderUtils.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMaxY() - RenderUtils.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMinY();
        float f = (float)(n >> 16 & 0xFF) / 255.0f;
        float f2 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f3 = (float)(n & 0xFF) / 255.0f;
        float f4 = (float)(n >> 24 & 0xFF) / 255.0f;
        GL11.glPushMatrix();
        GL11.glEnable(3042);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glEnable(2848);
        GL11.glDisable(3553);
        GL11.glDisable(2929);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3553);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glLineWidth(1.0f);
        GL11.glColor4f(f, f2, f3, f4);
        RenderUtils.drawSelectionBox(new AxisAlignedBB(d, d2, d3, d + 1.0, d2 + d4, d3 + 1.0));
        GL11.glColor3f(1.0f, 1.0f, 1.0f);
        GL11.glEnable(3553);
        GL11.glEnable(2929);
        GL11.glDepthMask(true);
        GL11.glDisable(3042);
        GL11.glDisable(3042);
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glDisable(3042);
        GL11.glEnable(2929);
        GlStateManager.disableBlend();
        GL11.glPopMatrix();
    }

    public static boolean isInView(Entity entity) {
        return RenderUtils.isInView(entity.getEntityBoundingBox()) || entity.ignoreFrustumCheck;
    }

    public static void drawBlockTracer(BlockPos blockPos, int n) {
        Minecraft minecraft = Minecraft.getMinecraft();
        double d = (double)blockPos.getX() - minecraft.getRenderManager().renderPosX + 0.5;
        double d2 = (double)blockPos.getY() - minecraft.getRenderManager().renderPosY + 0.5;
        double d3 = (double)blockPos.getZ() - minecraft.getRenderManager().renderPosZ + 0.5;
        GL11.glPushMatrix();
        GL11.glEnable(3042);
        GL11.glEnable(2848);
        GL11.glDisable(2929);
        GL11.glDisable(3553);
        GL11.glBlendFunc(770, 771);
        GL11.glLineWidth(1.0f);
        double cfr_ignored_0 = minecraft.thePlayer.posX;
        blockPos.getX();
        double cfr_ignored_1 = minecraft.thePlayer.posY;
        blockPos.getY();
        float f = (float)(n >> 16 & 0xFF) / 255.0f;
        float f2 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f3 = (float)(n & 0xFF) / 255.0f;
        float f4 = (float)(n >> 24 & 0xFF) / 255.0f;
        GL11.glColor4f(f, f2, f3, f4);
        GL11.glLoadIdentity();
        boolean bl = minecraft.gameSettings.viewBobbing;
        minecraft.gameSettings.viewBobbing = false;
        minecraft.entityRenderer.orientCamera(minecraft.timer.renderPartialTicks);
        GL11.glBegin(3);
        GL11.glVertex3d(0.0, minecraft.thePlayer.getEyeHeight(), 0.0);
        GL11.glVertex3d(d, d2, d3);
        GL11.glVertex3d(d, d2, d3);
        GL11.glEnd();
        minecraft.gameSettings.viewBobbing = bl;
        GL11.glEnable(3553);
        GL11.glEnable(2929);
        GL11.glDisable(2848);
        GL11.glDisable(3042);
        GL11.glPopMatrix();
    }

    public static void drawBoxBorder(float f, float f2, float f3, float f4, Color color, boolean bl) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glColor4f(0.0f, 0.0f, 0.0f, 1.0f);
        GL11.glDisable(3553);
        GL11.glLineWidth(1.0f);
        GL11.glBegin(7);
        if (bl) {
            GL11.glVertex2f(f, f2);
            GL11.glVertex2f(f, f4);
            GL11.glVertex2f(f + 1.5f, f4);
            GL11.glVertex2f(f + 1.5f, f2);
            GL11.glVertex2f(f3 - 1.5f, f2);
            GL11.glVertex2f(f3 - 1.5f, f4);
            GL11.glVertex2f(f3, f4);
            GL11.glVertex2f(f3, f2);
            GL11.glVertex2f(f + 1.5f, f2);
            GL11.glVertex2f(f + 1.5f, f2 + 1.5f);
            GL11.glVertex2f(f3 - 1.5f, f2 + 1.5f);
            GL11.glVertex2f(f3 - 1.5f, f2);
            GL11.glVertex2f(f + 1.5f, f4 - 1.5f);
            GL11.glVertex2f(f + 1.5f, f4);
            GL11.glVertex2f(f3 - 1.5f, f4);
            GL11.glVertex2f(f3 - 1.5f, f4 - 1.5f);
        }
        RenderUtils.glColor(color);
        GL11.glVertex2f(f + 0.5f, f2 + 0.5f);
        GL11.glVertex2f(f + 0.5f, f4 - 0.5f);
        GL11.glVertex2f(f + 1.0f, f4 - 0.5f);
        GL11.glVertex2f(f + 1.0f, f2 + 0.5f);
        GL11.glVertex2f(f3 - 1.0f, f2 + 0.5f);
        GL11.glVertex2f(f3 - 1.0f, f4 - 0.5f);
        GL11.glVertex2f(f3 - 0.5f, f4 - 0.5f);
        GL11.glVertex2f(f3 - 0.5f, f2 + 0.5f);
        GL11.glVertex2f(f + 0.5f, f2 + 0.5f);
        GL11.glVertex2f(f + 0.5f, f2 + 1.0f);
        GL11.glVertex2f(f3 - 0.5f, f2 + 1.0f);
        GL11.glVertex2f(f3 - 0.5f, f2 + 0.5f);
        GL11.glVertex2f(f + 0.5f, f4 - 1.0f);
        GL11.glVertex2f(f + 0.5f, f4 - 0.5f);
        GL11.glVertex2f(f3 - 0.5f, f4 - 0.5f);
        GL11.glVertex2f(f3 - 0.5f, f4 - 1.0f);
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawRainbowString(String string, double d, double d2) {
        int n = 0;
        for (char c : string.toCharArray()) {
            RenderUtils.minecraft.fontRendererObj.drawString(String.valueOf(c), (float)d, (float)d2, Colors.getHudColor((long)n), true);
            d += (double)RenderUtils.minecraft.fontRendererObj.getCharWidth(c);
            n -= 120;
        }
    }

    public static void drawLine(double d, double d2, double d3, double d4, double d5, int n) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GL11.glLineWidth((float)d5);
        RenderUtils.glColor(new Color(n));
        GL11.glBegin(3);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d, d2 + (d4 - d2));
        GL11.glVertex2d(d + (d3 - d), d2 + (d4 - d2));
        GL11.glVertex2d(d + (d3 - d), d2);
        GL11.glVertex2d(d, d2);
        GL11.glEnd();
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static Vec3d getInterpolatedPosition(EntityPlayer entityPlayer) {
        float f = Minecraft.getMinecraft().timer.renderPartialTicks;
        double d = entityPlayer.lastTickPosX + (entityPlayer.posX - entityPlayer.lastTickPosX) * (double)f;
        double d2 = entityPlayer.lastTickPosY + (entityPlayer.posY - entityPlayer.lastTickPosY) * (double)f;
        double d3 = entityPlayer.lastTickPosZ + (entityPlayer.posZ - entityPlayer.lastTickPosZ) * (double)f;
        return new Vec3d(d, d2, d3);
    }

    public static void drawRoundedRectF(float f, float f2, float f3, float f4, float f5, int n) {
        RenderUtils.drawRoundedRectWithOutline((double)f, (double)f2, (double)f3, (double)f4, (double)f5, 1.0f, n, 0);
    }

    public static void drawPoint(double d, double d2, double d3, int n) {
        GL11.glEnable(3008);
        GL11.glEnable(3042);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        RenderUtils.glColor(n);
        GL11.glPointSize((float)d3 * 2.0f);
        GL11.glEnable(2832);
        GL11.glBegin(0);
        GL11.glVertex2d(d, d2);
        GL11.glEnd();
        GL11.glDisable(2832);
        GlStateManager.enableTexture2D();
    }

    public static void drawBox(double d, double d2, double d3, double d4, double d5, float f, float f2, float f3, float f4) {
        GL11.glPushMatrix();
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glColor4f(f, f2, f3, f4);
        RenderUtils.drawSelectionBox(new AxisAlignedBB(d - d4, d2, d3 - d4, d + d4, d2 + d5, d3 + d4));
        RenderUtils.drawFilledBox(new AxisAlignedBB(d - d4, d2, d3 - d4, d + d4, d2 + d5, d3 + d4));
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glEnable(2929);
        GL11.glDepthMask(true);
        GL11.glDisable(3042);
        GL11.glPopMatrix();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static int getRainbowColor() {
        float f = (System.currentTimeMillis() - 15L) % 6000L;
        Color color = Color.getHSBColor(f /= 6000.0f, 1.0f, 1.0f);
        return color.getRGB();
    }

    public static void drawRectSized(float f, float f2, float f3, float f4, int n) {
        GlStateManager.disableTexture2D();
        GL11.glLineWidth(1.0f);
        RenderUtils.glColor(n);
        GL11.glBegin(7);
        GL11.glVertex2f(f, f2);
        GL11.glVertex2f(f, f2 + (f4 - f2));
        GL11.glVertex2f(f + (f3 - f), f2 + (f4 - f2));
        GL11.glVertex2f(f + (f3 - f), f2);
        GL11.glEnd();
        GlStateManager.enableTexture2D();
    }

    public static int getRainbowColor(int n, int n2) {
        float f = (System.currentTimeMillis() + (long)n2) % (long)n;
        return Color.getHSBColor(f /= (float)n, 0.75f, 1.0f).getRGB();
    }

    public static void drawDropdownArrow(double d, double d2, int n, int n2, double d3) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GL11.glLineWidth(n);
        RenderUtils.glColor(new Color(n2));
        GL11.glBegin(3);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d + 3.0, d2 + d3);
        GL11.glVertex2d(d + 6.0, d2);
        GL11.glEnd();
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawSideGradientRect(double d, double d2, double d3, double d4, int n, int n2) {
        double d5 = d + d3;
        double d6 = d2 + d4;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GL11.glShadeModel(7425);
        GL11.glBegin(7);
        RenderUtils.setColor(n);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d, d6);
        RenderUtils.setColor(n2);
        GL11.glVertex2d(d5, d6);
        GL11.glVertex2d(d5, d2);
        GL11.glEnd();
        GL11.glShadeModel(7424);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static int getHealthColor(@NotNull EntityLivingBase entityLivingBase) {
        float health = entityLivingBase.getHealth();
        float maxHealth = entityLivingBase.getMaxHealth();
        float f = Math.max(0.0f, Math.min(health, maxHealth) / maxHealth);
        return Color.HSBtoRGB(f / 3.5f, 1.0f, 0.9f) | 0xFF000000;
    }

    public static void drawRainbowRoundedRectOutline(double d, double d2, double d3, double d4, double d5, float f, long l) {
        int n;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glLineWidth(f);
        GL11.glBegin(3);
        HUD cfr_ignored_0 = (HUD)Modules.HUD.getModule();
        long l2 = 0L;
        for (n = 0; n <= 90; n += 3) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * (d5 * -1.0));
            l2 -= l;
        }
        n = (int)(d2 + d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * (d5 * -1.0)) + 1;
        while ((double)n < d7 - d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * (d5 * -1.0)) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d, n);
            l2 -= l;
            ++n;
        }
        for (n = 90; n <= 180; n += 3) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * (d5 * -1.0));
            l2 -= l;
        }
        n = (int)(d + d5 + (double)MathHelper.calculateAmount(Math.PI) * (d5 * -1.0)) + 1;
        while ((double)n < d6 - d5 + (double)MathHelper.calculateAmount(0.0) * d5) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(n, d7);
            l2 -= l;
            ++n;
        }
        for (n = 0; n <= 90; n += 3) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * d5);
            l2 += l;
        }
        n = (int)(d7 - d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * d5);
        while ((double)n > d2 + d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * d5) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d + d3, n);
            l2 += l;
            --n;
        }
        for (n = 90; n <= 180; n += 3) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n * (Math.PI / 180)) * d5);
            l2 += l;
        }
        n = (int)(d6 - d5 + (double)MathHelper.calculateAmount(Math.PI) * d5);
        while ((double)n > d + d5 + (double)MathHelper.sin(0.0f) * (d5 * -1.0) - 1.0) {
            RenderUtils.glColor(Colors.getHudColor(l2));
            GL11.glVertex2d(n, d2);
            l2 += l;
            --n;
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawRect(float f, float f2, float f3, float f4, int n) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        RenderUtils.glColor(n);
        GL11.glBegin(7);
        GL11.glVertex2d(f3, f2);
        GL11.glVertex2d(f, f2);
        GL11.glVertex2d(f, f4);
        GL11.glVertex2d(f3, f4);
        GL11.glEnd();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
    }

    public static void drawRoundedPanelWithShadow(double d, double d2, double d3, double d4, double d5, float f, int n, int n2, GlowShader framebufferHolder2, int n3, int n4) {
        if (framebufferHolder2 != null) {
            StencilUtil.beginWrite(false);
            RenderUtils.drawRoundedRect(d, d2, d3, d4, d5, Colors.BLACK.getColor());
            StencilUtil.beginRead(false);
            framebufferHolder2.handleNumber(n3, (int)(1.5686274509803921 * (double)n4), true, () -> RenderUtils.drawRoundedRectWithRainbowOutline(d + 4.0, d2 + 4.0, d3 - 8.0, d4 - 8.0, d5, 32.0f, Colors.BLACK.getColor(), (long)n2, false), null);
            GL11.glDisable(2960);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
        }
        RenderUtils.drawRoundedRectWithRainbowOutline(d, d2, d3, d4, d5, f, n, (long)n2, true);
    }

    public static void drawRainbowBar(double d, double d2, double d3, double d4, int n) {
        int n2 = 0;
        for (double d5 = d; d5 < d + d3; d5 += 0.5) {
            RenderUtils.drawRect(d5, d2, d5 + 0.5, d2 + d4, Colors.getHudColor((long)n2));
            n2 -= n;
        }
    }

    public static void drawGradientRoundedRect(double d, double d2, double d3, double d4, double d5, int n, int n2) {
        int n3;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GL11.glEnable(2848);
        GL11.glShadeModel(7425);
        GL11.glBegin(9);
        RenderUtils.glColor(n);
        for (n3 = 0; n3 <= 90; ++n3) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n3 * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n3 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n3 = 90; n3 <= 180; ++n3) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n3 * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n3 * (Math.PI / 180)) * (d5 * -1.0));
        }
        RenderUtils.glColor(n2);
        for (n3 = 0; n3 <= 90; ++n3) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n3 * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n3 * (Math.PI / 180)) * d5);
        }
        for (n3 = 90; n3 <= 180; ++n3) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n3 * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n3 * (Math.PI / 180)) * d5);
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
    }

    public static void drawPingBars(double d, double d2, int n, NetworkPlayerInfo networkPlayerInfo) {
        int responseTime = networkPlayerInfo.getResponseTime();
        int color = Colors.BLACK.getColor();
        RenderUtils.drawRect(d, d2, d + 1.0, d2 - 1.0, color);
        RenderUtils.drawRect(d + 2.0, d2, d + 3.0, d2 - 2.0, color);
        RenderUtils.drawRect(d + 4.0, d2, d + 5.0, d2 - 3.0, color);
        RenderUtils.drawRect(d + 6.0, d2, d + 7.0, d2 - 4.0, color);
        RenderUtils.drawRect(d + 8.0, d2, d + 9.0, d2 - 5.0, color);
        double d3 = Math.min(350.0 / (double)Math.max(1, responseTime), 5.0);
        double d4 = d;
        double d5 = d2;
        int n4 = 0;
        while ((double)n4 < d3) {
            RenderUtils.drawRect(d4, d2, d4 + 1.0, d5 - 1.0, n);
            d5 -= 1.0;
            d4 += 2.0;
            ++n4;
        }
    }

    public static void drawTargetRing(Entity entity, int n) {
        double d;
        double d2;
        float f = RenderUtils.minecraft.timer.renderPartialTicks;
        EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
        if (minecraft.getRenderManager() == null || entityLivingBase == null) {
            return;
        }
        double d3 = entityLivingBase.prevPosX + (entityLivingBase.posX - entityLivingBase.prevPosX) * (double)f - RenderUtils.minecraft.getRenderManager().renderPosX;
        double d4 = entityLivingBase.prevPosY + (entityLivingBase.posY - entityLivingBase.prevPosY) * (double)f + Math.sin((double)System.currentTimeMillis() / 200.0) + 1.0 - RenderUtils.minecraft.getRenderManager().renderPosY;
        double d5 = entityLivingBase.prevPosZ + (entityLivingBase.posZ - entityLivingBase.prevPosZ) * (double)f - RenderUtils.minecraft.getRenderManager().renderPosZ;
        GL11.glPushMatrix();
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glEnable(2832);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glHint(3154, 4354);
        GL11.glHint(3155, 4354);
        GL11.glHint(3153, 4354);
        GL11.glDepthMask(false);
        GlStateManager.alphaFunc(516, 0.0f);
        GL11.glShadeModel(7425);
        GlStateManager.disableCull();
        GL11.glBegin(5);
        float f2 = 0.0f;
        while ((double)f2 <= 6.4795348480289485) {
            d2 = d3 + 0.67 * Math.cos(f2);
            d = d5 + 0.67 * Math.sin(f2);
            RenderUtils.glColor(Colors.withAlpha(n, 82));
            GL11.glVertex3d(d2, d4, d);
            f2 = (float)((double)f2 + 0.19634954084936207);
        }
        f2 = 0.0f;
        while ((double)f2 <= 6.4795348480289485) {
            d2 = d3 + 0.67 * Math.cos(f2);
            d = d5 + 0.67 * Math.sin(f2);
            RenderUtils.glColor(Colors.withAlpha(n, 82));
            GL11.glVertex3d(d2, d4, d);
            RenderUtils.glColor(Colors.withAlpha(n, 0));
            GL11.glVertex3d(d2, d4 - Math.cos((double)System.currentTimeMillis() / 200.0) / 2.0, d);
            f2 = (float)((double)f2 + 0.19634954084936207);
        }
        GL11.glEnd();
        GL11.glShadeModel(7424);
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GlStateManager.alphaFunc(516, 0.1f);
        GlStateManager.enableCull();
        GL11.glDisable(2848);
        GL11.glDisable(2848);
        GL11.glEnable(2832);
        GL11.glEnable(3553);
        GL11.glPopMatrix();
        RenderUtils.glColor(Color.WHITE);
    }

    public static void drawHueGradientBar(double d, double d2, double d3, double d4) {
        HUD hUD = (HUD)Modules.HUD.getModule();
        for (double d5 = d; d5 < d3; d5 += 0.5) {
            float f = (float)(1.0 / (d3 - d) * (d5 - d));
            float[] fArray = hUD.getColor().toHsb();
            Color color = Color.getHSBColor(f, fArray[1], fArray[2]);
            RenderUtils.drawRect(d5, d2, d5 + 0.5, d4, color.getRGB());
        }
    }

    public static void drawCheckMark(double d, double d2, int n, int n2) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GL11.glLineWidth(n);
        RenderUtils.glColor(new Color(n2));
        GL11.glBegin(3);
        GL11.glVertex2d(d, d2);
        GL11.glVertex2d(d + 2.0, d2 + 3.0);
        GL11.glVertex2d(d + 6.0, d2 - 2.0);
        GL11.glEnd();
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawCenteredSquare(double d, double d2, double d3, int n) {
        RenderUtils.drawRect(d - d3 / 2.0, d2 - d3 / 2.0, d + d3 / 2.0, d2 + d3 / 2.0, n);
    }

    private static void renderBeaconBeam(Render3DEvent marker19Impl7, double d, double d2, double d3, int n, int n2) {
        float f = 1.0f;
        GlStateManager.alphaFunc(516, 0.1f);
        if (f > 0.0f) {
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            GlStateManager.disableFog();
            int n3 = 0;
            int n4 = n3 + n;
            minecraft.getTextureManager().bindTexture(BEACON_BEAM);
            GL11.glTexParameterf(3553, 10242, 10497.0f);
            GL11.glTexParameterf(3553, 10243, 10497.0f);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
            double d4 = (double)RenderUtils.minecraft.theWorld.getTotalWorldTime() + (double)marker19Impl7.getPartialTicks();
            double d5 = MathHelper.frac(-d4 * 0.2 - (double)MathHelper.floor_double(-d4 * 0.1));
            float f2 = (float)(n2 >> 16 & 0xFF) / 255.0f;
            float f3 = (float)(n2 >> 8 & 0xFF) / 255.0f;
            float f4 = (float)(n2 & 0xFF) / 255.0f;
            double d6 = d4 * 0.025 * -1.5;
            double d7 = 0.5 + (double)MathHelper.calculateAmount2(d6 + 2.356194490192345) * 0.2;
            double d8 = 0.5 + (double)MathHelper.calculateAmount(d6 + 2.356194490192345) * 0.2;
            double d9 = 0.5 + (double)MathHelper.calculateAmount2(d6 + 0.7853981633974483) * 0.2;
            double d10 = 0.5 + (double)MathHelper.calculateAmount(d6 + 0.7853981633974483) * 0.2;
            double d11 = 0.5 + (double)MathHelper.calculateAmount2(d6 + 3.9269908169872414) * 0.2;
            double d12 = 0.5 + (double)MathHelper.calculateAmount(d6 + 3.9269908169872414) * 0.2;
            double d13 = 0.5 + (double)MathHelper.calculateAmount2(d6 + 5.497787143782138) * 0.2;
            double d14 = 0.5 + (double)MathHelper.calculateAmount(d6 + 5.497787143782138) * 0.2;
            double d15 = -1.0 + d5;
            double d16 = (double)((float)n * f) * 2.5 + d15;
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(d + d7, d2 + (double)n4, d3 + d8).tex(1.0, d16).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d7, d2 + (double)n3, d3 + d8).tex(1.0, d15).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d9, d2 + (double)n3, d3 + d10).tex(0.0, d15).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d9, d2 + (double)n4, d3 + d10).tex(0.0, d16).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d13, d2 + (double)n4, d3 + d14).tex(1.0, d16).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d13, d2 + (double)n3, d3 + d14).tex(1.0, d15).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d11, d2 + (double)n3, d3 + d12).tex(0.0, d15).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d11, d2 + (double)n4, d3 + d12).tex(0.0, d16).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d9, d2 + (double)n4, d3 + d10).tex(1.0, d16).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d9, d2 + (double)n3, d3 + d10).tex(1.0, d15).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d13, d2 + (double)n3, d3 + d14).tex(0.0, d15).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d13, d2 + (double)n4, d3 + d14).tex(0.0, d16).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d11, d2 + (double)n4, d3 + d12).tex(1.0, d16).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d11, d2 + (double)n3, d3 + d12).tex(1.0, d15).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d7, d2 + (double)n3, d3 + d8).tex(0.0, d15).color(f2, f3, f4, 1.0f).endVertex();
            worldRenderer.pos(d + d7, d2 + (double)n4, d3 + d8).tex(0.0, d16).color(f2, f3, f4, 1.0f).endVertex();
            tessellator.draw();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.depthMask(false);
            double d17 = -1.0 + d5;
            double d18 = (double)((float)n * f) + d17;
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(d + 0.2, d2 + (double)n4, d3 + 0.2).tex(1.0, d18).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.2, d2 + (double)n3, d3 + 0.2).tex(1.0, d17).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.8, d2 + (double)n3, d3 + 0.2).tex(0.0, d17).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.8, d2 + (double)n4, d3 + 0.2).tex(0.0, d18).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.8, d2 + (double)n4, d3 + 0.8).tex(1.0, d18).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.8, d2 + (double)n3, d3 + 0.8).tex(1.0, d17).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.2, d2 + (double)n3, d3 + 0.8).tex(0.0, d17).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.2, d2 + (double)n4, d3 + 0.8).tex(0.0, d18).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.8, d2 + (double)n4, d3 + 0.2).tex(1.0, d18).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.8, d2 + (double)n3, d3 + 0.2).tex(1.0, d17).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.8, d2 + (double)n3, d3 + 0.8).tex(0.0, d17).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.8, d2 + (double)n4, d3 + 0.8).tex(0.0, d18).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.2, d2 + (double)n4, d3 + 0.8).tex(1.0, d18).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.2, d2 + (double)n3, d3 + 0.8).tex(1.0, d17).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.2, d2 + (double)n3, d3 + 0.2).tex(0.0, d17).color(f2, f3, f4, 0.125f).endVertex();
            worldRenderer.pos(d + 0.2, d2 + (double)n4, d3 + 0.2).tex(0.0, d18).color(f2, f3, f4, 0.125f).endVertex();
            tessellator.draw();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.depthMask(true);
        }
    }

    private RenderUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static boolean isInView(AxisAlignedBB axisAlignedBB) {
        Entity renderViewEntity = Minecraft.getMinecraft().getRenderViewEntity();
        FRUSTUM.setPosition(renderViewEntity.posX, renderViewEntity.posY, renderViewEntity.posZ);
        return FRUSTUM.isBoundingBoxInFrustum(axisAlignedBB);
    }

    public static void drawRainbowString(CustomFontRenderer hasNumber3, String string, double d, double d2) {
        int n = 0;
        for (char c : string.toCharArray()) {
            hasNumber3.drawString((CharSequence)String.valueOf(c), d, d2, Colors.getHudColor((long)n), true);
            d += hasNumber3.getCharWidth(c);
            n -= 120;
        }
    }

    public static void fillRect(double d, double d2, double d3, double d4, int n) {
        double d5;
        if (d < d3) {
            d5 = d;
            d = d3;
            d3 = d5;
        }
        if (d2 < d4) {
            d5 = d2;
            d2 = d4;
            d4 = d5;
        }
        float f = (float)(n >> 24 & 0xFF) / 255.0f;
        float f2 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f3 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f4 = (float)(n & 0xFF) / 255.0f;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glBlendFunc(770, 771);
        GL11.glColor4f(f2, f3, f4, f);
        worldRenderer.quadsToTriangles();
        worldRenderer.pos(d, d4, 0.0);
        worldRenderer.pos(d3, d4, 0.0);
        worldRenderer.pos(d3, d2, 0.0);
        worldRenderer.pos(d, d2, 0.0);
        tessellator.draw();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
    }

    public static void setupCamera() {
        GL11.glEnable(3042);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glEnable(2848);
        GL11.glDisable(3553);
        GL11.glDisable(2929);
        RenderUtils.minecraft.entityRenderer.setupCameraTransform(RenderUtils.minecraft.timer.renderPartialTicks, 0);
    }

    public static void setColor(int n) {
        float f = (float)(n >> 24 & 0xFF) / 255.0f;
        float f2 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f3 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f4 = (float)(n & 0xFF) / 255.0f;
        GL11.glColor4f(f2, f3, f4, f);
    }

    public static void drawMicrosoftLogo(double d, double d2, int n) {
        RenderUtils.drawRect(d, d2, d + (double)n, d2 + (double)n, Colors.rgba(242, 80, 35, 255));
        RenderUtils.drawRect(d + (double)n + 2.0, d2, d + (double)(n * 2) + 2.0, d2 + (double)n, Colors.rgba(124, 187, 0, 255));
        RenderUtils.drawRect(d, d2 + (double)n + 2.0, d + (double)n, d2 + (double)(n * 2) + 2.0, Colors.rgba(1, 163, 240, 255));
        RenderUtils.drawRect(d + (double)n + 2.0, d2 + (double)n + 2.0, d + (double)(n * 2) + 2.0, d2 + (double)(n * 2) + 2.0, Colors.rgba(255, 184, 2, 255));
    }

    public static void glColor(int n) {
        float f = (float)(n >> 24 & 0xFF) / 255.0f;
        float f2 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f3 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f4 = (float)(n & 0xFF) / 255.0f;
        GL11.glColor4f(f2, f3, f4, f);
    }

    public static void drawRoundedRectOutline(double d, double d2, double d3, double d4, double d5, float f, int n) {
        int n2;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        RenderUtils.glColor(n);
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glLineWidth(f);
        GL11.glBegin(3);
        HUD cfr_ignored_0 = (HUD)Modules.HUD.getModule();
        for (n2 = 0; n2 <= 90; n2 += 3) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * (d5 * -1.0));
        }
        n2 = (int)(d2 + d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * (d5 * -1.0)) + 1;
        while ((double)n2 < d7 - d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * (d5 * -1.0)) {
            GL11.glVertex2d(d, n2);
            ++n2;
        }
        for (n2 = 90; n2 <= 180; n2 += 3) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * (d5 * -1.0));
        }
        n2 = (int)(d + d5 + (double)MathHelper.calculateAmount(Math.PI) * (d5 * -1.0)) + 1;
        while ((double)n2 < d6 - d5 + (double)MathHelper.calculateAmount(0.0) * d5) {
            GL11.glVertex2d(n2, d7);
            ++n2;
        }
        for (n2 = 0; n2 <= 90; n2 += 3) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * d5);
        }
        n2 = (int)(d7 - d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * d5);
        while ((double)n2 > d2 + d5 + (double)MathHelper.calculateAmount2(1.5707963267948966) * d5) {
            GL11.glVertex2d(d + d3, n2);
            --n2;
        }
        for (n2 = 90; n2 <= 180; n2 += 3) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * d5);
        }
        n2 = (int)(d6 - d5 + (double)MathHelper.calculateAmount(Math.PI) * d5);
        while ((double)n2 > d + d5 + (double)MathHelper.sin(0.0f) * (d5 * -1.0) - 1.0) {
            GL11.glVertex2d(n2, d2);
            --n2;
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawRoundedRectWithRainbowOutline(double d, double d2, double d3, double d4, double d5, float f, int n, long l, boolean bl) {
        int n2;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        RenderUtils.glColor(n);
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glBegin(9);
        for (n2 = 0; n2 <= 90; ++n2) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n2 = 90; n2 <= 180; ++n2) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n2 = 0; n2 <= 90; ++n2) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * d5);
        }
        for (n2 = 90; n2 <= 180; ++n2) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * d5);
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        RenderUtils.drawRainbowRoundedRectOutline(d, d2, d3, d4, d5, f, l, bl);
    }

    public static void drawImage(ResourceLocation resourceLocation, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
        GL11.glDisable(2929);
        GL11.glEnable(3042);
        GL11.glDepthMask(false);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        RenderUtils.glColor(n);
        minecraft.getTextureManager().bindTexture(resourceLocation);
        Gui.drawModalRectWithCustomSizedTexture(n2, n3, n8, n9, n4, n5, n6, n7);
        GL11.glDepthMask(true);
        GL11.glDisable(3042);
        GL11.glEnable(2929);
    }

    public static void drawRoundedRectWithRainbowOutline(double d, double d2, double d3, double d4, double d5, float f, int n, long l) {
        int n2;
        double d6 = d + d3;
        double d7 = d2 + d4;
        GL11.glPushAttrib(0);
        GL11.glDisable(3553);
        RenderUtils.glColor(n);
        GlStateManager.enableBlend();
        GL11.glEnable(2848);
        GL11.glBegin(9);
        for (n2 = 0; n2 <= 90; ++n2) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * (d5 * -1.0), d2 + d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n2 = 90; n2 <= 180; ++n2) {
            GL11.glVertex2d(d + d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * (d5 * -1.0), d7 - d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * (d5 * -1.0));
        }
        for (n2 = 0; n2 <= 90; ++n2) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * d5, d7 - d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * d5);
        }
        for (n2 = 90; n2 <= 180; ++n2) {
            GL11.glVertex2d(d6 - d5 + (double)MathHelper.calculateAmount((double)n2 * (Math.PI / 180)) * d5, d2 + d5 + (double)MathHelper.calculateAmount2((double)n2 * (Math.PI / 180)) * d5);
        }
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glPopAttrib();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        RenderUtils.drawRainbowRoundedRectOutline(d, d2, d3, d4, d5, f, l);
    }

    public static void renderItem(ItemStack itemStack, float f, float f2, double d) {
        GL11.glPushMatrix();
        GlStateManager.disableLighting();
        if (RenderUtils.minecraft.theWorld != null) {
            GL11.glPushMatrix();
            GL11.glRotatef(-30.0f, 0.0f, 1.0f, 0.0f);
            GL11.glRotatef(165.0f, 1.0f, 0.0f, 0.0f);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
        }
        GL11.glPushMatrix();
        GlStateManager.disableAlpha();
        GlStateManager.clear(256);
        RenderUtils.minecraft.getRenderItem().zLevel = -150.0f;
        minecraft.getRenderItem().handleItemStack2(itemStack, f, f2, d);
        RenderUtils.minecraft.getRenderItem().zLevel = 0.0f;
        GlStateManager.enableBlend();
        float f3 = 0.5f;
        GL11.glScalef(f3, f3, f3);
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.enableDepth();
        GL11.glScalef(2.0f, 2.0f, 2.0f);
        GlStateManager.enableAlpha();
        GL11.glPopMatrix();
        GL11.glPopMatrix();
    }

    public static void renderItem(ItemStack itemStack, double d, double d2) {
        GL11.glPushMatrix();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld != null) {
            GL11.glPushMatrix();
            GL11.glRotatef(-30.0f, 0.0f, 1.0f, 0.0f);
            GL11.glRotatef(165.0f, 1.0f, 0.0f, 0.0f);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
        }
        GL11.glPushMatrix();
        GlStateManager.disableAlpha();
        GlStateManager.clear(256);
        minecraft.getRenderItem().zLevel = -150.0f;
        minecraft.getRenderItem().handleItemStack(itemStack, (float)d, (float)d2);
        minecraft.getRenderItem().zLevel = 0.0f;
        GlStateManager.enableBlend();
        float f = 0.5f;
        GL11.glScalef(f, f, f);
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.enableDepth();
        GL11.glScalef(2.0f, 2.0f, 2.0f);
        GlStateManager.enableAlpha();
        GL11.glPopMatrix();
        GL11.glPopMatrix();
    }

    public static void drawCapsule(float f, float f2, float f3, int n, double d) {
        int n2;
        float f4 = (float)(n >> 24 & 0xFF) / 255.0f;
        float f5 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f6 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f7 = (float)(n & 0xFF) / 255.0f;
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glBlendFunc(770, 771);
        GL11.glColor4f(f5, f6, f7, f4);
        GL11.glBegin(9);
        for (n2 = 180; n2 > -1; --n2) {
            GL11.glVertex2d((double)f - d - Math.sin(Math.toRadians(n2)) * (double)f3, (double)f2 + Math.cos(Math.toRadians(n2)) * (double)f3);
        }
        for (n2 = 360; n2 > 180; --n2) {
            GL11.glVertex2d((double)f + d - Math.sin(Math.toRadians(n2)) * (double)f3, (double)f2 + Math.cos(Math.toRadians(n2)) * (double)f3);
        }
        GL11.glEnd();
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static int interpolateColor(Color color, Color color2, double d) {
        int n = (int)((double)color.getRed() + (double)(color2.getRed() - color.getRed()) * d);
        int n2 = (int)((double)color.getGreen() + (double)(color2.getGreen() - color.getGreen()) * d);
        int n3 = (int)((double)color.getBlue() + (double)(color2.getBlue() - color.getBlue()) * d);
        int n4 = (int)((double)color.getAlpha() + (double)(color2.getAlpha() - color.getAlpha()) * d);
        try {
            return new Color(n, n2, n3, n4).getRGB();
        }
        catch (Exception exception) {
            return -1;
        }
    }

    public static void drawAnimatedTargetRing(Render3DEvent marker19Impl7, Color color, Entity entity) {
        if (entity != null) {
            double d;
            double d2;
            int n;
            ringAlpha = 200;
            double d3 = (double)entity.height + 0.2;
            if (!ringDescending && ringHeight < d3 + 0.5) {
                ringHeight += 0.01;
                ringTrailHeight += 0.01;
            } else {
                ringDescending = true;
                ringTrailHeight = ringHeight + 0.5;
            }
            if (ringDescending && ringHeight > -0.5) {
                ringHeight -= 0.01;
                ringTrailHeight -= 0.01;
            } else {
                ringDescending = false;
                ringTrailHeight = ringHeight - 0.5;
            }
            GL11.glPushMatrix();
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glDisable(3553);
            GlStateManager.disableDepth();
            GL11.glDisable(2896);
            GL11.glLineWidth(1.0f);
            GL11.glShadeModel(7425);
            double d4 = 0.7;
            double d5 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)marker19Impl7.getPartialTicks() - RenderUtils.minecraft.getRenderManager().renderPosX;
            double d6 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)marker19Impl7.getPartialTicks() - RenderUtils.minecraft.getRenderManager().renderPosY;
            double d7 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)marker19Impl7.getPartialTicks() - RenderUtils.minecraft.getRenderManager().renderPosZ;
            double d8 = ((EntityLivingBase)entity).getHealth() / (((EntityLivingBase)entity).getMaxHealth() / 100.0f) / 100.0f;
            animatedHealth = (float)((double)animatedHealth + (d8 - (double)animatedHealth) * (double)0.85f);
            long l = Sys.getTime() * 1000L / Sys.getTimerResolution();
            GlStateManager.disableCull();
            GL11.glBegin(5);
            for (n = 0; n <= 360; ++n) {
                d2 = d4 * Math.cos((double)n * Math.PI / 180.0);
                d = d4 * Math.sin((double)n * Math.PI / 180.0);
                RenderUtils.glColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
                GL11.glVertex3d(d5 + d2, d6 + MathHelper.clamp_double(ringHeight, 0.0, d3), d7 + d);
                RenderUtils.glColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 0));
                GL11.glVertex3d(d5 + d2, d6 + MathHelper.clamp_double(ringTrailHeight, 0.0, d3), d7 + d);
            }
            GL11.glEnd();
            GL11.glLineWidth(2.0f);
            GL11.glBegin(3);
            for (n = 0; n <= 360; ++n) {
                d2 = d4 * Math.cos((double)n * Math.PI / 180.0);
                d = d4 * Math.sin((double)n * Math.PI / 180.0);
                RenderUtils.glColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), ringAlpha));
                GL11.glVertex3d(d5 + d2, d6 + MathHelper.clamp_double(ringHeight, 0.0, d3), d7 + d);
                l += 6L;
            }
            GL11.glEnd();
            GlStateManager.enableDepth();
            GL11.glEnable(2929);
            GL11.glDisable(2848);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
        }
    }

    public static void drawRainbowArc(double d, double d2, double d3, double d4, double d5, float f, long l) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        if (d3 > d4) {
            double d6 = d4;
            d4 = d3;
            d3 = d6;
        }
        GL11.glLineWidth(f);
        GL11.glEnable(2848);
        GL11.glBegin(3);
        int n = 0;
        for (double d7 = d3; d7 <= d4; d7 += 2.0) {
            double d8 = Math.cos(d7 * Math.PI / 180.0) * d5;
            double d9 = Math.sin(d7 * Math.PI / 180.0) * d5;
            RenderUtils.glColor(Colors.getHudColor((long)n));
            GL11.glVertex2d(d + d8, d2 + d9);
            n = (int)((long)n - l);
        }
        GL11.glEnd();
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawOutlinedTrapezoid(double d, double d2, double d3, double d4, Color color, Color color2) {
        RenderUtils.drawTrapezoid(d, d2, d3, d4, color);
        RenderUtils.drawTrapezoidOutline(d, d2, d3, d4, color2);
    }

    public static void drawBoxBorder(float f, float f2, float f3, float f4, float f5, float f6, Color color) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        GL11.glColor4f(0.0f, 0.0f, 0.0f, 1.0f);
        GL11.glDisable(3553);
        GL11.glLineWidth(1.0f);
        GL11.glBegin(7);
        GL11.glVertex2f(f, f2);
        GL11.glVertex2f(f, f4);
        GL11.glVertex2f(f + 1.5f, f4);
        GL11.glVertex2f(f + 1.5f, f2);
        GL11.glVertex2f(f3 - 1.5f, f2);
        GL11.glVertex2f(f3 - 1.5f, f4);
        GL11.glVertex2f(f3, f4);
        GL11.glVertex2f(f3, f2);
        GL11.glVertex2f(f + 1.5f, f2);
        GL11.glVertex2f(f + 1.5f, f2 + 1.5f);
        GL11.glVertex2f(f3 - 1.5f, f2 + 1.5f);
        GL11.glVertex2f(f3 - 1.5f, f2);
        GL11.glVertex2f(f + 1.5f, f4 - 1.5f);
        GL11.glVertex2f(f + 1.5f, f4);
        GL11.glVertex2f(f3 - 1.5f, f4);
        GL11.glVertex2f(f3 - 1.5f, f4 - 1.5f);
        RenderUtils.glColor(color.darker().darker().darker());
        GL11.glVertex2f(f + 0.5f, f2 + 0.5f);
        GL11.glVertex2f(f + 0.5f, f4 - 0.5f);
        GL11.glVertex2f(f + 1.0f, f4 - 0.5f);
        GL11.glVertex2f(f + 1.0f, f2 + 0.5f);
        GL11.glVertex2f(f3 - 1.0f, f2 + 0.5f);
        GL11.glVertex2f(f3 - 1.0f, f4 - 0.5f);
        GL11.glVertex2f(f3 - 0.5f, f4 - 0.5f);
        GL11.glVertex2f(f3 - 0.5f, f2 + 0.5f);
        GL11.glVertex2f(f + 0.5f, f2 + 0.5f);
        GL11.glVertex2f(f + 0.5f, f2 + 1.0f);
        GL11.glVertex2f(f3 - 0.5f, f2 + 1.0f);
        GL11.glVertex2f(f3 - 0.5f, f2 + 0.5f);
        GL11.glVertex2f(f + 0.5f, f4 - 1.0f);
        GL11.glVertex2f(f + 0.5f, f4 - 0.5f);
        GL11.glVertex2f(f3 - 0.5f, f4 - 0.5f);
        GL11.glVertex2f(f3 - 0.5f, f4 - 1.0f);
        GL11.glEnd();
        GL11.glEnable(3553);
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void draw2DBox(double d, double d2, double d3, double d4, float f, boolean bl, boolean bl2) {
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glPushMatrix();
        if (bl) {
            double d5 = Math.abs(d3 - d);
            double d6 = Math.abs(d4 - d2);
            double d7 = d5 / 4.0;
            double d8 = d6 / 4.0;
            int n = 0;
            if (d5 != 0.0 && d6 != 0.0) {
                double d9;
                if (bl2) {
                    GL11.glLineWidth(2.5f);
                    RenderUtils.glColor(Color.BLACK);
                    GL11.glBegin(3);
                    GL11.glVertex2d(d + d7, d2);
                    GL11.glVertex2d(d, d2);
                    GL11.glVertex2d(d, d2 + d8);
                    GL11.glEnd();
                    GL11.glBegin(3);
                    GL11.glVertex2d(d, d2 + d6 - d8);
                    GL11.glVertex2d(d, d2 + d6);
                    GL11.glVertex2d(d + d7, d2 + d6);
                    GL11.glEnd();
                    GL11.glBegin(3);
                    GL11.glVertex2d(d + d5 - d7, d2 + d6);
                    GL11.glVertex2d(d + d5, d2 + d6);
                    GL11.glVertex2d(d + d5, d2 + d6 - d8);
                    GL11.glEnd();
                    GL11.glBegin(3);
                    GL11.glVertex2d(d + d5, d2 + d8);
                    GL11.glVertex2d(d + d5, d2);
                    GL11.glVertex2d(d + d5 - d7, d2);
                    GL11.glEnd();
                }
                GL11.glLineWidth(1.5f);
                GL11.glBegin(3);
                for (d9 = 0.0; d9 <= d7; d9 += d7 / 8.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d7 - d9, d2);
                    n -= 120;
                }
                for (d9 = 0.0; d9 <= d8; d9 += d8 / 8.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d, d2 + d9);
                    n -= 120;
                }
                GL11.glEnd();
                GL11.glBegin(3);
                for (d9 = 0.0; d9 <= d8; d9 += d8 / 8.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d, d2 + d6 - d8 + d9);
                    n -= 120;
                }
                for (d9 = 0.0; d9 <= d7; d9 += d7 / 8.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d9, d2 + d6);
                    n -= 120;
                }
                GL11.glEnd();
                GL11.glBegin(3);
                for (d9 = 0.0; d9 <= d7; d9 += d7 / 8.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d5 - d7 + d9, d2 + d6);
                    n -= 240;
                }
                for (d9 = 0.0; d9 <= d8; d9 += d8 / 8.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d5, d2 + d6 - d9);
                    n -= 240;
                }
                GL11.glEnd();
                GL11.glBegin(3);
                for (d9 = 0.0; d9 <= d8; d9 += d8 / 8.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d5, d2 + d8 - d9);
                    n -= 240;
                }
                for (d9 = 0.0; d9 <= d7; d9 += d7 / 8.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d5 - d9, d2);
                    n -= 240;
                }
                GL11.glEnd();
            }
        } else {
            GL11.glLineWidth(2.5f);
            double d10 = Math.abs(d3 - d);
            double d11 = Math.abs(d4 - d2);
            if (bl2) {
                RenderUtils.glColor(new Color(-16777216));
                GL11.glBegin(3);
                GL11.glVertex2d(d, d2);
                GL11.glVertex2d(d + (d3 - d), d2);
                GL11.glVertex2d(d + (d3 - d), d2 + (d4 - d2));
                GL11.glVertex2d(d, d2 + (d4 - d2));
                GL11.glVertex2d(d, d2);
                GL11.glEnd();
            }
            GL11.glLineWidth(1.5f);
            GL11.glBegin(3);
            int n = 0;
            if (d11 != 0.0 && d10 != 0.0) {
                double d12;
                for (d12 = 0.0; d12 <= d11; d12 += d11 / 10.0) {
                    RenderUtils.glColor(Colors.getHudColor((long)n));
                    GL11.glVertex2d(d, d2 + d12);
                    n -= 240;
                }
                for (d12 = 0.0; d12 <= d10; d12 += d10 / 10.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d12, d2 + d11);
                    n -= 240;
                }
                for (d12 = 0.0; d12 <= d11; d12 += d11 / 10.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d10, d2 + d11 - d12);
                    n += 240;
                }
                for (d12 = 0.0; d12 <= d10; d12 += d10 / 10.0) {
                    RenderUtils.glColor(new Color(Colors.getHudColor((long)n)));
                    GL11.glVertex2d(d + d10 - d12, d2);
                    n += 240;
                }
            }
            GL11.glVertex2d(d, d2);
            GL11.glEnd();
        }
        GL11.glPopMatrix();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void drawEntityOnScreen(int n, int n2, float f, EntityLivingBase entityLivingBase) {
        GlStateManager.enableColorMaterial();
        GL11.glPushMatrix();
        GlStateManager.color(255.0f, 255.0f, 255.0f, 1.0f);
        GL11.glTranslatef(n, n2, 50.0f);
        GL11.glScalef(-f, f, f);
        GL11.glRotatef(180.0f, 0.0f, 0.0f, 1.0f);
        GL11.glRotatef(135.0f, 0.0f, 1.0f, 0.0f);
        RenderHelper.enableStandardItemLighting();
        GL11.glRotatef(-135.0f, 0.0f, 1.0f, 0.0f);
        GL11.glTranslatef(0.0f, 0.0f, 0.0f);
        RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
        renderManager.setPlayerViewY(1.0f);
        renderManager.setRenderShadow(false);
        renderManager.handleEntity(entityLivingBase, 0.0, 0.0, 0.0, 0.0f, 1.0f);
        renderManager.setRenderShadow(true);
        GL11.glPopMatrix();
        GlStateManager.disableLighting();
        GlStateManager.matrixMode(0);
        GlStateManager.matrixMode(1);
        GlStateManager.disableColorMaterial();
        GlStateManager.disableRescaleNormal();
        ARBMultitexture.glActiveTextureARB(OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        ARBMultitexture.glActiveTextureARB(OpenGlHelper.defaultTexUnit);
    }

    public static double interpolate(double d, double d2, double d3) {
        return d2 + (d - d2) * d3;
    }
}

