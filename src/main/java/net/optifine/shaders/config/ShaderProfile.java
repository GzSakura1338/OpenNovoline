package net.optifine.shaders.config;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ShaderProfile {
   private String name = null;
   private Map<String, String> mapOptionValues = new HashMap();
   private Set<String> disabledPrograms = new HashSet();

   public String getName() {
      return this.name;
   }

   public void applyOptionValues(ShaderOption[] shaderOptionArray) {
      ShaderOption[] shaderOptionArray2 = shaderOptionArray;
      int n = shaderOptionArray.length;
      int n2 = 0;

      for (boolean flag = true; n2 < n; n2++) {
         ShaderOption shaderOption = shaderOptionArray2[n2];
         String name = shaderOption.getName();
         String string = (String)this.mapOptionValues.get(name);
         if (string != null) {
            shaderOption.setValue(string);
         }
      }
   }

   public String getValue(String string) {
      return (String)this.mapOptionValues.get(string);
   }

   public String[] getOptions() {
      Set set = this.mapOptionValues.keySet();
      return (String[])set.toArray(new String[set.size()]);
   }

   public void addOptionValues(ShaderProfile shaderProfile) {
      if (shaderProfile != null) {
         this.mapOptionValues.putAll(shaderProfile.mapOptionValues);
      }
   }

   public Collection<String> getDisabledPrograms() {
      return new HashSet(this.disabledPrograms);
   }

   public void addOptionValue(String string, String string2) {
      this.mapOptionValues.put(string, string2);
   }

   public void removeDisabledProgram(String string) {
      this.disabledPrograms.add(string);
   }

   public boolean isProgramDisabled(String string) {
      return this.disabledPrograms.contains(string);
   }

   public void addDisabledPrograms(Collection<String> collection) {
      this.disabledPrograms.addAll(collection);
   }

   public ShaderProfile(String name) {
      this.name = name;
   }
}
