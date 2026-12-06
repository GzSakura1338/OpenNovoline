package wtf.novoline.config;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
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
import ninja.leaping.configurate.ValueType;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;
import wtf.novoline.module.value.Property;
import ninja.leaping.configurate.objectmapping.DefaultFieldData;

public final class PropertyFieldData extends DefaultFieldData {
   private void handleValue(@NonNull Object object, @NonNull Field field, Object object2) throws ObjectMappingException, IllegalAccessException {
      Property property = this.computeProperty(field, object);
      Object object3 = ((Property)object2).getValue();

      try {
         this.handleProperty(property, object3);
      } catch (ClassCastException classCastException) {
         try {
            this.handleProperty2(property, Objects.requireNonNull(object3));
         } catch (Throwable throwable) {
            throw new ObjectMappingException("Cannot update value", throwable);
         }
      } catch (Throwable throwable2) {
         throw new ObjectMappingException("Cannot update value", throwable2);
      }
   }

   private Property<?> computeProperty(@NonNull Field field, @NonNull Object object) throws IllegalAccessException {
      return (Property<?>)field.get(object);
   }

   private void handleProperty2(@NonNull Property property, @NonNull Object object) throws Throwable {
      if (property instanceof IntegerValue) {
         this.handleProperty(property, ((Number)object).intValue());
      } else if (property instanceof DoubleValue) {
         this.handleProperty(property, ((Number)object).doubleValue());
      } else if (property instanceof FloatValue) {
         this.handleProperty(property, ((Number)object).floatValue());
      } else if (property instanceof LongValue) {
         this.handleProperty(property, ((Number)object).longValue());
      } else if (property instanceof StringValue) {
         this.handleProperty(property, object.toString());
      } else if (property instanceof MultiSelectValue) {
         this.handleProperty(property, new ObjectArrayList<>(new Object[]{object}));
      } else if (property instanceof BooleanValue) {
         if (object instanceof Number) {
            this.handleProperty(property, ((Number)object).shortValue() > 0);
            return;
         }

         throw new ObjectMappingException();
      }
   }

   public PropertyFieldData(Field field, String text) {
      super(field, text);
   }

   @Override
   public void handleValue(Object object, ConfigurationNode configurationNode, TypeSerializer<?> typeSerializer) throws ObjectMappingException {
      try {
         if (configurationNode.getValueType() == ValueType.LIST) {
            Property property = this.computeProperty(this.field, object);
            List list = (List)configurationNode.getValue2();
            ObjectArrayList objectArrayList = list != null ? new ObjectArrayList(list) : new ObjectArrayList();
            this.handleProperty(property, objectArrayList);
         } else {
            Object object2 = configurationNode.isEnabled2() ? null : typeSerializer.deserialize(this.typeToken, configurationNode);
            if (object2 == null) {
               Object object3 = this.field.get(object);
               if (object3 != null) {
                  this.handleValue2(object, configurationNode);
               }
            } else {
               this.handleValue(object, this.field, object2);
            }
         }
      } catch (IllegalAccessException illegalAccessException) {
         throw new ObjectMappingException("Unable to deserialize field " + this.field.getName(), illegalAccessException);
      }
   }

   private void handleProperty(@NonNull Property property, @Nullable Object object) {
      property.setValue(object);
   }
}
