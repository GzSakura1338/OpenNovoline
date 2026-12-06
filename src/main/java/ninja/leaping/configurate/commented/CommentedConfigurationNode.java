package ninja.leaping.configurate.commented;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ninja.leaping.configurate.ConfigurationNode;

public interface CommentedConfigurationNode extends ConfigurationNode {
   @NotNull
   Optional<String> getComment();

   @NotNull
   CommentedConfigurationNode getHelper10();

   @NotNull
   @Override
   Map<Object, ? extends CommentedConfigurationNode> getChildrenMap();

   @NotNull
   CommentedConfigurationNode getNode(@NotNull Object... objectArray);

   @Nullable
   CommentedConfigurationNode getAttributedConfigurationNode();

   @NotNull
   CommentedConfigurationNode mergeValuesFrom(@NotNull ConfigurationNode configurationNode);

   @NotNull
   @Override
   List<? extends CommentedConfigurationNode> getChildrenList();

   @NotNull
   CommentedConfigurationNode getBaseSub9();

   @NotNull
   CommentedConfigurationNode computeCommentedConfigurationNode(@Nullable String string);

   @NotNull
   CommentedConfigurationNode setValue(@Nullable Object object);
}
