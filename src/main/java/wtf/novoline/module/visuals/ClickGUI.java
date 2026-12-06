/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.event.WorldEntityAction;
import wtf.novoline.utils.ChatChannel;
import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.irc.IrcUsernamePacket;
import wtf.novoline.gui.clickgui.ClickGuiScreen;
import wtf.novoline.gui.FontSelectorScreen;
import wtf.novoline.gui.clickgui.CategoryPanel;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.module.ModuleRegistryHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.event.WorldEntityEvent;
import wtf.novoline.event.KeybindChangeEvent;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.DisconnectEvent;
import wtf.novoline.utils.notification.Notification;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.task.BedWhitelistTask;
import wtf.novoline.utils.task.ApiKeyRequestTask;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.chat.ColorCodes;
import wtf.novoline.event.BlurMaskRenderEvent;
import wtf.novoline.event.EventBus;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.network.Packet;
import net.minecraft.network.login.server.S02PacketLoginSuccess;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.network.play.server.S45PacketTitle;
import org.apache.commons.io.IOUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.json.JSONObject;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import wtf.novoline.enums.RelationType;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.ModuleRegistry;
import wtf.novoline.module.combat.AutoClicker;
import wtf.novoline.module.combat.Criticals;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.combat.TargetStrafe;
import wtf.novoline.module.combat.Velocity;
import wtf.novoline.module.exploits.Blink;
import wtf.novoline.module.exploits.Disabler;
import wtf.novoline.module.exploits.NoFall;
import wtf.novoline.module.movement.NoSlowDown;
import wtf.novoline.module.movement.Speed;
import wtf.novoline.module.movement.Step;
import wtf.novoline.module.movement.WaterWalk;
import wtf.novoline.module.player.AutoArmor;
import wtf.novoline.module.player.ChestStealer;
import wtf.novoline.module.player.GameSpeed;
import wtf.novoline.module.player.InventoryManager;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.module.visuals.SessionInfo;
import wtf.novoline.utils.notification.NotificationType;

