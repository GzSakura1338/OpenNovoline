package wtf.novoline.script.api;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.ChatComponentText;
import wtf.novoline.module.Module;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.event.ScriptApi;

public class ClientApi {
   @ScriptApi
   public void print(String... stringArray) {
      String string = Arrays.toString(stringArray);
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(string));
   }

   @ScriptApi
   public String getVersion() {
      return Novoline.getInstance().getVersion();
   }

   @ScriptApi
   public void toggleModule(String string) {
      Novoline.getInstance().getModuleManager().<Module>getModule(string).toggle();
   }

   @ScriptApi
   public void postNotification(String string, String string2, int n, NotificationType notificationType) {
      Novoline.getInstance().getNotificationManager().show(string, string2, n, notificationType);
   }

   @ScriptApi
   public Entity getAuraTarget() {
      KillAura killAura = Novoline.getInstance().getModuleManager().getModule(KillAura.class);
      return killAura.getTarget();
   }

   @ScriptApi
   public boolean isModuleEnabled(String string) {
      return Novoline.getInstance().getModuleManager().getModules().<Module>getByName(string).isEnabled();
   }
}
