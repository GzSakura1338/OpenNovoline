package net.minecraft.command;

public class SyntaxErrorException extends CommandException {
   public SyntaxErrorException(String arg0, Object... errorObjects) {
      super(arg0, errorObjects);
   }

   public SyntaxErrorException() {
      this("commands.generic.snytax");
   }
}
