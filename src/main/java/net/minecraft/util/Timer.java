package net.minecraft.util;

import org.lwjgl.Sys;

public class Timer {
   private long counter;
   private long lastSyncHRClock;
   private double lastHRTime;
   public int elapsedTicks;
   public float elapsedPartialTicks;
   private long lastSyncSysClock;
   public float renderPartialTicks;
   public float ticksPerSecond;
   private double timeSyncAdjustment;
   public float timerSpeed = 1.0F;

   public void updateTimer() {
      long l = Sys.getTime() * 1000L / Sys.getTimerResolution();
      long l2 = l - this.lastSyncSysClock;
      long l3 = System.nanoTime() / 1000000L;
      double d = l3 / 1000.0;
      if (l2 <= 1000L && l2 >= 0L) {
         this.counter += l2;
         if (this.counter > 1000L) {
            long l4 = l3 - this.lastSyncHRClock;
            double d2 = (double)this.counter / l4;
            this.timeSyncAdjustment = this.timeSyncAdjustment + (d2 - this.timeSyncAdjustment) * 0.2F;
            this.lastSyncHRClock = l3;
            this.counter = 0L;
         }

         if (this.counter < 0L) {
            this.lastSyncHRClock = l3;
         }
      } else {
         this.lastHRTime = d;
      }

      this.lastSyncSysClock = l;
      double d3 = (d - this.lastHRTime) * this.timeSyncAdjustment;
      this.lastHRTime = d;
      d3 = MathHelper.clamp_double(d3, 0.0, 1.0);
      this.elapsedPartialTicks = (float)(this.elapsedPartialTicks + d3 * this.timerSpeed * this.ticksPerSecond);
      this.elapsedTicks = (int)this.elapsedPartialTicks;
      this.elapsedPartialTicks = this.elapsedPartialTicks - this.elapsedTicks;
      if (this.elapsedTicks > 10) {
         this.elapsedTicks = 10;
      }

      this.renderPartialTicks = this.elapsedPartialTicks;
   }

   public void setAmount(float f) {
      long l = Sys.getTime() * 1000L / Sys.getTimerResolution();
      long l2 = l - this.lastSyncSysClock;
      long l3 = System.nanoTime() / 1000000L;
      double d = l3 / 1000.0;
      if (l2 <= 1000L && l2 >= 0L) {
         this.counter += l2;
         if (this.counter > 1000L) {
            long l4 = l3 - this.lastSyncHRClock;
            double d2 = (double)this.counter / l4;
            this.timeSyncAdjustment = this.timeSyncAdjustment + (d2 - this.timeSyncAdjustment) * 0.2F;
            this.lastSyncHRClock = l3;
            this.counter = 0L;
         }

         if (this.counter < 0L) {
            this.lastSyncHRClock = l3;
         }
      } else {
         this.lastHRTime = d;
      }

      this.lastSyncSysClock = l;
      double d3 = (d - this.lastHRTime) * this.timeSyncAdjustment;
      this.lastHRTime = d;
      d3 = MathHelper.clamp_double(d3, 0.0, 1.0);
      this.elapsedPartialTicks = (float)(this.elapsedPartialTicks + d3 * f * this.ticksPerSecond);
      this.elapsedTicks = (int)this.elapsedPartialTicks;
      this.elapsedPartialTicks = this.elapsedPartialTicks - this.elapsedTicks;
      if (this.elapsedTicks > 10) {
         this.elapsedTicks = 10;
      }

      this.renderPartialTicks = this.elapsedPartialTicks;
   }

   public Timer(float ticksPerSecond) {
      this.timeSyncAdjustment = 1.0;
      this.ticksPerSecond = ticksPerSecond;
      this.lastSyncSysClock = Sys.getTime() * 1000L / Sys.getTimerResolution();
      this.lastSyncHRClock = System.nanoTime() / 1000000L;
   }
}
