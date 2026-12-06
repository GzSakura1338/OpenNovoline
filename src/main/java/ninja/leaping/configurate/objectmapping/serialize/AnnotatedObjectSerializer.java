package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.Modifier;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public class AnnotatedObjectSerializer implements TypeSerializer<Object> {
   public AnnotatedObjectSerializer(MapTypeToken typeTokenSub9) {
      this();
   }

   private AnnotatedObjectSerializer() {
   }

   private Class<?> computeClass(TypeToken<?> typeToken, String string) throws ObjectMappingException {
      Class clazz;
      if (!typeToken.getRawType().isInterface() && !Modifier.isAbstract(typeToken.getRawType().getModifiers())) {
         clazz = typeToken.getRawType();
      } else {
         if (string == null) {
            throw new ObjectMappingException("No available configured type for instances of " + typeToken);
         }

         try {
            clazz = Class.forName(string);
         } catch (ClassNotFoundException classNotFoundException) {
            throw new ObjectMappingException("Unknown class of object " + string, classNotFoundException);
         }

         if (!typeToken.getRawType().isAssignableFrom(clazz)) {
            throw new ObjectMappingException("Configured type " + string + " does not extend " + typeToken.getRawType().getCanonicalName());
         }
      }

      return clazz;
   }

   @Override
   public Object deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      Class clazz = this.computeClass(typeToken, configurationNode.getNode("__class__").getString());
      return configurationNode.getOptions().getObjectMapperFactory2().getMapper(clazz).getBoundInstance().computeValue(configurationNode);
   }

   @Override
   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Object object, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      if (object == null) {
         configurationNode.setValue((java.lang.Object) null);
      } else {
         if (typeToken.getRawType().isInterface() || Modifier.isAbstract(typeToken.getRawType().getModifiers())) {
            configurationNode.getNode("__class__").setValue(object.getClass().getName());
         }

         configurationNode.getOptions()
            .getObjectMapperFactory2()
            .getMapper((Class)object.getClass())
            .bind(object)
            .setConfigurationNode(configurationNode);
      }
   }
}
