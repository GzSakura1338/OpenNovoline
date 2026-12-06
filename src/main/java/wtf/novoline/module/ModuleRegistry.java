package wtf.novoline.module;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.irc.IrcTokenPacket;
import wtf.novoline.command.NovolineCommandHandler;
import wtf.novoline.utils.render.KawaseBlur;
import wtf.novoline.gui.clickgui.ClickGuiScreen;
import wtf.novoline.gui.WelcomeScreen;
import wtf.novoline.gui.NovolineMainMenu;
import wtf.novoline.module.value.Keybind;
import wtf.novoline.module.value.KeyboardKeybind;
import wtf.novoline.gui.alt.ProfileManagerPanel;
import wtf.novoline.script.ScriptManager;
import wtf.novoline.utils.notification.NotificationManager;
import wtf.novoline.utils.TaskScheduler;
import wtf.novoline.Novoline;
import wtf.novoline.command.ChatCommandListener;
import wtf.novoline.config.ConfigManager;
import wtf.novoline.utils.RelationManager;
import wtf.novoline.utils.hypixel.ServerUtils;
import cc.novoline.misc.Util32;
import wtf.novoline.event.EventBus;
import wtf.novoline.irc.NovolineIrcClient;
import java.lang.reflect.Field;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.skidunion.UserInfo;
import net.skidunion.AesCbcCipher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.Display;
import wtf.novoline.command.BindsCommand;
import wtf.novoline.command.CommandCommand;
import wtf.novoline.command.CommandCommand2;
import wtf.novoline.command.KillsultsCommand;
import wtf.novoline.command.OnlineCommand;
import wtf.novoline.command.RegisterCommand;
import wtf.novoline.command.DisplayTitleCommand;
import wtf.novoline.command.KickCommand;
import wtf.novoline.command.ClaimCommand;
import wtf.novoline.command.ConfigsCommand;
import wtf.novoline.command.FbCommand;
import wtf.novoline.command.FontCommand;
import wtf.novoline.command.FriendsCommand;
import wtf.novoline.command.HideCommand;
import wtf.novoline.command.IgnCommand;
import wtf.novoline.command.MessageCommand;
import wtf.novoline.command.MojangCommand;
import wtf.novoline.command.PanicCommand;
import wtf.novoline.command.RenameCommand;
import wtf.novoline.command.ScriptCommand;
import wtf.novoline.command.SpectateCommand;
import wtf.novoline.command.TargetsCommand;
import wtf.novoline.command.TeleportCommand;
import wtf.novoline.command.ToggleCommand;
import wtf.novoline.command.VclipCommand;
import wtf.novoline.command.WaypointsCommand;
import wtf.novoline.module.combat.AimAssist;
import wtf.novoline.module.combat.AntiBot;
import wtf.novoline.module.combat.AutoClicker;
import wtf.novoline.module.combat.AutoGapple;
import wtf.novoline.module.combat.AutoHead;
import wtf.novoline.module.combat.AutoPotion;
import wtf.novoline.module.combat.Criticals;
import wtf.novoline.module.combat.HitBox;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.combat.Killsults;
import wtf.novoline.module.combat.Reach;
import wtf.novoline.module.combat.TargetHUD;
import wtf.novoline.module.combat.TargetStrafe;
import wtf.novoline.module.combat.Velocity;
import wtf.novoline.module.exploits.Blink;
import wtf.novoline.module.exploits.ClickTeleport;
import wtf.novoline.module.exploits.Disabler;
import wtf.novoline.module.exploits.Fireball;
import wtf.novoline.module.exploits.NoFall;
import wtf.novoline.module.exploits.Phase;
import wtf.novoline.module.misc.AntiAtlas;
import wtf.novoline.module.misc.AntiFireBall;
import wtf.novoline.module.misc.AutoHypixel;
import wtf.novoline.module.misc.AutoTool;
import wtf.novoline.module.misc.ChatFeatures;
import wtf.novoline.module.misc.Debug;
import wtf.novoline.module.misc.FastPlace;
import wtf.novoline.module.misc.GuiMove;
import wtf.novoline.module.misc.LightningTracker;
import wtf.novoline.module.misc.MiddleClick;
import wtf.novoline.module.misc.NoEffects;
import wtf.novoline.module.misc.NoJumpDelay;
import wtf.novoline.module.misc.NoRotate;
import wtf.novoline.module.misc.Notifier;
import wtf.novoline.module.misc.Optimizations;
import wtf.novoline.module.misc.ResetVL;
import wtf.novoline.module.misc.Respawn;
import wtf.novoline.module.misc.StaffAnalyzer;
import wtf.novoline.module.misc.UHCCrafts;
import wtf.novoline.module.movement.AutoJump;
import wtf.novoline.module.movement.FastSneak;
import wtf.novoline.module.movement.Fly;
import wtf.novoline.module.movement.HClip;
import wtf.novoline.module.movement.LongJump;
import wtf.novoline.module.movement.NoSlowDown;
import wtf.novoline.module.movement.Speed;
import wtf.novoline.module.movement.Sprint;
import wtf.novoline.module.movement.Step;
import wtf.novoline.module.movement.WaterWalk;
import wtf.novoline.module.player.AntiObbyTrap;
import wtf.novoline.module.player.AntiVoid;
import wtf.novoline.module.player.AutoArmor;
import wtf.novoline.module.player.BedBreaker;
import wtf.novoline.module.player.ChestStealer;
import wtf.novoline.module.player.Freecam;
import wtf.novoline.module.player.GameSpeed;
import wtf.novoline.module.player.InventoryManager;
import wtf.novoline.module.player.SafeWalk;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.player.SpeedMine;
import wtf.novoline.module.value.KeybindValue;
import wtf.novoline.module.visuals.Animations;
import wtf.novoline.module.visuals.Arrows;
import wtf.novoline.module.visuals.Atmosphere;
import wtf.novoline.module.visuals.BlockOutline;
import wtf.novoline.module.visuals.Breadcrumbs;
import wtf.novoline.module.visuals.Brightness;
import wtf.novoline.module.visuals.Camera;
import wtf.novoline.module.visuals.Chams;
import wtf.novoline.module.visuals.ChestESP;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.module.visuals.Crosshair;
import wtf.novoline.module.visuals.CustomHitGlint;
import wtf.novoline.module.visuals.CustomTitle;
import wtf.novoline.module.visuals.DamageParticles;
import wtf.novoline.module.visuals.GlintColorize;
import wtf.novoline.module.visuals.Glow;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.module.visuals.HypixelStats;
import wtf.novoline.module.visuals.ItemESP;
import wtf.novoline.module.visuals.ItemPhysic;
import wtf.novoline.module.visuals.JumpCircle;
import wtf.novoline.module.visuals.MoreBends;
import wtf.novoline.module.visuals.Nametags;
import wtf.novoline.module.visuals.PlayerESP;
import wtf.novoline.module.visuals.Projectiles;
import wtf.novoline.module.visuals.Radar;
import wtf.novoline.module.visuals.Scoreboard;
import wtf.novoline.module.visuals.SessionInfo;
import wtf.novoline.module.visuals.SimsESP;
import wtf.novoline.module.visuals.TabGUI;
import wtf.novoline.module.visuals.Tracers;
import wtf.novoline.module.visuals.Trail;
import wtf.novoline.module.visuals.Waypoints;
import wtf.novoline.module.visuals.Wings;
import wtf.novoline.module.visuals.XRay;
import wtf.novoline.platform.ViaMCP;

