/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.utils.render;

import wtf.novoline.event.Render2DEvent;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import wtf.novoline.module.visuals.Chams;

public class ChamsShader {
    private static final Map MAP = new HashMap(13);
    private int programId;
    public Framebuffer framebuffer;
    public int lastDisplayHeight;
    private Minecraft minecraft = Minecraft.getMinecraft();
    private long startTime;
    private int vertexShaderId;
    private int fragmentShaderId;
    public int lastDisplayWidth;
    public Framebuffer framebuffer2;
    public int lastGuiScale;
    private HashMap<String, Integer> uniformLocations;

    private void setChams(Chams chams) {
        GL20.glUniform1i(this.uniformLocations.get("texture"), 0);
        GL20.glUniform1i(this.uniformLocations.get("texture2"), 8);
        GL20.glUniform2f(this.uniformLocations.get("texelSize"), 1.0f / (float)this.minecraft.displayWidth, 1.0f / (float)this.minecraft.displayHeight);
        int[] nArray = new int[]{chams.getShaderColor().getRed(), chams.getShaderColor().getGreen(), chams.getShaderColor().getBlue()};
        float[] fArray = Color.RGBtoHSB(nArray[0], nArray[1], nArray[2], null);
        int n = Color.HSBtoRGB(fArray[0], fArray[1], 0.015f);
        Color color = new Color(n);
        GL20.glUniform3f(this.uniformLocations.get("color"), color.getRed(), color.getGreen(), color.getBlue());
        int n2 = GL20.glGetUniformLocation(this.programId, "time");
        GL20.glUniform1f(n2, (float)(System.currentTimeMillis() - this.startTime) / 1000.0f);
        int n3 = GL20.glGetUniformLocation(this.programId, "resolution");
        GL20.glUniform2f(n3, this.minecraft.displayWidth * 2, this.minecraft.displayHeight * 2);
    }

    private Framebuffer computeFramebuffer(Framebuffer framebuffer) {
        if (framebuffer != null) {
            framebuffer.deleteFramebuffer();
        }
        framebuffer = new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
        return framebuffer;
    }

    public void run() {
        this.framebuffer2 = this.computeFramebuffer(this.framebuffer2);
        this.framebuffer = this.computeFramebuffer(this.framebuffer);
    }

    public ChamsShader() {
        this.programId = ARBShaderObjects.glCreateProgramObjectARB();
        this.uniformLocations = new HashMap();
        this.startTime = System.currentTimeMillis();
        this.vertexShaderId = this.compileShader("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}", 35633);
        this.fragmentShaderId = this.compileShader("#version 120\nuniform sampler2D texture;\nuniform sampler2D texture2;\nuniform vec2 direction;\nuniform vec2 texelSize;\nuniform vec3 _color;\n#define NUM_OCTAVES 16\n\nuniform float time;\nuniform vec2 resolution;\n\nmat3 rotX(float a) {\n\tfloat c = cos(a);\n\tfloat s = sin(a);\n\treturn mat3(\n\t\t1, 0, 0,\n\t\t0, c, -s,\n\t\t0, s, c\n\t);\n}\nmat3 rotY(float a) {\n\tfloat c = cos(a);\n\tfloat s = sin(a);\n\treturn mat3(\n\t\tc, 0, -s,\n\t\t0, 1, 0,\n\t\ts, 0, c\n\t);\n}\n\nfloat random(vec2 pos) {\n\treturn fract(sin(dot(pos.xy, vec2(12.9898, 78.233))) * 43758.5453123);\n}\n\nfloat noise(vec2 pos) {\n\tvec2 i = floor(pos);\n\tvec2 f = fract(pos);\n\tfloat a = random(i + vec2(0.0, 0.0));\n\tfloat b = random(i + vec2(1.0, 0.0));\n\tfloat c = random(i + vec2(0.0, 1.0));\n\tfloat d = random(i + vec2(1.0, 1.0));\n\tvec2 u = f * f * (3.0 - 2.0 * f);\n\treturn mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;\n}\n\nfloat fbm(vec2 pos) {\n\tfloat v = 0.0;\n\tfloat a = 0.5;\n\tvec2 shift = vec2(100.0);\n\tmat2 rot = mat2(cos(0.5), sin(0.5), -sin(0.5), cos(0.5));\n\tfor (int i=0; i<NUM_OCTAVES; i++) {\n\t\tv += a * noise(pos);\n\t\tpos = rot * pos * 2.0 + shift;\n\t\ta *= 0.5;\n\t}\n\treturn v;\n}\n\nvoid main(void) {\n        vec2 texCoord = gl_TexCoord[0].st;\n        if(texture2D(texture2,texCoord).a == 0) return;\n\tvec2 p = (gl_FragCoord.xy * 2.0 - resolution.xy) / min(resolution.x, resolution.y);\n\n\tfloat t = 0.0, d;\n\n\tfloat time2 = 3.0 * time / 2.0;\n\n\tvec2 q = vec2(0.0);\n\tq.x = fbm(p + 0.00 * time2);\n\tq.y = fbm(p + vec2(1.0));\n\tvec2 r = vec2(0.0);\n\tr.x = fbm(p + 1.0 * q + vec2(1.7, 9.2) + 0.15 * time2);\n\tr.y = fbm(p + 1.0 * q + vec2(8.3, 2.8) + 0.126 * time2);\n\tfloat f = fbm(p + r);\n\tvec3 color = mix(\n\t\tvec3(0, 0, 0),\n\t\t_color,\n\t\tclamp((f * f) * 4.0, 0.0, 1.0)\n\t);\n\t\n\n\n\n\tcolor = (f *f * f + 0.6 * f * f + 0.5 * f) * color;\n\n\tgl_FragColor = vec4(color, 1.0);\n}", 35632);
        OpenGlHelper.glAttachShader(this.programId, this.vertexShaderId);
        OpenGlHelper.glAttachShader(this.programId, this.fragmentShaderId);
        OpenGlHelper.glLinkProgram(this.programId);
        this.uniformLocations.put("texture", GL20.glGetUniformLocation(this.programId, "texture"));
        this.uniformLocations.put("texture2", GL20.glGetUniformLocation(this.programId, "texture2"));
        this.uniformLocations.put("texelSize", GL20.glGetUniformLocation(this.programId, "texelSize"));
        this.uniformLocations.put("color", GL20.glGetUniformLocation(this.programId, "_color"));
    }

