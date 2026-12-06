/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public final class ChestESP
extends Module {
    private static final Map MAP = new HashMap(13);
    @ConfigKey(value="color-box")
    private final StringValue colorBox;
    @ConfigKey(value="color-ender")
    private final ColorValue colorEnder;
    private final FloatBuffer floatBuffer;
    @ConfigKey(value="bordered")
    private final BooleanValue bordered;
    @ConfigKey(value="color-visible")
    private final ColorValue colorVisible;
    private final FloatBuffer floatBuffer2;
    private final FloatBuffer floatBuffer3;
    private int intValue;
    @ConfigKey(value="color")
    private final ColorValue color = ColorValue.createColorValue(-65339);
    private final IntBuffer intBuffer;
    @ConfigKey(value="color-hidden")
    private final ColorValue colorHidden;
    @ConfigKey(value="mode")
    private final StringValue mode;

    private @NonNull AxisAlignedBB computeAxisAlignedBB(double d, double d2, double d3) {
        RenderManager renderManager = this.minecraft.getRenderManager();
        return new AxisAlignedBB(d + (double)0.05f - renderManager.renderPosX, d2 - renderManager.renderPosY, d3 + (double)0.05f - renderManager.renderPosZ, d + (double)1.95f - renderManager.renderPosX, d2 + (double)0.9f - renderManager.renderPosY, d3 + (double)0.95f - renderManager.renderPosZ);
    }

    public void renderOne() {
        this.checkSetupFbo();
        GL11.glPushAttrib(1048575);
        GL11.glDisable(3008);
        GL11.glDisable(3553);
        GL11.glDisable(2896);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glLineWidth(3.0f);
        GL11.glEnable(2848);
        GL11.glEnable(2960);
        GL11.glClear(1024);
        GL11.glClearStencil(15);
        GL11.glStencilFunc(512, 1, 15);
        GL11.glStencilOp(7681, 7681, 7681);
        GL11.glPolygonMode(1032, 6913);
    }

    public ColorValue getColorHidden() {
        return this.colorHidden;
    }

    public ColorValue getColorVisible() {
        return this.colorVisible;
    }

    public void renderFive() {
        GL11.glPolygonOffset(1.0f, 2000000.0f);
        GL11.glDisable(10754);
        GL11.glEnable(2929);
        GL11.glDepthMask(true);
        GL11.glDisable(2960);
        GL11.glDisable(2848);
        GL11.glHint(3154, 4352);
        GL11.glEnable(3042);
        GL11.glEnable(2896);
        GL11.glEnable(3553);
        GL11.glEnable(3008);
        GL11.glPopAttrib();
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        if (this.mode.checkText2("2D")) {
            long l = 0L;
            for (TileEntity tileEntity : this.getList()) {
                BlockPos pos = tileEntity.getPos();
                AxisAlignedBB axisAlignedBB = new AxisAlignedBB((double)pos.getX() + 0.1, pos.getY(), (double)pos.getZ() + 0.1, (double)pos.getX() + 0.9, (double)pos.getY() + 0.8, (double)pos.getZ() + 0.9);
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
                if (vector4d == null) continue;
                double d = vector4d.x;
                double d2 = vector4d.y;
                double d3 = vector4d.z;
                double d4 = vector4d.w;
                if (!this.mode.checkText2("2D")) continue;
                double d5 = GuiScaleUtil.getInverseScale(true);
                double d6 = d * (1.0 / d5);
                double d7 = d2 * (1.0 / d5);
                double d8 = d3 * (1.0 / d5);
                double d9 = d4 * (1.0 / d5);
                if (this.colorBox.checkText2("Client")) {
                    RenderUtils.drawBoxBorder((float)d6, (float)d7, (float)d8, (float)d9, new Color(Colors.getHudColor(l)), (Boolean)this.bordered.getValue());
                    l -= 240L;
                } else if (tileEntity instanceof TileEntityEnderChest) {
                    RenderUtils.drawBoxBorder((float)d6, (float)d7, (float)d8, (float)d9, this.colorEnder.getColor(), (Boolean)this.bordered.getValue());
                } else {
                    RenderUtils.drawBoxBorder((float)d6, (float)d7, (float)d8, (float)d9, this.color.getColor(), (Boolean)this.bordered.getValue());
                }
                GL11.glScaled(1.0 / d5, 1.0 / d5, 1.0 / d5);
            }
        }
    }

    public void renderTwo() {
        GL11.glStencilFunc(512, 0, 15);
        GL11.glStencilOp(7681, 7681, 7681);
        GL11.glPolygonMode(1032, 6914);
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

    private List<TileEntity> getList() {
        return this.minecraft.theWorld.getTickableTileEntities().stream().filter(tileEntity -> tileEntity instanceof TileEntityChest || tileEntity instanceof TileEntityEnderChest).collect(Collectors.toList());
    }

    public void renderThree() {
        GL11.glStencilFunc(514, 1, 15);
        GL11.glStencilOp(7680, 7680, 7680);
        GL11.glPolygonMode(1032, 6913);
    }

    public void renderFour(int n) {
        this.setColor(n);
        GL11.glDepthMask(false);
        GL11.glDisable(2929);
        GL11.glEnable(10754);
        GL11.glPolygonOffset(1.0f, -2000000.0f);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0f, 240.0f);
    }

    public void renderTwoDuplicate() {
        GL11.glStencilFunc(512, 0, 15);
        GL11.glStencilOp(7681, 7681, 7681);
        GL11.glPolygonMode(1032, 6914);
    }

    public ColorValue getColor() {
        return this.color;
    }

    private @NonNull AxisAlignedBB computeAxisAlignedBB2(double d, double d2, double d3) {
        RenderManager renderManager = this.minecraft.getRenderManager();
        return new AxisAlignedBB(d + (double)0.05f - renderManager.renderPosX, d2 - renderManager.renderPosY, d3 + (double)0.05f - renderManager.renderPosZ - 1.0, d + (double)0.95f - renderManager.renderPosX, d2 + (double)0.9f - renderManager.renderPosY, d3 + (double)0.95f - renderManager.renderPosZ);
    }

    public void setColor(int n) {
        float f = (float)(n >> 24 & 0xFF) / 255.0f;
        boolean bl = true;
        float f2 = (float)(n >> 16 & 0xFF) / 255.0f;
        float f3 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f4 = (float)(n & 0xFF) / 255.0f;
        if (f == 0.0f) {
            f = 1.0f;
        }
        GL11.glColor4f(f2, f3, f4, f);
    }

    public void renderThreeDuplicate() {
        GL11.glStencilFunc(514, 1, 15);
        GL11.glStencilOp(7680, 7680, 7680);
        GL11.glPolygonMode(1032, 6913);
    }

    public int toArgb(float f, float f2, float f3, float f4) {
        return ((int)(f4 * 255.0f) & 0xFF) << 24 | ((int)(f * 255.0f) & 0xFF) << 16 | ((int)(f2 * 255.0f) & 0xFF) << 8 | (int)(f3 * 255.0f) & 0xFF;
    }

    public ColorValue getColorEnder() {
        return this.colorEnder;
    }

    public void setFramebuffer(Framebuffer framebuffer) {
        EXTFramebufferObject.glDeleteRenderbuffersEXT(framebuffer.depthBuffer);
        int n = EXTFramebufferObject.glGenRenderbuffersEXT();
        EXTFramebufferObject.glBindRenderbufferEXT(36161, n);
        EXTFramebufferObject.glRenderbufferStorageEXT(36161, 34041, Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight);
        EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36128, 36161, n);
        EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, n);
    }

    private @NonNull AxisAlignedBB computeAxisAlignedBB3(double d, double d2, double d3) {
        RenderManager renderManager = this.minecraft.getRenderManager();
        return new AxisAlignedBB(d + (double)0.05f - renderManager.renderPosX, d2 - renderManager.renderPosY, d3 + (double)0.05f - renderManager.renderPosZ, d + (double)0.95f - renderManager.renderPosX, d2 + (double)0.9f - renderManager.renderPosY, d3 + (double)0.95f - renderManager.renderPosZ);
    }

    @EventTarget
    public void onRender3D(Render3DEvent marker19Impl7) {
        if (this.mode.checkText2("Filled")) {
            for (TileEntity tileEntity : this.getList()) {
                if (tileEntity.isInvalid() || this.minecraft.theWorld.getBlockState(tileEntity.getPos()) == null) continue;
                if (tileEntity instanceof TileEntityEnderChest) {
                    this.renderChest(tileEntity, this.colorEnder.getColor());
                    continue;
                }
                this.renderChest(tileEntity, this.color.getColor());
            }
        }
    }

    public void checkSetupFbo() {
        Framebuffer framebuffer = Minecraft.getMinecraft().getFramebuffer();
        boolean bl = false;
        if (framebuffer != null && framebuffer.depthBuffer > -1) {
            this.setFramebuffer(framebuffer);
            framebuffer.depthBuffer = -1;
        }
    }

    public float[] toRgbWithAlpha200(Color color) {
        return new float[]{color.getRed(), color.getGreen(), color.getBlue(), 200.0f};
    }

    private void renderChest(@NonNull TileEntity tileEntity, Color color) {
        double d = tileEntity.getPos().getX();
        double d2 = tileEntity.getPos().getY();
        double d3 = tileEntity.getPos().getZ();
        AxisAlignedBB axisAlignedBB = null;
        Block block = this.minecraft.theWorld.getBlockState(new BlockPos(d, d2, d3)).getBlock();
        Block block2 = this.minecraft.theWorld.getBlockState(new BlockPos(d + 1.0, d2, d3)).getBlock();
        Block block3 = this.minecraft.theWorld.getBlockState(new BlockPos(d - 1.0, d2, d3)).getBlock();
        Block block4 = this.minecraft.theWorld.getBlockState(new BlockPos(d, d2, d3 + 1.0)).getBlock();
        Block block5 = this.minecraft.theWorld.getBlockState(new BlockPos(d, d2, d3 - 1.0)).getBlock();
        if (block2 == block) {
            axisAlignedBB = this.computeAxisAlignedBB(d, d2, d3);
        } else if (block5 == block) {
            axisAlignedBB = this.computeAxisAlignedBB2(d, d2, d3);
        } else if (block3 != block && block4 != block) {
            axisAlignedBB = this.computeAxisAlignedBB3(d, d2, d3);
        }
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GL11.glEnable(2848);
        float[] fArray = this.toRgbWithAlpha200(color);
        RenderHelper.handleAxisAlignedBB(axisAlignedBB, 1.0f, this.toArgb(fArray[0] / 255.0f, fArray[1] / 255.0f, fArray[2] / 255.0f, 0.2f));
        GL11.glDisable(2848);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.enableAlpha();
    }

    public StringValue getMode() {
        return this.mode;
    }

    public ChestESP(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
        super(moduleManager, moduleCategory, name, displayName);
        this.colorEnder = ColorValue.createColorValue(-65339);
        this.mode = StringValue.createStringValue("Outline").computeStringValue("Outline", "Filled", "Chams", "2D");
        this.colorVisible = ColorValue.createColorValue(new Color(255, 101, 101).getRGB());
        this.colorHidden = ColorValue.createColorValue(new Color(165, 163, 165).getRGB());
        this.colorBox = StringValue.createStringValue("Client").computeStringValue("Static", "Client");
        this.bordered = BooleanValue.createBooleanValue(true);
        this.intBuffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asIntBuffer();
        this.floatBuffer2 = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.floatBuffer3 = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.floatBuffer = ByteBuffer.allocateDirect(4 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        ModuleSettings.register(new ModuleSetting("CHESTESP_MODE", "Mode", SettingType.COMBOBOX, (Module)this, this.mode));
        ModuleSettings.register(new ModuleSetting("CHESTESP_BOX_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, (Module)this, this.colorBox, () -> this.mode.checkText2("2D")));
        ModuleSettings.register(new ModuleSetting("CHESTESP_COLOR", "Chest", SettingType.COLOR_PICKER, (Module)this, this.color, null, () -> !this.mode.checkText2("Chams") && (!this.mode.checkText2("2D") || this.colorBox.checkText2("Static"))));
        ModuleSettings.register(new ModuleSetting("CHESTESP_COLOR_ENDER", "Ender Chest", SettingType.COLOR_PICKER, (Module)this, this.colorEnder, null, () -> !this.mode.checkText2("Chams") && (!this.mode.checkText2("2D") || this.colorBox.checkText2("Static"))));
        ModuleSettings.register(new ModuleSetting("CHESTESP_BOX_BORDERED", "Bordered", SettingType.CHECKBOX, (Module)this, this.bordered, () -> this.mode.checkText2("2D")));
        ModuleSettings.register(new ModuleSetting("CHESTESP_COLOR", "Chams Visible", SettingType.COLOR_PICKER, (Module)this, this.colorVisible, null, () -> this.mode.checkText2("Chams")));
        ModuleSettings.register(new ModuleSetting("CHESTESP_COLOR", "Chams Hidden", SettingType.COLOR_PICKER, (Module)this, this.colorHidden, null, () -> this.mode.checkText2("Chams")));
    }
}

