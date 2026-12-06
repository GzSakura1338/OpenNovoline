package ninja.leaping.configurate.commented;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;
import ninja.leaping.configurate.SimpleConfigurationNode;

public class SimpleCommentedConfigurationNode extends SimpleConfigurationNode implements CommentedConfigurationNode {
   private String comment = null;

   @Override
   public @NonNull Map<Object, ? extends SimpleCommentedConfigurationNode> getChildrenMap() {
      return (Map<Object, ? extends SimpleCommentedConfigurationNode>)(Map)super.getChildrenMap();
   }

   public @NonNull SimpleCommentedConfigurationNode computeSimpleConfigurationNode(@Nullable SimpleConfigurationNode simpleConfigurationNode) {
      SimpleCommentedConfigurationNode simpleCommentedConfigurationNode = new SimpleCommentedConfigurationNode(simpleConfigurationNode, this);
      simpleCommentedConfigurationNode.comment = this.comment;
      return simpleCommentedConfigurationNode;
   }

   public @NonNull SimpleCommentedConfigurationNode getBaseSub9() {
      return this.computeSimpleConfigurationNode((ninja.leaping.configurate.SimpleConfigurationNode) null);
   }

   public SimpleCommentedConfigurationNode createNode(Object object) {
      return new SimpleCommentedConfigurationNode(object, this, this.getOptions());
   }

   public @Nullable SimpleCommentedConfigurationNode getAttributedConfigurationNode() {
      return (SimpleCommentedConfigurationNode)super.getAttributedConfigurationNode();
   }

   @Override
   public @NonNull List<? extends SimpleCommentedConfigurationNode> getChildrenList() {
      return (List<? extends SimpleCommentedConfigurationNode>)(List)super.getChildrenList();
   }

   public @NonNull SimpleCommentedConfigurationNode mergeValuesFrom(@NonNull ConfigurationNode configurationNode) {
      if (configurationNode instanceof CommentedConfigurationNode) {
         Optional comment = ((CommentedConfigurationNode)configurationNode).getComment();
         if (this.comment == null && comment.isPresent()) {
            this.comment = (String)comment.get();
         }
      }

      return (SimpleCommentedConfigurationNode)super.mergeValuesFrom(configurationNode);
   }

   public @NonNull SimpleCommentedConfigurationNode computeCommentedConfigurationNode(@Nullable String string) {
      this.run();
      this.comment = string;
      return this;
   }

   public static @NonNull SimpleCommentedConfigurationNode root(@NonNull ConfigurationOptions configurationOptions) {
      return new SimpleCommentedConfigurationNode(null, null, configurationOptions);
   }

   public SimpleCommentedConfigurationNode(@Nullable Object key, @Nullable SimpleConfigurationNode simpleConfigurationNode, @NonNull ConfigurationOptions configurationOptions) {
      super(key, simpleConfigurationNode, configurationOptions);
   }

   @Override
   public String toString() {
      return "SimpleCommentedConfigurationNode{super=" + super.toString() + ", comment=" + this.comment + '}';
   }

   @Override
   public @NonNull Optional<String> getComment() {
      return Optional.ofNullable(this.comment);
   }

   public @NonNull SimpleCommentedConfigurationNode getNode(@NonNull Object... objectArray) {
      return (SimpleCommentedConfigurationNode)super.getNode(objectArray);
   }

   @Override
   public int hashCode() {
      int n = super.hashCode();
      int n2 = 108;
      return 31 * n + Objects.hashCode(this.comment);
   }

   public @NonNull SimpleCommentedConfigurationNode setValue(@Nullable Object object) {
      if (object instanceof CommentedConfigurationNode && ((CommentedConfigurationNode)object).getComment().isPresent()) {
         this.computeCommentedConfigurationNode((String)((CommentedConfigurationNode)object).getComment().get());
      }

      return (SimpleCommentedConfigurationNode)super.setValue(object);
   }

   public @NonNull SimpleCommentedConfigurationNode getHelper10() {
      return (SimpleCommentedConfigurationNode)super.getHelper10();
   }

   public SimpleCommentedConfigurationNode(@Nullable SimpleConfigurationNode parent, @NonNull SimpleConfigurationNode simpleConfigurationNode) {
      super(parent, simpleConfigurationNode);
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof SimpleCommentedConfigurationNode)) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         SimpleCommentedConfigurationNode simpleCommentedConfigurationNode = (SimpleCommentedConfigurationNode)object;
         return Objects.equals(this.comment, simpleCommentedConfigurationNode.comment);
      }
   }
}
