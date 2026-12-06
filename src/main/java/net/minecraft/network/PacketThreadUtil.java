package net.minecraft.network;

import net.minecraft.util.IThreadListener;

public class PacketThreadUtil {
   public static <T extends INetHandler> void handlePacket(Packet<T> packet, T t, IThreadListener iThreadListener) throws ThreadQuickExitException {
      if (!iThreadListener.isCallingFromMinecraftThread()) {
         iThreadListener.addScheduledTask(() -> packet.processPacket(t));
         throw ThreadQuickExitException.INSTANCE;
      }
   }
}
