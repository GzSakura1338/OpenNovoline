package wtf.novoline.command;

import wtf.novoline.utils.chat.ClientMessage;
import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.module.value.Keybind;
import wtf.novoline.module.value.KeyboardKeybind;
import wtf.novoline.module.value.MouseKeybind;
import wtf.novoline.Novoline;
import wtf.novoline.module.ModuleMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.util.EnumChatFormatting;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.input.Keyboard;
import wtf.novoline.module.Module;

public final class BindsCommand extends Command {
   private static final Map<String, Integer> MAP = new Object2ObjectOpenHashMap<>();

   public void handleModule(@NotNull Module module, Keybind keybind) {
      module.setBind(keybind);
      this.novoline.getModuleManager().getBindManager().save();
   }

   @Override
   public void execute(char c, long l, String[] stringArray) {
      if (stringArray.length < 2) {
         this.printUsage("Binds help:", ".bind", DetailLine.createDetailLine("(module) (key)", "sets keyBind to module"));
         this.clearMessage();
         this.setClientMessage(
            ClientMessage.createClientMessage("TIP: ", EnumChatFormatting.GRAY)
               .computeClientMessage("Use ")
               .computeClientMessage("\"none\"", EnumChatFormatting.YELLOW)
               .computeClientMessage(" to unbind!")
         );
      } else {
         String string = stringArray[0];
         String string2 = stringArray[1].toUpperCase(Locale.ROOT);
         Integer integer = (Integer)MAP.getOrDefault(string2, null);
         if (integer == null) {
            this.notifyError("Key was not found!");
         } else {
            Module module = this.novoline.getModuleManager().getModule(string);
            if (module == null) {
               this.notifyError("Module " + string + " not found!");
            } else {
               Object object;
               if (integer >= 0) {
                  object = KeyboardKeybind.of(integer);
               } else {
                  object = MouseKeybind.createMouseKeybind(-integer);
               }

               this.handleModule(module, (Keybind)object);
               this.notifyInfo("Module " + module.getDisplayName() + " was " + (integer != 0 ? "bound to " + string2 : "unbound"));
            }
         }
      }
   }

   static {
      MAP.put("MOUSE4", -4);
      MAP.put("MOUSE3", -3);

      try {
         for (Field field : Keyboard.class.getFields()) {
            if (field.getName().startsWith("KEY_")) {
               field.setAccessible(true);
               MAP.put(field.getName().substring(4).toUpperCase(Locale.ROOT), (Integer)field.get(null));
            }
         }
      } catch (IllegalAccessException illegalAccessException) {
         illegalAccessException.printStackTrace();
      }
   }

   public BindsCommand(@NotNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }

   @Nullable
   @Override
   public List<String> tabComplete(@NotNull String[] stringArray) {
      switch (stringArray.length) {
         case 1:
            ModuleMap modules = this.novoline.getModuleManager().getModules();
            ObjectCollection<ModuleHolder<?>> objectCollection = modules.values();
            return this.filterByPrefix(objectCollection.stream().map(ModuleHolder::getModule).map(Module::getName), stringArray[0], true);
         case 2:
            return this.filterByPrefix(MAP.keySet(), stringArray[1], true);
         default:
            return null;
      }
   }
}
