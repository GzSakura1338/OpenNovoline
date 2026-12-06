/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import wtf.novoline.Novoline;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldSettings;
import org.lwjgl.Sys;

public class GuiPlayerTabOverlay
extends Gui {
    private static final Ordering<NetworkPlayerInfo> PLAYER_ORDERING = Ordering.from(new PlayerComparator(null));
    private boolean isBeingRendered;
    private IChatComponent footer;
    private IChatComponent header;
    private long lastTimeOpened;
    private final GuiIngame guiIngame;
    private final Minecraft mc;

    public void updatePlayerList(boolean bl) {
        if (bl && !this.isBeingRendered) {
            this.lastTimeOpened = Sys.getTime() * 1000L / Sys.getTimerResolution();
        }
        this.isBeingRendered = bl;
    }

    public void drawPing(int n, int n2, int n3, NetworkPlayerInfo networkPlayerInfo) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(Gui.icons);
        int n4 = 0;
        int n5 = networkPlayerInfo.getResponseTime() < 0 ? 5 : (networkPlayerInfo.getResponseTime() < 150 ? 0 : (networkPlayerInfo.getResponseTime() < 300 ? 1 : (networkPlayerInfo.getResponseTime() < 600 ? 2 : (networkPlayerInfo.getResponseTime() < 1000 ? 3 : 4))));
        Gui.zLevel += 100.0f;
        this.drawTexturedModalRect(n2 + n - 11, n3, n4 * 10, 176 + n5 * 8, 10, 8);
        Gui.zLevel -= 100.0f;
    }

    public List<NetworkPlayerInfo> getList() {
        return PLAYER_ORDERING.sortedCopy(this.mc.getNetHandler().getPlayerInfoMap());
    }

    public void setHeader(IChatComponent iChatComponent) {
        this.header = iChatComponent;
    }

    public String getPlayerName(NetworkPlayerInfo networkPlayerInfo) {
        StringBuilder stringBuilder = new StringBuilder(networkPlayerInfo.getDisplayName() != null ? networkPlayerInfo.getDisplayName().getFormattedText() : ScorePlayerTeam.formatPlayerName(networkPlayerInfo.getPlayerTeam(), networkPlayerInfo.getGameProfile().getName()));
        if (Novoline.getInstance().isUnusedState()) {
            // empty if block
        }
        return stringBuilder.toString();
    }

    public List<EntityPlayer> getList2() {
        return PLAYER_ORDERING.sortedCopy(this.mc.getNetHandler().getPlayerInfoMap()).stream().map(networkPlayerInfo -> this.mc.theWorld.getPlayerEntityByUUID(networkPlayerInfo.getGameProfile().getId())).collect(Collectors.toList());
    }

    private void drawScoreboardValues(ScoreObjective scoreObjective, int n, String string, int n2, int n3, NetworkPlayerInfo networkPlayerInfo) {
        int scorePoints = scoreObjective.getScoreboard().getValueFromObjective(string, scoreObjective).getScorePoints();
        if (scoreObjective.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
            boolean bl;
            this.mc.getTextureManager().bindTexture(Gui.icons);
            if (this.lastTimeOpened == networkPlayerInfo.getRenderVisibilityId()) {
                if (scorePoints < networkPlayerInfo.getLastHealth()) {
                    networkPlayerInfo.setLastHealthTime(Sys.getTime() * 1000L / Sys.getTimerResolution());
                    networkPlayerInfo.setHealthBlinkTime(this.guiIngame.getUpdateCounter() + 20);
                } else if (scorePoints > networkPlayerInfo.getLastHealth()) {
                    networkPlayerInfo.setLastHealthTime(Sys.getTime() * 1000L / Sys.getTimerResolution());
                    networkPlayerInfo.setHealthBlinkTime(this.guiIngame.getUpdateCounter() + 10);
                }
            }
            if (Sys.getTime() * 1000L / Sys.getTimerResolution() - networkPlayerInfo.getLastHealthTime() > 1000L || this.lastTimeOpened != networkPlayerInfo.getRenderVisibilityId()) {
                networkPlayerInfo.setLastHealth(scorePoints);
                networkPlayerInfo.setDisplayHealth(scorePoints);
                networkPlayerInfo.setLastHealthTime(Sys.getTime() * 1000L / Sys.getTimerResolution());
            }
            networkPlayerInfo.setRenderVisibilityId(this.lastTimeOpened);
            networkPlayerInfo.setLastHealth(scorePoints);
            int n5 = MathHelper.ceiling_float_int((float)Math.max(scorePoints, networkPlayerInfo.getDisplayHealth()) / 2.0f);
            int n6 = Math.max(MathHelper.ceiling_float_int(scorePoints / 2), Math.max(MathHelper.ceiling_float_int(networkPlayerInfo.getDisplayHealth() / 2), 10));
            boolean bl2 = bl = networkPlayerInfo.getHealthBlinkTime() > (long)this.guiIngame.getUpdateCounter() && (networkPlayerInfo.getHealthBlinkTime() - (long)this.guiIngame.getUpdateCounter()) / 3L % 2L == 1L;
            if (n5 > 0) {
                float f = Math.min((float)(n3 - n2 - 4) / (float)n6, 9.0f);
                if (f > 3.0f) {
                    int n7;
                    for (n7 = n5; n7 < n6; ++n7) {
                        this.drawTexturedModalRect((float)n2 + (float)n7 * f, (float)n, bl ? 25 : 16, 0, 9, 9);
                    }
                    for (n7 = 0; n7 < n5; ++n7) {
                        this.drawTexturedModalRect((float)n2 + (float)n7 * f, (float)n, bl ? 25 : 16, 0, 9, 9);
                        if (bl) {
                            if (n7 * 2 + 1 < networkPlayerInfo.getDisplayHealth()) {
                                this.drawTexturedModalRect((float)n2 + (float)n7 * f, (float)n, 70, 0, 9, 9);
                            }
                            if (n7 * 2 + 1 == networkPlayerInfo.getDisplayHealth()) {
                                this.drawTexturedModalRect((float)n2 + (float)n7 * f, (float)n, 79, 0, 9, 9);
                            }
                        }
                        if (n7 * 2 + 1 < scorePoints) {
                            this.drawTexturedModalRect((float)n2 + (float)n7 * f, (float)n, n7 >= 10 ? 160 : 52, 0, 9, 9);
                        }
                        if (n7 * 2 + 1 != scorePoints) continue;
                        this.drawTexturedModalRect((float)n2 + (float)n7 * f, (float)n, n7 >= 10 ? 169 : 61, 0, 9, 9);
                    }
                } else {
                    float f2 = MathHelper.clamp_float((float)scorePoints / 20.0f, 0.0f, 1.0f);
                    int n8 = (int)((1.0f - f2) * 255.0f) << 16 | (int)(f2 * 255.0f) << 8;
                    String string2 = "" + (float)scorePoints / 2.0f;
                    if (n3 - this.mc.fontRendererObj.calculateNumber(string2 + "hp") >= n2) {
                        string2 = string2 + "hp";
                    }
                    this.mc.fontRendererObj.drawStringWithShadow(string2, (n3 + n2) / 2 - this.mc.fontRendererObj.calculateNumber(string2) / 2, n, n8);
                }
            }
        } else {
            String string3 = (Object)((Object)EnumChatFormatting.YELLOW) + "" + scorePoints;
            this.mc.fontRendererObj.drawStringWithShadow(string3, n3 - this.mc.fontRendererObj.calculateNumber(string3), n, 0xFFFFFF);
        }
    }

    public void resetFooterHeader() {
        this.header = null;
        this.footer = null;
    }

    public void setFooter(IChatComponent iChatComponent) {
        this.footer = iChatComponent;
    }

    public GuiPlayerTabOverlay(Minecraft mc, GuiIngame guiIngame) {
        this.mc = mc;
        this.guiIngame = guiIngame;
    }

    public void renderPlayerlist(int n, Scoreboard scoreboard, ScoreObjective scoreObjective) {
        int n2;
        boolean bl;
        int n3;
        int n4;
        NetHandlerPlayClient netHandlerPlayClient = this.mc.thePlayer.sendQueue;
        List<NetworkPlayerInfo> list = PLAYER_ORDERING.sortedCopy(netHandlerPlayClient.getPlayerInfoMap());
        int n5 = 0;
        int n6 = 0;
        for (NetworkPlayerInfo networkPlayerInfo : list) {
            n4 = this.mc.fontRendererObj.calculateNumber(this.getPlayerName(networkPlayerInfo));
            n5 = Math.max(n5, n4);
            if (scoreObjective == null || scoreObjective.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) continue;
            n4 = this.mc.fontRendererObj.calculateNumber(" " + scoreboard.getValueFromObjective(networkPlayerInfo.getGameProfile().getName(), scoreObjective).getScorePoints());
            n6 = Math.max(n6, n4);
        }
        list = list.subList(0, Math.min(list.size(), 80));
        int n7 = n3 = list.size();
        n4 = 1;
        while (n7 > 20) {
            n7 = (n3 + ++n4 - 1) / n4;
        }
        boolean bl2 = bl = this.mc.isIntegratedServerRunning() || this.mc.getNetHandler().getNetworkManager().getIsencrypted();
        int n8 = scoreObjective != null ? (scoreObjective.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS ? 90 : n6) : 0;
        int n9 = Math.min(n4 * ((bl ? 9 : 0) + n5 + n8 + 13), n - 50) / n4;
        int n10 = n / 2 - (n9 * n4 + (n4 - 1) * 5) / 2;
        int n11 = 10;
        int n12 = n9 * n4 + (n4 - 1) * 5;
        List list2 = null;
        List list3 = null;
        if (this.header != null) {
            list2 = this.mc.fontRendererObj.listFormattedStringToWidth(this.header.getFormattedText(), n - 50);
            for (String string : (Iterable<String>) (list2)) {
                n12 = Math.max(n12, this.mc.fontRendererObj.calculateNumber(string));
            }
        }
        if (this.footer != null) {
            list3 = this.mc.fontRendererObj.listFormattedStringToWidth(this.footer.getFormattedText(), n - 50);
            for (String string : (Iterable<String>) (list3)) {
                n12 = Math.max(n12, this.mc.fontRendererObj.calculateNumber(string));
            }
        }
        if (list2 != null) {
            this.handleNumber(n / 2 - n12 / 2 - 1, n11 - 1, n / 2 + n12 / 2 + 1, n11 + list2.size() * this.mc.fontRendererObj.FONT_HEIGHT, Integer.MIN_VALUE);
            for (String string : (Iterable<String>) (list2)) {
                n2 = this.mc.fontRendererObj.calculateNumber(string);
                this.mc.fontRendererObj.drawStringWithShadow(string, n / 2 - n2 / 2, n11, -1);
                n11 += this.mc.fontRendererObj.FONT_HEIGHT;
            }
            ++n11;
        }
        this.handleNumber(n / 2 - n12 / 2 - 1, n11 - 1, n / 2 + n12 / 2 + 1, n11 + n7 * 9, Integer.MIN_VALUE);
        for (int i = 0; i < n3; ++i) {
            int n13;
            int n14;
            int n15 = i / n7;
            n2 = i % n7;
            int n16 = n10 + n15 * n9 + n15 * 5;
            int n17 = n11 + n2 * 9;
            this.handleNumber(n16, n17, n16 + n9, n17 + 8, 0x20FFFFFF);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.enableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            if (i >= list.size()) continue;
            NetworkPlayerInfo networkPlayerInfo = list.get(i);
            String string = this.getPlayerName(networkPlayerInfo);
            GameProfile gameProfile = networkPlayerInfo.getGameProfile();
            if (bl) {
                EntityPlayer entityPlayer = this.mc.theWorld.getPlayerEntityByUUID(gameProfile.getId());
                n14 = entityPlayer != null && entityPlayer.isWearing(EnumPlayerModelParts.CAPE) && (gameProfile.getName().equals("Dinnerbone") || gameProfile.getName().equals("Grumm")) ? 1 : 0;
                this.mc.getTextureManager().bindTexture(networkPlayerInfo.getLocationSkin());
                int n18 = 8 + (n14 != 0 ? 8 : 0);
                int n19 = 8 * (n14 != 0 ? -1 : 1);
                Gui.drawScaledCustomSizeModalRect(n16, n17, 8.0f, n18, 8, n19, 8, 8, 64.0f, 64.0f);
                if (entityPlayer != null && entityPlayer.isWearing(EnumPlayerModelParts.HAT)) {
                    int n20 = 8 + (n14 != 0 ? 8 : 0);
                    int n21 = 8 * (n14 != 0 ? -1 : 1);
                    Gui.drawScaledCustomSizeModalRect(n16, n17, 40.0f, n20, 8, n21, 8, 8, 64.0f, 64.0f);
                }
                n16 += 9;
            }
            if (networkPlayerInfo.getGameType() == WorldSettings.GameType.SPECTATOR) {
                string = (Object)((Object)EnumChatFormatting.ITALIC) + string;
                this.mc.fontRendererObj.drawStringWithShadow(string, n16, n17, -1862270977);
            } else {
                this.mc.fontRendererObj.drawStringWithShadow(string, n16, n17, -1);
            }
            if (scoreObjective != null && networkPlayerInfo.getGameType() != WorldSettings.GameType.SPECTATOR && (n14 = (n13 = n16 + n5 + 1) + n8) - n13 > 5) {
                this.drawScoreboardValues(scoreObjective, n17, gameProfile.getName(), n13, n14, networkPlayerInfo);
            }
            this.drawPing(n9, n16 - (bl ? 9 : 0), n17, networkPlayerInfo);
        }
        if (list3 != null) {
            n11 = n11 + n7 * 9 + 1;
            this.handleNumber(n / 2 - n12 / 2 - 1, n11 - 1, n / 2 + n12 / 2 + 1, n11 + list3.size() * this.mc.fontRendererObj.FONT_HEIGHT, Integer.MIN_VALUE);
            for (String string : (Iterable<String>) (list3)) {
                n2 = this.mc.fontRendererObj.calculateNumber(string);
                this.mc.fontRendererObj.drawStringWithShadow(string, n / 2 - n2 / 2, n11, -1);
                n11 += this.mc.fontRendererObj.FONT_HEIGHT;
            }
        }
    }
}

