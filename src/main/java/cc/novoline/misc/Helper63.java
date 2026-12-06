package cc.novoline.misc;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.BlockPos;

public class Helper63 {
   private double doubleValue;
   private float floatValue;
   private float floatValue2;
   private double doubleValue2;
   private double doubleValue3;

   public double getAmount() {
      return this.doubleValue;
   }

   public Block getBlock() {
      return Minecraft.getMinecraft().theWorld.getBlockState(this.getBlockPos()).getBlock();
   }

   public Helper63 computeHelper633(double d) {
      this.doubleValue3 = d;
      return this;
   }

   public static Helper63 createHelper63(BlockPos blockPos) {
      return new Helper63(blockPos.getX(), blockPos.getY(), blockPos.getZ());
   }

   public float getAmount3() {
      return this.floatValue;
   }

   public Helper63(int doubleValue3, int doubleValue, int doubleValue2) {
      this.doubleValue3 = doubleValue3;
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
      this.floatValue2 = 0.0F;
      this.floatValue = 0.0F;
   }

   public Helper63 computeHelper632(double d) {
      this.doubleValue = d;
      return this;
   }

   public Helper63 computeHelper632(double d, double d2, double d3) {
      this.doubleValue3 += d;
      this.doubleValue += d2;
      this.doubleValue2 += d3;
      return this;
   }

   public Helper63(double doubleValue3, double doubleValue, double doubleValue2) {
      this.doubleValue3 = doubleValue3;
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
      this.floatValue2 = 0.0F;
      this.floatValue = 0.0F;
   }

   public Helper63 computeHelper63(float f) {
      this.floatValue = f;
      return this;
   }

   public Helper63 computeHelper632(float f) {
      this.floatValue2 = f;
      return this;
   }

   public Helper63(EntityLivingBase entityLivingBase) {
      this.doubleValue3 = entityLivingBase.posX;
      this.doubleValue = entityLivingBase.posY;
      this.doubleValue2 = entityLivingBase.posZ;
      this.floatValue2 = 0.0F;
      this.floatValue = 0.0F;
   }

   public float getAmount5() {
      return this.floatValue2;
   }

   public Helper63(double doubleValue3, double doubleValue, double doubleValue2, float floatValue2, float floatValue) {
      this.doubleValue3 = doubleValue3;
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
      this.floatValue2 = floatValue2;
      this.floatValue = floatValue;
   }

   public Helper63(BlockPos blockPos) {
      this.doubleValue3 = blockPos.getX();
      this.doubleValue = blockPos.getY();
      this.doubleValue2 = blockPos.getZ();
      this.floatValue2 = 0.0F;
      this.floatValue = 0.0F;
   }

   public Helper63 computeHelper63(double d) {
      this.doubleValue2 = d;
      return this;
   }

   public double calculateAmount(Helper63 helper63) {
      double d = helper63.doubleValue - this.doubleValue;
      return Math.sqrt(d * d);
   }

   public double getAmount4() {
      return this.doubleValue2;
   }

   public double calculateAmount2(Helper63 helper63) {
      double d = helper63.doubleValue3 - this.doubleValue3;
      double d2 = helper63.doubleValue2 - this.doubleValue2;
      double d3 = helper63.doubleValue - this.doubleValue;
      return Math.sqrt(d * d + d3 * d3 + d2 * d2);
   }

   public Helper63 computeHelper63(int n, int n2, int n3) {
      this.doubleValue3 -= n;
      this.doubleValue -= n2;
      this.doubleValue2 -= n3;
      return this;
   }

   public Helper63 computeHelper632(int n, int n2, int n3) {
      this.doubleValue3 += n;
      this.doubleValue += n2;
      this.doubleValue2 += n3;
      return this;
   }

   public double getAmount2() {
      return this.doubleValue3;
   }

   public BlockPos getBlockPos() {
      return new BlockPos(this.getAmount2(), this.getAmount(), this.getAmount4());
   }

   public Helper63 computeHelper63(double d, double d2, double d3) {
      this.doubleValue3 -= d;
      this.doubleValue -= d2;
      this.doubleValue2 -= d3;
      return this;
   }
}
