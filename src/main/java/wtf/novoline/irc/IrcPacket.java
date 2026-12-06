package wtf.novoline.irc;

import com.google.gson.JsonObject;

public abstract class IrcPacket {
   public final JsonObject jsonObject = new JsonObject();
   public int intValue;

   public abstract void handle();

   public abstract JsonObject write();

   public abstract IrcPacket read(JsonObject jsonObject);
}
