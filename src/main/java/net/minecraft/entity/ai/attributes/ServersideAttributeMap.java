package net.minecraft.entity.ai.attributes;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.management.LowerStringMap;

public class ServersideAttributeMap extends BaseAttributeMap {
   public final Map<String, IAttributeInstance> descriptionToAttributeInstanceMap;
   private final Set<IAttributeInstance> attributeInstanceSet = Sets.<IAttributeInstance>newHashSet();

   public ServersideAttributeMap() {
      this.descriptionToAttributeInstanceMap = new LowerStringMap();
   }

   public ModifiableAttributeInstance getAttributeInstance(IAttribute iAttribute) {
      return (ModifiableAttributeInstance)super.getAttributeInstance(iAttribute);
   }

   public Collection<IAttributeInstance> getWatchedAttributes() {
      HashSet hashSet = Sets.newHashSet();

      for (IAttributeInstance iAttributeInstance : this.getAllAttributes()) {
         if (iAttributeInstance.getAttribute().getShouldWatch()) {
            hashSet.add(iAttributeInstance);
         }
      }

      return hashSet;
   }

   @Override
   public IAttributeInstance registerAttribute(IAttribute iAttribute) {
      IAttributeInstance iAttributeInstance = super.registerAttribute(iAttribute);
      if (iAttribute instanceof RangedAttribute && ((RangedAttribute)iAttribute).getDescription() != null) {
         this.descriptionToAttributeInstanceMap.put(((RangedAttribute)iAttribute).getDescription(), iAttributeInstance);
      }

      return iAttributeInstance;
   }

   @Override
   public void onAttributeModified(IAttributeInstance iAttributeInstance) {
      if (iAttributeInstance.getAttribute().getShouldWatch()) {
         this.attributeInstanceSet.add(iAttributeInstance);
      }

      for (IAttribute iAttribute : this.descendantAttributes.get(iAttributeInstance.getAttribute())) {
         ModifiableAttributeInstance modifiableAttributeInstance = this.getAttributeInstance(iAttribute);
         if (modifiableAttributeInstance != null) {
            modifiableAttributeInstance.flagForUpdate();
         }
      }
   }

   @Override
   public IAttributeInstance createAttributeInstance(IAttribute iAttribute) {
      return new ModifiableAttributeInstance(this, iAttribute);
   }

   public ModifiableAttributeInstance getAttributeInstanceByName(String string) {
      IAttributeInstance iAttributeInstance = super.getAttributeInstanceByName(string);
      if (iAttributeInstance == null) {
         iAttributeInstance = (IAttributeInstance)this.descriptionToAttributeInstanceMap.get(string);
      }

      return (ModifiableAttributeInstance)iAttributeInstance;
   }

   public Set<IAttributeInstance> getAttributeInstanceSet() {
      return this.attributeInstanceSet;
   }
}
