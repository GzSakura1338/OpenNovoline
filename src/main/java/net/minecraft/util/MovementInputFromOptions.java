package net.minecraft.util;

import wtf.novoline.event.MoveInputEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.event.EventBus;
import net.minecraft.client.settings.GameSettings;
import wtf.novoline.module.misc.UHCCrafts;
import wtf.novoline.module.player.ChestStealer;

public class MovementInputFromOptions extends MovementInput {
   private final GameSettings gameSettings;

   public MovementInputFromOptions(GameSettings gameSettings) {
      this.gameSettings = gameSettings;
   }

   @Override
   public void updatePlayerMoveState() {
      MoveInputEvent moveInputEvent = new MoveInputEvent();
      EventBus.post(moveInputEvent);
      if (moveInputEvent.isCancelled()) {
         this.setAmount2(0.0F);
         this.setAmount(0.0F);
         this.setState(false);
         this.setState2(false);
      } else {
         this.setAmount(0.0F);
         this.setAmount2(0.0F);
         if (this.gameSettings.keyBindForward.isKeyDown()) {
            this.setAmount2(this.getAmount() + 1.0F);
         }

         if (this.gameSettings.keyBindBack.isKeyDown()) {
            this.setAmount2(this.getAmount() - 1.0F);
         }

         if (this.gameSettings.keyBindLeft.isKeyDown()) {
            this.setAmount(this.getAmount2() + 1.0F);
         }

         if (this.gameSettings.keyBindRight.isKeyDown()) {
            this.setAmount(this.getAmount2() - 1.0F);
         }

         this.setState2(this.gameSettings.keyBindJump.isKeyDown());
         this.setState(this.gameSettings.keyBindSneak.isKeyDown());
         if (this.isEnabled2()) {
            this.setAmount(this.getAmount2() * 0.3F);
            this.setAmount2(this.getAmount() * 0.3F);
         }

         ChestStealer chestStealer = Modules.CHESTSTEALER.getModule();
         UHCCrafts module = Modules.UHCCRAFTS.getModule();
         if (chestStealer.shouldStopMoving() || module.isEnabled3()) {
            this.setAmount(0.0F);
            this.setAmount2(0.0F);
         }
      }
   }
}
