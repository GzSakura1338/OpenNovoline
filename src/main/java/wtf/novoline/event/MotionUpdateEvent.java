package wtf.novoline.event;

import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.client.entity.EntityPlayerSP;

public class MotionUpdateEvent extends CancellableEvent {
   private double z;
   private float yaw;
   private EventState eventState;
   private float pitch;
   private double y;
   private double x;
   private EntityPlayerSP player;
   private boolean onGround;

   public void setZ(double d) {
      this.z = d;
   }

   public void setEventState(EventState eventState) {
      this.eventState = eventState;
   }

   public double getX() {
      return this.x;
   }

   public void setX(double d) {
      this.x = d;
   }

   public EventState getEventState() {
      return this.eventState;
   }

   public MotionUpdateEvent(EntityPlayerSP player, double d, double d2, double d3, float f, float f2, boolean flag, EventState eventState) {
      ScriptMotionEvent scriptMotionEvent = new ScriptMotionEvent(d, d2, d3, f, f2, flag, eventState);
      EventBus.post(scriptMotionEvent);
      this.x = scriptMotionEvent.getX();
      this.y = scriptMotionEvent.getY();
      this.z = scriptMotionEvent.getZ();
      this.yaw = scriptMotionEvent.getYaw();
      this.pitch = scriptMotionEvent.getPitch();
      this.onGround = scriptMotionEvent.isOnGround();
      this.eventState = scriptMotionEvent.getState();
      this.player = player;
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   public double getY() {
      return this.y;
   }

   public float getYaw() {
      return this.yaw;
   }

   public void setPitch(float f) {
      this.pitch = f;
   }

   public float getPitch() {
      return this.pitch;
   }

   public void setOnGround(boolean flag) {
      this.onGround = flag;
   }

   public MotionUpdateEvent(EntityPlayerSP entityPlayerSP, EventState eventState) {
      ScriptMotionEvent scriptMotionEvent = new ScriptMotionEvent(this.x, this.y, this.z, this.yaw, this.pitch, this.onGround, eventState);
      EventBus.post(scriptMotionEvent);
      this.x = entityPlayerSP.posX;
      this.y = entityPlayerSP.getEntityBoundingBox().minY;
      this.z = entityPlayerSP.posZ;
      this.yaw = entityPlayerSP.rotationYaw;
      this.pitch = entityPlayerSP.rotationPitch;
      this.onGround = entityPlayerSP.onGround;
      this.eventState = scriptMotionEvent.getState();
      this.player = entityPlayerSP;
   }

   public void setYaw(float f) {
      this.yaw = f;
   }

   public void setY(double d) {
      this.y = d;
   }

   public double getZ() {
      return this.z;
   }

   public C03PacketPlayer toPacket() {
      if (this.player.checkMotionUpdateEvent(this)) {
         return (C03PacketPlayer)(this.player.checkMotionUpdateEvent2(this)
            ? new C03PacketPlayer.C06PacketPlayerPosLook(this.x, this.y, this.z, this.yaw, this.pitch, this.onGround)
            : new C03PacketPlayer.C04PacketPlayerPosition(this.x, this.y, this.z, this.onGround));
      } else {
         return (C03PacketPlayer)(this.player.checkMotionUpdateEvent2(this)
            ? new C03PacketPlayer.C05PacketPlayerLook(this.yaw, this.pitch, this.onGround)
            : new C03PacketPlayer(this.onGround));
      }
   }
}
