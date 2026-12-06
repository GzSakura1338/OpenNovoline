package net.minecraft.client.multiplayer;

import cc.novoline.misc.Helper70;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class ServerData {
   public static List<Helper70> list = new ArrayList();
   public String populationInfo;
   private ServerData.ServerResourceMode resourceMode;
   public String serverIP;
   public String serverName;
   private String serverIcon;
   public boolean pinged;
   public String serverMOTD;
   private boolean lanServer;
   public int version = 47;
   public String gameVersion = "1.8.8";
   public long pingToServer;
   public String playerList;

   public String getBase64EncodedIconData() {
      return this.serverIcon;
   }

   public void setResourceMode(ServerData.ServerResourceMode serverResourceMode) {
      this.resourceMode = serverResourceMode;
   }

   public void setBase64EncodedIconData(String string) {
      this.serverIcon = string;
   }

   public ServerData.ServerResourceMode getResourceMode() {
      return this.resourceMode;
   }

   public void copyFrom(ServerData serverData) {
      this.serverIP = serverData.serverIP;
      this.serverName = serverData.serverName;
      this.setResourceMode(serverData.getResourceMode());
      this.serverIcon = serverData.serverIcon;
      this.lanServer = serverData.lanServer;
   }

   public NBTTagCompound getNBTCompound() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      nbtTagCompound.setString("name", this.serverName);
      nbtTagCompound.setString("ip", this.serverIP);
      if (this.serverIcon != null) {
         nbtTagCompound.setString("icon", this.serverIcon);
      }

      if (this.resourceMode == ServerData.ServerResourceMode.ENABLED) {
         nbtTagCompound.setBoolean("acceptTextures", true);
      } else if (this.resourceMode == ServerData.ServerResourceMode.DISABLED) {
         nbtTagCompound.setBoolean("acceptTextures", false);
      }

      return nbtTagCompound;
   }

   public static ServerData getServerDataFromNBTCompound(NBTTagCompound nbtTagCompound) {
      ServerData serverData = new ServerData(nbtTagCompound.getString("name"), nbtTagCompound.getString("ip"), false);
      if (nbtTagCompound.hasKey("icon", 8)) {
         serverData.setBase64EncodedIconData(nbtTagCompound.getString("icon"));
      }

      if (nbtTagCompound.hasKey("acceptTextures", 1)) {
         if (nbtTagCompound.getBoolean("acceptTextures")) {
            serverData.setResourceMode(ServerData.ServerResourceMode.ENABLED);
         } else {
            serverData.setResourceMode(ServerData.ServerResourceMode.DISABLED);
         }
      } else {
         serverData.setResourceMode(ServerData.ServerResourceMode.PROMPT);
      }

      return serverData;
   }

   public Helper70 getHelper70() {
      for (Helper70 helper70 : list) {
         if (Helper70.createText(helper70).equals(this.serverIP)) {
            return helper70;
         }
      }

      return new Helper70(this.serverIP, this.pingToServer);
   }

   public boolean isOnLAN() {
      return this.lanServer;
   }

   public ServerData(String serverName, String serverIP, boolean lanServer) {
      this.resourceMode = ServerData.ServerResourceMode.PROMPT;
      this.serverName = serverName;
      this.serverIP = serverIP;
      this.lanServer = lanServer;
   }

   public static enum ServerResourceMode {
      ENABLED("enabled"),
      DISABLED("disabled"),
      PROMPT("prompt");

      private final IChatComponent motd;

      public IChatComponent getMotd() {
         return this.motd;
      }

      private ServerResourceMode(String string) {
         this.motd = new ChatComponentTranslation("addServer.resourcePack." + string);
      }
   }
}
