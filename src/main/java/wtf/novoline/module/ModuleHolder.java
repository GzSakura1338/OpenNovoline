package wtf.novoline.module;

import com.google.common.reflect.TypeToken;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.module.Module;

public abstract class ModuleHolder<ModuleT extends Module> implements Cloneable {
   public ModuleT module;
   public final String name;
   public TypeToken<ModuleT> typeToken;

   public String toString() {
      return "ModuleHolder{name='" + this.name + '\'' + ", module=" + this.module + '}';
   }

   public Object clone() throws CloneNotSupportedException {
      return super.clone();
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   public ModuleHolder(@NotNull String name, @NotNull ModuleT object) {
      this.name = name;
      this.module = (ModuleT)object;
   }

   @NotNull
   public TypeToken<ModuleT> getTypeToken() {
      return this.typeToken != null ? this.typeToken : (this.typeToken = (TypeToken<ModuleT>)TypeToken.of(this.module.getClass()));
   }

   @NotNull
   public ModuleT getModule() {
      return this.module;
   }
}
