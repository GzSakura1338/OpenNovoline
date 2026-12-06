package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.LongValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;
import wtf.novoline.module.value.Property;

public final class PropertySerializer implements TypeSerializer<Property<?>> {
   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Property<?> property, @NonNull ConfigurationNode configurationNode) {
      if (property != null && property.getValue() != null) {
         configurationNode.setValue(property.getValue());
      } else {
         configurationNode.setValue((java.lang.Object) null);
      }
   }

   public @Nullable Property<?> deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      switch (configurationNode.getValueType()) {
         case LIST:
            return MultiSelectValue.of((java.util.Collection<MultiSelectValue<?>>)configurationNode.<MultiSelectValue<?>>getList(new MultiSelectListToken(this)));
         case SCALAR:
            Object object = configurationNode.getValue2();
            if (object instanceof CharSequence) {
               return StringValue.createStringValue(object.toString());
            } else if (object instanceof Integer) {
               return IntegerValue.createIntegerValue((Integer)object);
            } else if (object instanceof Double) {
               return DoubleValue.createDoubleValue((Double)object);
            } else if (object instanceof Boolean) {
               return BooleanValue.createBooleanValue((Boolean)object);
            } else if (object instanceof Float) {
               return FloatValue.createFloatValue((Float)object);
            } else if (object instanceof Long) {
               return LongValue.createLongValue((Long)object);
            }
         default:
            return null;
         case MAP:
            throw new ObjectMappingException("Unable to deserialize map property");
      }
   }
}
