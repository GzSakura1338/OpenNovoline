package net.minecraft.tileentity;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.StringUtils;

public class TileEntitySkull extends TileEntity {
   private int skullType;
   private GameProfile playerProfile = null;
   private int skullRotation;

   public int getSkullType() {
      return this.skullType;
   }

   private void updatePlayerProfile() {
      this.playerProfile = updateGameprofile(this.playerProfile);
      this.markDirty();
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      nbtTagCompound.setByte("SkullType", (byte)(this.skullType & 0xFF));
      nbtTagCompound.setByte("Rot", (byte)(this.skullRotation & 0xFF));
      if (this.playerProfile != null) {
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
         NBTUtil.writeGameProfile(nbtTagCompound2, this.playerProfile);
         nbtTagCompound.setTag("Owner", nbtTagCompound2);
      }
   }

   public void setPlayerProfile(GameProfile gameProfile) {
      this.skullType = 3;
      this.playerProfile = gameProfile;
      this.updatePlayerProfile();
   }

   public void setType(int n) {
      this.skullType = n;
      this.playerProfile = null;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      this.skullType = nbtTagCompound.getByte("SkullType");
      this.skullRotation = nbtTagCompound.getByte("Rot");
      if (this.skullType == 3) {
         if (nbtTagCompound.hasKey("Owner", 10)) {
            this.playerProfile = NBTUtil.readGameProfileFromNBT(nbtTagCompound.getCompoundTag("Owner"));
         } else if (nbtTagCompound.hasKey("ExtraType", 8)) {
            String string = nbtTagCompound.getString("ExtraType");
            if (!StringUtils.isEmpty(string)) {
               this.playerProfile = new GameProfile((UUID)null, string);
               this.updatePlayerProfile();
            }
         }
      }
   }

   public static GameProfile updateGameprofile(GameProfile gameProfile) {
      if (gameProfile != null && !StringUtils.isEmpty(gameProfile.getName())) {
         if (gameProfile.isComplete() && gameProfile.getProperties().containsKey("textures")) {
            return gameProfile;
         } else if (MinecraftServer.getServer() == null) {
            return gameProfile;
         } else {
            GameProfile gameProfile2 = MinecraftServer.getServer().getPlayerProfileCache().getGameProfileForUsername(gameProfile.getName());
            if (gameProfile2 == null) {
               return gameProfile;
            } else {
               Property property = Iterables.getFirst(gameProfile2.getProperties().get("textures"), null);
               if (property == null) {
                  gameProfile2 = MinecraftServer.getServer().getMinecraftSessionService().fillProfileProperties(gameProfile2, true);
               }

               return gameProfile2;
            }
         }
      } else {
         return gameProfile;
      }
   }

   public int getSkullRotation() {
      return this.skullRotation;
   }

   public GameProfile getPlayerProfile() {
      return this.playerProfile;
   }

   public void setSkullRotation(int n) {
      this.skullRotation = n;
   }

   @Override
   public Packet getDescriptionPacket() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      this.writeToNBT(nbtTagCompound);
      return new S35PacketUpdateTileEntity(this.pos, 4, nbtTagCompound);
   }
}
