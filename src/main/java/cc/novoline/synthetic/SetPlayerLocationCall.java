package cc.novoline.synthetic;

import java.util.Set;
import net.minecraft.network.NetHandlerPlayServer;

public class SetPlayerLocationCall {
   public static void handleNetHandlerPlayServer(NetHandlerPlayServer netHandlerPlayServer, double d, double d2, double d3, float f, float f2, Set set) {
      netHandlerPlayServer.setPlayerLocation(d, d2, d3, f, f2, set);
   }
}
