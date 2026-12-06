package net.minecraft.client.resources.data;

import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AnimationMetadataSection implements IMetadataSection {
   private final List<AnimationFrame> animationFrames;
   private final int frameWidth;
   private final int frameTime;
   private final int frameHeight;
   private final boolean interpolate;

   public int getFrameHeight() {
      return this.frameHeight;
   }

   public AnimationMetadataSection(List<AnimationFrame> animationFrames, int frameWidth, int frameHeight, int frameTime, boolean interpolate) {
      this.animationFrames = animationFrames;
      this.frameWidth = frameWidth;
      this.frameHeight = frameHeight;
      this.frameTime = frameTime;
      this.interpolate = interpolate;
   }

   public boolean isInterpolate() {
      return this.interpolate;
   }

   public int getFrameTime() {
      return this.frameTime;
   }

   public int getFrameIndex(int n) {
      return ((AnimationFrame)this.animationFrames.get(n)).getFrameIndex();
   }

   public Set<Integer> getFrameIndexSet() {
      HashSet hashSet = Sets.newHashSet();

      for (AnimationFrame animationFrame : this.animationFrames) {
         hashSet.add(animationFrame.getFrameIndex());
      }

      return hashSet;
   }

   public int getFrameCount() {
      return this.animationFrames.size();
   }

   public int getFrameTimeSingle(int n) {
      AnimationFrame animationFrame = this.getAnimationFrame(n);
      return animationFrame.hasNoTime() ? this.frameTime : animationFrame.getFrameTime();
   }

   public boolean frameHasTime(int n) {
      return !((AnimationFrame)this.animationFrames.get(n)).hasNoTime();
   }

   private AnimationFrame getAnimationFrame(int n) {
      return (AnimationFrame)this.animationFrames.get(n);
   }

   public int getFrameWidth() {
      return this.frameWidth;
   }
}
