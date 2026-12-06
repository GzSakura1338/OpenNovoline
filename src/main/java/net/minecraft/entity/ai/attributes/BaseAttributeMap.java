package net.minecraft.entity.ai.attributes;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.server.management.LowerStringMap;

public abstract class BaseAttributeMap {
   public final Map<String, IAttributeInstance> attributesByName;
   public final Map<IAttribute, IAttributeInstance> attributes = Maps.<IAttribute, IAttributeInstance>newHashMap();
   public final Multimap<IAttribute, IAttribute> descendantAttributes;

   public BaseAttributeMap() {
      this.attributesByName = new LowerStringMap();
      this.descendantAttributes = HashMultimap.create();
   }

   public IAttributeInstance registerAttribute(IAttribute iAttribute) {
      if (this.attributesByName.containsKey(iAttribute.getAttributeUnlocalizedName())) {
         throw new IllegalArgumentException("Attribute is already registered!");
      } else {
         IAttributeInstance iAttributeInstance = this.createAttributeInstance(iAttribute);
         this.attributesByName.put(iAttribute.getAttributeUnlocalizedName(), iAttributeInstance);
         this.attributes.put(iAttribute, iAttributeInstance);

         for (IAttribute parentAttribute = iAttribute.getParentAttribute(); parentAttribute != null; parentAttribute = parentAttribute.getParentAttribute()) {
            this.descendantAttributes.put(parentAttribute, iAttribute);
         }

         return iAttributeInstance;
      }
   }

   public IAttributeInstance getAttributeInstance(IAttribute iAttribute) {
      return (IAttributeInstance)this.attributes.get(iAttribute);
   }

   public void applyAttributeModifiers(Multimap<String, AttributeModifier> multimap) {
      for (Entry entry : multimap.entries()) {
         IAttributeInstance iAttributeInstance = this.getAttributeInstanceByName((String)entry.getKey());
         if (iAttributeInstance != null) {
            iAttributeInstance.removeModifier((AttributeModifier)entry.getValue());
            iAttributeInstance.applyModifier((AttributeModifier)entry.getValue());
         }
      }
   }

   public void removeAttributeModifiers(Multimap<String, AttributeModifier> multimap) {
      for (Entry entry : multimap.entries()) {
         IAttributeInstance iAttributeInstance = this.getAttributeInstanceByName((String)entry.getKey());
         if (iAttributeInstance != null) {
            iAttributeInstance.removeModifier((AttributeModifier)entry.getValue());
         }
      }
   }

   public void onAttributeModified(IAttributeInstance iAttributeInstance) {
   }

   public Collection<IAttributeInstance> getAllAttributes() {
      return this.attributesByName.values();
   }

   public IAttributeInstance getAttributeInstanceByName(String string) {
      return (IAttributeInstance)this.attributesByName.get(string);
   }

   public abstract IAttributeInstance createAttributeInstance(IAttribute iAttribute);
}