public final class ClickGUI
extends Module {
    private static final Map MAP = new HashMap(13);
    private Timer timer;
    private int staffTotal;
    @ConfigKey(value="dropdown-transparecny")
    private IntegerValue dropdownTransparecny;
    private Timer timer2;
    @ConfigKey(value="razer_fanboy")
    private final BooleanValue razerFanboy;
    private int halfScreenHeight;
    @ConfigKey(value="open-animation")
    private StringValue openAnimation;
    private int lastStaffTotal;
    @ConfigKey(value="crystal-gui-width")
    private DoubleValue crystalGuiWidth;
    private int sessionWins;
    private Timer timer3;
    @ConfigKey(value="dpi-scale-crystal")
    private final DoubleValue dpiScaleCrystal;
    private ModuleRegistry registryInstance;
    private int joinDelayTicks;
    private HypixelGame hypixelGame;
    private ChatChannel chatChannel;
    @ConfigKey(value="color-crystal")
    private final ColorValue colorCrystal;
    private Timer timer4;
    @ConfigKey(value="close_previous")
    private final BooleanValue closePrevious;
    private Timer timer5;
    private int intValue8;
    @ConfigKey(value="crystal-gui-pos-x")
    private IntegerValue crystalGuiPosX;
    private double appliedDpiScale = 1.0;
    private double serverTps;
    @ConfigKey(value="crystal-gui-pos-y")
    private IntegerValue crystalGuiPosY;
    private Dimension screenSize;
    private String text;
    private boolean pendingHypixelSetup;
    private int lastWatchdogTotal;
    @ConfigKey(value="shadow-effect-crystal")
    private BooleanValue shadowEffectCrystal;
    private int watchdogBansThisSession;
    @ConfigKey(value="dpi_scale")
    private final DoubleValue dpiScale;
    @ConfigKey(value="crystal-gui-height")
    private DoubleValue crystalGuiHeight;
    @ConfigKey(value="crystal-gui-current-tab")
    private StringValue crystalGuiCurrentTab;
    @ConfigKey(value="blur")
    private final BooleanValue blur;
    private int watchdogTotal;
    private HypixelGame hypixelGame2 = HypixelGame.NONE;
    private ArrayList<Long> keepAliveIntervals;
    private int staffBansThisSession;
    private Timer timer6;
    @ConfigKey(value="dsv")
    private final BooleanValue dsv;
    @ConfigKey(value="mode")
    private final StringValue mode;
    private long playTimeHoursOffset;
    private int halfScreenWidth;
    private long sessionStart;
    private boolean lastFullscreen;
    private int sessionKills;
    private String hypixelApiKey;
    @ConfigKey(value="dropdown-design")
    private StringValue dropdownDesign;
    private String fontName;

    public double getAppliedDpiScale() {
        return this.appliedDpiScale;
    }

    public IntegerValue getCrystalGuiPosX() {
        return this.crystalGuiPosX;
    }

    public double getOpacity() {
        return 1.0 - 0.01 * (double)((Integer)this.dropdownTransparecny.getValue() / 2);
    }

    public BooleanValue getBlur() {
        return this.blur;
    }

    @EventTarget
    public void onPacket(PacketEvent baseSub19) {
        if (baseSub19.getPacketDirection() == PacketDirection.INCOMING && baseSub19.getPacket() instanceof S02PacketLoginSuccess && this.novoline.getIrcClient() != null) {
            S02PacketLoginSuccess s02PacketLoginSuccess = (S02PacketLoginSuccess)baseSub19.getPacket();
            this.novoline.getIrcClient().sendPacket(new IrcUsernamePacket(s02PacketLoginSuccess.getProfile().getName()));
        }
    }

    public BooleanValue getRazerFanboy() {
        return this.razerFanboy;
    }

    @EventTarget
    public void onWorldEntity(WorldEntityEvent marker19Impl10) {
        if (marker19Impl10.getAction() == WorldEntityAction.ADD && marker19Impl10.getEntity() instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)marker19Impl10.getEntity();
            if (this.novoline.getRelationManager().checkText2(entityPlayer.getName(), RelationType.TARGET)) {
                this.notify("Target detected " + entityPlayer.getName(), 3000, NotificationType.WARNING);
            }
        }
    }

    @EventTarget
    public void onPacket2(PacketEvent baseSub19) {
        if (baseSub19.getPacketDirection().equals((Object)PacketDirection.INCOMING)) {
            if (baseSub19.getPacket() instanceof S00PacketKeepAlive) {
                S00PacketKeepAlive s00PacketKeepAlive = (S00PacketKeepAlive)baseSub19.getPacket();
                if (s00PacketKeepAlive.getId() % 4 == 0 && ServerUtils.isOnHypixel() && !this.hypixelApiKey.isEmpty()) {
                    CompletableFuture<JSONObject> completableFuture = CompletableFuture.supplyAsync(() -> {
                        CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
                        String string = "https://api.hypixel.net/punishmentstats?key=" + this.hypixelApiKey;
                        HttpGet httpGet = new HttpGet(string);
                        httpGet.setHeader("xf-api-key", this.hypixelApiKey);
                        httpGet.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:47.0) Gecko/20100101 Firefox/47.0");
                        CloseableHttpResponse closeableHttpResponse = null;
                        try {
                            closeableHttpResponse = closeableHttpClient.execute(httpGet);
                        }
                        catch (IOException iOException) {
                            iOException.printStackTrace();
                        }
                        String string2 = null;
                        try {
                            string2 = IOUtils.toString(closeableHttpResponse.getEntity().getContent(), StandardCharsets.UTF_8);
                        }
                        catch (IOException iOException) {
                            iOException.printStackTrace();
                        }
                        return new JSONObject(string2);
                    }, ForkJoinPool.commonPool());
                    completableFuture.whenCompleteAsync((jSONObject, throwable) -> {
                        if (jSONObject.getBoolean("success")) {
                            if (this.lastWatchdogTotal == 0 || this.lastStaffTotal == 0) {
                                this.watchdogTotal = jSONObject.getInt("watchdog_total");
                                this.staffTotal = jSONObject.getInt("staff_total");
                                this.lastWatchdogTotal = this.watchdogTotal;
                                this.lastStaffTotal = this.staffTotal;
                            } else {
                                this.watchdogTotal = jSONObject.getInt("watchdog_total");
                                this.staffTotal = jSONObject.getInt("staff_total");
                                if (this.watchdogTotal - this.lastWatchdogTotal > 0) {
                                    this.watchdogBansThisSession += this.watchdogTotal - this.lastWatchdogTotal;
                                }
                                if (this.staffTotal - this.lastStaffTotal > 0) {
                                    this.staffBansThisSession += this.staffTotal - this.lastStaffTotal;
                                }
                                this.lastWatchdogTotal = this.watchdogTotal;
                                this.lastStaffTotal = this.staffTotal;
                            }
                        }
                    });
                }
            } else if (baseSub19.getPacket() instanceof S03PacketTimeUpdate) {
                this.keepAliveIntervals.add(Math.max(1000L, this.timer3.elapsed()));
                long l = 0L;
                if (this.keepAliveIntervals.size() > 5) {
                    this.keepAliveIntervals.remove(0);
                }
                for (long l2 : this.keepAliveIntervals) {
                    l += l2;
                }
                long l3 = l / (long)this.keepAliveIntervals.size();
                this.serverTps = 20.0 / (double)l3 * 1000.0;
                this.timer3.reset();
            }
        }
    }

    public ChatChannel getChatChannel() {
        return this.chatChannel;
    }

    public long getSessionStart() {
        return this.sessionStart;
    }

    public static void handleClickGUI(ClickGUI clickGUI, Packet packet) {
        clickGUI.sendPacketSilently(packet);
    }

    public DoubleValue getDpiScale() {
        return this.dpiScale;
    }

    @Override
    public void onEnable() {
        this.minecraft.displayGuiScreen(this.novoline.getClickGuiScreen());
        this.toggle();
    }

    public ColorValue getColorCrystal() {
        return this.colorCrystal;
    }

    public void setHypixelGame(HypixelGame bWKind) {
        this.hypixelGame = bWKind;
    }

    public Integer getInteger4() {
        return this.sessionWins;
    }

    @EventTarget
    public void onKeybindChange(KeybindChangeEvent marker19Impl11) {
        this.minecraft.thePlayer.handleChatInput(".bind " + marker19Impl11.getModule().getName() + " " + marker19Impl11.getSettingKey());
    }

    public int getTextColor() {
        return Colors.WHITE.getColor();
    }

    @EventTarget
    public void onDisconnect(DisconnectEvent marker19Impl8) {
        this.minecraft.timer.timerSpeed = 1.0f;
        this.minecraft.getNetHandler().getPlayerInfoMap().clear();
        this.hypixelGame2 = HypixelGame.NONE;
        this.hypixelGame = HypixelGame.NONE;
        ((ChestStealer)Modules.CHESTSTEALER.getModule()).getList().clear();
        this.novoline.getTaskScheduler().getTasks().clear();
        this.hypixelApiKey = "";
        this.watchdogTotal = 0;
        this.staffTotal = 0;
        this.watchdogBansThisSession = 0;
        this.staffBansThisSession = 0;
        this.lastWatchdogTotal = 0;
        this.lastStaffTotal = 0;
        this.sessionKills = 0;
        this.sessionWins = 0;
    }

    public ClickGUI(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
        super(moduleManager, moduleCategory, name, displayName);
        this.hypixelGame = HypixelGame.NONE;
        this.chatChannel = ChatChannel.ALL;
        this.timer = new Timer();
        this.timer2 = new Timer();
        this.registryInstance = ModuleRegistryHolder.get(ModuleRegistryHolder.INSTANCE);
        this.text = this.registryInstance.serverHost;
        this.intValue8 = this.registryInstance.serverPort;
        this.joinDelayTicks = ThreadLocalRandom.current().nextInt(10, 25);
        this.hypixelApiKey = "";
        this.screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        this.halfScreenWidth = (int)(this.screenSize.getWidth() / 2.0);
        this.halfScreenHeight = (int)(this.screenSize.getHeight() / 2.0);
        this.blur = BooleanValue.createBooleanValue(false);
        this.closePrevious = BooleanValue.createBooleanValue(false);
        this.mode = StringValue.createStringValue("Dropdown").computeStringValue("Compact", "Dropdown", "Crystal", "Windows");
        this.razerFanboy = BooleanValue.createBooleanValue(false);
        this.dsv = BooleanValue.createBooleanValue(false);
        this.dpiScale = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(1.0).minimum(0.5)).maximum(3.0);
        this.dpiScaleCrystal = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(1.0).minimum(0.6)).maximum(1.0);
        this.colorCrystal = ColorValue.createColorValue(new Color(150, 100, 255).getRGB());
        this.shadowEffectCrystal = BooleanValue.createBooleanValue(false);
        this.crystalGuiPosX = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(100).minimum(1)).maximum(this.halfScreenWidth);
        this.crystalGuiPosY = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(this.halfScreenHeight / 4).minimum(1)).maximum(this.halfScreenHeight);
        this.crystalGuiWidth = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(560.0).minimum(560.0)).maximum(Double.valueOf(this.halfScreenWidth));
        this.crystalGuiHeight = (DoubleValue)((DoubleValue)DoubleValue.createDoubleValue(330.0).minimum(330.0)).maximum(Double.valueOf(this.halfScreenHeight));
        this.crystalGuiCurrentTab = StringValue.createStringValue("Combat");
        this.openAnimation = StringValue.createStringValue("Bouncing").computeStringValue("None", "Linear", "Bouncing");
        this.dropdownDesign = StringValue.createStringValue("Old").computeStringValue("Old", "Basic");
        this.dropdownTransparecny = (IntegerValue)((IntegerValue)IntegerValue.createIntegerValue(40).minimum(0)).maximum(100);
        this.timer4 = new Timer();
        this.timer6 = new Timer();
        this.keepAliveIntervals = new ArrayList();
        this.timer3 = new Timer();
        this.serverTps = 20.0;
        this.timer5 = new Timer();
        this.mode.setValue("Dropdown");
        ModuleSettings.register(new ModuleSetting("CG_DROPDOWN_DESIGN", "Design", SettingType.COMBOBOX, (Module)this, this.dropdownDesign, () -> this.mode.checkText2("Dropdown")));
        ModuleSettings.register(new ModuleSetting("CG_OPEN_ANIMATION", "Animation", SettingType.COMBOBOX, (Module)this, this.openAnimation, () -> this.mode.checkText2("Dropdown")));
        ModuleSettings.register(new ModuleSetting("CG_BLUR", "Blur", SettingType.CHECKBOX, (Module)this, this.blur, () -> this.mode.checkText2("Dropdown")));
        ModuleSettings.register(new ModuleSetting("CG_CP", "Close Previous", SettingType.CHECKBOX, (Module)this, this.closePrevious, () -> this.mode.checkText2("Dropdown")));
        ModuleSettings.register(new ModuleSetting("CG_RFM", "Full Outline", SettingType.CHECKBOX, (Module)this, this.razerFanboy, () -> this.mode.checkText2("Compact")));
        ModuleSettings.register(new ModuleSetting("CG_DSV", "Display Slider Values", SettingType.CHECKBOX, (Module)this, this.dsv, () -> this.mode.checkText2("Compact")));
        ModuleSettings.register(new ModuleSetting("CG_CRYSTAL_COLOR", "Accent Color", SettingType.COLOR_PICKER, (Module)this, this.colorCrystal, null, () -> this.mode.checkText2("Crystal")));
        ModuleSettings.register(new ModuleSetting("CG_DPI_SCALE_CRYSTAL", "DPI Scale", SettingType.SLIDER, (Module)this, this.dpiScaleCrystal, 0.05, () -> this.mode.checkText2("Crystal")));
        ModuleSettings.register(new ModuleSetting("CG_DROPDOWN_TRANSPARENCY", "Transparency", SettingType.SLIDER, this, this.dropdownTransparecny, 2.0, "%", () -> this.mode.checkText2("Dropdown") && this.dropdownDesign.checkText2("Old")));
        ModuleSettings.register(new ModuleSetting("CG_DPI_SCALE", "DPI Scale", SettingType.SLIDER, (Module)this, this.dpiScale, 0.05, () -> this.mode.checkText2("Compact") || this.mode.checkText2("Dropdown")));
        ModuleSettings.register(new ModuleSetting("CG_CRYSTAL_SHADOWS", "Glow Effects", SettingType.CHECKBOX, (Module)this, this.shadowEffectCrystal, () -> this.mode.checkText2("Crystal")));
        ModuleSettings.register(new ModuleSetting("CG_RESTORE_LAYOUT", "Restore Layout", SettingType.BUTTON, (Module)this, string -> {
            if (this.novoline.getClickGuiScreen() != null) {
                ClickGuiScreen guiScreenSub = this.novoline.getClickGuiScreen();
                for (CategoryPanel guiScreenSubHolder : guiScreenSub.getCategoryPanels()) {
                    if (guiScreenSubHolder.getModuleCategory() == ModuleCategory.COMBAT) {
                        guiScreenSubHolder.setX(guiScreenSub.combatPanelPos[0] - 65);
                        guiScreenSubHolder.setY(guiScreenSub.combatPanelPos[1] - 100);
                    }
                    if (guiScreenSubHolder.getModuleCategory() == ModuleCategory.MISC) {
                        guiScreenSubHolder.setX(guiScreenSub.miscPanelPos[0] - 65);
                        guiScreenSubHolder.setY(guiScreenSub.miscPanelPos[1] - 100);
                    }
                    if (guiScreenSubHolder.getModuleCategory() == ModuleCategory.EXPLOITS) {
                        guiScreenSubHolder.setX(guiScreenSub.exploitsPanelPos[0] - 65);
                        guiScreenSubHolder.setY(guiScreenSub.exploitsPanelPos[1] - 100);
                    }
                    if (guiScreenSubHolder.getModuleCategory() == ModuleCategory.MOVEMENT) {
                        guiScreenSubHolder.setX(guiScreenSub.movementPanelPos[0] - 65);
                        guiScreenSubHolder.setY(guiScreenSub.movementPanelPos[1] - 100);
                    }
                    if (guiScreenSubHolder.getModuleCategory() == ModuleCategory.PLAYER) {
                        guiScreenSubHolder.setX(guiScreenSub.playerPanelPos[0] - 65);
                        guiScreenSubHolder.setY(guiScreenSub.playerPanelPos[1] - 100);
                    }
                    if (guiScreenSubHolder.getModuleCategory() != ModuleCategory.VISUALS) continue;
                    guiScreenSubHolder.setX(guiScreenSub.visualsPanelPos[0] - 65);
                    guiScreenSubHolder.setY(guiScreenSub.visualsPanelPos[1] - 100);
                }
                guiScreenSub.getConfigsPanel().setX(guiScreenSub.configsPanelPos[0] - 65);
                guiScreenSub.getConfigsPanel().setY(guiScreenSub.configsPanelPos[1] - 70);
                guiScreenSub.getScriptsPanel().setX(guiScreenSub.scriptsPanelPos[0] - 65);
                guiScreenSub.getScriptsPanel().setY(guiScreenSub.scriptsPanelPos[1] - 80);
            }
        }, () -> this.mode.checkText2("Dropdown")));
    }

    @EventTarget
    public void onUpdate(UpdateEvent updateEvent) {
        boolean bl = false;
        for (int i = 0; i < 9; ++i) {
            if (this.minecraft.thePlayer.inventory.getStackInSlot(i) == null || this.minecraft.thePlayer.inventory.getStackInSlot((int)i).stackSize != 0) continue;
            this.minecraft.thePlayer.inventory.removeStackFromSlot(i);
        }
    }

    public void setFontName(String string) {
        this.fontName = string;
    }

    @EventTarget
    public void onSettingChange(SettingChangeEvent marker19Impl20) {
        Module module;
        Object settingKey = marker19Impl20.getSettingKey();
        int n = -1;
        boolean bl = true;
        switch (((String)settingKey).hashCode()) {
            case -2103527946: {
                if (!((String)settingKey).equals("CG_STYLE")) break;
                n = 0;
                break;
            }
            case -1102214930: {
                if (!((String)settingKey).equals("AC_MAX_CPS")) break;
                n = 1;
                break;
            }
            case -882416932: {
                if (!((String)settingKey).equals("AC_MIN_CPS")) break;
                n = 2;
                break;
            }
            case 1093374647: {
                if (!((String)settingKey).equals("HUD_FONT")) break;
                n = 3;
                break;
            }
            case 1146741435: {
                if (!((String)settingKey).equals("SPEED_MODE")) break;
                n = 4;
            }
        }
        switch (n) {
            case 0: {
                this.minecraft.displayGuiScreen(this.novoline.getClickGuiScreen());
                break;
            }
            case 1: 
            case 2: {
                module = (AutoClicker)Modules.AUTOCLICKER.getModule();
                if ((Integer)((AutoClicker)module).getMaximumCps().getValue() < (Integer)((AutoClicker)module).getMinimumCps().getValue()) {
                    ((AutoClicker)module).getMinimumCps().setValue((Integer)((AutoClicker)module).getMaximumCps().getValue());
                }
                if ((Integer)((AutoClicker)module).getMinimumCps().getValue() <= (Integer)((AutoClicker)module).getMaximumCps().getValue()) break;
                ((AutoClicker)module).getMaximumCps().setValue((Integer)((AutoClicker)module).getMinimumCps().getValue());
                break;
            }
            case 3: {
                module = (HUD)Modules.HUD.getModule();
                if (((HUD)module).getFont().checkText2("Custom")) {
                    if (((HUD)module).getFontFamily9() != null) break;
                    this.notify(module.getDisplayName(), "You either need to set the font through .font command or through the font repository", 3500, NotificationType.WARNING);
                    this.minecraft.displayGuiScreen(new FontSelectorScreen());
                    ((HUD)module).getFont().setValue(this.fontName);
                    break;
                }
                this.fontName = (String)((HUD)module).getFont().getValue();
                break;
            }
            case 4: {
                if (!marker19Impl20.getStringValue().checkText2("Motion")) break;
                this.notify("Speed", "MOTION Mode does not work with Target Strafe", 3000, NotificationType.WARNING);
            }
        }
        if (ServerUtils.isOnHypixel()) {
            settingKey = (InventoryManager)Modules.INVMANAGER.getModule();
            ((InventoryManager)settingKey).setSettingChangeEvent(marker19Impl20);
            AutoArmor autoArmor = (AutoArmor)Modules.AUTOARMOR.getModule();
            autoArmor.setSettingChangeEvent(marker19Impl20);
            module = (Scaffold)Modules.SCAFFOLD.getModule();
            ((Scaffold)module).setSettingChangeEvent(marker19Impl20);
            Speed speed = (Speed)Modules.SPEED.getModule();
            speed.setSettingChangeEvent(marker19Impl20);
            NoSlowDown noSlowDown = (NoSlowDown)Modules.NOSLOWDOWN.getModule();
            noSlowDown.setSettingChangeEvent(marker19Impl20);
            KillAura killAura = (KillAura)Modules.KILLAURA.getModule();
            killAura.setSettingChangeEvent(marker19Impl20);
            NoFall noFall = (NoFall)Modules.NOFALL.getModule();
            noFall.setSettingChangeEvent(marker19Impl20);
            Criticals criticals = (Criticals)Modules.CRITICALS.getModule();
            criticals.setSettingChangeEvent(marker19Impl20);
            Step step = (Step)Modules.STEP.getModule();
            step.setSettingChangeEvent(marker19Impl20);
            Disabler disabler = (Disabler)Modules.DISABLER.getModule();
            disabler.setSettingChangeEvent(marker19Impl20);
            Velocity velocity = (Velocity)Modules.VELOCITY.getModule();
            velocity.setSettingChangeEvent(marker19Impl20);
            TargetStrafe targetStrafe = (TargetStrafe)Modules.TARGETSTRAFE.getModule();
            targetStrafe.setSettingChangeEvent(marker19Impl20);
            WaterWalk waterWalk = (WaterWalk)Modules.WATERWALK.getModule();
            waterWalk.setSettingChangeEvent(marker19Impl20);
            GameSpeed gameSpeed = (GameSpeed)Modules.GAMESPEED.getModule();
            gameSpeed.setSettingChangeEvent(marker19Impl20);
            Blink blink = (Blink)Modules.BLINK.getModule();
            blink.setSettingChangeEvent(marker19Impl20);
        }
        settingKey = (KillAura)Modules.KILLAURA.getModule();
        ((KillAura)settingKey).setSettingChangeEvent3(marker19Impl20);
    }

    public double getServerTps() {
        return this.serverTps;
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent marker19Impl15) {
        Module module;
        if (ServerUtils.isOnHypixel()) {
            module = (InventoryManager)Modules.INVMANAGER.getModule();
            ((InventoryManager)module).setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            AutoArmor autoArmor = (AutoArmor)Modules.AUTOARMOR.getModule();
            autoArmor.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            Scaffold scaffold = (Scaffold)Modules.SCAFFOLD.getModule();
            scaffold.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            Speed speed = (Speed)Modules.SPEED.getModule();
            speed.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            NoSlowDown noSlowDown = (NoSlowDown)Modules.NOSLOWDOWN.getModule();
            noSlowDown.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            KillAura killAura = (KillAura)Modules.KILLAURA.getModule();
            killAura.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            NoFall noFall = (NoFall)Modules.NOFALL.getModule();
            noFall.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            Criticals criticals = (Criticals)Modules.CRITICALS.getModule();
            criticals.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            Step step = (Step)Modules.STEP.getModule();
            step.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            Disabler disabler = (Disabler)Modules.DISABLER.getModule();
            disabler.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            Velocity velocity = (Velocity)Modules.VELOCITY.getModule();
            velocity.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            TargetStrafe targetStrafe = (TargetStrafe)Modules.TARGETSTRAFE.getModule();
            targetStrafe.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            WaterWalk waterWalk = (WaterWalk)Modules.WATERWALK.getModule();
            waterWalk.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            GameSpeed gameSpeed = (GameSpeed)Modules.GAMESPEED.getModule();
            gameSpeed.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
            Blink blink = (Blink)Modules.BLINK.getModule();
            blink.setSettingChangeEvent((wtf.novoline.event.SettingChangeEvent) null);
        }
        module = (KillAura)Modules.KILLAURA.getModule();
        ((KillAura)module).setSettingChangeEvent3((wtf.novoline.event.SettingChangeEvent) null);
    }

    public IntegerValue getCrystalGuiPosY() {
        return this.crystalGuiPosY;
    }

    public static void handleClickGUI(ClickGUI clickGUI, String string, String string2, int n, NotificationType notificationType) {
        clickGUI.notify(string, string2, n, notificationType);
    }

    public IntegerValue getDropdownTransparecny() {
        return this.dropdownTransparecny;
    }

    public boolean isEnabled2() {
        return (Boolean)this.shadowEffectCrystal.getValue();
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        if (this.novoline.alwaysFalse()) {
            ScaledResolution scaledResolution = marker19Impl22.getScaledResolution();
            int n = scaledResolution.getScaledWidth() / 2;
            String string = "BETA " + this.novoline.getVersion();
            CustomFontRenderer hasNumber3 = SfBoldFont.FAMILY.ofSize(40);
            int n2 = hasNumber3.getStringWidth(string) / 2;
            GlStateManager.disableBlend();
            hasNumber3.drawString((CharSequence)string, n - n2, 40.0f, Colors.withAlpha(Colors.WHITE.getColor(), 30));
            GlStateManager.enableBlend();
        }
    }

    @EventTarget
    public void onRunTick(RunTickEvent runTickEvent) {
        if (!(this.minecraft.theWorld == null || this.minecraft.thePlayer == null || this.minecraft.isSingleplayer() || ServerUtils.isPlaying(HypixelGame.PRE) || ServerUtils.isPlaying(HypixelGame.LOBBY) || ServerUtils.isPlaying(HypixelGame.NONE))) {
            ServerUtils.setGameState(0 + 1);
        }
    }

    public String getChatChannelName() {
        return this.chatChannel.equals((Object)ChatChannel.PM) ? "Conversation" : ColorCodes.createText3(this.chatChannel.name().toLowerCase());
    }

    public DoubleValue getCrystalGuiWidth() {
        return this.crystalGuiWidth;
    }

    public Integer getInteger() {
        return this.sessionKills;
    }

    public Integer getInteger3() {
        return this.staffBansThisSession;
    }

    public void setAppliedDpiScale(double d) {
        this.appliedDpiScale = d;
    }

    public StringValue getCrystalGuiCurrentTab() {
        return this.crystalGuiCurrentTab;
    }

    @Override
    public void onDisable() {
        EventBus.register(this);
    }

    @EventTarget
    public void onBlurMaskRender(BlurMaskRenderEvent util63) {
        HUD hUD = (HUD)Modules.HUD.getModule();
        if (hUD.getNotificationBgColor().checkText2("Black") && hUD.getNotificationShader().contains("Blur") && hUD.getNotificationStyle().checkText2("Basic")) {
            for (Notification notificationTypeHolder : this.novoline.getNotificationManager().getNotifications()) {
                notificationTypeHolder.scaleAnimation.render(notificationTypeHolder.doubleValue, notificationTypeHolder.doubleValue11, 0.05, () -> RenderUtils.drawRect(notificationTypeHolder.doubleValue4, notificationTypeHolder.doubleValue6, notificationTypeHolder.doubleValue4 + notificationTypeHolder.doubleValue5, notificationTypeHolder.doubleValue6 + notificationTypeHolder.doubleValue7, Colors.BLACK.getColor()), 200L);
            }
        }
    }

    public BooleanValue getDsv() {
        return this.dsv;
    }

    public BooleanValue getClosePrevious() {
        return this.closePrevious;
    }

    public DoubleValue getCrystalGuiHeight() {
        return this.crystalGuiHeight;
    }

    public StringValue getDropdownDesign() {
        return this.dropdownDesign;
    }

    @EventTarget
    public void onPacket3(PacketEvent baseSub19) {
        if (baseSub19.getPacketDirection().equals((Object)PacketDirection.INCOMING)) {
            Object object;
            Object object2;
            Object object3;
            if (baseSub19.getPacket() instanceof S12PacketEntityVelocity) {
                object3 = (S12PacketEntityVelocity)baseSub19.getPacket();
                if (((S12PacketEntityVelocity)object3).getEntityID() == this.minecraft.thePlayer.getEntityId() && Math.abs(((S12PacketEntityVelocity)object3).getMotionX()) > 2000 || Math.abs(((S12PacketEntityVelocity)object3).getMotionZ()) > 200) {
                    this.minecraft.thePlayer.velocityTicks = 20;
                }
            } else if (baseSub19.getPacket() instanceof S02PacketLoginSuccess) {
                this.watchdogTotal = 0;
                this.staffTotal = 0;
                this.watchdogBansThisSession = 0;
                this.staffBansThisSession = 0;
                this.sessionKills = 0;
                this.sessionWins = 0;
                this.sessionStart = System.currentTimeMillis();
                object3 = (SessionInfo)Modules.SESSION.getModule();
                object2 = ((SessionInfo)object3).getSimpleDateFormat().format(new Date(System.currentTimeMillis() - this.sessionStart));
                this.playTimeHoursOffset = (long)Integer.parseInt(((String)object2).split(":")[0]) * 3600000L;
                this.pendingHypixelSetup = !this.minecraft.isSingleplayer() && (this.minecraft.getCurrentServerData().serverIP.toLowerCase().contains("hypixel") || this.minecraft.getCurrentServerData().serverIP.toLowerCase().contains("catgirls"));
                this.setAppliedDpiScale((Double)this.dpiScale.getValue());
                object = (HUD)Modules.HUD.getModule();
                ((HUD)object).createKeyStrokes();
            }
            if (baseSub19.getPacket() instanceof S01PacketJoinGame) {
                this.minecraft.getNetHandler().getPlayerInfoMap().clear();
                object3 = (ChestStealer)Modules.CHESTSTEALER.getModule();
                ((ChestStealer)object3).getList().clear();
                this.hypixelGame = HypixelGame.NONE;
                object2 = (HUD)Modules.HUD.getModule();
                ((HUD)object2).refreshArrayList();
            }
            if (baseSub19.getPacket() instanceof S02PacketChat) {
                object3 = (S02PacketChat)baseSub19.getPacket();
                if (ServerUtils.isOnHypixel()) {
                    object2 = ((S02PacketChat)object3).getChatComponent().getFormattedText();
                    object = ((S02PacketChat)object3).getChatComponent().getUnformattedText();
                    if (((String)object2).equals("\u00a7r\u00a7aSelected language: \u00a7r\u00a7eEnglish\u00a7r")) {
                        baseSub19.setCancelled(true);
                    }
                    if ((((String)object2).contains("\u00a7r\u00a7ewas") || ((String)object).contains("by")) && ((String)object).contains(this.minecraft.thePlayer.getName()) && !((String)object).split(" ")[0].equals(this.minecraft.thePlayer.getName())) {
                        ++this.sessionKills;
                    }
                    if (this.hypixelApiKey.isEmpty() && ((String)object2).startsWith("\u00a7aYour new API key")) {
                        this.hypixelApiKey = ((String)object).replace("Your new API key is ", "");
                        baseSub19.setCancelled(true);
                    }
                    if (((String)object2).startsWith("\u00a7aOpened a chat conversation with")) {
                        this.chatChannel = ChatChannel.PM;
                        this.notify("Hypixel", "You are now in the " + this.getChatChannelName() + " channel", 3000, NotificationType.INFO);
                        baseSub19.setCancelled(true);
                    } else if (((String)object2).equals("\u00a7aYou are now in the \u00a7r\u00a76ALL\u00a7r\u00a7a channel\u00a7r")) {
                        this.chatChannel = ChatChannel.ALL;
                        this.notify("Hypixel", "You are now in the " + this.getChatChannelName() + " channel", 3000, NotificationType.INFO);
                        baseSub19.setCancelled(true);
                    } else if (((String)object2).equals("\u00a7aYou are now in the \u00a7r\u00a76PARTY\u00a7r\u00a7a channel\u00a7r")) {
                        this.chatChannel = ChatChannel.PARTY;
                        this.notify("Hypixel", "You are now in the " + this.getChatChannelName() + " channel", 3000, NotificationType.INFO);
                        baseSub19.setCancelled(true);
                    } else if (((String)object2).equals("\u00a7aYou are now in the \u00a7r\u00a76GUILD\u00a7r\u00a7a channel\u00a7r")) {
                        this.chatChannel = ChatChannel.GUILD;
                        this.notify("Hypixel", "You are now in the " + this.getChatChannelName() + " channel", 3000, NotificationType.INFO);
                        baseSub19.setCancelled(true);
                    } else if (!this.chatChannel.equals((Object)ChatChannel.GUILD) && ((String)object2).startsWith("\u00a7r\u00a72Guild") && ((String)object2).contains(this.minecraft.thePlayer.getDisplayName().getFormattedText())) {
                        this.chatChannel = ChatChannel.GUILD;
                        this.notify("Hypixel", "You are now in the " + this.getChatChannelName() + " channel", 3000, NotificationType.INFO);
                    } else if (!this.chatChannel.equals((Object)ChatChannel.PARTY) && ((String)object2).startsWith("\u00a7r\u00a79Party") && ((String)object2).contains(this.minecraft.thePlayer.getDisplayName().getFormattedText())) {
                        this.chatChannel = ChatChannel.PARTY;
                        this.notify("Hypixel", "You are now in the " + this.getChatChannelName() + " channel", 3000, NotificationType.INFO);
                    } else if (!this.chatChannel.equals((Object)ChatChannel.PM) && ((String)object2).startsWith("\u00a7dTo")) {
                        this.chatChannel = ChatChannel.PM;
                        this.notify("Hypixel", "You are now in the " + this.getChatChannelName() + " channel", 3000, NotificationType.INFO);
                    } else if (this.chatChannel.equals((Object)ChatChannel.PARTY) && ((String)object2).contains(this.minecraft.thePlayer.getName()) && ((String)object2).endsWith("\u00a7r\u00a7ehas disbanded the party!\u00a7r")) {
                        this.sendPacketSilently(new C01PacketChatMessage("/chat all"));
                    } else if (!this.chatChannel.equals((Object)ChatChannel.ALL) && ((String)object2).equals("\u00a7cThe conversation you were in expired and you have been moved back to the ALL channel.\u00a7r")) {
                        this.chatChannel = ChatChannel.ALL;
                        this.notify("Hypixel", "You are now in the " + this.getChatChannelName() + " channel", 3000, NotificationType.INFO);
                    }
                }
            }
            if (baseSub19.getPacket() instanceof S45PacketTitle && ((S45PacketTitle)(object3 = (S45PacketTitle)baseSub19.getPacket())).getType().equals((Object)S45PacketTitle.Type.TITLE) && ((S45PacketTitle)object3).getMessage().getUnformattedText().contains("VICTORY")) {
                ++this.sessionWins;
            }
            if (baseSub19.getPacket() instanceof S3DPacketDisplayScoreboard) {
                object3 = (S3DPacketDisplayScoreboard)baseSub19.getPacket();
                if (ServerUtils.isOnHypixel()) {
                    object2 = ((S3DPacketDisplayScoreboard)object3).getScoreName();
                    this.hypixelGame2 = this.hypixelGame;
                    if (((String)object2).equalsIgnoreCase("Mw")) {
                        this.hypixelGame = HypixelGame.MW;
                    } else if (((String)object2).equalsIgnoreCase("\u00a7e\u00a7lHYPIXEL")) {
                        this.hypixelGame = HypixelGame.UHC;
                    } else if (((String)object2).equalsIgnoreCase("SForeboard")) {
                        this.hypixelGame = HypixelGame.SW;
                    } else if (((String)object2).equalsIgnoreCase("BForeboard")) {
                        this.hypixelGame = HypixelGame.BW;
                    } else if (((String)object2).equalsIgnoreCase("PreScoreboard")) {
                        this.hypixelGame = HypixelGame.PRE;
                    } else if (((String)object2).equalsIgnoreCase("Duels")) {
                        this.hypixelGame = HypixelGame.DUELS;
                    } else if (((String)object2).equalsIgnoreCase("Pit")) {
                        this.hypixelGame = HypixelGame.PIT;
                    } else if (((String)object2).equalsIgnoreCase("Blitz SG")) {
                        this.hypixelGame = HypixelGame.SG;
                    } else if (((String)object2).equalsIgnoreCase("MurderMystery")) {
                        this.hypixelGame = HypixelGame.MM;
                    } else if (!((String)object2).contains("health") && !((String)object2).contains("\u272b")) {
                        this.hypixelGame = HypixelGame.NONE;
                    }
                    if (this.hypixelGame2 == HypixelGame.PRE && this.hypixelGame == HypixelGame.BW) {
                        this.novoline.getTaskScheduler().schedule(new BedWhitelistTask(this, 75, TaskTiming.UPDATE));
                    }
                }
            }
            if (baseSub19.getPacket() instanceof S2DPacketOpenWindow) {
                object3 = (S2DPacketOpenWindow)baseSub19.getPacket();
                if (ServerUtils.isOnHypixel() && ((S2DPacketOpenWindow)object3).getWindowTitle().getFormattedText().equals("Select Language\u00a7r")) {
                    baseSub19.setCancelled(true);
                }
            }
            if (baseSub19.getPacket() instanceof S2EPacketCloseWindow) {
                S2EPacketCloseWindow cfr_ignored_0 = (S2EPacketCloseWindow)baseSub19.getPacket();
                if (this.minecraft.currentScreen instanceof GuiChat || this.minecraft.currentScreen instanceof GuiInventory || this.minecraft.currentScreen instanceof FontSelectorScreen || this.minecraft.currentScreen instanceof ClickGuiScreen) {
                    baseSub19.setCancelled(true);
                }
            }
            if (baseSub19.getPacket() instanceof S2FPacketSetSlot) {
                object3 = (S2FPacketSetSlot)baseSub19.getPacket();
                if (ServerUtils.isOnHypixel() && ServerUtils.isPlaying(HypixelGame.LOBBY) && ((S2FPacketSetSlot)object3).getItemStack() != null && ((S2FPacketSetSlot)object3).getItemStack().getItem() instanceof ItemEditableBook) {
                    baseSub19.setCancelled(true);
                }
            }
        } else if (baseSub19.getPacket() instanceof C03PacketPlayer) {
            if (this.pendingHypixelSetup && this.minecraft.thePlayer.ticksExisted > this.joinDelayTicks) {
                if (ServerUtils.isOnHypixel()) {
                    this.notify("Novoline", "Hypixel bypasses enabled!", NotificationType.INFO);
                    this.sendPacketSilently(new C01PacketChatMessage("/language english"));
                    this.novoline.getTaskScheduler().schedule(new ApiKeyRequestTask(this, 1500, TaskTiming.TICK));
                } else {
                    this.notify("Novoline", "Hypixel bypasses disabled! Contact staff", 6000, NotificationType.ERROR);
                }
                this.pendingHypixelSetup = false;
            }
        } else if (baseSub19.getPacket() instanceof C01PacketChatMessage) {
            C01PacketChatMessage c01PacketChatMessage = (C01PacketChatMessage)baseSub19.getPacket();
            if (ServerUtils.isOnHypixel() && c01PacketChatMessage.getMessage().startsWith("/language")) {
                baseSub19.setCancelled(true);
            }
        }
    }

    public String getHypixelApiKey() {
        return this.hypixelApiKey;
    }

    public StringValue getMode() {
        return this.mode;
    }

    @EventTarget
    public void onRunTick2(RunTickEvent runTickEvent) {
        if (this.lastFullscreen != this.minecraft.gameSettings.fullScreen) {
            this.lastFullscreen = this.minecraft.gameSettings.fullScreen;
            try {
                if (this.lastFullscreen) {
                    System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
                    Display.setDisplayMode(Display.getDesktopDisplayMode());
                    Display.setLocation(0, 0);
                    Display.setFullscreen(false);
                    Display.setResizable(false);
                } else {
                    System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
                    Display.setDisplayMode(new DisplayMode(this.minecraft.displayWidth, this.minecraft.displayHeight));
                    Display.setFullscreen(false);
                    Display.setResizable(true);
                }
            }
            catch (LWJGLException lWJGLException) {
                lWJGLException.printStackTrace();
            }
        }
    }

    public HypixelGame getHypixelGame2() {
        return this.hypixelGame2;
    }

    public StringValue getOpenAnimation() {
        return this.openAnimation;
    }

    public long getPlayTimeHoursOffset() {
        return this.playTimeHoursOffset;
    }

    public Integer getInteger2() {
        return this.watchdogBansThisSession;
    }

    public DoubleValue getDpiScaleCrystal() {
        return this.dpiScaleCrystal;
    }

    public HypixelGame getHypixelGame() {
        return this.hypixelGame;
    }
}

