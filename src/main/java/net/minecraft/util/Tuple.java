package net.minecraft.util;

public class Tuple<A, B> {
   private B b;
   private A a;

   public Tuple(A a2, B b2) {
      this.a = (A)a2;
      this.b = (B)b2;
   }

   public B getSecond() {
      return this.b;
   }

   public A getFirst() {
      return this.a;
   }
}
