package wtf.novoline.irc;

import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class IrcPacketRegistry {
   private final Map<Integer, Class<? extends IrcPacket>> packets = new HashMap();

   public int getId(IrcPacket ircPacket) {
      for (Entry entry : this.packets.entrySet()) {
         if (ircPacket.getClass() == entry.getValue()) {
            return (Integer)entry.getKey();
         }
      }

      throw new UnsupportedOperationException("Unsupported/Unknown packet");
   }

   public IrcPacketRegistry() {
      this.packets.put(0, IrcTokenPacket.class);
      this.packets.put(1, IrcRefreshTokenPacket.class);
      this.packets.put(2, IrcSendMessagePacket.class);
      this.packets.put(3, IrcMessagePacket.class);
      this.packets.put(4, IrcUsernamePacket.class);
      this.packets.put(5, IrcCapeListPacket.class);
   }

   public IrcPacket decode(JsonObject jsonObject) throws IllegalAccessException, InstantiationException {
      int asInt = jsonObject.get("id").getAsInt();
      Class clazz = this.getPacketClass(asInt);
      if (clazz == null) {
         throw new UnsupportedOperationException("Couldn't find a packet by id " + asInt);
      } else {
         IrcPacket ircPacket = (IrcPacket)clazz.newInstance();
         return ircPacket.read(jsonObject.get("data").getAsJsonObject());
      }
   }

   public String encode(IrcPacket ircPacket) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("id", this.getId(ircPacket));
      jsonObject.add("data", ircPacket.write());
      return jsonObject.toString();
   }

   public Class<? extends IrcPacket> getPacketClass(int n) {
      if (!this.packets.containsKey(n)) {
         throw new UnsupportedOperationException("Unknown packet");
      } else {
         return (Class<? extends IrcPacket>)this.packets.get(n);
      }
   }
}
