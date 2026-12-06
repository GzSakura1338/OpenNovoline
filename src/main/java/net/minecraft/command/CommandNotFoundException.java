package net.minecraft.command;

public class CommandNotFoundException extends CommandException {
   public CommandNotFoundException() {
      this("commands.generic.notFound");
   }

   public CommandNotFoundException(String arg0, Object... errorObjects) {
      super(arg0, errorObjects);
   }
}
