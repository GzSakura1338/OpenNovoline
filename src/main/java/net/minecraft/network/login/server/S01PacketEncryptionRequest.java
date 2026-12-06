package net.minecraft.network.login.server;

import java.io.IOException;
import java.security.PublicKey;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginClient;
import net.minecraft.util.CryptManager;

public class S01PacketEncryptionRequest implements Packet<INetHandlerLoginClient> {
   private byte[] verifyToken;
   private PublicKey publicKey;
   private String hashedServerId;

   public S01PacketEncryptionRequest() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.hashedServerId);
      packetBuffer.writeByteArray(this.publicKey.getEncoded());
      packetBuffer.writeByteArray(this.verifyToken);
   }

   public PublicKey getPublicKey() {
      return this.publicKey;
   }

   public void processPacket(INetHandlerLoginClient iNetHandlerLoginClient) {
      iNetHandlerLoginClient.handleEncryptionRequest(this);
   }

   public String getServerId() {
      return this.hashedServerId;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.hashedServerId = packetBuffer.readStringFromBuffer(20);
      this.publicKey = CryptManager.decodePublicKey(packetBuffer.readByteArray());
      this.verifyToken = packetBuffer.readByteArray();
   }

   public byte[] getVerifyToken() {
      return this.verifyToken;
   }

   public S01PacketEncryptionRequest(String hashedServerId, PublicKey publicKey, byte[] verifyToken) {
      this.hashedServerId = hashedServerId;
      this.publicKey = publicKey;
      this.verifyToken = verifyToken;
   }
}
