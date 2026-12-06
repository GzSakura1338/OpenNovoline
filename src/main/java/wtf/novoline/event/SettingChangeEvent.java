package wtf.novoline.event;

import wtf.novoline.module.Module;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.NumberValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;

public class SettingChangeEvent implements Event {
   private NumberValue numberValue;
   private MultiSelectValue<String> multiSelectValue;
   private final SettingType settingType;
   private BooleanValue booleanValue;
   private final Module module;
   private StringValue stringValue;
   private String label;
   private final String settingKey;

   public SettingChangeEvent(Module module, String settingKey, NumberValue numberValue) {
      this.module = module;
      this.settingKey = settingKey;
      this.settingType = SettingType.SLIDER;
      this.numberValue = numberValue;
   }

   public SettingChangeEvent(Module module, String settingKey, StringValue stringValue) {
      this.module = module;
      this.settingKey = settingKey;
      this.settingType = SettingType.COMBOBOX;
      this.stringValue = stringValue;
   }

   public SettingType getSettingType() {
      return this.settingType;
   }

   public StringValue getStringValue() {
      return this.stringValue;
   }

   public String getSettingKey() {
      return this.settingKey;
   }

   public SettingChangeEvent(Module module, String settingKey, BooleanValue booleanValue) {
      this.module = module;
      this.settingKey = settingKey;
      this.settingType = SettingType.CHECKBOX;
      this.booleanValue = booleanValue;
   }

   public String getLabel() {
      return this.label;
   }

   public NumberValue getNumberValue() {
      return this.numberValue;
   }

   public SettingChangeEvent(Module module, String settingKey) {
      this.module = module;
      this.settingKey = settingKey;
      this.settingType = SettingType.COLOR_PICKER;
   }

   public BooleanValue getBooleanValue() {
      return this.booleanValue;
   }

   public MultiSelectValue<String> getMultiSelectValue() {
      return this.multiSelectValue;
   }

   public SettingChangeEvent(Module module, String settingKey, String label, BooleanValue booleanValue) {
      this.module = module;
      this.settingKey = settingKey;
      this.label = label;
      this.settingType = SettingType.CHECKBOX;
      this.booleanValue = booleanValue;
   }

   public SettingChangeEvent(Module module, String settingKey, MultiSelectValue<String> multiSelectValue) {
      this.module = module;
      this.settingKey = settingKey;
      this.settingType = SettingType.SELECTBOX;
      this.multiSelectValue = multiSelectValue;
   }

   public Module getModule() {
      return this.module;
   }
}