public class ModuleRegistry {
   private static final Logger LOGGER = LogManager.getLogger();
   public int[] intConstants;
   public Runnable sendTransactionOrFakeAttack;
   public int serverPort;
   public boolean[] booleanConstants;
   public String marker;
   public Runnable transactionThenUnblock;
   public Runnable resetSlotOrSwing;
   public Runnable placeStoneBelow;
   public ItemStack fakeSwordStack;
   public Runnable switchSlotOrReleaseItem;
   public Runnable clickHeldSlot;
   private Minecraft minecraft;
   public String fallSoundName;
   public String serverHost;
   public double[] doubleConstants;
   public Runnable unblock;
   private boolean privilegedRank = false;

   public ModuleRegistry() {
      this.fakeSwordStack = new ItemStack(Items.diamond_sword);
      this.marker = "youGay";
      this.booleanConstants = new boolean[]{true, false};
      this.fallSoundName = "game.player.hurt.fall.small";
      this.serverHost = "youGay.chmo";
      this.serverPort = 69;
   }

   public void initializeAfterLogin(String string) {
      try {
         String string2 = "";
         fallSoundName = "";

         RenderGlobal.flag = true;
         WorldClient.flag = true;
         this.serverHost = "novoline.lol";
         this.serverPort = 8189;
         Field[] declaredFields = Util32.class.getDeclaredFields();
         int n = declaredFields.length;
         Novoline novoline = Novoline.getInstance();
         ModuleManager moduleManager = new ModuleManager(novoline, 11);
         novoline.setModuleManager(moduleManager);
         int n2 = Integer.parseInt(UserInfo.rank);
         this.privilegedRank = n2 == 1 || n2 == 2 || n2 == 4 || n2 == 5;
         novoline.setUnusedState2(this.privilegedRank);
         this.sendTransactionOrFakeAttack = () -> {
            boolean flag2 = ServerUtils.isOnHypixel();
            if (flag2) {
               if (flag2) {
               }

               EntityPlayerSP entityPlayerSP = this.minecraft.thePlayer;
               int n3 = entityPlayerSP.getNumber4();
               entityPlayerSP = this.minecraft.thePlayer;
               Container container = entityPlayerSP.inventoryContainer;
               short s = container.getNumber();
               NetHandlerPlayClient netHandlerPlayClient = this.minecraft.getNetHandler();
               C0FPacketConfirmTransaction c0FPacketConfirmTransaction = new C0FPacketConfirmTransaction(n3, s, true);
               netHandlerPlayClient.addToSendQueueUnregistered(c0FPacketConfirmTransaction);
            } else {
               NetHandlerPlayClient netHandlerPlayClient2 = this.minecraft.getNetHandler();
               WorldClient worldClient = this.minecraft.theWorld;
               EntityPig entityPig = new EntityPig(worldClient);
               C02PacketUseEntity.Action action = C02PacketUseEntity.Action.ATTACK;
               C02PacketUseEntity c02PacketUseEntity = new C02PacketUseEntity(entityPig, action);
               netHandlerPlayClient2.addToSendQueueUnregistered(c02PacketUseEntity);
            }
         };
         this.switchSlotOrReleaseItem = () -> {
            boolean onHypixel = ServerUtils.isOnHypixel();
            if (onHypixel) {
               if (onHypixel) {
               }

               EntityPlayerSP entityPlayerSP2 = this.minecraft.thePlayer;
               InventoryPlayer inventoryPlayer = entityPlayerSP2.inventory;
               int n4 = inventoryPlayer.currentItem;
               int n5 = n4 < 8 ? n4 + 1 : n4 - 1;
               NetHandlerPlayClient netHandlerPlayClient3 = this.minecraft.getNetHandler();
               C09PacketHeldItemChange c09PacketHeldItemChange = new C09PacketHeldItemChange(n5);
               netHandlerPlayClient3.addToSendQueueUnregistered(c09PacketHeldItemChange);
            } else {
               NetHandlerPlayClient netHandler = this.minecraft.getNetHandler();
               C07PacketPlayerDigging.Action action2 = C07PacketPlayerDigging.Action.RELEASE_USE_ITEM;
               C07PacketPlayerDigging c07PacketPlayerDigging = new C07PacketPlayerDigging(action2);
               netHandler.addToSendQueueUnregistered(c07PacketPlayerDigging);
            }
         };
         this.resetSlotOrSwing = () -> {
            if (ServerUtils.isOnHypixel()) {
               NetHandlerPlayClient netHandlerPlayClient5 = this.minecraft.getNetHandler();
               EntityPlayerSP entityPlayerSP3 = this.minecraft.thePlayer;
               InventoryPlayer inventoryPlayer2 = entityPlayerSP3.inventory;
               int n6 = inventoryPlayer2.currentItem;
               C09PacketHeldItemChange c09PacketHeldItemChange2 = new C09PacketHeldItemChange(n6);
               netHandlerPlayClient5.addToSendQueueUnregistered(c09PacketHeldItemChange2);
            } else {
               NetHandlerPlayClient netHandlerPlayClient6 = this.minecraft.getNetHandler();
               C0APacketAnimation c0APacketAnimation = new C0APacketAnimation();
               netHandlerPlayClient6.addToSendQueueUnregistered(c0APacketAnimation);
            }
         };
         this.unblock = () -> {
            this.switchSlotOrReleaseItem.run();
            this.resetSlotOrSwing.run();
         };
         this.clickHeldSlot = () -> {
            EntityPlayerSP entityPlayerSP4 = this.minecraft.thePlayer;
            InventoryPlayer inventoryPlayer3 = entityPlayerSP4.inventory;
            int n7 = inventoryPlayer3.currentItem;
            Container container2 = this.minecraft.thePlayer.inventoryContainer;
            NetHandlerPlayClient netHandlerPlayClient7 = this.minecraft.getNetHandler();
            ItemStack heldItem = this.minecraft.thePlayer.getHeldItem();
            short s2 = container2.getNumber();
            C0EPacketClickWindow c0EPacketClickWindow = new C0EPacketClickWindow(0, n7 + 36, 0, 0, heldItem, s2);
            netHandlerPlayClient7.addToSendQueueUnregistered(c0EPacketClickWindow);
            short s3 = container2.getNumber();
            C0EPacketClickWindow c0EPacketClickWindow2 = new C0EPacketClickWindow(0, n7 + 36, 0, 0, null, s3);
            netHandlerPlayClient7.addToSendQueueUnregistered(c0EPacketClickWindow2);
            Modules modules = Modules.DISABLER;
            Module module = modules.getModule();
            Disabler disabler = (Disabler)module;
            disabler.closeWindowThrottled();
         };
         this.transactionThenUnblock = () -> {
            this.sendTransactionOrFakeAttack.run();
            this.unblock.run();
         };
         this.placeStoneBelow = () -> {
            NetHandlerPlayClient netHandlerPlayClient8 = this.minecraft.getNetHandler();
            EntityPlayerSP entityPlayerSP5 = this.minecraft.thePlayer;
            BlockPos position = entityPlayerSP5.getPosition();
            BlockPos blockPos = position.down();
            EnumFacing enumFacing = EnumFacing.UP;
            int index = enumFacing.getIndex();
            Block block = Blocks.stone;
            Item item = Item.getItemFromBlock(block);
            ItemStack itemStack = new ItemStack(item);
            float f = (float)Math.random();
            float f2 = (float)Math.random();
            C08PacketPlayerBlockPlacement c08PacketPlayerBlockPlacement = new C08PacketPlayerBlockPlacement(blockPos, index, itemStack, f, 1.0F, f2);
            netHandlerPlayClient8.addToSendQueueUnregistered(c08PacketPlayerBlockPlacement);
         };
         this.marker = "OmCWLmtf5";
         this.intConstants = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
         this.doubleConstants = new double[]{0.42F, 0.54, 0.13, 1.8, 0.028, 0.084, 1.004, 1.18, 0.333125};
         this.booleanConstants = new boolean[]{false, true};
         Item[] itemArray = new Item[]{Items.stick, Items.book, Items.clock, Items.compass, Items.flint_and_steel, Items.snowball};
         ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
         int n9 = threadLocalRandom.nextInt(0, 6);
         this.fakeSwordStack = new ItemStack(itemArray[n9]);
         this.minecraft = Minecraft.getMinecraft();
         novoline.setChatCommandListener(new ChatCommandListener(this.minecraft));
         this.registerModule("sprint", moduleManager2 -> {
            ModuleCategory moduleCategory = ModuleCategory.MOVEMENT;
            String string3 = "Sprint";
            return new Sprint(moduleManager2, moduleCategory, string3);
         });
         this.registerModule("hud", moduleManager3 -> {
            ModuleCategory moduleCategory2 = ModuleCategory.VISUALS;
            String string4 = "HUD";
            return new HUD(moduleManager3, moduleCategory2, string4);
         });
         this.registerModule("click_gui", moduleManager4 -> {
            ModuleCategory moduleCategory3 = ModuleCategory.VISUALS;
            String string5 = "ClickGUI";
            String string6 = "Click GUI";
            return new ClickGUI(moduleManager4, moduleCategory3, string5, string6);
         });
         this.registerModule("session", moduleManager5 -> {
            ModuleCategory moduleCategory4 = ModuleCategory.VISUALS;
            String string7 = "SessionInfo";
            String string8 = "Session Info";
            return new SessionInfo(moduleManager5, moduleCategory4, string7, string8);
         });
         this.registerModule("radar", moduleManager6 -> {
            ModuleCategory moduleCategory5 = ModuleCategory.VISUALS;
            String string9 = "Radar";
            return new Radar(moduleManager6, moduleCategory5, string9);
         });
         this.registerModule("scoreboard", moduleManager7 -> {
            ModuleCategory moduleCategory6 = ModuleCategory.VISUALS;
            String string10 = "Scoreboard";
            return new Scoreboard(moduleManager7, moduleCategory6, string10);
         });
         this.registerModule("anti_bot", moduleManager8 -> {
            ModuleCategory moduleCategory7 = ModuleCategory.COMBAT;
            String string11 = "AntiBot";
            String string12 = "Anti Bot";
            return new AntiBot(moduleManager8, moduleCategory7, string11, string12);
         });
         this.registerModule("speed_mine", moduleManager9 -> {
            ModuleCategory moduleCategory8 = ModuleCategory.PLAYER;
            String string13 = "SpeedMine";
            String string14 = "Speed Mine";
            return new SpeedMine(moduleManager9, moduleCategory8, string13, string14);
         });
         this.registerModule("auto_pot", moduleManager10 -> {
            ModuleCategory moduleCategory9 = ModuleCategory.COMBAT;
            String string15 = "AutoPotion";
            String string16 = "Auto Potion";
            return new AutoPotion(moduleManager10, moduleCategory9, string15, string16);
         });
         this.registerModule("kill_aura", moduleManager11 -> {
            ModuleCategory moduleCategory10 = ModuleCategory.COMBAT;
            String string17 = "KillAura";
            return new KillAura(moduleManager11, moduleCategory10, string17);
         });
         this.registerModule("killsults", moduleManager12 -> {
            ModuleCategory moduleCategory11 = ModuleCategory.COMBAT;
            String string18 = "Killsults";
            return new Killsults(moduleManager12, moduleCategory11, string18);
         });
         this.registerModule("target-hud", moduleManager13 -> {
            ModuleCategory moduleCategory12 = ModuleCategory.COMBAT;
            String string19 = "TargetHUD";
            String string20 = "Target HUD";
            return new TargetHUD(moduleManager13, moduleCategory12, string19, string20);
         });
         this.registerModule("criticals", moduleManager14 -> {
            ModuleCategory moduleCategory13 = ModuleCategory.COMBAT;
            String string21 = "Criticals";
            return new Criticals(moduleManager14, moduleCategory13, string21);
         });
         this.registerModule("reach", moduleManager15 -> {
            ModuleCategory moduleCategory14 = ModuleCategory.COMBAT;
            String string22 = "Reach";
            return new Reach(moduleManager15, moduleCategory14, string22);
         });
         this.registerModule("step", moduleManager16 -> {
            ModuleCategory moduleCategory15 = ModuleCategory.MOVEMENT;
            String string23 = "Step";
            return new Step(moduleManager16, moduleCategory15, string23);
         });
         this.registerModule("water-walk", moduleManager17 -> {
            ModuleCategory moduleCategory16 = ModuleCategory.MOVEMENT;
            String string24 = "WaterWalk";
            String string25 = "Water Walk";
            return new WaterWalk(moduleManager17, moduleCategory16, string24, string25);
         });
         this.registerModule("no_slow", moduleManager18 -> {
            ModuleCategory moduleCategory17 = ModuleCategory.MOVEMENT;
            String string26 = "NoSlowDown";
            String string27 = "No Slow Down";
            return new NoSlowDown(moduleManager18, moduleCategory17, string26, string27);
         });
         this.registerModule("speed", moduleManager19 -> {
            ModuleCategory moduleCategory18 = ModuleCategory.MOVEMENT;
            String string28 = "Speed";
            return new Speed(moduleManager19, moduleCategory18, string28);
         });
         this.registerModule("velocity", moduleManager20 -> {
            ModuleCategory moduleCategory19 = ModuleCategory.COMBAT;
            String string29 = "Velocity";
            return new Velocity(moduleManager20, moduleCategory19, string29);
         });
         this.registerModule("glow", moduleManager21 -> {
            ModuleCategory moduleCategory20 = ModuleCategory.VISUALS;
            String string30 = "Glow";
            return new Glow(moduleManager21, moduleCategory20, string30);
         });
         this.registerModule("chams", moduleManager22 -> {
            ModuleCategory moduleCategory21 = ModuleCategory.VISUALS;
            String string31 = "Chams";
            return new Chams(moduleManager22, moduleCategory21, string31);
         });
         this.registerModule("chest_esp", moduleManager23 -> {
            ModuleCategory moduleCategory22 = ModuleCategory.VISUALS;
            String string32 = "ChestESP";
            String string33 = "Chest ESP";
            return new ChestESP(moduleManager23, moduleCategory22, string32, string33);
         });
         this.registerModule("nametags", moduleManager24 -> {
            ModuleCategory moduleCategory23 = ModuleCategory.VISUALS;
            String string34 = "Nametags";
            return new Nametags(moduleManager24, moduleCategory23, string34);
         });
         this.registerModule("no_fall", moduleManager25 -> {
            ModuleCategory moduleCategory24 = ModuleCategory.EXPLOITS;
            String string35 = "NoFall";
            String string36 = "No Fall";
            return new NoFall(moduleManager25, moduleCategory24, string35, string36);
         });
         this.registerModule("xray", moduleManager26 -> {
            ModuleCategory moduleCategory25 = ModuleCategory.VISUALS;
            String string37 = "XRay";
            return new XRay(moduleManager26, moduleCategory25, string37);
         });
         this.registerModule("chest_stealer", moduleManager27 -> {
            ModuleCategory moduleCategory26 = ModuleCategory.PLAYER;
            String string38 = "ChestStealer";
            String string39 = "Chest Stealer";
            return new ChestStealer(moduleManager27, moduleCategory26, string38, string39);
         });
         this.registerModule("auto_armor", moduleManager28 -> {
            ModuleCategory moduleCategory27 = ModuleCategory.PLAYER;
            String string40 = "AutoArmor";
            String string41 = "Auto Armor";
            return new AutoArmor(moduleManager28, moduleCategory27, string40, string41);
         });
         this.registerModule("inv_manager", moduleManager29 -> {
            ModuleCategory moduleCategory28 = ModuleCategory.PLAYER;
            String string42 = "InventoryManager";
            String string43 = "Inventory Manager";
            return new InventoryManager(moduleManager29, moduleCategory28, string42, string43);
         });
         this.registerModule("scaffold", moduleManager30 -> {
            ModuleCategory moduleCategory29 = ModuleCategory.PLAYER;
            String string44 = "Scaffold";
            return new Scaffold(moduleManager30, moduleCategory29, string44);
         });
         this.registerModule("auto-hypixel", moduleManager31 -> {
            ModuleCategory moduleCategory30 = ModuleCategory.MISC;
            String string45 = "AutoHypixel";
            String string46 = "Auto Hypixel";
            return new AutoHypixel(moduleManager31, moduleCategory30, string45, string46);
         });
         this.registerModule("gui_move", moduleManager32 -> {
            ModuleCategory moduleCategory31 = ModuleCategory.MISC;
            String string47 = "GuiMove";
            String string48 = "Gui Move";
            return new GuiMove(moduleManager32, moduleCategory31, string47, string48);
         });
         this.registerModule("phase", moduleManager33 -> {
            ModuleCategory moduleCategory32 = ModuleCategory.EXPLOITS;
            String string49 = "Phase";
            return new Phase(moduleManager33, moduleCategory32, string49);
         });
         this.registerModule("auto_tool", moduleManager34 -> {
            ModuleCategory moduleCategory33 = ModuleCategory.MISC;
            String string50 = "AutoTool";
            String string51 = "Auto Tool";
            return new AutoTool(moduleManager34, moduleCategory33, string50, string51);
         });
         this.registerModule("animations", moduleManager35 -> {
            ModuleCategory moduleCategory34 = ModuleCategory.VISUALS;
            String string52 = "Animations";
            return new Animations(moduleManager35, moduleCategory34, string52);
         });
         this.registerModule("glint-colorize", moduleManager36 -> {
            ModuleCategory moduleCategory35 = ModuleCategory.VISUALS;
            String string53 = "GlintColorize";
            String string54 = "Glint Colorize";
            return new GlintColorize(moduleManager36, moduleCategory35, string53, string54);
         });
         this.registerModule("middle-click", moduleManager37 -> {
            ModuleCategory moduleCategory36 = ModuleCategory.MISC;
            String string55 = "MiddleClick";
            String string56 = "Middle Click";
            return new MiddleClick(moduleManager37, moduleCategory36, string55, string56);
         });
         this.registerModule("dmg-particles", moduleManager38 -> {
            ModuleCategory moduleCategory37 = ModuleCategory.VISUALS;
            String string57 = "DamageParticles";
            String string58 = "Damage Particles";
            return new DamageParticles(moduleManager38, moduleCategory37, string57, string58);
         });
         this.registerModule("tracers", moduleManager39 -> {
            ModuleCategory moduleCategory38 = ModuleCategory.VISUALS;
            String string59 = "Tracers";
            return new Tracers(moduleManager39, moduleCategory38, string59);
         });
         this.registerModule("respawn", moduleManager40 -> {
            ModuleCategory moduleCategory39 = ModuleCategory.MISC;
            String string60 = "Respawn";
            return new Respawn(moduleManager40, moduleCategory39, string60);
         });
         this.registerModule("blink", moduleManager41 -> {
            ModuleCategory moduleCategory40 = ModuleCategory.EXPLOITS;
            String string61 = "Blink";
            return new Blink(moduleManager41, moduleCategory40, string61);
         });
         this.registerModule("no_effects", moduleManager42 -> {
            ModuleCategory moduleCategory41 = ModuleCategory.MISC;
            String string62 = "NoEffects";
            String string63 = "No Effects";
            return new NoEffects(moduleManager42, moduleCategory41, string62, string63);
         });
         this.registerModule("brightness", moduleManager43 -> {
            ModuleCategory moduleCategory42 = ModuleCategory.VISUALS;
            String string64 = "Brightness";
            return new Brightness(moduleManager43, moduleCategory42, string64);
         });
         this.registerModule("item_physic", moduleManager44 -> {
            ModuleCategory moduleCategory43 = ModuleCategory.VISUALS;
            String string65 = "ItemPhysic";
            String string66 = "Item Physic";
            return new ItemPhysic(moduleManager44, moduleCategory43, string65, string66);
         });
         this.registerModule("item_esp", moduleManager45 -> {
            ModuleCategory moduleCategory44 = ModuleCategory.VISUALS;
            String string67 = "ItemESP";
            String string68 = "Item ESP";
            return new ItemESP(moduleManager45, moduleCategory44, string67, string68);
         });
         this.registerModule("auto_clicker", moduleManager46 -> {
            ModuleCategory moduleCategory45 = ModuleCategory.COMBAT;
            String string69 = "AutoClicker";
            String string70 = "Auto Clicker";
            return new AutoClicker(moduleManager46, moduleCategory45, string69, string70);
         });
         this.registerModule("aim_assist", moduleManager47 -> {
            ModuleCategory moduleCategory46 = ModuleCategory.COMBAT;
            String string71 = "AimAssist";
            String string72 = "Aim Assist";
            return new AimAssist(moduleManager47, moduleCategory46, string71, string72);
         });
         this.registerModule("fast_place", moduleManager48 -> {
            ModuleCategory moduleCategory47 = ModuleCategory.MISC;
            String string73 = "FastPlace";
            String string74 = "Fast Place";
            return new FastPlace(moduleManager48, moduleCategory47, string73, string74);
         });
         this.registerModule("players_finder", moduleManager49 -> {
            ModuleCategory moduleCategory48 = ModuleCategory.MISC;
            String string75 = "Notifier";
            return new Notifier(moduleManager49, moduleCategory48, string75);
         });
         this.registerModule("world_time", moduleManager50 -> {
            ModuleCategory moduleCategory49 = ModuleCategory.VISUALS;
            String string76 = "Atmosphere";
            return new Atmosphere(moduleManager50, moduleCategory49, string76);
         });
         this.registerModule("player_esp", moduleManager51 -> {
            ModuleCategory moduleCategory50 = ModuleCategory.VISUALS;
            String string77 = "PlayerESP";
            String string78 = "Player ESP";
            return new PlayerESP(moduleManager51, moduleCategory50, string77, string78);
         });
         this.registerModule("hit_box", moduleManager52 -> {
            ModuleCategory moduleCategory51 = ModuleCategory.COMBAT;
            String string79 = "HitBox";
            String string80 = "Hit Box";
            return new HitBox(moduleManager52, moduleCategory51, string79, string80);
         });
         this.registerModule("waypoints", moduleManager53 -> {
            ModuleCategory moduleCategory52 = ModuleCategory.VISUALS;
            String string81 = "Waypoints";
            String string82 = "";
            String string83 = "waypoints";
            return new Waypoints(moduleManager53, moduleCategory52, string81, string82, string83);
         });
         this.registerModule("antiobbytrap", moduleManager54 -> {
            ModuleCategory moduleCategory53 = ModuleCategory.PLAYER;
            String string84 = "AntiObbyTrap";
            String string85 = "Anti Obby Trap";
            return new AntiObbyTrap(moduleManager54, moduleCategory53, string84, string85);
         });
         this.registerModule("freecam", moduleManager55 -> {
            ModuleCategory moduleCategory54 = ModuleCategory.PLAYER;
            String string86 = "Freecam";
            return new Freecam(moduleManager55, moduleCategory54, string86);
         });
         this.registerModule("tab-gui", moduleManager56 -> {
            ModuleCategory moduleCategory55 = ModuleCategory.VISUALS;
            String string87 = "TabGUI";
            String string88 = "Tab GUI";
            return new TabGUI(moduleManager56, moduleCategory55, string87, string88);
         });
         this.registerModule("lightning-trecker", moduleManager57 -> {
            ModuleCategory moduleCategory56 = ModuleCategory.MISC;
            String string89 = "LightningTracker";
            String string90 = "Lightning Tracker";
            return new LightningTracker(moduleManager57, moduleCategory56, string89, string90);
         });
         this.registerModule("camera", moduleManager58 -> {
            ModuleCategory moduleCategory57 = ModuleCategory.VISUALS;
            String string91 = "Camera";
            return new Camera(moduleManager58, moduleCategory57, string91);
         });
         this.registerModule("fast-sneak", moduleManager59 -> {
            ModuleCategory moduleCategory58 = ModuleCategory.MOVEMENT;
            String string92 = "FastSneak";
            String string93 = "Fast Sneak";
            return new FastSneak(moduleManager59, moduleCategory58, string92, string93);
         });
         this.registerModule("arrows", moduleManager60 -> {
            ModuleCategory moduleCategory59 = ModuleCategory.VISUALS;
            String string94 = "Arrows";
            return new Arrows(moduleManager60, moduleCategory59, string94);
         });
         this.registerModule("bed-breaker", moduleManager61 -> {
            ModuleCategory moduleCategory60 = ModuleCategory.PLAYER;
            String string95 = "BedBreaker";
            String string96 = "Bed Breaker";
            return new BedBreaker(moduleManager61, moduleCategory60, string95, string96);
         });
         this.registerModule("fly", moduleManager62 -> {
            ModuleCategory moduleCategory61 = ModuleCategory.MOVEMENT;
            String string97 = "Fly";
            return new Fly(moduleManager62, moduleCategory61, string97);
         });
         this.registerModule("anti_void", moduleManager63 -> {
            ModuleCategory moduleCategory62 = ModuleCategory.PLAYER;
            String string98 = "AntiVoid";
            String string99 = "Anti Void";
            return new AntiVoid(moduleManager63, moduleCategory62, string98, string99);
         });
         this.registerModule("long-jump", moduleManager64 -> {
            ModuleCategory moduleCategory63 = ModuleCategory.MOVEMENT;
            String string100 = "LongJump";
            String string101 = "Long Jump";
            return new LongJump(moduleManager64, moduleCategory63, string100, string101);
         });
         this.registerModule("anti-alts", moduleManager65 -> {
            ModuleCategory moduleCategory64 = ModuleCategory.MISC;
            String string102 = "AntiAtlas";
            String string103 = "Anti Atlas";
            return new AntiAtlas(moduleManager65, moduleCategory64, string102, string103);
         });
         this.registerModule("blocks-overlay", moduleManager66 -> {
            ModuleCategory moduleCategory65 = ModuleCategory.VISUALS;
            String string104 = "BlockOutline";
            String string105 = "Block Outline";
            return new BlockOutline(moduleManager66, moduleCategory65, string104, string105);
         });
         this.registerModule("game-speed", moduleManager67 -> {
            ModuleCategory moduleCategory66 = ModuleCategory.PLAYER;
            String string106 = "GameSpeed";
            String string107 = "Game Speed";
            return new GameSpeed(moduleManager67, moduleCategory66, string106, string107);
         });
         this.registerModule("no-rotate", moduleManager68 -> {
            ModuleCategory moduleCategory67 = ModuleCategory.MISC;
            String string108 = "NoRotate";
            String string109 = "No Rotate";
            return new NoRotate(moduleManager68, moduleCategory67, string108, string109);
         });
         this.registerModule("no-title", moduleManager69 -> {
            ModuleCategory moduleCategory68 = ModuleCategory.VISUALS;
            String string110 = "CustomTitle";
            String string111 = "Custom Title";
            return new CustomTitle(moduleManager69, moduleCategory68, string110, string111);
         });
         this.registerModule("click-teleport", moduleManager70 -> {
            ModuleCategory moduleCategory69 = ModuleCategory.EXPLOITS;
            String string112 = "ClickTeleport";
            String string113 = "Click Teleport";
            return new ClickTeleport(moduleManager70, moduleCategory69, string112, string113);
         });
         this.registerModule("jump-circle", moduleManager71 -> {
            ModuleCategory moduleCategory70 = ModuleCategory.VISUALS;
            String string114 = "JumpCircle";
            String string115 = "Jump Circle";
            return new JumpCircle(moduleManager71, moduleCategory70, string114, string115);
         });
         this.registerModule("custom-hit-glint", moduleManager72 -> {
            ModuleCategory moduleCategory71 = ModuleCategory.VISUALS;
            String string116 = "CustomHitGlint";
            String string117 = "Custom Hit Glint";
            return new CustomHitGlint(moduleManager72, moduleCategory71, string116, string117);
         });
         this.registerModule("staff-analyzer", moduleManager73 -> {
            ModuleCategory moduleCategory72 = ModuleCategory.MISC;
            String string118 = "StaffAnalyzer";
            String string119 = "Staff Analyzer";
            return new StaffAnalyzer(moduleManager73, moduleCategory72, string118, string119);
         });
         this.registerModule("trail", moduleManager74 -> {
            ModuleCategory moduleCategory73 = ModuleCategory.VISUALS;
            String string120 = "Trail";
            return new Trail(moduleManager74, moduleCategory73, string120);
         });
         this.registerModule("disabler", moduleManager75 -> {
            ModuleCategory moduleCategory74 = ModuleCategory.EXPLOITS;
            String string121 = "Disabler";
            return new Disabler(moduleManager75, moduleCategory74, string121);
         });
         this.registerModule("auto-head", moduleManager76 -> {
            ModuleCategory moduleCategory75 = ModuleCategory.COMBAT;
            String string122 = "AutoHead";
            String string123 = "Auto Head";
            return new AutoHead(moduleManager76, moduleCategory75, string122, string123);
         });
         this.registerModule("wings", moduleManager77 -> {
            ModuleCategory moduleCategory76 = ModuleCategory.VISUALS;
            String string124 = "Wings";
            return new Wings(moduleManager77, moduleCategory76, string124);
         });
         this.registerModule("mobends", moduleManager78 -> {
            ModuleCategory moduleCategory77 = ModuleCategory.VISUALS;
            String string125 = "MoreBends";
            String string126 = "More Bends";
            return new MoreBends(moduleManager78, moduleCategory77, string125, string126);
         });
         this.registerModule("optimizations", moduleManager79 -> {
            ModuleCategory moduleCategory78 = ModuleCategory.MISC;
            String string127 = "Optimizations";
            return new Optimizations(moduleManager79, moduleCategory78, string127);
         });
         this.registerModule("projectiles", moduleManager80 -> {
            ModuleCategory moduleCategory79 = ModuleCategory.VISUALS;
            String string128 = "Projectiles";
            return new Projectiles(moduleManager80, moduleCategory79, string128);
         });
         this.registerModule("sims-esp", moduleManager81 -> {
            ModuleCategory moduleCategory80 = ModuleCategory.VISUALS;
            String string129 = "SimsESP";
            String string130 = "Sims ESP";
            return new SimsESP(moduleManager81, moduleCategory80, string129, string130);
         });
         this.registerModule("breadcrumbs", moduleManager82 -> {
            ModuleCategory moduleCategory81 = ModuleCategory.VISUALS;
            String string131 = "Breadcrumbs";
            return new Breadcrumbs(moduleManager82, moduleCategory81, string131);
         });
         this.registerModule("h-clip", moduleManager83 -> {
            ModuleCategory moduleCategory82 = ModuleCategory.MOVEMENT;
            String string132 = "HClip";
            return new HClip(moduleManager83, moduleCategory82, string132);
         });
         this.registerModule("chat-futures", moduleManager84 -> {
            ModuleCategory moduleCategory83 = ModuleCategory.MISC;
            String string133 = "ChatFeatures";
            String string134 = "Chat Features";
            return new ChatFeatures(moduleManager84, moduleCategory83, string133, string134);
         });
         this.registerModule("target-strafe", moduleManager85 -> {
            ModuleCategory moduleCategory84 = ModuleCategory.COMBAT;
            String string135 = "TargetStrafe";
            String string136 = "Target Strafe";
            return new TargetStrafe(moduleManager85, moduleCategory84, string135, string136);
         });
         this.registerModule("reset-vl", moduleManager86 -> {
            ModuleCategory moduleCategory85 = ModuleCategory.MISC;
            String string137 = "ResetVL";
            String string138 = "Reset VL";
            return new ResetVL(moduleManager86, moduleCategory85, string137, string138);
         });
         this.registerModule("no-jump-delay", moduleManager87 -> {
            ModuleCategory moduleCategory86 = ModuleCategory.MISC;
            String string139 = "NoJumpDelay";
            String string140 = "No Jump Delay";
            return new NoJumpDelay(moduleManager87, moduleCategory86, string139, string140);
         });
         this.registerModule("auto-gapple", moduleManager88 -> {
            ModuleCategory moduleCategory87 = ModuleCategory.COMBAT;
            String string141 = "AutoGapple";
            String string142 = "Auto Gapple";
            return new AutoGapple(moduleManager88, moduleCategory87, string141, string142);
         });
         this.registerModule("safe-walk", moduleManager89 -> {
            ModuleCategory moduleCategory88 = ModuleCategory.PLAYER;
            String string143 = "SafeWalk";
            String string144 = "Safe Walk";
            return new SafeWalk(moduleManager89, moduleCategory88, string143, string144);
         });
         this.registerModule("hypixel-stats", moduleManager90 -> {
            ModuleCategory moduleCategory89 = ModuleCategory.VISUALS;
            String string145 = "HypixelStats";
            String string146 = "Hypixel Stats";
            return new HypixelStats(moduleManager90, moduleCategory89, string145, string146);
         });
         this.registerModule("crosshair", moduleManager91 -> {
            ModuleCategory moduleCategory90 = ModuleCategory.VISUALS;
            String string147 = "Crosshair";
            return new Crosshair(moduleManager91, moduleCategory90, string147);
         });
         this.registerModule("uhc-crafts", moduleManager92 -> {
            ModuleCategory moduleCategory91 = ModuleCategory.MISC;
            String string148 = "UHCCrafts";
            String string149 = "UHC Crafts";
            return new UHCCrafts(moduleManager92, moduleCategory91, string148, string149);
         });
         this.registerModule("fireball", moduleManager93 -> {
            ModuleCategory moduleCategory92 = ModuleCategory.EXPLOITS;
            String string150 = "Fireball";
            return new Fireball(moduleManager93, moduleCategory92, string150);
         });
         this.registerModule("anti-fireball", moduleManager94 -> {
            ModuleCategory moduleCategory93 = ModuleCategory.MISC;
            String string151 = "AntiFireBall";
            String string152 = "Anti Fireball";
            return new AntiFireBall(moduleManager94, moduleCategory93, string151, string152);
         });
         if (this.privilegedRank) {
            this.registerModule("auto-jump", moduleManager95 -> {
               ModuleCategory moduleCategory94 = ModuleCategory.MOVEMENT;
               String string153 = "AutoJump";
               String string154 = "Auto Jump";
               return new AutoJump(moduleManager95, moduleCategory94, string153, string154);
            });
            this.registerModule("debug", moduleManager96 -> {
               ModuleCategory moduleCategory95 = ModuleCategory.MISC;
               String string155 = "Debug";
               return new Debug(moduleManager96, moduleCategory95, string155);
            });
         }

         novoline.setTaskScheduler(new TaskScheduler());

         try {
            ModuleCategory[] moduleCategoryArray = new ModuleCategory[]{
               ModuleCategory.EXPLOITS, ModuleCategory.PLAYER, ModuleCategory.MISC, ModuleCategory.MOVEMENT, ModuleCategory.VISUALS, ModuleCategory.COMBAT
            };

            for (ModuleCategory moduleCategory96 : moduleCategoryArray) {
               for (Object object : novoline.getModuleManager().getModules(moduleCategory96)) {
                  Module module2 = (Module)object;
                  String string156 = module2.getName() == null ? "" : module2.getName().toLowerCase().replace("_", "").replace(" ", "");
                  String string157 = module2.getDescription() == null ? "" : module2.getDescription().toLowerCase().replace("_", "").replace(" ", "");
                  if (string156.equals("hud") || string157.equals("hud")) {
                     module2.setEnabled(true);
                  }

                  if (string156.equals("clickgui") || string157.equals("clickgui")) {
                     module2.setBind(KeyboardKeybind.of(54));
                  }
               }
            }
         } catch (Throwable throwable) {
         }

         novoline.setRelationManager(new RelationManager(novoline, "players.novo"));
         novoline.setNotificationManager(new NotificationManager());
         novoline.setScriptManager(new ScriptManager(novoline));
         novoline.setCommandHandler(new NovolineCommandHandler(novoline));
         novoline.getCommandHandler().setICommand(new TargetsCommand(novoline, "target", Arrays.asList("tar", "target")));
         novoline.getCommandHandler()
            .setICommand(new BindsCommand(novoline, "bind", "Binds key for module", Arrays.asList("b", "binding", "binds", "keybind", "setbind")));
         novoline.getCommandHandler()
            .setICommand(new ConfigsCommand(novoline, "config", "Manages configs stuff", Arrays.asList("cfg", "conf", "configs", "configure", "configuration")));
         novoline.getCommandHandler().setICommand(new FriendsCommand(novoline, "f", "Adds a friend", "friend"));
         novoline.getCommandHandler().setICommand(new MojangCommand(novoline, "name", "names"));
         novoline.getCommandHandler().setICommand(new ToggleCommand(novoline, "t", "Toggles module", "toggle"));
         novoline.getCommandHandler().setICommand(new VclipCommand(novoline, "vc", "vclip"));
         novoline.getCommandHandler().setICommand(new WaypointsCommand(novoline, "waypoint", "Manages waypoints", Arrays.asList("waypoints", "wp")));
         novoline.getCommandHandler().setICommand(new PanicCommand(novoline, "p", "Disable modules", "panic"));
         novoline.getCommandHandler().setICommand(new HideCommand(novoline, "Hide", "Hides modules from arraylist", Arrays.asList("hide", "h")));
         novoline.getCommandHandler().setICommand(new CommandCommand(novoline, "chat", "Sends a message to the public chat", Arrays.asList("c", "chat")));
         novoline.getCommandHandler().setICommand(new MessageCommand(novoline, "message", "Directly message an online user", Arrays.asList("dm", "msg", "m")));
         novoline.getCommandHandler().setICommand(new RenameCommand(novoline, "rename", "Renames the given module", Arrays.asList("modulerename", "modulerename")));
         novoline.getCommandHandler().setICommand(new KillsultsCommand(novoline, "killsults", Arrays.asList("ks", "sults")));
         novoline.getCommandHandler().setICommand(new FbCommand(novoline, "FindBounty", "Finds the bounty", Arrays.asList("fb", "findbounty")));
         novoline.getCommandHandler().setICommand(new FontCommand(novoline, "font"));
         novoline.getCommandHandler().setICommand(new IgnCommand(novoline, "ign"));
         novoline.getCommandHandler().setICommand(new KickCommand(novoline, "kick", "kicks a user", "kick"));
         novoline.getCommandHandler().setICommand(new DisplayTitleCommand(novoline, "displaytitle", "XD", "dt"));
         novoline.getCommandHandler().setICommand(new SpectateCommand(novoline, "SpectateCommand", "Spectate an entity", Arrays.asList("spec", "spectate")));
         novoline.getCommandHandler().setICommand(new ScriptCommand(novoline, "Script", "Script command", Arrays.asList("s", "script")));
         novoline.getCommandHandler().setICommand(new OnlineCommand(novoline, "online", Arrays.asList("online", "onlinelist")));
         novoline.getCommandHandler().setICommand(new CommandCommand2(novoline, "report", Arrays.asList("wdr", "report")));
         novoline.getCommandHandler().setICommand(new TeleportCommand(novoline, "teleport", "Hypixel UHC Teleport", "tp"));
         novoline.getCommandHandler().setICommand(new ClaimCommand(novoline, "claim"));
         novoline.getCommandHandler().setICommand(new RegisterCommand(novoline, "register", Arrays.asList("r", "reg")));
         TargetHUD targetHUD = Modules.TARGETHUD.getModule();
         KillAura killAura = Modules.KILLAURA.getModule();
         targetHUD.setKillAura(killAura);
         EventBus.register(novoline.getModuleManager().getModule(ClickGUI.class));
         EventBus.register(novoline.getChatCommandListener());
         ViaMCP.getViaMCP().start();
         novoline.getModuleManager().getBindManager().load();
         ConfigManager configManager = novoline.getModuleManager().getConfigManager();
         Path path = configManager.getConfigFile("default");
         String dataDirectoryPath = novoline.getDataDirectoryPath();
         Path path2 = Paths.get(dataDirectoryPath + "scripts");
         ModuleMap moduleMap = novoline.getModuleManager().getModules();

         for (ModuleHolder moduleHolder : moduleMap.values()) {
            Module module3 = moduleHolder.getModule();
            KeybindValue bind = module3.getBind();
            Keybind keybind = bind.getValue();
            keybind.getKey();
            module3.getDefaultKey();
         }

         if (!Files.exists(path2, new LinkOption[0])) {
            Files.createDirectory(path2);
         }

         boolean flag = novoline.getModuleManager().getBindManager().save();
         boolean flag5 = Files.exists(path, new LinkOption[0]);
         if (flag5) {
            configManager.load(path, false);
         }

         this.minecraft.ingameGUI.setKawaseBlur(new KawaseBlur());
         URI uri = URI.create("ws://novoline.lol:2095");
         NovolineIrcClient novolineIrcClient = new NovolineIrcClient(uri);
         Consumer consumer = object2 -> {
            NovolineIrcClient ircClient = novoline.getIrcClient();
            IrcTokenPacket ircTokenPacket = new IrcTokenPacket("LT:" + string2);
            ircClient.sendPacket(ircTokenPacket);
         };
         novolineIrcClient = novolineIrcClient.whenConnected(consumer);
         novoline.setIrcClient(novolineIrcClient);
         novoline.getIrcClient().connect();
         Display.setTitle("Novoline " + novoline.getVersion() + "\u0000\n");
         System.setProperty("java.net.preferIPv4Stack", "true");
         novoline.setClickGuiScreen(new ClickGuiScreen(novoline));
         novoline.setAltManager(new ProfileManagerPanel(novoline));
         novoline.setWelcomeScreen(new WelcomeScreen(novoline));
         this.openMainMenu();
      } catch (Throwable throwable2) {
         throwable2.printStackTrace();
      }
   }

