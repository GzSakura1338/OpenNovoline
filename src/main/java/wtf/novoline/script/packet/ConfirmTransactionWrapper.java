package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import wtf.novoline.event.ScriptApi;

public class ConfirmTransactionWrapper implements ScriptPacket {
   private C0FPacketConfirmTransaction c0FPacketConfirmTransaction;

   @ScriptApi
   public void setAccepted() {
      this.c0FPacketConfirmTransaction.setAccepted(true);
   }

   public ConfirmTransactionWrapper(C0FPacketConfirmTransaction c0FPacketConfirmTransaction) {
      this.c0FPacketConfirmTransaction = c0FPacketConfirmTransaction;
   }

   @ScriptApi
   public int getWindowID() {
      return this.c0FPacketConfirmTransaction.getWindowId();
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c0FPacketConfirmTransaction;
   }

   @ScriptApi
   public void setTransactionID(short s) {
      this.c0FPacketConfirmTransaction.setUid(s);
   }

   @ScriptApi
   public void setWindowID(int n) {
      this.c0FPacketConfirmTransaction.setWindowId(n);
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x0F";
   }

   @ScriptApi
   public short getTransactionID() {
      return this.c0FPacketConfirmTransaction.getUid();
   }

   @ScriptApi
   public boolean isAccepted() {
      return this.c0FPacketConfirmTransaction.isAccepted();
   }
}
