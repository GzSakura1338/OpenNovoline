package net.skidunion;

public class RuntimeExceptionSub2 extends RuntimeException {
   public RuntimeExceptionSub2(String arg0) {
      super(arg0);
      this.setStackTrace(new StackTraceElement[0]);
   }

   public RuntimeExceptionSub2(Throwable arg0) {
      super(arg0);
      this.setStackTrace(new StackTraceElement[0]);
   }
}
