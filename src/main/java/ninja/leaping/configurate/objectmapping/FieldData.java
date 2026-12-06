package ninja.leaping.configurate.objectmapping;

import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public interface FieldData {
   void handleValue(Object object, ConfigurationNode configurationNode) throws ObjectMappingException;

   void handleValue2(Object object, ConfigurationNode configurationNode) throws ObjectMappingException;
}
