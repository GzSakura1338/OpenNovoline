package net.minecraft.command;

public class PlayerNotFoundException extends CommandException {
   public PlayerNotFoundException(String arg0, Object... errorObjects) {
      super(arg0, errorObjects);
   }

   public PlayerNotFoundException() {
      this("commands.generic.player.notFound");
   }
}
