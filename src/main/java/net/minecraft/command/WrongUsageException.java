package net.minecraft.command;

public class WrongUsageException extends SyntaxErrorException {
   public WrongUsageException(String arg0, Object... errorObjects) {
      super(arg0, errorObjects);
   }
}
