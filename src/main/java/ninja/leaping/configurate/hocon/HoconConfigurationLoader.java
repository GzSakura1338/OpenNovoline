package ninja.leaping.configurate.hocon;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigList;
import com.typesafe.config.ConfigObject;
import com.typesafe.config.ConfigOrigin;
import com.typesafe.config.ConfigOriginFactory;
import com.typesafe.config.ConfigParseOptions;
import com.typesafe.config.ConfigRenderOptions;
import com.typesafe.config.ConfigValue;
import com.typesafe.config.ConfigValueFactory;
import com.typesafe.config.ConfigValueType;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Pattern;
import org.jetbrains.annotations.NotNull;
import cc.novoline.synthetic.ImmutableSetCall;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;
import ninja.leaping.configurate.commented.CommentedConfigurationNode;
import ninja.leaping.configurate.commented.SimpleCommentedConfigurationNode;
import ninja.leaping.configurate.loader.AbstractConfigurationLoader;
import ninja.leaping.configurate.loader.CommentHandler;
import ninja.leaping.configurate.loader.CommentHandlers;

public class HoconConfigurationLoader extends AbstractConfigurationLoader<CommentedConfigurationNode> {
   public static final Pattern CRLF_MATCH = Pattern.compile("\r?");
   private static final ConfigRenderOptions DEFAULT_RENDER_OPTIONS = ConfigRenderOptions.defaults().setOriginComments(false).setJson(false);
   private static final ConfigOrigin CONFIGURATE_ORIGIN = ConfigOriginFactory.newSimple("configurate-hocon");
   private static final Constructor<? extends ConfigValue> CONFIG_OBJECT_CONSTRUCTOR;
   private static final Constructor<? extends ConfigValue> CONFIG_LIST_CONSTRUCTOR;
   private final ConfigRenderOptions render;
   private final ConfigParseOptions parse;

   @NotNull
   public static HoconConfigurationLoaderBuilder createHoconConfigurationLoaderBuilder() {
      return new HoconConfigurationLoaderBuilder();
   }

   public void loadInternal(CommentedConfigurationNode commentedConfigurationNode, BufferedReader bufferedReader) throws IOException {
      Config config = ConfigFactory.parseReader(bufferedReader, this.parse);
      config = config.resolve();

      for (Entry entry : config.root().entrySet()) {
         readConfigValue((ConfigValue)entry.getValue(), commentedConfigurationNode.getNode(entry.getKey()));
      }
   }

   @Override
   public void saveInternal(ConfigurationNode configurationNode, Writer writer) throws IOException {
      if (!configurationNode.isEnabled4()) {
         if (configurationNode.getValue2() == null) {
            writer.write(AbstractConfigurationLoader.TEXT);
         } else {
            throw new IOException("HOCON cannot write nodes not in map format!");
         }
      } else {
         ConfigValue configValue = fromValue(configurationNode);
         String string = configValue.render(this.render);
         writer.write(string);
      }
   }

   public static ConfigValue newConfigObject(Map<String, ConfigValue> map) {
      try {
         return (ConfigValue)CONFIG_OBJECT_CONSTRUCTOR.newInstance(CONFIGURATE_ORIGIN, map);
      } catch (IllegalAccessException | InvocationTargetException | InstantiationException object) {
         throw new RuntimeException(object);
      }
   }

   private static void readConfigValue(ConfigValue configValue, CommentedConfigurationNode commentedConfigurationNode) {
      if (!configValue.origin().comments().isEmpty()) {
         commentedConfigurationNode.computeCommentedConfigurationNode(CRLF_MATCH.matcher(Joiner.on('\n').join(configValue.origin().comments())).replaceAll(""));
      }

      switch (HoconConfigurationLoader.SwitchMap1.$SwitchMap$com$typesafe$config$ConfigValueType[configValue.valueType().ordinal()]) {
         case 1:
            if (((ConfigObject)configValue).isEmpty()) {
               commentedConfigurationNode.setValue(ImmutableMap.of());
            } else {
               for (Entry entry : ((ConfigObject)configValue).entrySet()) {
                  readConfigValue((ConfigValue)entry.getValue(), commentedConfigurationNode.getNode(entry.getKey()));
               }
            }
            break;
         case 2:
            if (((ConfigList)configValue).isEmpty()) {
               commentedConfigurationNode.setValue(ImmutableList.of());
            } else {
               ConfigList configList = (ConfigList)configValue;

               for (int i = 0; i < configList.size(); i++) {
                  readConfigValue((ConfigValue)configList.get(i), commentedConfigurationNode.getNode(i));
               }
            }
            break;
         case 3:
            return;
         default:
            commentedConfigurationNode.setValue(configValue.unwrapped());
      }
   }

