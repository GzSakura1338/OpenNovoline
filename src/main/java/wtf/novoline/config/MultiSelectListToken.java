package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import java.util.List;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.config.PropertySerializer;

public class MultiSelectListToken extends TypeToken<List<MultiSelectValue<?>>> {
   public final PropertySerializer propertySerializer;

   public MultiSelectListToken(PropertySerializer hasValueImpl22) {
      this.propertySerializer = hasValueImpl22;
   }
}
