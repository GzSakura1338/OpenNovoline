package wtf.novoline.script;

import java.util.ArrayList;
import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ScriptModule;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.event.EventBus;
import wtf.novoline.event.ScriptApi;
import wtf.novoline.module.FactoryModuleHolder;
import wtf.novoline.module.ModuleFactory;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.script.api.AngleUtil;
import wtf.novoline.script.api.ClientApi;
import wtf.novoline.script.api.ConnectionApi;
import wtf.novoline.script.api.EntityUtil;
import wtf.novoline.script.api.FileUtil;
import wtf.novoline.script.api.GameApi;
import wtf.novoline.script.api.PlayerApi;
import wtf.novoline.script.api.RenderUtil;
import wtf.novoline.script.api.TimerUtil;
import wtf.novoline.script.api.WebUtil;
import wtf.novoline.script.api.WorldApi;

public class Script {
   public String name;
   public ScriptEngine scriptEngine;
   public Invocable invocable;
   public FactoryModuleHolder factoryModuleHolder;
   public String source;
   public Module module;
   public boolean enabled;

   public void setState(boolean flag) {
      this.enabled = flag;
      if (!flag) {
         this.unload();
      }
   }

   public void unload() {
      EventBus.unregister(this);
      boolean flag = true;
      if (this.module != null && this.module.isEnabled()) {
         this.module.toggle();
      }

      for (ModuleHolder moduleHolder : (Iterable<ModuleHolder>) (new ArrayList(Novoline.getInstance().getModuleManager().getModules().values()))) {
         if (moduleHolder.getName().equals(this.name + "-SCRIPT")) {
            moduleHolder.getModule().setEnabled(false);

            for (ModuleSetting moduleSetting : ModuleSettings.of(this.module)) {
               ModuleSettings.all().remove(moduleSetting);
            }

            Novoline.getInstance().getModuleManager().getModules().remove(this.name + "-SCRIPT");
            Novoline.getInstance().getScriptManager().getScriptModules().remove(this.module);
         }
      }
   }

   public void evaluate() {
      try {
         this.scriptEngine.eval(this.getSource());
      } catch (ScriptException scriptException) {
         Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(EnumChatFormatting.RED + scriptException.getMessage().split("\tat")[0]));
      }
   }

   public Script(String text, String text2) {
      this.source = text2;
      this.name = text;
      ScriptEngineManager scriptEngineManager = new ScriptEngineManager();
      ScriptEngine scriptEngine = scriptEngineManager.getEngineByName("nashorn");
      this.scriptEngine = scriptEngine;
      this.invocable = (Invocable)scriptEngine;
      scriptEngine.put("script", this);
      scriptEngine.put("COMBAT", ModuleCategory.COMBAT);
      scriptEngine.put("MOVEMENT", ModuleCategory.MOVEMENT);
      scriptEngine.put("PLAYER", ModuleCategory.PLAYER);
      scriptEngine.put("MISC", ModuleCategory.MISC);
      scriptEngine.put("VISUALS", ModuleCategory.VISUALS);
      scriptEngine.put("EXPLOITS", ModuleCategory.EXPLOITS);
      scriptEngine.put("connection", new ConnectionApi(scriptEngine));
      scriptEngine.put("player", new PlayerApi());
      scriptEngine.put("world", new WorldApi());
      scriptEngine.put("angle_util", new AngleUtil());
      scriptEngine.put("entity_util", new EntityUtil());
      scriptEngine.put("timer_util", new TimerUtil());
      scriptEngine.put("file_util", new FileUtil());
      scriptEngine.put("web_util", new WebUtil());
      scriptEngine.put("game", new GameApi());
      scriptEngine.put("client", new ClientApi());
      scriptEngine.put("render_util", new RenderUtil());
      scriptEngine.put("ATTACK", C02PacketUseEntity.Action.ATTACK);
      scriptEngine.put("INTERACT", C02PacketUseEntity.Action.INTERACT);
      scriptEngine.put("INTERACT_AT", C02PacketUseEntity.Action.INTERACT_AT);
      scriptEngine.put("START_SNEAKING", C0BPacketEntityAction.Action.START_SNEAKING);
      scriptEngine.put("STOP_SNEAKING", C0BPacketEntityAction.Action.STOP_SNEAKING);
      scriptEngine.put("START_SPRINTING", C0BPacketEntityAction.Action.START_SPRINTING);
      scriptEngine.put("STOP_SPRINTING", C0BPacketEntityAction.Action.STOP_SPRINTING);
      scriptEngine.put("STOP_SLEEPING", C0BPacketEntityAction.Action.STOP_SLEEPING);
      scriptEngine.put("RIDING_JUMP", C0BPacketEntityAction.Action.RIDING_JUMP);
      scriptEngine.put("OPEN_INVENTORY", C0BPacketEntityAction.Action.OPEN_INVENTORY);
      scriptEngine.put("UP", EnumFacing.UP);
      scriptEngine.put("DOWN", EnumFacing.DOWN);
      boolean flag = false;
      scriptEngine.put("SOUTH", EnumFacing.SOUTH);
      scriptEngine.put("NORTH", EnumFacing.NORTH);
      scriptEngine.put("WEST", EnumFacing.WEST);
      scriptEngine.put("EAST", EnumFacing.EAST);
      scriptEngine.put("START_DESTROY_BLOCK", C07PacketPlayerDigging.Action.START_DESTROY_BLOCK);
      scriptEngine.put("ABORT_DESTROY_BLOCK", C07PacketPlayerDigging.Action.ABORT_DESTROY_BLOCK);
      scriptEngine.put("STOP_DESTROY_BLOCK", C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK);
      scriptEngine.put("DROP_ALL_ITEMS", C07PacketPlayerDigging.Action.DROP_ALL_ITEMS);
      scriptEngine.put("DROP_ITEM", C07PacketPlayerDigging.Action.DROP_ITEM);
      scriptEngine.put("RELEASE_USE_ITEM", C07PacketPlayerDigging.Action.RELEASE_USE_ITEM);
      scriptEngine.put("INFO", NotificationType.INFO);
      scriptEngine.put("SUCCESS", NotificationType.SUCCESS);
      scriptEngine.put("WARNING", NotificationType.WARNING);
      scriptEngine.put("ERROR", NotificationType.ERROR);
      scriptEngine.put("GL11", GL11.class);
   }

   public String getSource() {
      return this.source;
   }

   public String getName() {
      return this.name;
   }

   public Module getModule() {
      return this.module;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   @ScriptApi
   public ScriptModule registerModule(String string, ModuleCategory moduleCategory) {
      this.unload();
      EventBus.register(this);
      ScriptModule scriptModule = new ScriptModule(Novoline.getInstance().getModuleManager(), string, moduleCategory, this.scriptEngine);
      ModuleFactory moduleFactory = moduleManager -> scriptModule;
      Novoline.getInstance().getModuleManager().register(this.name + "-SCRIPT", moduleFactory, false);
      this.module = scriptModule;
      Novoline.getInstance().getScriptManager().getScriptModules().add(scriptModule);
      return scriptModule;
   }

   public void setSource(String string) {
      this.source = string;
   }
}
