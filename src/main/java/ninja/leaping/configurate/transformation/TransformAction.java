package ninja.leaping.configurate.transformation;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;

@FunctionalInterface
public interface TransformAction {
   @Nullable Object[] visitPath(@NonNull NodePathImpl hasNumber2Impl, @NonNull ConfigurationNode configurationNode);
}