   private HoconConfigurationLoader(HoconConfigurationLoaderBuilder baseSub68) {
      super(baseSub68, new CommentHandler[]{CommentHandlers.HASH, CommentHandlers.DOUBLE_SLASH});
      this.render = baseSub68.getConfigRenderOptions();
      this.parse = baseSub68.getConfigParseOptions();
   }

   public HoconConfigurationLoader(HoconConfigurationLoaderBuilder baseSub68, HoconConfigurationLoader.SwitchMap1 switchMap1) {
      this(baseSub68);
   }

   static {
      Class clazz;
      Class clazz2;
      try {
         clazz = Class.forName("com.typesafe.config.impl.SimpleConfigObject").asSubclass(ConfigValue.class);
         clazz2 = Class.forName("com.typesafe.config.impl.SimpleConfigList").asSubclass(ConfigValue.class);
      } catch (ClassNotFoundException classNotFoundException) {
         throw new ExceptionInInitializerError(classNotFoundException);
      }

      try {
         CONFIG_OBJECT_CONSTRUCTOR = clazz.getDeclaredConstructor(ConfigOrigin.class, Map.class);
         CONFIG_OBJECT_CONSTRUCTOR.setAccessible(true);
         CONFIG_LIST_CONSTRUCTOR = clazz2.getDeclaredConstructor(ConfigOrigin.class, List.class);
         CONFIG_LIST_CONSTRUCTOR.setAccessible(true);
      } catch (NoSuchMethodException noSuchMethodException) {
         throw new ExceptionInInitializerError(noSuchMethodException);
      }
   }

   public static ConfigValue newConfigList(List<ConfigValue> list) {
      try {
         return (ConfigValue)CONFIG_LIST_CONSTRUCTOR.newInstance(CONFIGURATE_ORIGIN, list);
      } catch (IllegalAccessException | InvocationTargetException | InstantiationException object) {
         throw new RuntimeException(object);
      }
   }

   @NotNull
   public CommentedConfigurationNode computeConfigurationNode2(@NotNull ConfigurationOptions configurationOptions) {
      configurationOptions = configurationOptions.withNativeTypes(
         ImmutableSetCall.of(Map.class, List.class, Double.class, Long.class, Integer.class, Boolean.class, new Class[]{String.class, Number.class})
      );
      return SimpleCommentedConfigurationNode.root(configurationOptions);
   }

   private static ConfigValue fromValue(ConfigurationNode configurationNode) {
      ConfigValue configValue;
      if (configurationNode.isEnabled4()) {
         ConcurrentMap concurrentMap = configurationNode.getOptions().getMapFactory().create();

         for (Entry entry : configurationNode.getChildrenMap().entrySet()) {
            concurrentMap.put(String.valueOf(entry.getKey()), fromValue((ConfigurationNode)entry.getValue()));
         }

         configValue = newConfigObject(concurrentMap);
      } else if (configurationNode.isEnabled()) {
         ArrayList arrayList = new ArrayList();

         for (ConfigurationNode configurationNode2 : configurationNode.getChildrenList()) {
            arrayList.add(fromValue(configurationNode2));
         }

         configValue = newConfigList(arrayList);
      } else {
         configValue = ConfigValueFactory.fromAnyRef(configurationNode.getValue2(), "configurate-hocon");
      }

      if (configurationNode instanceof CommentedConfigurationNode) {
         CommentedConfigurationNode commentedConfigurationNode = (CommentedConfigurationNode)configurationNode;
         ConfigValue configValue2 = configValue;
         configValue = (ConfigValue)commentedConfigurationNode.getComment().map(string -> configValue2.withOrigin(configValue2.origin().withComments(AbstractConfigurationLoader.LINE_SPLITTER.splitToList(string)))).orElse(configValue);
      }

      return configValue;
   }

   public static ConfigRenderOptions getDEFAULT_RENDER_OPTIONS() {
      return DEFAULT_RENDER_OPTIONS;
   }

   public static class SwitchMap1 {
      public static final int[] $SwitchMap$com$typesafe$config$ConfigValueType = new int[ConfigValueType.values().length];

      static {
         try {
            $SwitchMap$com$typesafe$config$ConfigValueType[ConfigValueType.OBJECT.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError) {
         }

         try {
            $SwitchMap$com$typesafe$config$ConfigValueType[ConfigValueType.LIST.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError2) {
         }

         try {
            $SwitchMap$com$typesafe$config$ConfigValueType[ConfigValueType.NULL.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError3) {
         }
      }
   }
}
