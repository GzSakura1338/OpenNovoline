/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.chat.ColorCodes;
import wtf.novoline.utils.hypixel.PlayerStats;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.util.MathHelper;
import org.apache.commons.io.IOUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.json.JSONObject;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.module.visuals.HUD;

public class HypixelStats
extends Module {
    private static final Map MAP = new HashMap(13);
    private String uhcKey = "UHC";
    private Timer timer;
    private String playerKey = "player";
    private int[] intValueArray;
    private List<PlayerStats> playerStats;
    private int dragOffsetY;
    private List<String> requestedPlayers;
    private double panelWidth;
    private String killsTeamKey = "kills_team";
    private String skyWarsKey = "SkyWars";
    private int halfScreenWidth;
    private int halfScreenHeight;
    private int dragOffsetX;
    private String scoreKey = "score";
    private String deathsSoloKey = "deaths_solo";
    private boolean dragging;
    private String statsKey = "stats";
    private String successKey = "success";
    private double panelHeight;
    private String deathsTeamKey = "deaths_team";
    @ConfigKey(value="y-position")
    private IntegerValue yPosition;
    private String hungerGamesKey = "HungerGames";
    private String killsSoloKey = "kills_solo";
    private String displayNameKey = "displayname";
    @ConfigKey(value="alpha")
    private IntegerValue alpha;
    @ConfigKey(value="x-position")
    private IntegerValue xPosition;
    private Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
    @ConfigKey(value="smoothness")
    private IntegerValue smoothness;

    private int getFontHeight() {
        HUD hUD = (HUD)Modules.HUD.getModule();
        return hUD.getFontHeight(19);
    }

    private int getStringWidth(String string) {
        HUD hUD = (HUD)Modules.HUD.getModule();
        return hUD.getStringWidth(19, string);
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        double d = GuiScaleUtil.getInverseScale(true);
        int n = (Integer)this.xPosition.getValue();
        int n2 = (Integer)this.yPosition.getValue();
        this.panelWidth = this.getPanelWidth() + (this.isInUhc() ? 125 : 80);
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)(n - 2), (double)(n2 - 22), this.panelWidth + 4.0, 20.0 - 0.625 * (double)((Integer)this.smoothness.getValue()).intValue(), 0.0, (double)((Integer)this.smoothness.getValue()).intValue(), new Color(0, 0, 0, (Integer)this.alpha.getValue() + 30), true);
        String string = "Players";
        this.drawStringWithShadow(string, (double)(n + 4), (double)n2 - 16.5 - 0.25 * (double)((Integer)this.smoothness.getValue()).intValue());
        String string2 = "SKD";
        this.drawCenteredString(string2, n + this.getPanelWidth() + 35, (double)n2 - 16.5 - 0.25 * (double)((Integer)this.smoothness.getValue()).intValue());
        String string3 = "TKD";
        this.drawCenteredString(string3, n + this.getPanelWidth() + 68, (double)n2 - 16.5 - 0.25 * (double)((Integer)this.smoothness.getValue()).intValue());
        if (this.isInUhc()) {
            String string4 = "Stars";
            this.drawCenteredString(string4, n + this.getPanelWidth() + 106, (double)n2 - 16.5 - 0.25 * (double)((Integer)this.smoothness.getValue()).intValue());
        }
        this.panelHeight = this.playerStats.isEmpty() ? 20.0 : (double)this.getFontHeight() * 1.25 * (double)this.playerStats.size();
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw((double)(n - 2), (double)(n2 - 2), this.panelWidth + 4.0, this.panelHeight + 2.0, 0.0, (double)((Integer)this.smoothness.getValue()).intValue(), new Color(0, 0, 0, (Integer)this.alpha.getValue()), true);
        double d2 = n2;
        if (this.playerStats.isEmpty()) {
            this.drawCenteredString("Retrieving Data...", (double)n + this.panelWidth / 2.0, (double)n2 + this.panelHeight / 2.0 - 6.0);
        } else {
            for (PlayerStats util572 : this.playerStats) {
                this.drawStringWithShadow(PlayerStats.nameOf(util572), (double)(n + 11), d2);
                double d3 = PlayerStats.soloKillsOf(util572) / (double)Math.max(1, PlayerStats.soloDeathsOf(util572));
                this.drawStringWithShadow(String.format(d3 > 9.0 ? "%.1f" : "%.2f", d3).replace(",", "."), (double)(n + this.getPanelWidth() + 25), d2);
                double d4 = PlayerStats.teamKillsOf(util572) / (double)Math.max(1, PlayerStats.teamDeathsOf(util572));
                this.drawStringWithShadow(String.format(d4 > 9.0 ? "%.1f" : "%.2f", d4).replace(",", "."), (double)(n + this.getPanelWidth() + 58), d2);
                if (this.isInUhc()) {
                    this.drawCenteredString(String.valueOf(PlayerStats.levelOf(util572)), n + this.getPanelWidth() + 106, d2);
                }
                this.handlePlayerStats(util572, (double)n + 0.5, d2 - 0.5, 8, 8);
                d2 += (double)this.getFontHeight() * 1.25;
            }
            if (this.minecraft.thePlayer.ticksExisted > 20 && ServerUtils.isPlaying(HypixelGame.LOBBY)) {
                this.playerStats.removeIf(util57 -> this.isInTabList(PlayerStats.nameOf(util57)));
            }
        }
        GuiScaleUtil.undoScale(d);
    }

    private boolean isInUhc() {
        return ServerUtils.isPlaying(HypixelGame.UHC) || this.minecraft.ingameGUI.getScoreObjective() != null && ColorCodes.createText(this.minecraft.ingameGUI.getScoreObjective().getDisplayName()).contains("UHC");
    }

    private void drawCenteredString(String string, double d, double d2) {
        HUD hUD = (HUD)Modules.HUD.getModule();
        hUD.drawCenteredString(19, string, d, d2, 0xFFFFFF);
    }

    @EventTarget
    public void onGuiScreen(GuiScreenEvent guiScreenHolder) {
        if (guiScreenHolder.getGuiScreen() instanceof GuiChat) {
            int n = GuiScaleUtil.scaleXInt(guiScreenHolder.getNumber2());
            int n2 = GuiScaleUtil.scaleYInt(guiScreenHolder.getNumber3());
            int n3 = (Integer)this.xPosition.getValue();
            int n4 = (Integer)this.yPosition.getValue();
            if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                if (this.isInside(n, n2) && guiScreenHolder.getNumber() == 0) {
                    this.dragOffsetX = n3 - n;
                    this.dragOffsetY = n4 - n2;
                    this.dragging = true;
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                if (this.dragging) {
                    this.xPosition.setValue(MathHelper.clamp_int(this.dragOffsetX + n, (Integer)this.xPosition.getMin(), (Integer)this.xPosition.getMax()));
                    this.yPosition.setValue(MathHelper.clamp_int(this.dragOffsetY + n2, (Integer)this.yPosition.getMin(), (Integer)this.yPosition.getMax()));
                }
                if (this.isInside(n, n2)) {
                    double d = GuiScaleUtil.getInverseScale(true);
                    RenderUtils.drawBorderedRect((double)(n3 - 2), (double)(n4 - 22), (double)n3 + this.panelWidth + 4.0, (double)n4 + this.panelHeight + 2.0, 2.5f, Colors.WHITE.getColor(), Colors.withAlpha(Colors.BLACK.getColor(), 100));
                    GuiScaleUtil.undoScale(d);
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RELEASE) {
                this.dragging = false;
            }
        }
    }

    private void handlePlayerStats(PlayerStats util57, double d, double d2, int n, int n2) {
        NetworkPlayerInfo networkPlayerInfo = this.minecraft.getNetHandler().getPlayerInfo(PlayerStats.nameOf(util57));
        this.minecraft.getTextureManager().bindTexture(networkPlayerInfo == null ? DefaultPlayerSkin.TEXTURE_STEVE : networkPlayerInfo.getLocationSkin());
        Gui.handleAmount(d, d2, 8.0f, 8.0f, 8, 8, n, n2, 64.0f, 64.0f);
    }

    private CompletableFuture<JSONObject> fetchPlayer(String string, String string2) {
        return CompletableFuture.supplyAsync(() -> {
            CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
            HttpGet httpGet = new HttpGet("https://api.hypixel.net/player?key=" + string + "&uuid=" + string2);
            httpGet.setHeader("xf-api-key", string);
            httpGet.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:47.0) Gecko/20100101 Firefox/47.0");
            CloseableHttpResponse closeableHttpResponse = null;
            try {
                closeableHttpResponse = closeableHttpClient.execute(httpGet);
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
            String string3 = null;
            try {
                string3 = IOUtils.toString(closeableHttpResponse.getEntity().getContent(), StandardCharsets.UTF_8);
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
            return new JSONObject(string3);
        }, ForkJoinPool.commonPool());
    }

    public HypixelStats(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
        super(moduleManager, moduleCategory, name, displayName);
        this.halfScreenWidth = (int)(this.dimension.getWidth() / 2.0);
        this.halfScreenHeight = (int)(this.dimension.getHeight() / 2.0);
        this.smoothness = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(8).minimum(0)).maximum(16);
        this.xPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(200).minimum(1)).maximum(this.halfScreenWidth);
        this.yPosition = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(300).minimum(1)).maximum(this.halfScreenHeight);
        this.alpha = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(150).minimum(100)).maximum(180);
        this.timer = new Timer();
        this.intValueArray = new int[]{10, 50, 150, 250, 500, 750, 1000, 2500, 5000};
        this.playerStats = new ArrayList<PlayerStats>();
        this.requestedPlayers = new ArrayList<String>();
        ModuleSettings.register(new ModuleSetting("HYPIXEL_STATS_ALPHA", "Alpha", SettingType.SLIDER, (Module)this, this.alpha, 5.0));
        ModuleSettings.register(new ModuleSetting("HYPIXEL_STATS_SMOOTHNESS", "Smoothness", SettingType.SLIDER, (Module)this, this.smoothness, 1.0));
    }

    @EventTarget
    public void onPacket(PacketEvent baseSub19) {
        ClickGUI clickGUI;
        String string;
        if (baseSub19.getPacketDirection() == PacketDirection.INCOMING && baseSub19.getPacket() instanceof S00PacketKeepAlive && !(string = (clickGUI = (ClickGUI)Modules.CLICKGUI.getModule()).getHypixelApiKey()).isEmpty()) {
            for (NetworkPlayerInfo networkPlayerInfo : this.minecraft.ingameGUI.getTabList().getList()) {
                String name = networkPlayerInfo.getGameProfile().getName();
                if (!this.hasStats(name) || this.requestedPlayers.contains(name) || !this.timer.hasElapsed(50L)) continue;
                CompletableFuture<JSONObject> completableFuture = this.fetchPlayer(string, networkPlayerInfo.getGameProfile().getId().toString());
                completableFuture.whenCompleteAsync((jSONObject, throwable) -> {
                    JSONObject jSONObject2;
                    if (jSONObject.getBoolean(this.successKey) && !jSONObject.isNull(this.playerKey) && !(jSONObject2 = jSONObject.getJSONObject(this.playerKey)).isNull(this.statsKey)) {
                        JSONObject jSONObject3 = jSONObject2.getJSONObject(this.statsKey);
                        String statsKey = this.isInUhc() ? this.uhcKey : (ServerUtils.isPlaying(HypixelGame.SG) ? this.hungerGamesKey : this.skyWarsKey);
                        String statsName = jSONObject2.getString(this.displayNameKey);
                        int n = 0;
                        int n2 = 0;
                        int n3 = 0;
                        int n4 = 0;
                        int n5 = 1;
                        if (!jSONObject3.isNull(statsKey)) {
                            JSONObject jSONObject4 = jSONObject3.getJSONObject(statsKey);
                            n = jSONObject4.isNull(this.killsSoloKey) ? 0 : jSONObject4.getInt(this.killsSoloKey);
                            n2 = jSONObject4.isNull(this.deathsSoloKey) ? 0 : jSONObject4.getInt(this.deathsSoloKey);
                            n3 = jSONObject4.isNull(this.killsTeamKey) ? 0 : jSONObject4.getInt(this.killsTeamKey);
                            n4 = jSONObject4.isNull(this.deathsTeamKey) ? 0 : jSONObject4.getInt(this.deathsTeamKey);
                            int n6 = jSONObject4.isNull(this.scoreKey) ? 0 : jSONObject4.getInt(this.scoreKey);
                            n5 = n6 == 0 ? 1 : Math.min(this.calculateNumber(n6), 15);
                        }
                        this.playerStats.add(PlayerStats.of(statsName, n, n2, n3, n4, n5));
                    }
                });
                this.requestedPlayers.add(name);
                this.timer.reset();
            }
        }
    }

    private void drawStringWithShadow(String string, double d, double d2) {
        HUD hUD = (HUD)Modules.HUD.getModule();
        hUD.drawStringWithShadow(19, string, d, d2, 0xFFFFFF);
    }

    private int getPanelWidth() {
        return this.playerStats.isEmpty() ? this.getStringWidth("Retrieving Data...") + 4 : this.getStringWidth(PlayerStats.nameOf(this.playerStats.stream().max(Comparator.comparingInt(util57 -> this.getStringWidth(PlayerStats.nameOf(util57)))).get()));
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent marker19Impl15) {
        this.playerStats.clear();
        this.requestedPlayers.clear();
    }

    private boolean isInside(int n, int n2) {
        return n >= (Integer)this.xPosition.getValue() - 2 && (double)n <= (double)((Integer)this.xPosition.getValue()).intValue() + this.panelWidth + 4.0 && n2 >= (Integer)this.yPosition.getValue() - 22 && (double)n2 <= (double)((Integer)this.yPosition.getValue()).intValue() + this.panelHeight + 2.0;
    }

    private boolean hasStats(String string) {
        Iterator<PlayerStats> iterator = this.playerStats.iterator();
        boolean bl = false;
        while (iterator.hasNext()) {
            PlayerStats util57 = iterator.next();
            if (!PlayerStats.nameOf(util57).equals(string)) continue;
            return false;
        }
        return true;
    }

    private int calculateNumber(int n) {
        int n2 = 1;
        for (int n3 : this.intValueArray) {
            if (n < n3) break;
            n -= n3;
            ++n2;
        }
        return n2 + n / 3000;
    }

    private boolean isInTabList(String string) {
        Iterator<NetworkPlayerInfo> iterator = this.minecraft.getNetHandler().getPlayerInfoMap().iterator();
        boolean bl = true;
        while (iterator.hasNext()) {
            NetworkPlayerInfo networkPlayerInfo = iterator.next();
            if (!networkPlayerInfo.getGameProfile().getName().equals(string)) continue;
            return false;
        }
        return true;
    }
}

