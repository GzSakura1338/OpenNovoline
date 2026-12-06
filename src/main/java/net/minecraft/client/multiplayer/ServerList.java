package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import java.io.File;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerList {
   private static final Logger logger = LogManager.getLogger();
   private final List<ServerData> servers = Lists.<ServerData>newArrayList();
   private final Minecraft mc;

   public ServerData getServerData(int n) {
      return (ServerData)this.servers.get(n);
   }

   public void addServerData(ServerData serverData) {
      this.servers.add(serverData);
   }

   public static void saveSingleServer(ServerData serverData) {
      ServerList serverList = new ServerList(Minecraft.getMinecraft());
      serverList.loadServerList();

      for (int i = 0; i < serverList.countServers(); i++) {
         ServerData serverData2 = serverList.getServerData(i);
         if (serverData2.serverName.equals(serverData.serverName) && serverData2.serverIP.equals(serverData.serverIP)) {
            serverList.setServer(i, serverData);
            break;
         }
      }

      serverList.saveServerList();
   }

   public void setServer(int n, ServerData serverData) {
      this.servers.set(n, serverData);
   }

   public void swapServers(int n, int n2) {
      ServerData serverData = this.getServerData(n);
      this.servers.set(n, this.getServerData(n2));
      this.servers.set(n2, serverData);
      this.saveServerList();
   }

   public void loadServerList() {
      try {
         this.servers.clear();
         NBTTagCompound nbtTagCompound = CompressedStreamTools.read(new File(this.mc.mcDataDir, "servers.dat"));
         if (nbtTagCompound == null) {
            return;
         }

         NBTTagList nbtTagList = nbtTagCompound.getTagList("servers", 10);

         for (int i = 0; i < nbtTagList.tagCount(); i++) {
            this.servers.add(ServerData.getServerDataFromNBTCompound(nbtTagList.getCompoundTagAt(i)));
         }
      } catch (Exception exception) {
         logger.error("Couldn't load server list", exception);
      }
   }

   public ServerList(Minecraft mc) {
      this.mc = mc;
      this.loadServerList();
   }

   public int countServers() {
      return this.servers.size();
   }

   public void saveServerList() {
      try {
         NBTTagList nbtTagList = new NBTTagList();

         for (ServerData serverData : this.servers) {
            nbtTagList.appendTag(serverData.getNBTCompound());
         }

         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         nbtTagCompound.setTag("servers", nbtTagList);
         CompressedStreamTools.safeWrite(nbtTagCompound, new File(this.mc.mcDataDir, "servers.dat"));
      } catch (Exception exception) {
         logger.error("Couldn't save server list", exception);
      }
   }

   public void removeServerData(int n) {
      this.servers.remove(n);
   }
}
