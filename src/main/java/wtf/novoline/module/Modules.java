package wtf.novoline.module;

import org.jetbrains.annotations.NotNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.combat.AimAssist;
import wtf.novoline.module.combat.AntiBot;
import wtf.novoline.module.combat.AutoClicker;
import wtf.novoline.module.combat.AutoGapple;
import wtf.novoline.module.combat.AutoHead;
import wtf.novoline.module.combat.AutoPotion;
import wtf.novoline.module.combat.Criticals;
import wtf.novoline.module.combat.HitBox;
import wtf.novoline.module.combat.KillAura;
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
import wtf.novoline.module.misc.AutoHypixel;
import wtf.novoline.module.misc.AutoTool;
import wtf.novoline.module.misc.ChatFeatures;
import wtf.novoline.module.misc.FastPlace;
import wtf.novoline.module.misc.GuiMove;
import wtf.novoline.module.misc.LightningTracker;
import wtf.novoline.module.misc.MiddleClick;
import wtf.novoline.module.misc.NoEffects;
import wtf.novoline.module.misc.NoJumpDelay;
import wtf.novoline.module.misc.NoRotate;
import wtf.novoline.module.misc.Notifier;
import wtf.novoline.module.misc.Optimizations;
import wtf.novoline.module.misc.Respawn;
import wtf.novoline.module.misc.StaffAnalyzer;
import wtf.novoline.module.misc.UHCCrafts;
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
import wtf.novoline.Novoline;

public enum Modules {
   HUD(HUD.class),
   SPRINT(Sprint.class),
   CLICKGUI(ClickGUI.class),
   SESSION(SessionInfo.class),
   RADAR(Radar.class),
   SCOREBOARD(Scoreboard.class),
   ANTIBOT(AntiBot.class),
   SPEEDMINE(SpeedMine.class),
   AUTOPOT(AutoPotion.class),
   KILLAURA(KillAura.class),
   CRITICALS(Criticals.class),
   REACH(Reach.class),
   STEP(Step.class),
   WATERWALK(WaterWalk.class),
   NOSLOWDOWN(NoSlowDown.class),
   SPEED(Speed.class),
   VELOCITY(Velocity.class),
   GLOW(Glow.class),
   CHAMS(Chams.class),
   CHESTESP(ChestESP.class),
   NAMETAGS(Nametags.class),
   NOFALL(NoFall.class),
   XRAY(XRay.class),
   CHESTSTEALER(ChestStealer.class),
   SCAFFOLD(Scaffold.class),
   AUTOARMOR(AutoArmor.class),
   INVMANAGER(InventoryManager.class),
   AUTOHYPIXEL(AutoHypixel.class),
   GUIMOVE(GuiMove.class),
   PHASE(Phase.class),
   AUTOTOOL(AutoTool.class),
   ANIMATIONS(Animations.class),
   GLINTCOLORIZE(GlintColorize.class),
   MIDDLECLICK(MiddleClick.class),
   DMGPARTICLES(DamageParticles.class),
   TRACERS(Tracers.class),
   RESPAWN(Respawn.class),
   BLINK(Blink.class),
   NOEFFECTS(NoEffects.class),
   BRIGHTNESS(Brightness.class),
   ITEMPHYSIC(ItemPhysic.class),
   ITEMESP(ItemESP.class),
   AUTOCLICKER(AutoClicker.class),
   AIMASSIST(AimAssist.class),
   FASTPLACE(FastPlace.class),
   PLAYERSFINDER(Notifier.class),
   ATMOSPHERE(Atmosphere.class),
   PLAYERESP(PlayerESP.class),
   HITBOX(HitBox.class),
   WAYPOINTS(Waypoints.class),
   ANTIOBBYTRAP(AntiObbyTrap.class),
   FREECAM(Freecam.class),
   TABGUI(TabGUI.class),
   LIGHTNINGTRECKER(LightningTracker.class),
   CAMERA(Camera.class),
   FASTSNEAK(FastSneak.class),
   ARROWS(Arrows.class),
   BEDBREAKER(BedBreaker.class),
   FLY(Fly.class),
   ANTIVOID(AntiVoid.class),
   LONGJUMP(LongJump.class),
   ANTIALTS(AntiAtlas.class),
   BLOCKSOVERLAY(BlockOutline.class),
   GAMESPEED(GameSpeed.class),
   NOROTATE(NoRotate.class),
   NOTITLE(CustomTitle.class),
   CLICKTELEPORT(ClickTeleport.class),
   JUMPCIRCLE(JumpCircle.class),
   CUSTOMHITGLINT(CustomHitGlint.class),
   STAFFANALYZER(StaffAnalyzer.class),
   TRAIN(Trail.class),
   DISABLER(Disabler.class),
   AUTOHEAD(AutoHead.class),
   WINGS(Wings.class),
   MOBENDS(MoreBends.class),
   OPTIMIZATIONS(Optimizations.class),
   PROJECTILES(Projectiles.class),
   SIMSESP(SimsESP.class),
   BREADCRUMBS(Breadcrumbs.class),
   HCLIP(HClip.class),
   CHATFUTURES(ChatFeatures.class),
   TARGETSTRAFE(TargetStrafe.class),
   TARGETHUD(TargetHUD.class),
   NOJUMPDELAY(NoJumpDelay.class),
   SAFEWALK(SafeWalk.class),
   AUTOGAPPLE(AutoGapple.class),
   HYPIXELSTATS(HypixelStats.class),
   CROSSHAIR(Crosshair.class),
   UHCCRAFTS(UHCCrafts.class),
   FIREBALL(Fireball.class);

   private static String[] textArray;
   private final Module module;

   static {
      handleTextArray(null);
   }

   private Modules(Class<? extends Module> clazz) {
      this.module = Novoline.getInstance().getModuleManager().getModule(clazz);
   }

   public static void handleTextArray(String[] stringArray) {
      textArray = stringArray;
   }

   @NotNull
   public <ModuleT extends Module> ModuleT getModule() {
      return (ModuleT)this.module;
   }
}
