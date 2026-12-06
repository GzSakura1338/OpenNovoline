package ninja.leaping.configurate.loader;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.NoSuchFileException;
import java.util.concurrent.Callable;
import net.optifine.shaders.ProgramStage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;

public abstract class AbstractConfigurationLoader<NodeType extends ConfigurationNode> implements ConfigurationLoader<NodeType> {
   public static final Splitter LINE_SPLITTER = Splitter.on("\n");
   public static final String TEXT = System.lineSeparator();
   @NotNull
   private final ProgramStage programStage;
   @NotNull
   private final CommentHandler[] commentHandlers;
   public static final String CONSTANT__ = "\n";
   @Nullable
   public final Callable<BufferedReader> source;
   @Nullable
   public final Callable<BufferedWriter> sink;
   @NotNull
   private final ConfigurationOptions defaultOptions;
   private static int intValue;

   public abstract void loadInternal(NodeType nodeType, BufferedReader bufferedReader) throws IOException;

   public static void handleNumber(int n) {
      intValue = n;
   }

   static {
      handleNumber(70);
   }

   @NotNull
   @Override
   public ConfigurationOptions getDefaultOptions() {
      return this.defaultOptions;
   }

   public abstract void saveInternal(ConfigurationNode configurationNode, Writer writer) throws IOException;

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Override
   public void save(@NotNull ConfigurationNode configurationNode) throws IOException {
      if (this.sink == null) {
         throw new IOException("No sink present to write to!");
      } else {
         try {
            Writer writer = (Writer)this.sink.call();
            Throwable throwable = null;
            boolean flag = false /* VF: Semaphore variable */;

            try {
               flag = true;
               this.writeHeaderInternal(writer);
               if (this.programStage != ProgramStage.NONE) {
                  String header = configurationNode.getOptions().getHeader();
                  if (header != null && !header.isEmpty()) {
                     for (String string : this.getDefaultCommentHandler().toComment(ImmutableList.<String>copyOf(LINE_SPLITTER.split(header)))) {
                        writer.write(string);
                        writer.write(TEXT);
                     }

                     writer.write(TEXT);
                  }
               }

               this.saveInternal(configurationNode, writer);
               flag = false;
            } catch (Throwable throwable2) {
               throwable = throwable2;
               throw throwable2;
            } finally {
               if (flag) {
                  if (writer != null) {
                     if (throwable != null) {
                        try {
                           writer.close();
                        } catch (Throwable throwable3) {
                           throwable.addSuppressed(throwable3);
                        }
                     } else {
                        writer.close();
                     }
                  }
               }
            }

            if (writer != null) {
               writer.close();
            }
         } catch (Exception exception) {
            if (exception instanceof IOException) {
               throw (IOException)exception;
            } else {
               throw new IOException(exception);
            }
         }
      }
   }

   @NotNull
   public CommentHandler getDefaultCommentHandler() {
      return this.commentHandlers[0];
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @NotNull
   @Override
   public NodeType computeConfigurationNode(@NotNull ConfigurationOptions configurationOptions) throws IOException {
      if (this.source == null) {
         throw new IOException("No source present to read from!");
      } else {
         try {
            BufferedReader bufferedReader = (BufferedReader)this.source.call();
            Throwable throwable = null;
            boolean flag = false /* VF: Semaphore variable */;

            ConfigurationNode configurationNode;
            try {
               flag = true;
               if (this.programStage == ProgramStage.PRESERVE || this.programStage == ProgramStage.NONE) {
                  String string = CommentHandlers.extractComment(bufferedReader, this.commentHandlers);
                  if (string != null && string.length() > 0) {
                     configurationOptions = configurationOptions.withHeader(string);
                  }
               }

               ConfigurationNode configurationNode2 = this.computeConfigurationNode2(configurationOptions);
               this.loadInternal((NodeType)configurationNode2, bufferedReader);
               configurationNode = configurationNode2;
               flag = false;
            } catch (Throwable throwable2) {
               throwable = throwable2;
               throw throwable2;
            } finally {
               if (flag) {
                  if (bufferedReader != null) {
                     if (throwable != null) {
                        try {
                           bufferedReader.close();
                        } catch (Throwable throwable3) {
                           throwable.addSuppressed(throwable3);
                        }
                     } else {
                        bufferedReader.close();
                     }
                  }
               }
            }

            if (bufferedReader != null) {
               bufferedReader.close();
            }

            return (NodeType)configurationNode;
         } catch (NoSuchFileException | FileNotFoundException object) {
            return this.computeConfigurationNode2(configurationOptions);
         } catch (Exception exception) {
            if (exception instanceof IOException) {
               throw (IOException)exception;
            } else {
               throw new IOException(exception);
            }
         }
      }
   }

   @Override
   public final boolean isEnabled() {
      return this.source != null;
   }

   public void writeHeaderInternal(Writer writer) throws IOException {
   }

   public AbstractConfigurationLoader(@NotNull AbstractConfigurationLoaderBuilder<?> callableHolder, @NotNull CommentHandler[] commentHandlers) {
      this.source = callableHolder.getCallable();
      this.sink = callableHolder.getCallable2();
      this.programStage = callableHolder.getProgramStage();
      this.commentHandlers = commentHandlers;
      this.defaultOptions = callableHolder.getConfigurationOptions();
   }

   @Override
   public final boolean isEnabled2() {
      return this.sink != null;
   }
}