    private int compileShader(String string, int n) {
        int n2 = ARBShaderObjects.glCreateShaderObjectARB(n);
        ARBShaderObjects.glShaderSourceARB(n2, string);
        ARBShaderObjects.glCompileShaderARB(n2);
        return n2;
    }

    public void handleChams(Chams chams, Render2DEvent marker19Impl22) {
        GL11.glDisable(3042);
        GL11.glPushMatrix();
        GL11.glPushAttrib(8256);
        GlStateManager.enableDepth();
        GL11.glEnable(2929);
        if (this.lastGuiScale != this.minecraft.gameSettings.guiScale || this.lastDisplayWidth != this.minecraft.displayWidth || this.lastDisplayHeight != this.minecraft.displayHeight) {
            this.run();
        }
        this.framebuffer.framebufferClear();
        this.framebuffer2.framebufferClear();
        this.framebuffer2.bindFramebuffer(true);
        this.minecraft.entityRenderer.setupCameraTransform(this.minecraft.timer.renderPartialTicks, 0);
        for (Entity entity : this.minecraft.theWorld.getLoadedEntityList().stream().filter(chams::shouldRender).collect(Collectors.toList())) {
            this.minecraft.getRenderManager().handleEntity(entity, this.minecraft.timer.renderPartialTicks);
        }
        this.minecraft.entityRenderer.setupOverlayRendering();
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        this.framebuffer.bindFramebuffer(true);
        OpenGlHelper.glUseProgram(this.programId);
        this.setChams(chams);
        this.drawFramebufferQuad(this.framebuffer2, marker19Impl22.getScaledResolution());
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit + 7);
        this.drawFramebufferQuad(this.framebuffer2, marker19Impl22.getScaledResolution());
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        this.minecraft.getFramebuffer().bindFramebuffer(true);
        this.drawFramebufferQuad(this.framebuffer, marker19Impl22.getScaledResolution());
        OpenGlHelper.glUseProgram(0);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
        GL11.glEnable(3008);
        this.lastGuiScale = this.minecraft.gameSettings.guiScale;
        this.lastDisplayWidth = this.minecraft.displayWidth;
        this.lastDisplayHeight = this.minecraft.displayHeight;
    }

    private void drawFramebufferQuad(Framebuffer framebuffer, ScaledResolution scaledResolution) {
        GL11.glBindTexture(3553, framebuffer.framebufferTexture);
        GL11.glBegin(7);
        GL11.glTexCoord2d(0.0, 1.0);
        GL11.glVertex2d(0.0, 0.0);
        GL11.glTexCoord2d(0.0, 0.0);
        GL11.glVertex2d(0.0, scaledResolution.getScaledHeight());
        GL11.glTexCoord2d(1.0, 0.0);
        GL11.glVertex2d(scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight());
        GL11.glTexCoord2d(1.0, 1.0);
        GL11.glVertex2d(scaledResolution.getScaledWidth(), 0.0);
        GL11.glEnd();
    }
}

