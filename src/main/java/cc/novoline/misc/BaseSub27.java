package cc.novoline.misc;

import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.utils.Checks;

public final class BaseSub27<ModuleT extends Module> extends ModuleHolder<ModuleT> {
   private BaseSub27(@NonNull String name, @NonNull ModuleT object) {
      super(name, (ModuleT)object);
   }

   public static <ModuleT extends Module> @NonNull BaseSub27<ModuleT> createBaseSub27(@NonNull String string, @NonNull ModuleT object) {
      Checks.notBlank(string, "name");
      Checks.notNull(object, "module");
      return new BaseSub27<>(string, (ModuleT)object);
   }

   public void setModule(@NonNull ModuleT object) {
      Checks.notNull(object, "module");
      this.module = (ModuleT)object;
   }
}
