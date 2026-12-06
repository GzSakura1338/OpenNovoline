package wtf.novoline.command;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.Novoline;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandException;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class VclipCommand extends Command {
   public VclipCommand(@NonNull Novoline novoline, String text3, String string) {
      super(novoline, text3, string);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException {
      if (stringArray.length != 1) {
         this.notifyError("Use .vclip (height)");
      } else {
         EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().thePlayer;
         double d = this.parseDoubleArgument(stringArray[0]);
         entityPlayerSP.setPositionAndUpdate(entityPlayerSP.posX, entityPlayerSP.posY + d, entityPlayerSP.posZ);
      }
   }
}
