package net.minecraft.client.renderer;

public class GlStencilState {
   public int intValue;
   public int intValue2;
   public int intValue3;
   public GlStencilFunc glStencilFunc = new GlStencilFunc();
   public int intValue4;

   public GlStencilState() {
      this.intValue = -1;
      this.intValue3 = 7680;
      this.intValue4 = 7680;
      this.intValue2 = 7680;
   }
}
