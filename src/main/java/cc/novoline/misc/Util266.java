package cc.novoline.misc;

import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;

public class Util266 {
   public static void handleICommand(ICommand iCommand, int n, ICommandSender iCommandSender, int n2, String[] stringArray, short s) throws net.minecraft.command.CommandException {
      long l = ((long)n << 32 | (long)n2 << 48 >>> 32 | (long)s << 48 >>> 48) ^ 132200467493431L;
      long l2 = (l ^ 32581688756182L) >>> 32;
      int n3 = (int)((l ^ 32581688756182L) << 32 >>> 32);
      iCommand.processCommand(iCommandSender, l2, n3, stringArray);
   }
}
