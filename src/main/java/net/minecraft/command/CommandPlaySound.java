package net.minecraft.command;

import wtf.novoline.utils.Vec3d;
import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandPlaySound extends CommandBase {
   @Override
   public String getCommandName() {
      return "playsound";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 2) {
         throw new WrongUsageException(this.getCommandUsage(iCommandSender));
      } else {
         int n2 = 0;
         String string = stringArray[n2++];
         EntityPlayerMP entityPlayerMP = CommandBase.getPlayer(iCommandSender, stringArray[n2++]);
         Vec3d positionVector = iCommandSender.getPositionVector();
         double d = positionVector.doubleValue;
         if (stringArray.length > n2) {
            d = CommandBase.parseDouble(d, stringArray[n2++], true);
         }

         double d2 = positionVector.doubleValue3;
         if (stringArray.length > n2) {
            d2 = CommandBase.parseDouble(d2, stringArray[n2++], 0, 0, false);
         }

         double d3 = positionVector.doubleValue2;
         if (stringArray.length > n2) {
            d3 = CommandBase.parseDouble(d3, stringArray[n2++], true);
         }

         double d4 = 1.0;
         if (stringArray.length > n2) {
            d4 = CommandBase.parseDouble(stringArray[n2++], 0.0, Float.MAX_VALUE);
         }

         double d5 = 1.0;
         if (stringArray.length > n2) {
            d5 = CommandBase.parseDouble(stringArray[n2++], 0.0, 2.0);
         }

         double d6 = 0.0;
         if (stringArray.length > n2) {
            d6 = CommandBase.parseDouble(stringArray[n2], 0.0, 1.0);
         }

         double d7 = d4 > 1.0 ? d4 * 16.0 : 16.0;
         double d8 = entityPlayerMP.getDistance(d, d2, d3);
         if (d8 > d7) {
            if (d6 <= 0.0) {
               throw new CommandException("commands.playsound.playerTooFar", entityPlayerMP.getName());
            }

            double d9 = d - entityPlayerMP.posX;
            double d10 = d2 - entityPlayerMP.posY;
            double d11 = d3 - entityPlayerMP.posZ;
            double d12 = Math.sqrt(d9 * d9 + d10 * d10 + d11 * d11);
            if (d12 > 0.0) {
               d = entityPlayerMP.posX + d9 / d12 * 2.0;
               d2 = entityPlayerMP.posY + d10 / d12 * 2.0;
               d3 = entityPlayerMP.posZ + d11 / d12 * 2.0;
            }

            d4 = d6;
         }

         entityPlayerMP.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(string, d, d2, d3, (float)d4, (float)d5));
         CommandBase.notifyOperators(iCommandSender, this, "commands.playsound.success", string, entityPlayerMP.getName());
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.playsound.usage";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 2
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()))
         : (stringArray.length > 2 && stringArray.length <= 5 ? CommandBase.getCoordinateTabCompletion(stringArray, 2, blockPos) : null);
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 1;
   }
}
