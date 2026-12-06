package wtf.novoline.command;

import wtf.novoline.Novoline;
import wtf.novoline.event.EventBus;
import java.io.IOException;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;

public class ClaimCommand extends Command {
   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      long l2 = (long)c << 48 | l << 16 >>> 16;
      long l3 = l2 ^ 61015671911396L;
      int n = (int)((l2 ^ 61015671911396L) >>> 48);
      int n2 = (int)((l2 ^ 61015671911396L) << 16 >>> 32);
      int n3 = (int)(l3 << 48 >>> 48);
      EventBus.register(new HypixelRewardClaimer((char)n, this.lazy.get(), n2, n3));
   }

   public ClaimCommand(@NotNull Novoline novoline, String text3) {
      super(novoline, text3);
   }
}