   private <ModuleT extends Module> void registerModule(@NotNull String string, @NotNull ModuleFactory<ModuleT> moduleFactory) {
      Novoline novoline = Novoline.getInstance();
      ModuleManager moduleManager = novoline.getModuleManager();
      moduleManager.register(string, moduleFactory, true);
   }

   public void openMainMenu() {
      Minecraft minecraft = this.minecraft;
      NovolineMainMenu novolineMainMenu = new NovolineMainMenu();
      minecraft.displayGuiScreen(novolineMainMenu);
   }

   public String computeText(String string) {
      try {
         return AesCbcCipher.decrypt(string, "{vj}PpLfn/ZM&+2+", "7Y<+k69=@4sw?{]I");
      } catch (Exception exception) {
         exception.printStackTrace();
         return string;
      }
   }

   public boolean isEnabled2() {
      int n = Integer.parseInt(UserInfo.rank);
      return n == 1 || n == 2 || n == 4 || n == 5;
   }

   public boolean isPrivilegedRank() {
      return this.privilegedRank;
   }

   public String computeText(Object object, String string) {
      StringBuilder stringBuilder = new StringBuilder();
      String string2 = object.toString();
      int n = string.length();

      for (int i = 0; i < string2.length(); i++) {
         stringBuilder.append((char)(string2.charAt(i) ^ string.charAt(i % n)));
      }

      return stringBuilder.toString();
   }
}
