package wtf.novoline.module.misc;

import wtf.novoline.event.MoveInputEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.event.EventBus;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.MovementInput;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.input.Keyboard;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.player.ChestStealer;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;

public final class GuiMove extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("sneak")
   private final BooleanValue sneak = BooleanValue.createBooleanValue(false);

   @Override
   public void onEnable() {
      this.setSuffix(ServerUtils.isOnHypixel() ? "Hypixel" : "");
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(ServerUtils.isOnHypixel() ? "Hypixel" : "");
   }

   public GuiMove(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(new ModuleSetting("GM_SNEAK", "Sneak", SettingType.CHECKBOX, this, this.sneak));
   }

   public void run() {
      MovementInput movementInput = this.minecraft.thePlayer.getMovementInput();
      MoveInputEvent moveInputEvent = new MoveInputEvent();
      EventBus.post(moveInputEvent);
      int n = 9;
      if (moveInputEvent.isCancelled()) {
         movementInput.setAmount2(0.0F);
         movementInput.setAmount(0.0F);
         movementInput.setState(false);
         movementInput.setState2(false);
      } else {
         movementInput.setAmount(0.0F);
         movementInput.setAmount2(0.0F);
         if (Keyboard.isKeyDown(this.minecraft.gameSettings.keyBindForward.getKeyCode())) {
            movementInput.setAmount2(movementInput.getAmount() + 1.0F);
         }

         if (Keyboard.isKeyDown(this.minecraft.gameSettings.keyBindBack.getKeyCode())) {
            movementInput.setAmount2(movementInput.getAmount() - 1.0F);
         }

         if (Keyboard.isKeyDown(this.minecraft.gameSettings.keyBindLeft.getKeyCode())) {
            movementInput.setAmount(movementInput.getAmount2() + 1.0F);
         }

         if (Keyboard.isKeyDown(this.minecraft.gameSettings.keyBindRight.getKeyCode())) {
            movementInput.setAmount(movementInput.getAmount2() - 1.0F);
         }

         movementInput.setState2(Keyboard.isKeyDown(this.minecraft.gameSettings.keyBindJump.getKeyCode()));
         movementInput.setState(
            this.sneak.getValue()
               ? Keyboard.isKeyDown(this.minecraft.gameSettings.keyBindSneak.getKeyCode())
               : this.minecraft.gameSettings.keyBindSneak.isKeyDown()
         );
         if (movementInput.isEnabled2() && !Modules.FASTSNEAK.<Module>getModule().isEnabled()) {
            movementInput.setAmount(movementInput.getAmount2() * 0.3F);
            movementInput.setAmount2(movementInput.getAmount() * 0.3F);
         }

         ChestStealer chestStealer = Modules.CHESTSTEALER.getModule();
         UHCCrafts module = Modules.UHCCRAFTS.getModule();
         if (chestStealer.shouldStopMoving() || module.isEnabled3()) {
            movementInput.setAmount(0.0F);
            movementInput.setAmount2(0.0F);
         }
      }
   }
}
