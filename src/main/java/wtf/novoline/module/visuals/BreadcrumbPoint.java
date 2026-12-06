package wtf.novoline.module.visuals;

public class BreadcrumbPoint {
   private double doubleValue;
   private double doubleValue2;
   private int intValue;
   private double doubleValue3;

   public BreadcrumbPoint(double doubleValue, double doubleValue2, double doubleValue3) {
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
      this.doubleValue3 = doubleValue3;
   }

   public double getAmount() {
      return this.doubleValue3;
   }

   public void setNumber(int n) {
      this.intValue = n;
   }

   public double getAmount3() {
      return this.doubleValue2;
   }

   public double getAmount2() {
      return this.doubleValue;
   }

   public int getNumber() {
      return this.intValue;
   }
}
