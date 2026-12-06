package wtf.novoline.module.player;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.EventState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFurnace;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;

public final class AntiObbyTrap extends Module {
   private boolean flag;
   private float floatValue;

   public AntiObbyTrap(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
   }

   public boolean isEnabled2() {
      return this.flag;
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      ChestStealer.createText();
      if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
         if (this.minecraft.theWorld.getBlockState(new BlockPos(motionUpdateEvent.getX(), motionUpdateEvent.getY() + 1.0, motionUpdateEvent.getZ())).getBlock() != Blocks.obsidian
            && this.minecraft.theWorld.getBlockState(new BlockPos(motionUpdateEvent.getX(), motionUpdateEvent.getY() + 1.0, motionUpdateEvent.getZ())).getBlock()
               != Blocks.cobblestone
            && !(
               this.minecraft.theWorld.getBlockState(new BlockPos(motionUpdateEvent.getX(), motionUpdateEvent.getY() + 2.0, motionUpdateEvent.getZ())).getBlock() instanceof BlockFurnace
            )) {
            this.floatValue = 0.0F;
            this.flag = false;
         } else {
            motionUpdateEvent.setPitch(90.0F);
            Block block = this.minecraft.theWorld.getBlockState(new BlockPos(motionUpdateEvent.getX(), motionUpdateEvent.getY() - 1.0, motionUpdateEvent.getZ())).getBlock();
            BlockPos blockPos = new BlockPos(motionUpdateEvent.getX(), motionUpdateEvent.getY() - 1.0, motionUpdateEvent.getZ());
            if (this.floatValue == 0.0F) {
               this.flag = true;
               this.sendPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.START_DESTROY_BLOCK, blockPos, EnumFacing.UP));
            }

            this.minecraft.thePlayer.selectBestToolFor(blockPos);
            this.sendPacket(new C0APacketAnimation());
            this.floatValue = this.floatValue + block.getPlayerRelativeBlockHardness(this.minecraft.thePlayer, this.minecraft.theWorld, blockPos);
            this.minecraft.theWorld.sendBlockBreakProgress(this.minecraft.thePlayer.getEntityId(), blockPos, (int)(this.floatValue * 10.0F) - 1);
            if (this.floatValue >= 1.0F) {
               this.sendPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK, blockPos, EnumFacing.UP));
               this.minecraft.playerController.handleBlockPos(blockPos, EnumFacing.UP);
               this.floatValue = 0.0F;
               this.flag = false;
            }
         }
      }
   }
}
