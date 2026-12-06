package wtf.novoline.module;

import wtf.novoline.event.BlockCollisionEvent;
import wtf.novoline.event.EventTarget;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.player.ChestStealer;

public final class AntiCactus extends Module {
   public AntiCactus(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
   }

   @EventTarget
   private void onBlockCollision(BlockCollisionEvent blockCollisionEvent) {
      String string = ChestStealer.createText();
      if (blockCollisionEvent.getBlock() == Blocks.cactus) {
         blockCollisionEvent.setBoundingBox(new AxisAlignedBB(blockCollisionEvent.getPos(), blockCollisionEvent.getPos().add(1, 1, 1)));
      }
   }
}
