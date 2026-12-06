package net.minecraft.network.play.server;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;

public class S37PacketStatistics implements Packet<INetHandlerPlayClient> {
   private Map<StatBase, Integer> statsMap;

   public S37PacketStatistics(Map<StatBase, Integer> statsMap) {
      this.statsMap = statsMap;
   }

   public S37PacketStatistics() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.statsMap.size());

      for (Entry entry : this.statsMap.entrySet()) {
         packetBuffer.writeString(((StatBase)entry.getKey()).statId);
         packetBuffer.computePacketBuffer((Integer)entry.getValue());
      }
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleStatistics(this);
   }

   public Map<StatBase, Integer> getStats() {
      return this.statsMap;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      int n = packetBuffer.readVarIntFromBuffer();
      this.statsMap = Maps.<StatBase, Integer>newHashMap();

      for (int i = 0; i < n; i++) {
         StatBase statBase = StatList.getOneShotStat(packetBuffer.readStringFromBuffer(32767));
         int n2 = packetBuffer.readVarIntFromBuffer();
         if (statBase != null) {
            this.statsMap.put(statBase, n2);
         }
      }
   }
}
