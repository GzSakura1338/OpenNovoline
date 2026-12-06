package net.minecraft.command;

public interface IAdminCommand {
   void notifyOperators(ICommandSender iCommandSender, ICommand iCommand, int n, String string, Object... objectArray);
}
