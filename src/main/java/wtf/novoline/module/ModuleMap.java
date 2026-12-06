package wtf.novoline.module;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.utils.NovolineException;

public final class ModuleMap extends Object2ObjectArrayMap<String, ModuleHolder<?>> {
   public <ModuleT extends Module> ModuleT getByName(@Nullable String string) {
      return this.getByName(string, true);
   }

   public ModuleMap() {
   }

   public <ModuleT extends Module> ModuleT get(@NotNull Class<? extends ModuleT> clazz) {
      return (ModuleT)this.entrySet()
         .stream()
         .filter(entry -> ((ModuleHolder)entry.getValue()).getModule().getClass() == clazz)
         .findFirst()
         .map(java.util.Map.Entry::getValue)
         .map(ModuleHolder::getModule)
         .orElseThrow(() -> new NovolineException("Module " + clazz.getCanonicalName() + " is not registered!"));
   }

   @NotNull
   public <ModuleT extends Module> ModuleHolder<ModuleT> getHolder(@NotNull Class<? extends ModuleT> clazz) {
      return (ModuleHolder<ModuleT>)this.entrySet()
         .stream()
         .filter(entry -> ((ModuleHolder)entry.getValue()).getModule().getClass() == clazz)
         .findFirst()
         .map(java.util.Map.Entry::getValue)
         .orElseThrow(() -> new NovolineException("Module " + clazz.getCanonicalName() + " is not registered!"));
   }

   public ModuleMap(int arg0) {
      super(arg0);
   }

   @NotNull
   public List<Module> getByCategory(ModuleCategory moduleCategory) {
      return (List<Module>)this.values()
         .stream()
         .filter(moduleHolder -> moduleHolder.getModule().getModuleCategory().equals(moduleCategory))
         .map(ModuleHolder::getModule)
         .collect(Collectors.toCollection(ObjectArrayList::new));
   }

   public ModuleMap(Object2ObjectMap<String, ModuleHolder<?>> arg0) {
      super(arg0);
   }

   public <ModuleT extends Module> ModuleT getByName(@Nullable String string, boolean flag) {
      if (StringUtils.isBlank(string)) {
         return null;
      } else {
         Stream<ModuleHolder<?>> stream = this.values().stream();
         if (flag) {
            stream = stream.filter(moduleHolder -> moduleHolder.getModule().getName().equalsIgnoreCase(string));
         } else {
            stream = stream.filter(moduleHolder2 -> moduleHolder2.getModule().getName().equals(string));
         }

         return (ModuleT)stream.findAny().map(ModuleHolder::getModule).orElse(null);
      }
   }
}
