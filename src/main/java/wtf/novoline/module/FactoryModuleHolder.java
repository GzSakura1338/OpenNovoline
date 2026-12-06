package wtf.novoline.module;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.BiFunction;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.config.PropertyObjectMapper;
import wtf.novoline.config.PropertyCopier;
import wtf.novoline.config.EnabledStateCopier;
import wtf.novoline.utils.Checks;

public final class FactoryModuleHolder<ModuleT extends Module> extends ModuleHolder<ModuleT> {
   private final @NonNull ModuleManager moduleManager;
   private final @NonNull ModuleFactory<ModuleT> factory;
   private final @NonNull Map<@NonNull String, @NonNull PropertyCopier> properties;

   private Map<String, PropertyCopier> collectProperties() {
      Object2ObjectArrayMap object2ObjectArrayMap = new Object2ObjectArrayMap();
      Class clazz = this.module.getClass();
      Field[] declaredFields = Module.class.getDeclaredFields();
      int n = declaredFields.length;
      boolean flag = true;

      for (int i = 0; i < n; i++) {
         Field field = declaredFields[i];
         this.addProperty(
            object2ObjectArrayMap,
            field,
            (string, field2) -> (PropertyCopier)(string.equalsIgnoreCase("enabled") ? new EnabledStateCopier(string, field2, null) : new PropertyCopier(string, field2, null))
         );
      }

      for (Field field3 : clazz.getDeclaredFields()) {
         this.addProperty(object2ObjectArrayMap, field3, (string2, field4) -> new PropertyCopier(string2, field4, null));
      }

      return object2ObjectArrayMap;
   }

   public @NonNull ModuleT createModule() {
      return this.factory.create(this.moduleManager);
   }

   private void addProperty(Map<@NonNull String, @NonNull PropertyCopier> map, @NonNull Field field, @NonNull BiFunction<String, Field, PropertyCopier> biFunction) {
      ConfigKey configKey = (ConfigKey)field.getAnnotation(ConfigKey.class);
      boolean flag = false;
      if (configKey != null) {
         field.setAccessible(true);
         String string = PropertyObjectMapper.createText(field, configKey);
         PropertyCopier fieldHolder = (PropertyCopier)biFunction.apply(string, field);
         map.put(string, fieldHolder);
      }
   }

   public @NonNull Map<@NonNull String, @NonNull PropertyCopier> getProperties() {
      return this.properties;
   }

   private FactoryModuleHolder(@NonNull ModuleManager moduleManager, @NonNull String name, @NonNull ModuleFactory<ModuleT> moduleFactory) {
      super(name, (ModuleT)moduleFactory.create(moduleManager));
      this.moduleManager = moduleManager;
      this.factory = moduleFactory;
      this.properties = this.collectProperties();
   }

   public static <ModuleT extends Module> @NonNull FactoryModuleHolder<ModuleT> create(
      @NonNull ModuleManager moduleManager, @NonNull String string, @NonNull ModuleFactory<ModuleT> moduleFactory
   ) {
      Checks.notNull(moduleManager, "module manager");
      Checks.notBlank(string, "name");
      Checks.notNull(moduleFactory, "module creator");
      return new FactoryModuleHolder<>(moduleManager, string, moduleFactory);
   }
}
