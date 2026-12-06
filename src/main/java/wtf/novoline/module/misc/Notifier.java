package wtf.novoline.module.misc;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.WorldEntityEvent;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.IntegerValue;

public final class Notifier extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("additional_y")
   private IntegerValue additionalY = IntegerValue.createIntegerValue(10).minimum(10).maximum(90);

   public Notifier(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      ModuleSettings.register(new ModuleSetting("NF_ADD_Y", "Addition Y", SettingType.SLIDER, this, this.additionalY, 5.0));
   }

   public boolean checkEntity(Entity entity) {
      return entity.getDisplayName().getFormattedText().contains("§8[NPC]");
   }

   @EventTarget
   public void onWorldEntity(WorldEntityEvent worldEntityEvent) {
      if (worldEntityEvent.getEntity() instanceof EntityPlayer
         && worldEntityEvent.getEntity().getEntityId() != this.minecraft.thePlayer.getEntityId()
         && !this.checkEntity(worldEntityEvent.getEntity())) {
         int n = (int)worldEntityEvent.getEntity().posX;
         int n2 = (int)worldEntityEvent.getEntity().posY;
         int n3 = (int)worldEntityEvent.getEntity().posZ;
         String string = this.minecraft.isSingleplayer() ? "/tp " : ".tp ";
         String string2 = worldEntityEvent.getEntity().getName().toLowerCase();
         ChatComponentText chatComponentText = new ChatComponentText("§dNotifier§r§7 » ");
         ChatComponentText chatComponentText2 = new ChatComponentText("§3Name: §r");
         ChatComponentText chatComponentText3 = new ChatComponentText(string2);
         chatComponentText3 = (ChatComponentText)chatComponentText3.setChatStyle(
            chatComponentText3.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(string + string2)))
         );
         chatComponentText3 = (ChatComponentText)chatComponentText3.setChatStyle(chatComponentText3.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, string + string2)));
         ChatComponentText chatComponentText4 = new ChatComponentText(" §3Coords: §r");
         ChatComponentText chatComponentText5 = new ChatComponentText("§bX:§r " + n + " §bY:§r " + n2 + " §bZ:§r " + n3);
         String string3 = string + n + " " + n2 + " " + n3;
         chatComponentText5 = (ChatComponentText)chatComponentText5.setChatStyle(
            chatComponentText5.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(string3)))
         );
         chatComponentText5 = (ChatComponentText)chatComponentText5.setChatStyle(chatComponentText5.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, string3)));
         chatComponentText.appendSibling(chatComponentText2).appendSibling(chatComponentText3).appendSibling(chatComponentText4).appendSibling(chatComponentText5);
         this.minecraft.ingameGUI.getChatGUI().printChatMessage(chatComponentText);
      }
   }
}
