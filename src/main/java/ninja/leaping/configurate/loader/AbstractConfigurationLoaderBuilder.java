package ninja.leaping.configurate.loader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.Callable;
import net.optifine.shaders.ProgramStage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ninja.leaping.configurate.ConfigurationOptions;
import ninja.leaping.configurate.loader.AbstractConfigurationLoader;
import ninja.leaping.configurate.loader.AtomicFiles;

public abstract class AbstractConfigurationLoaderBuilder<T extends AbstractConfigurationLoaderBuilder> {
   @Nullable
   public Callable<BufferedWriter> callable;
   @NotNull
   public ConfigurationOptions configurationOptions;
   @Nullable
   public Callable<BufferedReader> callable2;
   @NotNull
   public ProgramStage programStage = ProgramStage.PRESERVE;

   @NotNull
   private T getAbstractConfigurationLoaderBuilder() {
      return (T)this;
   }

   @Nullable
   public Callable<BufferedReader> getCallable() {
      return this.callable2;
   }

   public AbstractConfigurationLoaderBuilder() {
      this.configurationOptions = ConfigurationOptions.defaults();
   }

   @NotNull
   public abstract AbstractConfigurationLoader getAbstractConfigurationLoaderSub();

   @NotNull
   public T computeAbstractConfigurationLoaderBuilder(@NotNull ConfigurationOptions configurationOptions) {
      this.configurationOptions = (ConfigurationOptions)Objects.requireNonNull(configurationOptions, "defaultOptions");
      return this.getAbstractConfigurationLoaderBuilder();
   }

   @NotNull
   public T computeAbstractConfigurationLoaderBuilder(@Nullable Callable<BufferedWriter> callable) {
      this.callable = callable;
      return this.getAbstractConfigurationLoaderBuilder();
   }

   @Deprecated
   public boolean isEnabled() {
      return this.programStage == ProgramStage.PRESERVE;
   }

   @NotNull
   public T computeAbstractConfigurationLoaderBuilder(@NotNull Path path) {
      Path path2 = ((Path)Objects.requireNonNull(path, "path")).toAbsolutePath();
      this.callable2 = () -> Files.newBufferedReader(path2, StandardCharsets.UTF_8);
      this.callable = AtomicFiles.createAtomicWriterFactory(path2, StandardCharsets.UTF_8);
      return this.getAbstractConfigurationLoaderBuilder();
   }

   @Nullable
   public Callable<BufferedWriter> getCallable2() {
      return this.callable;
   }

   @NotNull
   public T computeAbstractConfigurationLoaderBuilder2(@Nullable Callable<BufferedReader> callable) {
      this.callable2 = callable;
      return this.getAbstractConfigurationLoaderBuilder();
   }

   @Deprecated
   @NotNull
   public T computeAbstractConfigurationLoaderBuilder(boolean flag) {
      this.programStage = flag ? ProgramStage.PRESERVE : ProgramStage.PRESET;
      return this.getAbstractConfigurationLoaderBuilder();
   }

   @NotNull
   public T computeAbstractConfigurationLoaderBuilder(@NotNull URL url) {
      Objects.requireNonNull(url, "url");
      this.callable2 = () -> new BufferedReader(new InputStreamReader(url.openConnection().getInputStream(), StandardCharsets.UTF_8));
      return this.getAbstractConfigurationLoaderBuilder();
   }

   @NotNull
   public ProgramStage getProgramStage() {
      return this.programStage;
   }

   @NotNull
   public ConfigurationOptions getConfigurationOptions() {
      return this.configurationOptions;
   }

   @NotNull
   public T computeAbstractConfigurationLoaderBuilder(@NotNull File file) {
      return this.computeAbstractConfigurationLoaderBuilder(((File)Objects.requireNonNull(file, "file")).toPath());
   }

   @NotNull
   public T computeAbstractConfigurationLoaderBuilder(@NotNull ProgramStage programStage) {
      this.programStage = (ProgramStage)Objects.requireNonNull(programStage, "mode");
      return this.getAbstractConfigurationLoaderBuilder();
   }
}
