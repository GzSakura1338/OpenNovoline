package net.minecraft.client.renderer.culling;

import net.minecraft.util.AxisAlignedBB;

public class Frustum implements ICamera {
   private double xPosition;
   private double zPosition;
   private ClippingHelper clippingHelper;
   private double yPosition;

   @Override
   public void setPosition(double d, double d2, double d3) {
      this.xPosition = d;
      this.yPosition = d2;
      this.zPosition = d3;
   }

   public boolean isBoxInFrustum(double d, double d2, double d3, double d4, double d5, double d6) {
      return this.clippingHelper
         .isBoxInFrustum(
            d - this.xPosition, d2 - this.yPosition, d3 - this.zPosition, d4 - this.xPosition, d5 - this.yPosition, d6 - this.zPosition
         );
   }

   public Frustum(ClippingHelper clippingHelper) {
      this.clippingHelper = clippingHelper;
   }

   @Override
   public boolean isBoundingBoxInFrustum(AxisAlignedBB axisAlignedBB) {
      return this.isBoxInFrustum(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ, axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
   }

   public Frustum() {
      this(ClippingHelperImpl.getInstance());
   }
}
