package wtf.novoline.command;

import wtf.novoline.Novoline;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandException;
import net.minecraft.entity.player.EntityPlayer;
import org.jetbrains.annotations.NotNull;

public class SpectateCommand extends Command {
   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      if (stringArray.length == 1) {
         if (stringArray[0].equalsIgnoreCase("stop")) {
            Minecraft.getMinecraft().setRenderViewEntity(Minecraft.getMinecraft().thePlayer);
         } else {
            EntityPlayer entityPlayer = null;

            for (EntityPlayer entityPlayer2 : Minecraft.getMinecraft().theWorld.getPlayerEntities()) {
               if (entityPlayer2.getName().equalsIgnoreCase(stringArray[0])) {
                  entityPlayer = entityPlayer2;
               }
            }

            if (entityPlayer != null) {
               Minecraft.getMinecraft().setRenderViewEntity(entityPlayer);
            } else {
               this.printChat("Player not found, did you spell the name right?");
            }
         }
      } else {
         this.printDetail("Spectate", ".spectate <name>");
      }
   }

   public SpectateCommand(@NotNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }
}
