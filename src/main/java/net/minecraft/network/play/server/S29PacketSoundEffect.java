package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;
import org.apache.commons.lang3.Validate;

public class S29PacketSoundEffect implements Packet<INetHandlerPlayClient> {
   private int posX;
   private int posY = Integer.MAX_VALUE;
   private String soundName;
   private float soundVolume;
   private int posZ;
   private int soundPitch;

   public double getX() {
      return this.posX / 8.0F;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.soundName);
      packetBuffer.writeInt(this.posX);
      packetBuffer.writeInt(this.posY);
      packetBuffer.writeInt(this.posZ);
      packetBuffer.writeFloat(this.soundVolume);
      packetBuffer.writeByte(this.soundPitch);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.soundName = packetBuffer.readStringFromBuffer(256);
      this.posX = packetBuffer.readInt();
      this.posY = packetBuffer.readInt();
      this.posZ = packetBuffer.readInt();
      this.soundVolume = packetBuffer.readFloat();
      this.soundPitch = packetBuffer.readUnsignedByte();
   }

   public float getVolume() {
      return this.soundVolume;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleSoundEffect(this);
   }

   public String getSoundName() {
      return this.soundName;
   }

   public double getZ() {
      return this.posZ / 8.0F;
   }

   public double getY() {
      return this.posY / 8.0F;
   }

   public float getPitch() {
      return this.soundPitch / 63.0F;
   }

   public S29PacketSoundEffect() {
   }

   public S29PacketSoundEffect(String string, double d, double d2, double d3, float soundVolume, float f) {
      Validate.notNull(string, "name");
      this.soundName = string;
      this.posX = (int)(d * 8.0);
      this.posY = (int)(d2 * 8.0);
      this.posZ = (int)(d3 * 8.0);
      this.soundVolume = soundVolume;
      this.soundPitch = (int)(f * 63.0F);
      f = MathHelper.clamp_float(f, 0.0F, 255.0F);
   }
}
