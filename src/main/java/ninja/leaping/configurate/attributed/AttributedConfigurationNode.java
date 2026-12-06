package ninja.leaping.configurate.attributed;

import java.util.List;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;

public interface AttributedConfigurationNode extends ConfigurationNode {
   @Override
   @NonNull List<? extends AttributedConfigurationNode> getChildrenList();

   @NonNull AttributedConfigurationNode getNode(@NonNull Object... objectArray);

   @NonNull AttributedConfigurationNode addAttribute(@NonNull String string, @NonNull String string2);

   @Nullable String getAttribute(@NonNull String string);

   @NonNull String getTagName();

   @Override
   @NonNull Map<Object, ? extends AttributedConfigurationNode> getChildrenMap();

   boolean hasAttributes();

   @NonNull AttributedConfigurationNode getBaseSub9();

   @NonNull AttributedConfigurationNode computeBaseSub9(@NonNull String string);

   @NonNull AttributedConfigurationNode mergeValuesFrom(@NonNull ConfigurationNode configurationNode);

   @NonNull AttributedConfigurationNode setValue(@Nullable Object object);

   @NonNull AttributedConfigurationNode setAttributes(@NonNull Map<String, String> map);

   @Nullable AttributedConfigurationNode getAttributedConfigurationNode();

   @NonNull AttributedConfigurationNode computeAttributedConfigurationNode(@NonNull String string);

   @NonNull AttributedConfigurationNode getHelper10();

   @NonNull Map<String, String> getAttributes();
}
