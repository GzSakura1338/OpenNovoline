package wtf.novoline.config;

import java.lang.reflect.Field;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.utils.Checks;
import cc.novoline.misc.Helper49;

public class EnabledStateCopier extends PropertyCopier {
   private EnabledStateCopier(@NonNull String text, @NonNull Field field) {
      super(text, field, null);
   }

   @Override
   public void copy(@NonNull Module module, @NonNull Module module2, boolean flag) throws IllegalAccessException {
      Checks.check(module2.getClass().isAssignableFrom(module.getClass()), "cannot copy value of property from different modules");
      BooleanValue booleanValue = (BooleanValue)this.field.get(module);
      BooleanValue booleanValue2 = (BooleanValue)this.field.get(module2);
      module2.setEnabled(booleanValue.getValue());
   }

   public EnabledStateCopier(String text, Field field, Helper49 helper49) {
      this(text, field);
   }
}
