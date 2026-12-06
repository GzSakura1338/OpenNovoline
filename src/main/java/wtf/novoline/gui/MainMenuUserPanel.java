/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui;

import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.font.IconFont2Font;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;
import java.awt.Color;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ForkJoinPool;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import net.skidunion.UserInfo;
import org.apache.commons.io.IOUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class MainMenuUserPanel {
    private float halfWidth;
    private float scrollTarget;
    private boolean blocked;
    private float radius;
    private float centerX;
    private float centerY;
    private boolean draggingScrollbar;
    private NovolineMainMenu novolineMainMenu;
    private float smoothScroll;
    private float scrollbarPosition;
    private float lastMouseY;
    private String content = "";
    private float initialRadius;
    private boolean expanded;
    private String contentUrl = "";
    private float halfHeight;
    private String iconGlyph = "";

    public void handleNumber(int n, int n2, Color color, Color color2) {
        double d;
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)(this.centerX - 15.0f), (double)(this.centerY - 15.0f), (double)(this.halfWidth * 2.0f), (double)(this.halfHeight * 2.0f), (double)(this.radius * 2.0f), 2.0, color, false);
        CustomFontRenderer hasNumber3 = IconFont2Font.FAMILY.ofSize(30);
        CustomFontRenderer hasNumber32 = PosteramaFont.FAMILY.ofSize(17);
        hasNumber3.drawString((CharSequence)this.iconGlyph, (double)(this.centerX - (float)(hasNumber3.getStringWidth(this.iconGlyph) / 2)), (double)(this.centerY - (float)(hasNumber3.getHeight() / 2)), !this.blocked ? (this.checkNumber(n, n2) ? color2.getRGB() : 0xFFFFFF) : new Color(200, 200, 200).getRGB(), false);
        double d2 = 0.0;
        int n3 = 0;
        if (this.content != null && !this.content.isEmpty()) {
            n3 = this.wrapContentLines(hasNumber32).size();
            d2 = n3 * (hasNumber32.getHeight() + 3) / 2;
        }
        double d3 = this.content == null || this.content.isEmpty() ? 15.0 : Math.min(20.0 + d2, 140.0);
        double d4 = d = this.content == null || this.content.isEmpty() ? (double)((hasNumber32.getStringWidth("Retrieving data...") + 35) / 2) : 120.0;
        if (this.expanded) {
            this.halfWidth = (float)Math.min(d, (double)this.halfWidth + (d - (double)this.halfWidth) * 0.025);
            this.halfHeight = (float)Math.min(d3, (double)this.halfHeight + (d3 - (double)this.halfHeight) * 0.025);
        } else if (this.halfWidth > this.radius || this.halfHeight > this.radius) {
            this.halfWidth = (float)((double)this.halfWidth + (double)(this.radius - this.halfWidth) * 0.04);
            this.halfHeight = (float)((double)this.halfHeight + (double)(this.radius - this.halfHeight) * 0.04);
        }
        double d5 = this.halfHeight * 2.0f - 31.0f;
        double d6 = this.halfHeight * 2.0f - 5.0f - (this.centerY - this.radius);
        double d7 = n3 * (hasNumber32.getHeight() + 3) + 8;
        double d8 = d6 / d7 * d5;
        double d9 = d5 - d8;
        double d10 = d7 - d5;
        double d11 = d10 / d9;
        this.smoothScroll = (float)((double)this.smoothScroll + (double)(this.scrollTarget - this.smoothScroll) * 0.1);
        this.scrollTarget = (float)((double)this.scrollbarPosition * d11);
        if (d7 > d6) {
            int n4;
            if (this.isOverContent(n, n2) && (n4 = Mouse.getDWheel()) != 0) {
                this.scrollbarPosition = n4 < 0 ? (this.scrollbarPosition += 10.0f) : (this.scrollbarPosition -= 10.0f);
            }
            this.scrollbarPosition = (float)MathHelper.clamp_double(this.scrollbarPosition, 0.0, d5 - d8);
        }
        if (this.expanded) {
            if (this.content != null && !this.content.isEmpty()) {
                StencilUtil.beginWrite(false);
                RenderUtils.drawRect(this.centerX - 6.0f, this.centerY + 15.0f, this.centerX - 6.0f + this.halfWidth * 2.0f, this.halfHeight * 2.0f - 5.0f, -1);
                StencilUtil.beginRead(true);
                List<String> list = this.wrapContentLines(hasNumber32);
                int n5 = 0;
                for (String string : list) {
                    hasNumber32.drawString((CharSequence)string, (double)(this.centerX - 5.0f), (double)(this.centerY + 15.0f + (float)(n5 * (hasNumber32.getHeight() + 3)) - this.smoothScroll), -1, true);
                    ++n5;
                }
                GL11.glDisable(2960);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                if (d7 > d6) {
                    MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)(this.centerX - 23.0f + this.halfWidth * 2.0f), (double)this.centerY, 5.0, (double)(this.halfHeight * 2.0f - 30.0f), 4.0, 3.0, new Color(25, 25, 25), false);
                    MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)(this.centerX - 22.5f + this.halfWidth * 2.0f), (double)(this.centerY + 0.5f + this.scrollbarPosition), 4.0, (double)((float)d8), 4.0, 2.0, color2, false);
                }
            } else {
                StencilUtil.beginWrite(false);
                RenderUtils.drawRoundedRectF(this.centerX - this.radius, this.centerY - this.radius, this.halfWidth * 2.0f, this.halfHeight * 2.0f, 25.0f, -1);
                StencilUtil.beginRead(true);
                hasNumber32.drawString((CharSequence)"Retrieving data...", (double)(this.centerX + 10.0f), (double)(this.centerY - 4.0f), -1, true);
                GL11.glDisable(2960);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
            }
        }
        if (this.draggingScrollbar && (float)n2 - this.lastMouseY != 0.0f) {
            this.scrollbarPosition += (float)n2 - this.lastMouseY;
            this.scrollbarPosition = (float)MathHelper.clamp_double(this.scrollbarPosition, 0.0, d5 - d8);
            this.lastMouseY = n2;
        }
    }

    public float getCenterX() {
        return this.centerX;
    }

    public boolean isOverContent(int n, int n2) {
        return (float)n >= this.centerX - 6.0f && (float)n <= this.centerX - 6.0f + this.halfWidth * 2.0f && (float)n2 >= this.centerY + 15.0f && (float)n2 <= this.halfHeight * 2.0f - 5.0f;
    }

    public boolean isOpen() {
        return this.expanded || this.halfWidth - this.radius > 1.0f && this.halfHeight - this.radius > 1.0f;
    }

    public String getContent() {
        return this.content;
    }

    public boolean checkNumber(int n, int n2) {
        return Math.pow(this.centerX - (float)n, 2.0) + Math.pow(this.centerY - (float)n2, 2.0) <= (double)(this.radius * this.radius);
    }

    public float getRadius() {
        return this.radius;
    }

    public static String createText(String string) {
        CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
        HttpGet httpGet = new HttpGet(string);
        httpGet.setHeader("User-Agent", "NovoProtect/1.0 " + UserInfo.text8);
        CloseableHttpResponse closeableHttpResponse = null;
        try {
            closeableHttpResponse = closeableHttpClient.execute(httpGet);
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
        try {
            return IOUtils.toString(closeableHttpResponse.getEntity().getContent(), StandardCharsets.UTF_8);
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
            return "";
        }
    }

    public void run() {
        this.draggingScrollbar = false;
    }

    public float getCenterY() {
        return this.centerY;
    }

    public List<String> wrapContentLines(CustomFontRenderer hasNumber3) {
        CopyOnWriteArrayList<String> copyOnWriteArrayList = new CopyOnWriteArrayList<String>();
        for (String string : this.content.split("\n")) {
            if (string.isEmpty()) continue;
            float f = this.halfWidth * 2.0f - 35.0f;
            if ((float)hasNumber3.getStringWidth(string) > f) {
                String string2 = hasNumber3.trimToWidth(string, (int)f, false);
                String string3 = string.replace(string2, "");
                copyOnWriteArrayList.add(string2);
                if (string3.isEmpty()) continue;
                copyOnWriteArrayList.add(string3);
                continue;
            }
            copyOnWriteArrayList.add(string);
        }
        return copyOnWriteArrayList;
    }

    public MainMenuUserPanel(NovolineMainMenu guiScreenSub8, float floatValue4, float floatValue5, float f, String text3, String text2) {
        this.novolineMainMenu = guiScreenSub8;
        this.centerX = floatValue4;
        this.centerY = floatValue5;
        this.radius = f;
        this.initialRadius = f;
        this.iconGlyph = text3;
        this.halfWidth = f;
        this.halfHeight = f;
        this.contentUrl = text2;
        this.content = "";
    }

    public void setRadius(float f) {
        this.radius = f;
    }

    public void mouseClicked(int n, int n2, int n3) {
        if (this.blocked) {
            return;
        }
        if (this.checkNumber(n, n2) && n3 == 0) {
            if (this.iconGlyph.equals("P")) {
                try {
                    Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler https://novoline.lol/flow/discord");
                }
                catch (Exception exception) {}
            } else {
                boolean bl = this.expanded = !this.expanded;
                if (this.expanded) {
                    for (MainMenuUserPanel guiScreenSub8Holder : this.novolineMainMenu.getList()) {
                        if (guiScreenSub8Holder.equals(this)) continue;
                        guiScreenSub8Holder.blocked = true;
                    }
                    if (this.contentUrl != null) {
                        CompletableFuture<String> completableFuture = CompletableFuture.supplyAsync(() -> MainMenuUserPanel.createText(this.contentUrl), ForkJoinPool.commonPool());
                        completableFuture.whenCompleteAsync((string, throwable) -> {
                            this.content = string;
                        });
                    }
                } else {
                    this.content = "";
                    this.scrollbarPosition = 0.0f;
                    for (MainMenuUserPanel guiScreenSub8Holder : this.novolineMainMenu.getList()) {
                        if (guiScreenSub8Holder.equals(this)) continue;
                        guiScreenSub8Holder.blocked = false;
                    }
                }
            }
        }
        if (this.expanded && this.iconGlyph.equals("N") && this.isOverContent(n, n2) && n3 == 0) {
            try {
                Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler https://discord.gg/rNPjX8HMnW");
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
        if (this.expanded && (float)n >= this.centerX - 23.0f + this.halfWidth * 2.0f && (float)n <= this.centerX - 23.0f + this.halfWidth * 2.0f + 5.0f && (float)n2 >= this.centerY && (float)n2 <= this.centerY + this.halfHeight * 2.0f - 30.0f) {
            this.draggingScrollbar = true;
            this.lastMouseY = n2;
        }
    }
}

