package net.minecraft.world;

import java.util.Set;
import java.util.TreeMap;
import net.minecraft.nbt.NBTTagCompound;

public class GameRules {
   private TreeMap theGameRules = new TreeMap();

   public int getInt(String string) {
      GameRules.Value value = (GameRules.Value)this.theGameRules.get(string);
      return value != null ? value.getInt() : 0;
   }

   public boolean hasRule(String string) {
      return this.theGameRules.containsKey(string);
   }

   public String getString(String string) {
      GameRules.Value value = (GameRules.Value)this.theGameRules.get(string);
      return value != null ? value.getString() : "";
   }

   public GameRules() {
      this.addGameRule("doFireTick", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("mobGriefing", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("keepInventory", "false", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("doMobSpawning", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("doMobLoot", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("doTileDrops", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("doEntityDrops", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("commandBlockOutput", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("naturalRegeneration", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("doDaylightCycle", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("logAdminCommands", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("showDeathMessages", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("randomTickSpeed", "3", GameRules.ValueType.NUMERICAL_VALUE);
      this.addGameRule("sendCommandFeedback", "true", GameRules.ValueType.BOOLEAN_VALUE);
      this.addGameRule("reducedDebugInfo", "false", GameRules.ValueType.BOOLEAN_VALUE);
   }

   public void addGameRule(String string, String string2, GameRules.ValueType valueType) {
      this.theGameRules.put(string, new GameRules.Value(string2, valueType));
   }

   public void setOrCreateGameRule(String string, String string2) {
      GameRules.Value value = (GameRules.Value)this.theGameRules.get(string);
      if (value != null) {
         value.setValue(string2);
      } else {
         this.addGameRule(string, string2, GameRules.ValueType.ANY_VALUE);
      }
   }

   public NBTTagCompound writeToNBT() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();

      for (Object object : this.theGameRules.keySet()) {
         GameRules.Value value = (GameRules.Value)this.theGameRules.get(object);
         nbtTagCompound.setString((String)object, value.getString());
      }

      return nbtTagCompound;
   }

   public boolean getBoolean(String string) {
      GameRules.Value value = (GameRules.Value)this.theGameRules.get(string);
      return value != null && value.getBoolean();
   }

   public boolean areSameType(String string, GameRules.ValueType valueType) {
      GameRules.Value value = (GameRules.Value)this.theGameRules.get(string);
      return value != null && (value.getType() == valueType || valueType == GameRules.ValueType.ANY_VALUE);
   }

   public String[] getRules() {
      Set set = this.theGameRules.keySet();
      return (String[])set.toArray(new String[set.size()]);
   }

   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      for (String string : nbtTagCompound.getKeySet()) {
         String string2 = nbtTagCompound.getString(string);
         this.setOrCreateGameRule(string, string2);
      }
   }

   public static class Value {
      private boolean valueBoolean;
      private String valueString;
      private final GameRules.ValueType type;
      private int valueInteger;
      private double valueDouble;

      public int getInt() {
         return this.valueInteger;
      }

      public boolean getBoolean() {
         return this.valueBoolean;
      }

      public GameRules.ValueType getType() {
         return this.type;
      }

      public String getString() {
         return this.valueString;
      }

      public Value(String string, GameRules.ValueType type) {
         this.type = type;
         this.setValue(string);
      }

      public void setValue(String string) {
         this.valueString = string;
         if (string != null) {
            if (string.equals("false")) {
               this.valueBoolean = false;
               return;
            }

            if (string.equals("true")) {
               this.valueBoolean = true;
               return;
            }
         }

         this.valueBoolean = Boolean.parseBoolean(string);
         this.valueInteger = this.valueBoolean ? 1 : 0;

         try {
            this.valueInteger = Integer.parseInt(string);
         } catch (NumberFormatException numberFormatException) {
         }

         try {
            this.valueDouble = Double.parseDouble(string);
         } catch (NumberFormatException numberFormatException2) {
         }
      }
   }

   public static enum ValueType {
      ANY_VALUE("ANY_VALUE"),
      BOOLEAN_VALUE("BOOLEAN_VALUE"),
      NUMERICAL_VALUE("NUMERICAL_VALUE");

      private static final GameRules.ValueType[] $VALUES2 = new GameRules.ValueType[]{ANY_VALUE, BOOLEAN_VALUE, NUMERICAL_VALUE};

      private ValueType(String string) {
      }
   }
}
