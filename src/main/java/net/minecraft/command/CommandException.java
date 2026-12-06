package net.minecraft.command;

public class CommandException extends Exception {
   private final Object[] errorObjects;

   public Object[] getErrorObjects() {
      return this.errorObjects;
   }

   public CommandException(String arg0, Object... errorObjects) {
      super(arg0);
      this.errorObjects = errorObjects;
   }

   public CommandException(String arg0, Throwable arg1, Object... errorObjects) {
      super(arg0, arg1);
      this.errorObjects = errorObjects;
   }
}
