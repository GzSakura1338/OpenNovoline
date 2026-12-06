package net.minecraft.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class CommandSpreadPlayers extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.spreadplayers.usage";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   private int spreadPositions(
      CommandSpreadPlayers.Position position,
      double d,
      World world,
      Random random,
      double d2,
      double d3,
      double d4,
      double d5,
      CommandSpreadPlayers.Position[] positionArray,
      boolean flag
   ) throws CommandException {
      boolean flag2 = true;
      double d6 = Float.MAX_VALUE;

      int n;
      for (n = 0; n < 10000 && flag2; n++) {
         flag2 = false;
         d6 = Float.MAX_VALUE;

         for (int i = 0; i < positionArray.length; i++) {
            CommandSpreadPlayers.Position position2 = positionArray[i];
            int n2 = 0;
            CommandSpreadPlayers.Position position3 = new CommandSpreadPlayers.Position();

            for (int j = 0; j < positionArray.length; j++) {
               if (i != j) {
                  CommandSpreadPlayers.Position position4 = positionArray[j];
                  double d7 = position2.getDistance(position4);
                  d6 = Math.min(d7, d6);
                  if (d7 < d) {
                     n2++;
                     position3.x = position3.x + (position4.x - position2.x);
                     position3.z = position3.z + (position4.z - position2.z);
                  }
               }
            }

            if (n2 > 0) {
               position3.x /= n2;
               position3.z /= n2;
               double length = position3.getLength();
               if (length > 0.0) {
                  position3.normalize();
                  position2.moveAwayFrom(position3);
               } else {
                  position2.randomize(random, d2, d3, d4, d5);
               }

               flag2 = true;
            }

            if (position2.clampToBounds(d2, d3, d4, d5)) {
               flag2 = true;
            }
         }

         if (!flag2) {
            for (CommandSpreadPlayers.Position position5 : positionArray) {
               if (!position5.isSafe(world)) {
                  position5.randomize(random, d2, d3, d4, d5);
                  flag2 = true;
               }
            }
         }
      }

      if (n >= 10000) {
         throw new CommandException(
            "commands.spreadplayers.failure." + (flag ? "teams" : "players"), positionArray.length, position.x, position.z, String.format("%.2f", d6)
         );
      } else {
         return n;
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length >= 1 && stringArray.length <= 2 ? CommandBase.getCoordinateXZTabCompletion(stringArray, 0, blockPos) : null;
   }

   private double setPlayerPositions(List<Entity> list, World world, CommandSpreadPlayers.Position[] positionArray, boolean flag) {
      double d = 0.0;
      int n = 0;
      HashMap hashMap = Maps.newHashMap();

      for (Entity entity : list) {
         CommandSpreadPlayers.Position position;
         if (flag) {
            Team team = entity instanceof EntityPlayer ? ((EntityPlayer)entity).getTeam() : null;
            if (!hashMap.containsKey(team)) {
               hashMap.put(team, positionArray[n++]);
            }

            position = (CommandSpreadPlayers.Position)hashMap.get(team);
         } else {
            position = positionArray[n++];
         }

         entity.setPositionAndUpdate(MathHelper.floor_double(position.x) + 0.5F, position.getSpawnY(world), MathHelper.floor_double(position.z) + 0.5);
         double d2 = Double.MAX_VALUE;

         for (CommandSpreadPlayers.Position position2 : positionArray) {
            if (position != position2) {
               double d3 = position.getDistance(position2);
               d2 = Math.min(d3, d2);
            }
         }

         d += d2;
      }

      return d / list.size();
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 6) {
         throw new WrongUsageException("commands.spreadplayers.usage");
      } else {
         int n2 = 0;
         BlockPos position = iCommandSender.getPosition();
         double d = CommandBase.parseDouble(position.getX(), stringArray[n2++], true);
         double d2 = CommandBase.parseDouble(position.getZ(), stringArray[n2++], true);
         double d3 = CommandBase.parseDouble(stringArray[n2++], 0.0, Double.MAX_VALUE);
         double d4 = CommandBase.parseDouble(stringArray[n2++], d3 + 1.0, Double.MAX_VALUE);
         boolean flag = CommandBase.parseBoolean(stringArray[n2++]);
         ArrayList arrayList = Lists.newArrayList();

         while (n2 < stringArray.length) {
            String string = stringArray[n2++];
            if (PlayerSelector.hasArguments(string)) {
               List list = PlayerSelector.matchEntities(iCommandSender, string, Entity.class);
               if (list.isEmpty()) {
                  throw new EntityNotFoundException();
               }

               arrayList.addAll(list);
            } else {
               EntityPlayerMP entityPlayerMP = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(string);
               if (entityPlayerMP == null) {
                  throw new PlayerNotFoundException();
               }

               arrayList.add(entityPlayerMP);
            }
         }

         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, arrayList.size());
         if (arrayList.isEmpty()) {
            throw new EntityNotFoundException();
         } else {
            iCommandSender.addChatMessage(
               new ChatComponentTranslation("commands.spreadplayers.spreading." + (flag ? "teams" : "players"), arrayList.size(), d4, d, d2, d3)
            );
            this.spread(iCommandSender, arrayList, new CommandSpreadPlayers.Position(d, d2), d3, d4, ((Entity)arrayList.get(0)).worldObj, flag);
         }
      }
   }

   @Override
   public String getCommandName() {
      return "spreadplayers";
   }

   private CommandSpreadPlayers.Position[] createInitialPositions(Random random, int n, double d, double d2, double d3, double d4) {
      CommandSpreadPlayers.Position[] positionArray = new CommandSpreadPlayers.Position[n];

      for (int i = 0; i < positionArray.length; i++) {
         CommandSpreadPlayers.Position position = new CommandSpreadPlayers.Position();
         position.randomize(random, d, d2, d3, d4);
         positionArray[i] = position;
      }

      return positionArray;
   }

   private int getNumberOfTeams(List<Entity> list) {
      HashSet hashSet = Sets.newHashSet();

      for (Entity entity : list) {
         if (entity instanceof EntityPlayer) {
            hashSet.add(((EntityPlayer)entity).getTeam());
         } else {
            hashSet.add((Team)null);
         }
      }

      return hashSet.size();
   }

   private void spread(ICommandSender iCommandSender, List<Entity> list, CommandSpreadPlayers.Position position, double d, double d2, World world, boolean flag) throws CommandException {
      Random random = new Random();
      double d3 = position.x - d2;
      double d4 = position.z - d2;
      double d5 = position.x + d2;
      double d6 = position.z + d2;
      CommandSpreadPlayers.Position[] positionArray = this.createInitialPositions(random, flag ? this.getNumberOfTeams(list) : list.size(), d3, d4, d5, d6);
      int n = this.spreadPositions(position, d, world, random, d3, d4, d5, d6, positionArray, flag);
      double d7 = this.setPlayerPositions(list, world, positionArray, flag);
      CommandBase.notifyOperators(iCommandSender, this, "commands.spreadplayers.success." + (flag ? "teams" : "players"), positionArray.length, position.x, position.z);
      if (positionArray.length > 1) {
         iCommandSender.addChatMessage(new ChatComponentTranslation("commands.spreadplayers.info." + (flag ? "teams" : "players"), String.format("%.2f", d7), n));
      }
   }

   public static class Position {
      public double x;
      public double z;

      public double getDistance(CommandSpreadPlayers.Position position) {
         double d = this.x - position.x;
         double d2 = this.z - position.z;
         return Math.sqrt(d * d + d2 * d2);
      }

      public boolean clampToBounds(double d, double d2, double d3, double d4) {
         boolean flag = false;
         if (this.x < d) {
            this.x = d;
            flag = true;
         } else if (this.x > d3) {
            this.x = d3;
            flag = true;
         }

         if (this.z < d2) {
            this.z = d2;
            flag = true;
         } else if (this.z > d4) {
            this.z = d4;
            flag = true;
         }

         return flag;
      }

      public int getSpawnY(World world) {
         BlockPos blockPos = new BlockPos(this.x, 256.0, this.z);

         while (blockPos.getY() > 0) {
            blockPos = blockPos.down();
            if (world.getBlockState(blockPos).getBlock().getMaterial() != Material.air) {
               return blockPos.getY() + 1;
            }
         }

         return 257;
      }

      public boolean isSafe(World world) {
         BlockPos blockPos = new BlockPos(this.x, 256.0, this.z);

         while (blockPos.getY() > 0) {
            blockPos = blockPos.down();
            Material material = world.getBlockState(blockPos).getBlock().getMaterial();
            if (material != Material.air) {
               return !material.isLiquid() && material != Material.fire;
            }
         }

         return false;
      }

      public void normalize() {
         double length = this.getLength();
         this.x /= length;
         this.z /= length;
      }

      public void moveAwayFrom(CommandSpreadPlayers.Position position) {
         this.x = this.x - position.x;
         this.z = this.z - position.z;
      }

      public Position() {
      }

      public Position(double x, double z) {
         this.x = x;
         this.z = z;
      }

      public float getLength() {
         return (float)Math.sqrt(this.x * this.x + this.z * this.z);
      }

      public void randomize(Random random, double d, double d2, double d3, double d4) {
         this.x = MathHelper.getRandomDoubleInRange(random, d, d3);
         this.z = MathHelper.getRandomDoubleInRange(random, d2, d4);
      }
   }
}
