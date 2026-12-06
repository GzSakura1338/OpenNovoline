package ninja.leaping.configurate.objectmapping;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.Field;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.commented.CommentedConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;

public class DefaultFieldData implements FieldData {
   public final TypeToken<?> typeToken;
   public final Field field;
   public final String text;

   @Override
   public void handleValue(Object object, ConfigurationNode configurationNode) throws ObjectMappingException {
      TypeSerializer typeSerializer = configurationNode.getOptions().getSerializers().get(this.typeToken);
      if (typeSerializer == null) {
         throw new ObjectMappingException("No TypeSerializer found for field " + this.field.getName() + " of type " + this.typeToken);
      } else {
         this.handleValue(object, configurationNode, typeSerializer);
      }
   }

   public DefaultFieldData(Field field, String text) {
      this.field = field;
      this.text = text;
      this.typeToken = TypeToken.of(field.getGenericType());
   }

   @Override
   public void handleValue2(Object object, ConfigurationNode configurationNode) throws ObjectMappingException {
      try {
         Object object2 = this.field.get(object);
         if (object2 == null) {
            configurationNode.setValue((java.lang.Object) null);
         } else {
            TypeSerializer typeSerializer = configurationNode.getOptions().getSerializers().get(this.typeToken);
            if (typeSerializer == null) {
               throw new ObjectMappingException("No TypeSerializer found for field " + this.field.getName() + " of type " + this.typeToken);
            }

            typeSerializer.serialize(this.typeToken, object2, configurationNode);
         }

         if (configurationNode instanceof CommentedConfigurationNode && this.text != null && !this.text.isEmpty()) {
            CommentedConfigurationNode commentedConfigurationNode = (CommentedConfigurationNode)configurationNode;
            if (!commentedConfigurationNode.getComment().isPresent()) {
               commentedConfigurationNode.computeCommentedConfigurationNode(this.text);
            }
         }
      } catch (IllegalAccessException illegalAccessException) {
         throw new ObjectMappingException("Unable to serialize field " + this.field.getName(), illegalAccessException);
      }
   }

   public void handleValue(Object object, ConfigurationNode configurationNode, TypeSerializer<?> typeSerializer) throws ObjectMappingException {
      Object object2 = configurationNode.isEnabled2() ? null : typeSerializer.deserialize(this.typeToken, configurationNode);

      try {
         if (object2 == null) {
            Object object3 = this.field.get(object);
            if (object3 != null) {
               this.handleValue2(object, configurationNode);
            }
         } else {
            this.field.set(object, object2);
         }
      } catch (IllegalAccessException illegalAccessException) {
         throw new ObjectMappingException("Unable to deserialize field " + this.field.getName(), illegalAccessException);
      }
   }
}
