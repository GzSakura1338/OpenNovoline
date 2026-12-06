package net.minecraft.nbt;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;

public final class NBTUtil {
   public static NBTTagCompound writeGameProfile(NBTTagCompound nbtTagCompound, GameProfile gameProfile) {
      if (!StringUtils.isEmpty(gameProfile.getName())) {
         nbtTagCompound.setString("Name", gameProfile.getName());
      }

      if (gameProfile.getId() != null) {
         nbtTagCompound.setString("Id", gameProfile.getId().toString());
      }

      if (!gameProfile.getProperties().isEmpty()) {
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();

         for (String string : gameProfile.getProperties().keySet()) {
            NBTTagList nbtTagList = new NBTTagList();

            for (Property property : gameProfile.getProperties().get(string)) {
               NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
               nbtTagCompound3.setString("Value", property.getValue());
               if (property.hasSignature()) {
                  nbtTagCompound3.setString("Signature", property.getSignature());
               }

               nbtTagList.appendTag(nbtTagCompound3);
            }

            nbtTagCompound2.setTag(string, nbtTagList);
         }

         nbtTagCompound.setTag("Properties", nbtTagCompound2);
      }

      return nbtTagCompound;
   }

   public static GameProfile readGameProfileFromNBT(NBTTagCompound nbtTagCompound) {
      String string = null;
      String string2 = null;
      if (nbtTagCompound.hasKey("Name", 8)) {
         string = nbtTagCompound.getString("Name");
      }

      if (nbtTagCompound.hasKey("Id", 8)) {
         string2 = nbtTagCompound.getString("Id");
      }

      if (StringUtils.isEmpty(string) && StringUtils.isEmpty(string2)) {
         return null;
      } else {
         UUID uuid;
         try {
            uuid = UUID.fromString(string2);
         } catch (Throwable throwable) {
            uuid = null;
         }

         GameProfile gameProfile = new GameProfile(uuid, string);
         if (nbtTagCompound.hasKey("Properties", 10)) {
            NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Properties");

            for (String string3 : nbtTagCompound2.getKeySet()) {
               NBTTagList nbtTagList = nbtTagCompound2.getTagList(string3, 10);

               for (int i = 0; i < nbtTagList.tagCount(); i++) {
                  NBTTagCompound nbtTagCompound3 = nbtTagList.getCompoundTagAt(i);
                  String string4 = nbtTagCompound3.getString("Value");
                  if (nbtTagCompound3.hasKey("Signature", 8)) {
                     gameProfile.getProperties().put(string3, new Property(string3, string4, nbtTagCompound3.getString("Signature")));
                  } else {
                     gameProfile.getProperties().put(string3, new Property(string3, string4));
                  }
               }
            }
         }

         return gameProfile;
      }
   }

   public static boolean areNBTEquals(NBTBase nbtBase, NBTBase nbtBase2, boolean flag) {
      if (nbtBase == nbtBase2) {
         return true;
      } else if (nbtBase == null) {
         return true;
      } else if (nbtBase2 == null) {
         return false;
      } else if (!nbtBase.getClass().equals(nbtBase2.getClass())) {
         return false;
      } else if (nbtBase instanceof NBTTagCompound) {
         NBTTagCompound nbtTagCompound = (NBTTagCompound)nbtBase;
         NBTTagCompound nbtTagCompound2 = (NBTTagCompound)nbtBase2;

         for (String string : nbtTagCompound.getKeySet()) {
            NBTBase nbtBase3 = nbtTagCompound.getTag(string);
            if (!areNBTEquals(nbtBase3, nbtTagCompound2.getTag(string), flag)) {
               return false;
            }
         }

         return true;
      } else if (nbtBase instanceof NBTTagList && flag) {
         NBTTagList nbtTagList = (NBTTagList)nbtBase;
         NBTTagList nbtTagList2 = (NBTTagList)nbtBase2;
         if (nbtTagList.tagCount() == 0) {
            return nbtTagList2.tagCount() == 0;
         } else {
            for (int i = 0; i < nbtTagList.tagCount(); i++) {
               NBTBase nbtBase4 = nbtTagList.get(i);
               boolean flag2 = false;

               for (int j = 0; j < nbtTagList2.tagCount(); j++) {
                  if (areNBTEquals(nbtBase4, nbtTagList2.get(j), flag)) {
                     flag2 = true;
                     break;
                  }
               }

               if (!flag2) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return nbtBase.equals(nbtBase2);
      }
   }
}
