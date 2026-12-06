/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Random;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class GuiWinGame
extends GuiScreen {
    private static final Logger logger = LogManager.getLogger();
    private static final ResourceLocation MINECRAFT_LOGO = new ResourceLocation("textures/gui/title/minecraft.png");
    private static final ResourceLocation VIGNETTE_TEXTURE = new ResourceLocation("textures/misc/vignette.png");
    private List<String> creditsLines;
    private int creditsHeight;
    private final float SCROLL_SPEED = 0.5f;
    private int creditsScrollTicks;

    @Override
    public void keyTyped(char c, int n) throws IOException {
        if (n == 1) {
            this.sendRespawnPacket();
        }
    }

    private void sendRespawnPacket() {
        this.mc.thePlayer.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.PERFORM_RESPAWN));
        this.mc.displayGuiScreen(null);
    }

    private void setAmount(float f) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
        worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        int n = this.width;
        float f2 = 0.0f - ((float)this.creditsScrollTicks + f) * 0.5f * this.SCROLL_SPEED;
        float f3 = (float)this.height - ((float)this.creditsScrollTicks + f) * 0.5f * this.SCROLL_SPEED;
        float f4 = ((float)this.creditsScrollTicks + f - 0.0f) * 0.02f;
        float f5 = (float)(this.creditsHeight + this.height + this.height + 24) / this.SCROLL_SPEED;
        float f6 = (f5 - 20.0f - ((float)this.creditsScrollTicks + f)) * 0.005f;
        if (f6 < f4) {
            f4 = f6;
        }
        if (f4 > 1.0f) {
            f4 = 1.0f;
        }
        f4 *= f4;
        f4 = f4 * 96.0f / 255.0f;
        worldRenderer.pos(0.0, this.height, Gui.zLevel).tex(0.0, f2 * 0.015625f).color(f4, f4, f4, 1.0f).endVertex();
        worldRenderer.pos(n, this.height, Gui.zLevel).tex((float)n * 0.015625f, f2 * 0.015625f).color(f4, f4, f4, 1.0f).endVertex();
        worldRenderer.pos(n, 0.0, Gui.zLevel).tex((float)n * 0.015625f, f3 * 0.015625f).color(f4, f4, f4, 1.0f).endVertex();
        worldRenderer.pos(0.0, 0.0, Gui.zLevel).tex(0.0, f3 * 0.015625f).color(f4, f4, f4, 1.0f).endVertex();
        tessellator.draw();
    }

    @Override
    public void initGui() {
        if (this.creditsLines == null) {
            this.creditsLines = Lists.newArrayList();
            try {
                String string;
                String string2 = "" + (Object)((Object)EnumChatFormatting.WHITE) + (Object)((Object)EnumChatFormatting.OBFUSCATED) + (Object)((Object)EnumChatFormatting.GREEN) + (Object)((Object)EnumChatFormatting.AQUA);
                InputStream inputStream = this.mc.getResourceManager().getResource(new ResourceLocation("texts/end.txt")).getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, Charsets.UTF_8));
                Random random = new Random(8124371L);
                while ((string = bufferedReader.readLine()) != null) {
                    string = string.replaceAll("PLAYERNAME", this.mc.getSession().getUsername());
                    while (string.contains(string2)) {
                        int n = string.indexOf(string2);
                        String string3 = string.substring(0, n);
                        String string4 = string.substring(n + string2.length());
                        string = string3 + (Object)((Object)EnumChatFormatting.WHITE) + (Object)((Object)EnumChatFormatting.OBFUSCATED) + "XXXXXXXX".substring(0, random.nextInt(4) + 3) + string4;
                    }
                    this.creditsLines.addAll(this.mc.fontRendererObj.listFormattedStringToWidth(string, 274));
                    this.creditsLines.add("");
                }
                inputStream.close();
                for (int i = 0; i < 8; ++i) {
                    this.creditsLines.add("");
                }
                inputStream = this.mc.getResourceManager().getResource(new ResourceLocation("texts/credits.txt")).getInputStream();
                bufferedReader = new BufferedReader(new InputStreamReader(inputStream, Charsets.UTF_8));
                while ((string = bufferedReader.readLine()) != null) {
                    string = string.replaceAll("PLAYERNAME", this.mc.getSession().getUsername());
                    string = string.replaceAll("\t", "    ");
                    this.creditsLines.addAll(this.mc.fontRendererObj.listFormattedStringToWidth(string, 274));
                    this.creditsLines.add("");
                }
                inputStream.close();
                this.creditsHeight = this.creditsLines.size() * 12;
            }
            catch (Exception exception) {
                logger.error("Couldn't load credits", (Throwable)exception);
            }
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return true;
    }

    @Override
    public void updateScreen() {
        MusicTicker musicTicker = this.mc.getMusicTicker();
        SoundHandler soundHandler = this.mc.getSoundHandler();
        if (this.creditsScrollTicks == 0) {
            musicTicker.stopMusic();
            musicTicker.playMusic(MusicTicker.MusicType.CREDITS);
            soundHandler.resumeSounds();
        }
        soundHandler.update();
        ++this.creditsScrollTicks;
        float f = (float)(this.creditsHeight + this.height + this.height + 24) / this.SCROLL_SPEED;
        if ((float)this.creditsScrollTicks > f) {
            this.sendRespawnPacket();
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        int n3;
        this.setAmount(f);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        int n4 = this.width / 2 - 137;
        int n5 = this.height + 50;
        float f2 = -((float)this.creditsScrollTicks + f) * this.SCROLL_SPEED;
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0f, f2, 0.0f);
        this.mc.getTextureManager().bindTexture(MINECRAFT_LOGO);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.drawTexturedModalRect(n4, n5, 0, 0, 155, 44);
        this.drawTexturedModalRect(n4 + 155, n5, 0, 45, 155, 44);
        int n6 = n5 + 200;
        for (n3 = 0; n3 < this.creditsLines.size(); ++n3) {
            float f3;
            if (n3 == this.creditsLines.size() - 1 && (f3 = (float)n6 + f2 - (float)(this.height / 2 - 6)) < 0.0f) {
                GL11.glTranslatef(0.0f, -f3, 0.0f);
            }
            if ((float)n6 + f2 + 12.0f + 8.0f > 0.0f && (float)n6 + f2 < (float)this.height) {
                String string = this.creditsLines.get(n3);
                if (string.startsWith("[C]")) {
                    this.fontRendererObj.drawStringWithShadow(string.substring(3), n4 + (274 - this.fontRendererObj.calculateNumber(string.substring(3))) / 2, n6, 0xFFFFFF);
                } else {
                    this.fontRendererObj.fontRandom.setSeed((long)n3 * 4238972211L + (long)(this.creditsScrollTicks / 4));
                    this.fontRendererObj.drawStringWithShadow(string, n4, n6, 0xFFFFFF);
                }
            }
            n6 += 12;
        }
        GL11.glPopMatrix();
        this.mc.getTextureManager().bindTexture(VIGNETTE_TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(0, 769);
        n3 = this.width;
        int n7 = this.height;
        worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        worldRenderer.pos(0.0, n7, Gui.zLevel).tex(0.0, 1.0).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        worldRenderer.pos(n3, n7, Gui.zLevel).tex(1.0, 1.0).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        worldRenderer.pos(n3, 0.0, Gui.zLevel).tex(1.0, 0.0).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        worldRenderer.pos(0.0, 0.0, Gui.zLevel).tex(0.0, 0.0).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        tessellator.draw();
        GlStateManager.disableBlend();
        super.drawScreen(n, n2, f);
    }
}

