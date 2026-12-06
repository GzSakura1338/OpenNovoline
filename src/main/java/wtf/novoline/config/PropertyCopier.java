package wtf.novoline.config;

import java.lang.reflect.Field;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.value.Property;
import wtf.novoline.utils.Checks;
import cc.novoline.misc.Helper49;

public class PropertyCopier {
   public final @NonNull Field field;
   public final @NonNull String text;

   private PropertyCopier(@NonNull String text, @NonNull Field field) {
      this.text = text;
      this.field = field;
   }

   public void copy(@NonNull Module module, @NonNull Module module2, boolean flag) throws IllegalAccessException {
      Checks.check(module2.getClass().isAssignableFrom(module.getClass()), "cannot copy value of property from different modules");
      Property property = (Property)this.field.get(module);
      Property property2 = (Property)this.field.get(module2);
      property2.setValue(property.getValue());
   }

   public PropertyCopier(String text, Field field, Helper49 helper49) {
      this(text, field);
   }
}
