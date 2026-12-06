package net.minecraft.command.server;

import wtf.novoline.utils.Vec3d;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class CommandSummon extends CommandBase {
   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, EntityList.getEntityNameList())
         : (stringArray.length > 1 && stringArray.length <= 4 ? CommandBase.getCoordinateTabCompletion(stringArray, 1, blockPos) : null);
   }

   @Override
   public String getCommandName() {
      return "summon";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.summon.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         throw new WrongUsageException("commands.summon.usage");
      } else {
         String string = stringArray[0];
         BlockPos position = iCommandSender.getPosition();
         Vec3d positionVector = iCommandSender.getPositionVector();
         double d = positionVector.doubleValue;
         double d2 = positionVector.doubleValue3;
         double d3 = positionVector.doubleValue2;
         if (stringArray.length >= 4) {
            d = CommandBase.parseDouble(d, stringArray[1], true);
            d2 = CommandBase.parseDouble(d2, stringArray[2], false);
            d3 = CommandBase.parseDouble(d3, stringArray[3], true);
            position = new BlockPos(d, d2, d3);
         }

         World entityWorld = iCommandSender.getEntityWorld();
         if (!entityWorld.isBlockLoaded(position)) {
            throw new CommandException("commands.summon.outOfWorld");
         } else {
            if ("LightningBolt".equals(string)) {
               entityWorld.addWeatherEffect(new EntityLightningBolt(entityWorld, d, d2, d3));
               CommandBase.notifyOperators(iCommandSender, this, "commands.summon.success");
            } else {
               NBTTagCompound nbtTagCompound = new NBTTagCompound();
               boolean flag = false;
               if (stringArray.length >= 5) {
                  IChatComponent iChatComponent = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 4, false);

                  try {
                     nbtTagCompound = JsonToNBT.getTagFromJson(iChatComponent.getUnformattedText());
                     flag = true;
                  } catch (NBTException nbtException) {
                     throw new CommandException("commands.summon.tagError", nbtException.getMessage());
                  }
               }

               nbtTagCompound.setString("id", string);

               Entity entity;
               try {
                  entity = EntityList.createEntityFromNBT(nbtTagCompound, entityWorld);
               } catch (RuntimeException runtimeException) {
                  throw new CommandException("commands.summon.failed");
               }

               if (entity == null) {
                  throw new CommandException("commands.summon.failed");
               }

               entity.setLocationAndAngles(d, d2, d3, entity.rotationYaw, entity.rotationPitch);
               if (!flag && entity instanceof EntityLiving) {
                  ((EntityLiving)entity).onInitialSpawn(entityWorld.getDifficultyForLocation(new BlockPos(entity)), (IEntityLivingData)null);
               }

               entityWorld.spawnEntityInWorld(entity);
               Entity entity2 = entity;

               for (NBTTagCompound nbtTagCompound2 = nbtTagCompound; entity2 != null && nbtTagCompound2.hasKey("Riding", 10); nbtTagCompound2 = nbtTagCompound2.getCompoundTag("Riding")) {
                  Entity entity3 = EntityList.createEntityFromNBT(nbtTagCompound2.getCompoundTag("Riding"), entityWorld);
                  if (entity3 != null) {
                     entity3.setLocationAndAngles(d, d2, d3, entity3.rotationYaw, entity3.rotationPitch);
                     entityWorld.spawnEntityInWorld(entity3);
                     entity2.mountEntity(entity3);
                  }

                  entity2 = entity3;
               }

               CommandBase.notifyOperators(iCommandSender, this, "commands.summon.success");
            }
         }
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }
}
