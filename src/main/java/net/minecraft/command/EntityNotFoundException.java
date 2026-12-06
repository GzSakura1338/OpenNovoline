package net.minecraft.command;

public class EntityNotFoundException extends CommandException {
   public EntityNotFoundException(String arg0, Object... errorObjects) {
      super(arg0, errorObjects);
   }

   public EntityNotFoundException() {
      this("commands.generic.entity.notFound");
   }
}
