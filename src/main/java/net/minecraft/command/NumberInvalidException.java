package net.minecraft.command;

public class NumberInvalidException extends CommandException {
   public NumberInvalidException() {
      this("commands.generic.num.invalid");
   }

   public NumberInvalidException(String arg0, Object... errorObjects) {
      super(arg0, errorObjects);
   }
}
