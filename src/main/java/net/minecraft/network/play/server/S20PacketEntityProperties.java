package net.minecraft.network.play.server;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S20PacketEntityProperties implements Packet<INetHandlerPlayClient> {
   private int entityId;
   private final List<S20PacketEntityProperties.Snapshot> snapshots = Lists.<S20PacketEntityProperties.Snapshot>newArrayList();

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.writeInt(this.snapshots.size());

      for (S20PacketEntityProperties.Snapshot snapshot : this.snapshots) {
         packetBuffer.writeString(snapshot.getName());
         packetBuffer.writeDouble(snapshot.getBaseValue());
         packetBuffer.computePacketBuffer(snapshot.getModifiers().size());

         for (AttributeModifier attributeModifier : snapshot.getModifiers()) {
            packetBuffer.computePacketBuffer(attributeModifier.getID());
            packetBuffer.writeDouble(attributeModifier.getAmount());
            packetBuffer.writeByte(attributeModifier.getOperation());
         }
      }
   }

   public int getEntityId() {
      return this.entityId;
   }

   public List<S20PacketEntityProperties.Snapshot> getSnapshots() {
      return this.snapshots;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityProperties(this);
   }

   public S20PacketEntityProperties() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      int n = packetBuffer.readInt();

      for (int i = 0; i < n; i++) {
         String string = packetBuffer.readStringFromBuffer(64);
         double d = packetBuffer.readDouble();
         ArrayList arrayList = Lists.newArrayList();
         int n2 = packetBuffer.readVarIntFromBuffer();

         for (int j = 0; j < n2; j++) {
            UUID uuid = packetBuffer.readUuid();
            arrayList.add(new AttributeModifier(uuid, "Unknown synced attribute modifier", packetBuffer.readDouble(), packetBuffer.readByte()));
         }

         this.snapshots.add(new S20PacketEntityProperties.Snapshot(string, d, arrayList));
      }
   }

   public S20PacketEntityProperties(int entityId, Collection<IAttributeInstance> collection) {
      this.entityId = entityId;

      for (IAttributeInstance iAttributeInstance : collection) {
         this.snapshots
            .add(new S20PacketEntityProperties.Snapshot(iAttributeInstance.getAttribute().getAttributeUnlocalizedName(), iAttributeInstance.getBaseValue(), iAttributeInstance.getModifiers()));
      }
   }

   public class Snapshot {
      private final String name;
      private final Collection<AttributeModifier> modifiers;
      private final double baseValue;

      public Collection<AttributeModifier> getModifiers() {
         return this.modifiers;
      }

      public double getBaseValue() {
         return this.baseValue;
      }

      public Snapshot(String name, double baseValue, Collection<AttributeModifier> modifiers) {
         this.name = name;
         this.baseValue = baseValue;
         this.modifiers = modifiers;
      }

      public String getName() {
         return this.name;
      }
   }
}
