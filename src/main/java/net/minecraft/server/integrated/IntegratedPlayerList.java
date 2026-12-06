package net.minecraft.server.integrated;

import com.mojang.authlib.GameProfile;
import java.net.SocketAddress;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.management.ServerConfigurationManager;

public class IntegratedPlayerList extends ServerConfigurationManager {
   private NBTTagCompound hostPlayerData;

   public IntegratedServer getServerInstance() {
      return (IntegratedServer)super.getServerInstance();
   }

   @Override
   public String allowUserToConnect(SocketAddress socketAddress, GameProfile gameProfile) {
      return gameProfile.getName().equalsIgnoreCase(this.getServerInstance().getServerOwner()) && this.getPlayerByUsername(gameProfile.getName()) != null
         ? "That name is already taken."
         : super.allowUserToConnect(socketAddress, gameProfile);
   }

   @Override
   public void writePlayerData(EntityPlayerMP entityPlayerMP) {
      if (entityPlayerMP.getName().equals(this.getServerInstance().getServerOwner())) {
         this.hostPlayerData = new NBTTagCompound();
         entityPlayerMP.writeToNBT(this.hostPlayerData);
      }

      super.writePlayerData(entityPlayerMP);
   }

   public IntegratedPlayerList(IntegratedServer mcServer) {
      super(mcServer);
      this.setViewDistance(10);
   }

   @Override
   public NBTTagCompound getHostPlayerData() {
      return this.hostPlayerData;
   }
}
