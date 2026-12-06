package net.minecraft.client.resources.data;

public class AnimationFrame {
   private final int frameTime;
   private final int frameIndex;

   public AnimationFrame(int frameIndex, int frameTime) {
      this.frameIndex = frameIndex;
      this.frameTime = frameTime;
   }

   public int getFrameIndex() {
      return this.frameIndex;
   }

   public AnimationFrame(int frameIndex) {
      this(frameIndex, -1);
   }

   public boolean hasNoTime() {
      return this.frameTime == -1;
   }

   public int getFrameTime() {
      return this.frameTime;
   }
}
