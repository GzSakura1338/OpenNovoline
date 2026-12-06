package net.minecraft.client.network;

import com.google.common.util.concurrent.FutureCallback;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;

public class ResourcePackLoadedCallback implements FutureCallback<Object> {
   public final NetHandlerPlayClient netHandlerPlayClient;
   public final String text;

   @Override
   public void onSuccess(Object object) {
      NetHandlerPlayClient.netManagerOf(this.netHandlerPlayClient)
         .sendPacket(new C19PacketResourcePackStatus(this.text, C19PacketResourcePackStatus.Action.SUCCESSFULLY_LOADED));
   }

   public ResourcePackLoadedCallback(NetHandlerPlayClient netHandlerPlayClient, String text) {
      this.netHandlerPlayClient = netHandlerPlayClient;
      this.text = text;
   }

   @Override
   public void onFailure(Throwable throwable) {
      NetHandlerPlayClient.netManagerOf(this.netHandlerPlayClient)
         .sendPacket(new C19PacketResourcePackStatus(this.text, C19PacketResourcePackStatus.Action.FAILED_DOWNLOAD));
   }
}
