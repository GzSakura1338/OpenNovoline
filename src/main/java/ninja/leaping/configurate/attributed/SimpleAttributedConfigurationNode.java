package ninja.leaping.configurate.attributed;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;
import ninja.leaping.configurate.SimpleConfigurationNode;

public class SimpleAttributedConfigurationNode extends SimpleConfigurationNode implements AttributedConfigurationNode {
   private String tagName;
   private final Map<String, String> attributes = new LinkedHashMap();

   public @NonNull SimpleAttributedConfigurationNode mergeValuesFrom(@NonNull ConfigurationNode configurationNode) {
      if (configurationNode instanceof AttributedConfigurationNode) {
         AttributedConfigurationNode attributedConfigurationNode = (AttributedConfigurationNode)configurationNode;
         this.computeBaseSub9(attributedConfigurationNode.getTagName());

         for (Entry entry : attributedConfigurationNode.getAttributes().entrySet()) {
            this.addAttribute((String)entry.getKey(), (String)entry.getValue());
         }
      }

      return (SimpleAttributedConfigurationNode)super.mergeValuesFrom(configurationNode);
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof SimpleAttributedConfigurationNode)) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         SimpleAttributedConfigurationNode simpleAttributedConfigurationNode = (SimpleAttributedConfigurationNode)object;
         return this.tagName.equals(simpleAttributedConfigurationNode.tagName) && this.attributes.equals(simpleAttributedConfigurationNode.attributes);
      }
   }

   public @NonNull SimpleAttributedConfigurationNode computeBaseSub9(@NonNull String string) {
      if (Strings.isNullOrEmpty(string)) {
         throw new IllegalArgumentException("Tag name cannot be null/empty");
      } else {
         this.tagName = string;
         return this;
      }
   }

   public @NonNull SimpleAttributedConfigurationNode getBaseSub9() {
      return this.computeSimpleConfigurationNode((ninja.leaping.configurate.SimpleConfigurationNode) null);
   }

   public static @NonNull SimpleAttributedConfigurationNode root(@NonNull String string, @NonNull ConfigurationOptions configurationOptions) {
      return new SimpleAttributedConfigurationNode(string, null, null, configurationOptions);
   }

   public @NonNull SimpleAttributedConfigurationNode setValue(@Nullable Object object) {
      if (object instanceof AttributedConfigurationNode) {
         AttributedConfigurationNode attributedConfigurationNode = (AttributedConfigurationNode)object;
         this.computeBaseSub9(attributedConfigurationNode.getTagName());
         this.setAttributes(attributedConfigurationNode.getAttributes());
      }

      return (SimpleAttributedConfigurationNode)super.setValue(object);
   }

   public @NonNull SimpleAttributedConfigurationNode getHelper10() {
      return (SimpleAttributedConfigurationNode)super.getHelper10();
   }

   public @NonNull SimpleAttributedConfigurationNode getNode(@NonNull Object... objectArray) {
      return (SimpleAttributedConfigurationNode)super.getNode(objectArray);
   }

   public SimpleAttributedConfigurationNode createNode(Object object) {
      return new SimpleAttributedConfigurationNode("element", object, this, this.getOptions());
   }

   public @NonNull SimpleAttributedConfigurationNode setAttributes(@NonNull Map<String, String> map) {
      for (String string : map.keySet()) {
         if (Strings.isNullOrEmpty(string)) {
            throw new IllegalArgumentException("Attribute name cannot be null/empty");
         }
      }

      this.attributes.clear();
      this.attributes.putAll(map);
      return this;
   }

   @Override
   public @NonNull String getTagName() {
      return this.tagName;
   }

   @Override
   public @NonNull List<? extends SimpleAttributedConfigurationNode> getChildrenList() {
      return (List<? extends SimpleAttributedConfigurationNode>)(List)super.getChildrenList();
   }

   @Override
   public boolean hasAttributes() {
      return !this.attributes.isEmpty();
   }

   @Override
   public @NonNull Map<String, String> getAttributes() {
      return ImmutableMap.copyOf(this.attributes);
   }

   public @Nullable SimpleAttributedConfigurationNode getAttributedConfigurationNode() {
      return (SimpleAttributedConfigurationNode)super.getAttributedConfigurationNode();
   }

   public @NonNull SimpleAttributedConfigurationNode addAttribute(@NonNull String string, @NonNull String string2) {
      if (Strings.isNullOrEmpty(string)) {
         throw new IllegalArgumentException("Attribute name cannot be null/empty");
      } else {
         this.attributes.put(string, string2);
         return this;
      }
   }

   public @NonNull SimpleAttributedConfigurationNode computeSimpleConfigurationNode(@Nullable SimpleConfigurationNode simpleConfigurationNode) {
      SimpleAttributedConfigurationNode simpleAttributedConfigurationNode = new SimpleAttributedConfigurationNode(this.tagName, simpleConfigurationNode, this);
      simpleAttributedConfigurationNode.attributes.putAll(this.attributes);
      return simpleAttributedConfigurationNode;
   }

   public SimpleAttributedConfigurationNode(@NonNull String string, @Nullable Object key, @Nullable SimpleConfigurationNode simpleConfigurationNode, @NonNull ConfigurationOptions configurationOptions) {
      super(key, simpleConfigurationNode, configurationOptions);
      this.computeBaseSub9(string);
   }

   @Override
   public @Nullable String getAttribute(@NonNull String string) {
      return (String)this.attributes.get(string);
   }

   public SimpleAttributedConfigurationNode(@NonNull String string, @Nullable SimpleConfigurationNode parent, @NonNull SimpleConfigurationNode simpleConfigurationNode) {
      super(parent, simpleConfigurationNode);
      this.computeBaseSub9(string);
   }

   @Override
   public int hashCode() {
      int n = super.hashCode();
      n = 31 * n + this.tagName.hashCode();
      return 31 * n + this.attributes.hashCode();
   }

   @Override
   public @NonNull Map<Object, ? extends SimpleAttributedConfigurationNode> getChildrenMap() {
      return (Map<Object, ? extends SimpleAttributedConfigurationNode>)(Map)super.getChildrenMap();
   }

   @Override
   public String toString() {
      return "SimpleAttributedConfigurationNode{super=" + super.toString() + ", tagName=" + this.tagName + ", attributes=" + this.attributes + '}';
   }

   public @NonNull SimpleAttributedConfigurationNode computeAttributedConfigurationNode(@NonNull String string) {
      this.attributes.remove(string);
      return this;
   }
}
