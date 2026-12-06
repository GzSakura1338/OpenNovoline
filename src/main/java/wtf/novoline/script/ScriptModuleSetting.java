package wtf.novoline.script;

import java.util.List;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.event.ScriptApi;

public class ScriptModuleSetting {
   public ModuleSetting moduleSetting;

   @ScriptApi
   public long getLong() {
      return this.moduleSetting.getSnappedLong();
   }

   @ScriptApi
   public String getString() {
      return this.moduleSetting.getMode();
   }

   public ScriptModuleSetting(ModuleSetting moduleSetting) {
      this.moduleSetting = moduleSetting;
   }

   @ScriptApi
   public float getFloat() {
      return this.moduleSetting.getSnappedFloat();
   }

   @ScriptApi
   public double getDouble() {
      return this.moduleSetting.getSnappedValue();
   }

   @ScriptApi
   public String getText() {
      return this.moduleSetting.getTextString();
   }

   @ScriptApi
   public boolean getBoolean() {
      return this.moduleSetting.getBoolean();
   }

   @ScriptApi
   public List<String> getList() {
      return this.moduleSetting.getList();
   }

   @ScriptApi
   public int getInteger() {
      return this.moduleSetting.getSnappedInt();
   }
}
