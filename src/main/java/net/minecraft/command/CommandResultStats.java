package net.minecraft.command;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class CommandResultStats {
   private static final int NUM_RESULT_TYPES = CommandResultStats.Type.values().length;
   private static final String[] STRING_RESULT_TYPES = new String[NUM_RESULT_TYPES];
   private String[] entitiesID = STRING_RESULT_TYPES;
   private String[] objectives = STRING_RESULT_TYPES;

   private static void removeScoreBoardStat(CommandResultStats commandResultStats, CommandResultStats.Type type) {
      if (commandResultStats.entitiesID != STRING_RESULT_TYPES && commandResultStats.objectives != STRING_RESULT_TYPES) {
         commandResultStats.entitiesID[type.getTypeID()] = null;
         commandResultStats.objectives[type.getTypeID()] = null;
         boolean flag = true;

         for (CommandResultStats.Type type2 : CommandResultStats.Type.values()) {
            if (commandResultStats.entitiesID[type2.getTypeID()] != null && commandResultStats.objectives[type2.getTypeID()] != null) {
               flag = false;
               break;
            }
         }

         if (flag) {
            commandResultStats.entitiesID = STRING_RESULT_TYPES;
            commandResultStats.objectives = STRING_RESULT_TYPES;
         }
      }
   }

   public void addAllStats(CommandResultStats commandResultStats) {
      for (CommandResultStats.Type type : CommandResultStats.Type.values()) {
         setScoreBoardStat(this, type, commandResultStats.entitiesID[type.getTypeID()], commandResultStats.objectives[type.getTypeID()]);
      }
   }

   public static void setScoreBoardStat(CommandResultStats commandResultStats, CommandResultStats.Type type, String string, String string2) {
      if (string != null && !string.isEmpty() && string2 != null && !string2.isEmpty()) {
         if (commandResultStats.entitiesID == STRING_RESULT_TYPES || commandResultStats.objectives == STRING_RESULT_TYPES) {
            commandResultStats.entitiesID = new String[NUM_RESULT_TYPES];
            commandResultStats.objectives = new String[NUM_RESULT_TYPES];
         }

         commandResultStats.entitiesID[type.getTypeID()] = string;
         commandResultStats.objectives[type.getTypeID()] = string2;
      } else {
         removeScoreBoardStat(commandResultStats, type);
      }
   }

   public void readStatsFromNBT(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound.hasKey("CommandStats", 10)) {
         NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("CommandStats");

         for (CommandResultStats.Type type : CommandResultStats.Type.values()) {
            String string = type.getTypeName() + "Name";
            String string2 = type.getTypeName() + "Objective";
            if (nbtTagCompound2.hasKey(string, 8) && nbtTagCompound2.hasKey(string2, 8)) {
               String string3 = nbtTagCompound2.getString(string);
               String string4 = nbtTagCompound2.getString(string2);
               setScoreBoardStat(this, type, string3, string4);
            }
         }
      }
   }

   public void setCommandStatScore(final ICommandSender iCommandSender, CommandResultStats.Type type, int n) {
      String string = this.entitiesID[type.getTypeID()];
      if (string != null) {
         ICommandSender iCommandSender2 = new ICommandSender() {
            @Override
            public void addChatMessage(IChatComponent iChatComponent) {
               iCommandSender.addChatMessage(iChatComponent);
            }

            @Override
            public Entity getCommandSenderEntity() {
               return iCommandSender.getCommandSenderEntity();
            }

            @Override
            public boolean sendCommandFeedback() {
               return iCommandSender.sendCommandFeedback();
            }

            @Override
            public boolean canCommandSenderUseCommand(int n2, String string2) {
               return true;
            }

            @Override
            public BlockPos getPosition() {
               return iCommandSender.getPosition();
            }

            @Override
            public World getEntityWorld() {
               return iCommandSender.getEntityWorld();
            }

            @Override
            public String getName() {
               return iCommandSender.getName();
            }

            @Override
            public void setCommandStat(CommandResultStats.Type type2, int n3) {
               iCommandSender.setCommandStat(type2, n3);
            }

            @Override
            public Vec3d getPositionVector() {
               return iCommandSender.getPositionVector();
            }

            @Override
            public IChatComponent getDisplayName() {
               return iCommandSender.getDisplayName();
            }
         };

         String string3;
         try {
            string3 = CommandBase.getEntityName(iCommandSender2, string);
         } catch (EntityNotFoundException entityNotFoundException) {
            return;
         }

         String string4 = this.objectives[type.getTypeID()];
         if (string4 != null) {
            Scoreboard scoreboard = iCommandSender.getEntityWorld().getScoreboard();
            ScoreObjective scoreObjective = scoreboard.getObjective(string4);
            if (scoreObjective != null && scoreboard.entityHasObjective(string3, scoreObjective)) {
               Score score = scoreboard.getValueFromObjective(string3, scoreObjective);
               score.setScorePoints(n);
            }
         }
      }
   }

   public void writeStatsToNBT(NBTTagCompound nbtTagCompound) {
      NBTTagCompound nbtTagCompound2 = new NBTTagCompound();

      for (CommandResultStats.Type type : CommandResultStats.Type.values()) {
         String string = this.entitiesID[type.getTypeID()];
         String string2 = this.objectives[type.getTypeID()];
         if (string != null && string2 != null) {
            nbtTagCompound2.setString(type.getTypeName() + "Name", string);
            nbtTagCompound2.setString(type.getTypeName() + "Objective", string2);
         }
      }

      if (!nbtTagCompound2.hasNoTags()) {
         nbtTagCompound.setTag("CommandStats", nbtTagCompound2);
      }
   }

   public static enum Type {
      SUCCESS_COUNT(0, "SuccessCount"),
      AFFECTED_BLOCKS(1, "AffectedBlocks"),
      AFFECTED_ENTITIES(2, "AffectedEntities"),
      AFFECTED_ITEMS(3, "AffectedItems"),
      QUERY_RESULT(4, "QueryResult");

      public final String typeName;
      public final int typeID;

      public String getTypeName() {
         return this.typeName;
      }

      public static String[] getTypeNames() {
         String[] stringArray = new String[values().length];
         int n = 0;

         for (CommandResultStats.Type type : values()) {
            stringArray[n++] = type.getTypeName();
         }

         return stringArray;
      }

      private Type(int typeID, String typeName) {
         this.typeID = typeID;
         this.typeName = typeName;
      }

      public int getTypeID() {
         return this.typeID;
      }

      public static CommandResultStats.Type getTypeByName(String string) {
         for (CommandResultStats.Type type : values()) {
            if (type.getTypeName().equals(string)) {
               return type;
            }
         }

         return null;
      }
   }
}
