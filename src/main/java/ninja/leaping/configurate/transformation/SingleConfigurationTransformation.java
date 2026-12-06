package ninja.leaping.configurate.transformation;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;

public class SingleConfigurationTransformation extends ConfigurationTransformation {
   private final ThreadLocal<NodePathImpl> sharedPath = ThreadLocal.withInitial(NodePathImpl::new);
   private final MoveStrategy strategy;
   private final Map<Object[], TransformAction> actions;

   public SingleConfigurationTransformation(Map<Object[], TransformAction> actions, MoveStrategy strategy) {
      this.actions = actions;
      this.strategy = strategy;
   }

   private void applySingleAction(ConfigurationNode configurationNode, Object[] objectArray, int n, ConfigurationNode configurationNode2, TransformAction transformAction) {
      ConfigurationTransformation.createText();

      for (int i = n; i < objectArray.length; i++) {
         if (objectArray[i] == ConfigurationTransformation.WILDCARD_OBJECT) {
            if (configurationNode2.isEnabled()) {
               List childrenList = configurationNode2.getChildrenList();

               for (int j = 0; j < childrenList.size(); j++) {
                  objectArray[i] = j;
                  this.applySingleAction(configurationNode, objectArray, i + 1, (ConfigurationNode)childrenList.get(j), transformAction);
               }

               objectArray[i] = ConfigurationTransformation.WILDCARD_OBJECT;
            } else {
               if (!configurationNode2.isEnabled4()) {
                  return;
               }

               for (Entry entry : configurationNode2.getChildrenMap().entrySet()) {
                  objectArray[i] = entry.getKey();
                  this.applySingleAction(configurationNode, objectArray, i + 1, (ConfigurationNode)entry.getValue(), transformAction);
               }

               objectArray[i] = ConfigurationTransformation.WILDCARD_OBJECT;
            }

            return;
         }

         configurationNode2 = configurationNode2.getNode(objectArray[i]);
         if (configurationNode2.isEnabled2()) {
            return;
         }
      }

      NodePathImpl hasNumber2Impl = (NodePathImpl)this.sharedPath.get();
      hasNumber2Impl.valueArray = objectArray;
      Object[] objectArray2 = transformAction.visitPath(hasNumber2Impl, configurationNode2);
      if (objectArray2 != null && !Arrays.equals(objectArray, objectArray2)) {
         this.strategy.move(configurationNode2, configurationNode.getNode(objectArray2));
         configurationNode2.setValue((java.lang.Object) null);
      }
   }

   @Override
   public void apply(@NonNull ConfigurationNode configurationNode) {
      ConfigurationTransformation.createText();

      for (Entry entry : this.actions.entrySet()) {
         this.applySingleAction(configurationNode, (Object[])entry.getKey(), 0, configurationNode, (TransformAction)entry.getValue());
      }
   }
}
