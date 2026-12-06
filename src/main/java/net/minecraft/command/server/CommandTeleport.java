package net.minecraft.command.server;

import cc.novoline.synthetic.SetPlayerLocationCall;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class CommandTeleport extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.tp.usage";
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         throw new WrongUsageException("commands.tp.usage");
      } else {
         int n2 = 0;
         Object object;
         if (stringArray.length != 2 && stringArray.length != 4 && stringArray.length != 6) {
            object = CommandBase.getCommandSenderAsPlayer(iCommandSender);
         } else {
            object = CommandBase.getEntity(iCommandSender, stringArray[0], Entity.class);
            n2 = 1;
         }

         if (stringArray.length != 1 && stringArray.length != 2) {
            if (stringArray.length < n2 + 3) {
               throw new WrongUsageException("commands.tp.usage");
            }

            if (((Entity)object).worldObj != null) {
               int n3 = n2 + 1;
               CommandBase.CoordinateArg coordinateArg = CommandBase.parseCoordinate(((Entity)object).posX, stringArray[n2], true);
               CommandBase.CoordinateArg coordinateArg2 = CommandBase.parseCoordinate(((Entity)object).posY, stringArray[n3++], 0, 0, false);
               CommandBase.CoordinateArg coordinateArg3 = CommandBase.parseCoordinate(((Entity)object).posZ, stringArray[n3++], true);
               CommandBase.CoordinateArg coordinateArg4 = CommandBase.parseCoordinate(((Entity)object).rotationYaw, stringArray.length > n3 ? stringArray[n3++] : "~", false);
               CommandBase.CoordinateArg coordinateArg5 = CommandBase.parseCoordinate(((Entity)object).rotationPitch, stringArray.length > n3 ? stringArray[n3] : "~", false);
               if (object instanceof EntityPlayerMP) {
                  EnumSet enumSet = EnumSet.noneOf(S08PacketPlayerPosLook.EnumFlags.class);
                  if (coordinateArg.isRelative()) {
                     enumSet.add(S08PacketPlayerPosLook.EnumFlags.X);
                  }

                  if (coordinateArg2.isRelative()) {
                     enumSet.add(S08PacketPlayerPosLook.EnumFlags.Y);
                  }

                  if (coordinateArg3.isRelative()) {
                     enumSet.add(S08PacketPlayerPosLook.EnumFlags.Z);
                  }

                  if (coordinateArg5.isRelative()) {
                     enumSet.add(S08PacketPlayerPosLook.EnumFlags.X_ROT);
                  }

                  if (coordinateArg4.isRelative()) {
                     enumSet.add(S08PacketPlayerPosLook.EnumFlags.Y_ROT);
                  }

                  float f = (float)coordinateArg4.getAmount();
                  if (!coordinateArg4.isRelative()) {
                     f = MathHelper.wrapAngleTo180_float(f);
                  }

                  float f2 = (float)coordinateArg5.getAmount();
                  if (!coordinateArg5.isRelative()) {
                     f2 = MathHelper.wrapAngleTo180_float(f2);
                  }

                  if (f2 > 90.0F || f2 < -90.0F) {
                     f2 = MathHelper.wrapAngleTo180_float(180.0F - f2);
                     f = MathHelper.wrapAngleTo180_float(f + 180.0F);
                  }

                  ((Entity)object).mountEntity(null);
                  SetPlayerLocationCall.handleNetHandlerPlayServer(
                     ((EntityPlayerMP)object).playerNetServerHandler, coordinateArg.getAmount(), coordinateArg2.getAmount(), coordinateArg3.getAmount(), f, f2, enumSet
                  );
                  ((Entity)object).setRotationYawHead(f);
               } else {
                  float f3 = (float)MathHelper.wrapAngleTo180_double(coordinateArg4.getResult());
                  float f4 = (float)MathHelper.wrapAngleTo180_double(coordinateArg5.getResult());
                  if (f4 > 90.0F || f4 < -90.0F) {
                     f4 = MathHelper.wrapAngleTo180_float(180.0F - f4);
                     f3 = MathHelper.wrapAngleTo180_float(f3 + 180.0F);
                  }

                  ((Entity)object).setLocationAndAngles(coordinateArg.getResult(), coordinateArg2.getResult(), coordinateArg3.getResult(), f3, f4);
                  ((Entity)object).setRotationYawHead(f3);
               }

               CommandBase.notifyOperators(
                  iCommandSender, this, "commands.tp.success.coordinates", ((Entity)object).getName(), coordinateArg.getResult(), coordinateArg2.getResult(), coordinateArg3.getResult()
               );
            }
         } else {
            Entity entity = CommandBase.getEntity(iCommandSender, stringArray[stringArray.length - 1], Entity.class);
            if (entity.worldObj != ((Entity)object).worldObj) {
               throw new CommandException("commands.tp.notSameDimension");
            }

            ((Entity)object).mountEntity(null);
            if (object instanceof EntityPlayerMP) {
               ((EntityPlayerMP)object).playerNetServerHandler.setPlayerLocation(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
            } else {
               ((Entity)object).setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
            }

            CommandBase.notifyOperators(iCommandSender, this, "commands.tp.success", ((Entity)object).getName(), entity.getName());
         }
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandName() {
      return "tp";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length != 1 && stringArray.length != 2
         ? null
         : CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()));
   }
}
