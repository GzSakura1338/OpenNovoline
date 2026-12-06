package wtf.novoline.module.misc;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.MovingObjectPosition;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.input.Mouse;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.StringValue;

public class MiddleClick extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("tag-mode")
   private StringValue tagMode;
   @ConfigKey("friend")
   private final BooleanValue friend;
   private boolean flag;
   @ConfigKey("pearl")
   private final BooleanValue pearl = BooleanValue.createBooleanValue(true);
   @ConfigKey("down-place")
   private final BooleanValue downPlace;

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
         if (Mouse.isButtonDown(2)) {
            if (this.flag) {
               if (this.minecraft.objectMouseOver.entityHit == null
                  || !(this.minecraft.objectMouseOver.entityHit instanceof EntityPlayer)
                  || !this.friend.getValue()) {
                  if (this.getNumber() != -1
                     && this.pearl.getValue()
                     && (!this.downPlace.getValue() || this.minecraft.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK)) {
                     this.setNumber(this.getNumber());
                     this.sendPacket(new C08PacketPlayerBlockPlacement(this.minecraft.thePlayer.inventory.getStackInSlot(this.getNumber())));
                     this.setNumber(this.minecraft.thePlayer.inventory.currentItem);
                  }
               } else if (this.friend.getValue()) {
                  EntityPlayer entityPlayer = (EntityPlayer)this.minecraft.objectMouseOver.entityHit;
                  if (this.tagMode.checkText2("Friend")) {
                     this.minecraft.thePlayer.handleChatInput(".f " + entityPlayer.getName());
                  } else if (this.tagMode.checkText2("Target")) {
                     this.minecraft.thePlayer.handleChatInput(".tar " + entityPlayer.getName());
                  }
               }

               this.flag = false;
            }
         } else {
            this.flag = true;
         }
      }
   }

   private void setNumber(int n) {
      if (this.minecraft.thePlayer.inventory.currentItem != this.getNumber()) {
         this.sendPacketSilently(new C09PacketHeldItemChange(n));
      }
   }

   public boolean isEnabled2() {
      return this.isEnabled() && this.downPlace.getValue();
   }

   public MiddleClick(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.friend = BooleanValue.createBooleanValue(true);
      this.downPlace = BooleanValue.createBooleanValue(false);
      this.tagMode = StringValue.createStringValue("Friend").computeStringValue("Friend", "Target");
      this.flag = true;
      ModuleSettings.register(new ModuleSetting("MC_FRIEND", "Click Tag", SettingType.CHECKBOX, this, this.friend));
      ModuleSettings.register(new ModuleSetting("MC_TAG_MODE", "Tag Mode", SettingType.COMBOBOX, this, this.tagMode, this.friend::getValue));
      ModuleSettings.register(new ModuleSetting("MC_PEARL", "Pearl", SettingType.CHECKBOX, this, this.pearl));
      ModuleSettings.register(new ModuleSetting("MC_DOWN_PLACE", "Down Place", SettingType.CHECKBOX, this, this.downPlace));
   }

   private int getNumber() {
      return this.minecraft.thePlayer.findHotbarSlot(Items.ender_pearl);
   }
}
