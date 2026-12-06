package wtf.novoline.utils;

import java.util.Objects;

public final class Point {
   private int posY;
   private int posZ;
   private int posX;

   public Point(int posX, int posY, int posZ) {
      this.posX = posX;
      this.posY = posY;
      this.posZ = posZ;
   }

   public String toString() {
      return "Point{posX=" + this.posX + ", posY=" + this.posY + ", posZ=" + this.posZ + '}';
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.posX, this.posY, this.posZ});
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof Point)) {
         return false;
      } else {
         Point point = (Point)object;
         return this.posX == point.posX && this.posY == point.posY && this.posZ == point.posZ;
      }
   }

   public int getPosY() {
      return this.posY;
   }

   public void setPosY(int n) {
      this.posY = n;
   }

   public void setPosX(int n) {
      this.posX = n;
   }

   public int getPosX() {
      return this.posX;
   }

   public int getPosZ() {
      return this.posZ;
   }

   public void setPosZ(int n) {
      this.posZ = n;
   }
}
