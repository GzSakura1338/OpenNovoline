package net.minecraft.util;

public class Vec4b {
   private byte rotation;
   private byte x;
   private byte iconBit;
   private byte y;

   public Vec4b(byte iconBit, byte x, byte y, byte rotation) {
      this.iconBit = iconBit;
      this.x = x;
      this.y = y;
      this.rotation = rotation;
   }

   public Vec4b(Vec4b vec4b) {
      this.iconBit = vec4b.iconBit;
      this.x = vec4b.x;
      this.y = vec4b.y;
      this.rotation = vec4b.rotation;
   }

   public byte getRotation() {
      return this.rotation;
   }

   public byte getY() {
      return this.y;
   }

   public int hashCode() {
      int n = this.iconBit;
      n = 31 * n + this.x;
      n = 31 * n + this.y;
      return 31 * n + this.rotation;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof Vec4b)) {
         return false;
      } else {
         Vec4b vec4b = (Vec4b)object;
         return this.iconBit == vec4b.iconBit && this.rotation == vec4b.rotation && this.x == vec4b.x && this.y == vec4b.y;
      }
   }

   public byte getX() {
      return this.x;
   }

   public byte getIconBit() {
      return this.iconBit;
   }
}
