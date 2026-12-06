package wtf.novoline.irc;

import com.google.gson.JsonParser;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import cc.novoline.misc.ThrowableSub;
import wtf.novoline.Novoline;
import wtf.novoline.utils.RandomStrings;

public class NovolineIrcClient extends WebSocketClient {
   private String iv;
   private String refreshToken;
   private final IrcPacketRegistry packets = new IrcPacketRegistry();
   private Consumer<Void> onConnect;
   private List<CapeUser> capeUsers = new ArrayList();
   private String key;

   @Override
   public void onMessage(String string) {
      try {
         this.packets
            .decode(new JsonParser().parse(new AesCipher(this.key).decryptToString(string, this.iv.getBytes())).getAsJsonObject())
            .handle();
      } catch (InstantiationException | ThrowableSub | IllegalAccessException object) {
         object.printStackTrace();
      }
   }

   @Override
   public void onOpen(ServerHandshake serverHandshake) {
      this.key = RandomStrings.alphanumeric(16);
      this.iv = RandomStrings.alphanumeric(16);
      this.send("HS_EC:" + this.key + ":" + this.iv);
      this.onConnect.accept(null);
   }

   public void sendPacket(IrcPacket ircPacket) {
      AesCipher aesCipher = new AesCipher(this.key);
      String string = this.packets.encode(ircPacket);

      try {
         this.send(aesCipher.encryptToBase64(string, this.iv.getBytes()));
      } catch (ThrowableSub throwableSub) {
         throwableSub.printStackTrace();
      }
   }

   public NovolineIrcClient whenConnected(Consumer<Void> consumer) {
      this.onConnect = consumer;
      return this;
   }

   public List<CapeUser> getCapeUsers() {
      return this.capeUsers;
   }

   @Override
   public void onError(Exception exception) {
      System.out.println("Error in IRC connection: " + exception.getMessage());
   }

   public void setCapeUsers(List<CapeUser> list) {
      this.capeUsers = list;
   }

   public NovolineIrcClient(URI arg0) {
      super(arg0);
   }

   @Override
   public void onClose(int n, String string, boolean flag) {
      Novoline novoline = Novoline.getInstance();
      String string2 = this.refreshToken;
      ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
      scheduledExecutorService.schedule(
         () -> {
            novoline.setIrcClient(
               new NovolineIrcClient(URI.create("ws://novoline.lol:2095"))
                  .whenConnected(voidValue -> novoline.getIrcClient().sendPacket(new IrcTokenPacket("RT:" + string2)))
            );
            novoline.getIrcClient().connect();
         },
         5L,
         TimeUnit.SECONDS
      );
   }

   public void setRefreshToken(String string) {
      this.refreshToken = string;
   }
}
