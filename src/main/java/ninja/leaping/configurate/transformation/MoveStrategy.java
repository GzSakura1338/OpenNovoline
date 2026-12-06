package ninja.leaping.configurate.transformation;

import ninja.leaping.configurate.ConfigurationNode;

public enum MoveStrategy {
   MERGE {
      @Override
      public void move(ConfigurationNode configurationNode, ConfigurationNode configurationNode2) {
         configurationNode2.mergeValuesFrom(configurationNode);
      }
   },
   OVERWRITE {
      @Override
      public void move(ConfigurationNode configurationNode, ConfigurationNode configurationNode2) {
         configurationNode2.setValue(configurationNode);
      }
   };

   private MoveStrategy() {
   }

   public abstract void move(ConfigurationNode configurationNode, ConfigurationNode configurationNode2);
}
