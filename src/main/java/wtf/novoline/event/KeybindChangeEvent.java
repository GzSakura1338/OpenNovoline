package wtf.novoline.event;

import wtf.novoline.module.Module;

public class KeybindChangeEvent implements Event {
   private final String settingKey;
   private final int keyCode;
   private final Module module;

   public Module getModule() {
      return this.module;
   }

   public KeybindChangeEvent(Module module, int keyCode, String settingKey) {
      this.module = module;
      this.keyCode = keyCode;
      this.settingKey = settingKey;
   }

   public String getSettingKey() {
      return this.settingKey;
   }

   public int getKeyCode() {
      return this.keyCode;
   }
}
