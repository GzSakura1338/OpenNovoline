package net.skidunion;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000r\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0015\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\bH\u0010¢\u0006\u0002\b\tJ\u0015\u0010\n\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u000bH\u0010¢\u0006\u0002\b\fJ\u0015\u0010\r\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u000eH\u0010¢\u0006\u0002\b\u000fJ\u0010\u0010\u0010\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0013H\u0016J\u0010\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0015H\u0016J\u0010\u0010\u0016\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0017H\u0016J\u0010\u0010\u0018\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0019H\u0016J\u0010\u0010\u001a\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u001bH\u0016J\u0010\u0010\u001c\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u001dH\u0016J\u0010\u0010\u001e\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u001fH\u0016J\u0010\u0010 \u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020!H\u0016J\u0010\u0010\"\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020#H\u0016J\u0010\u0010$\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020%H\u0016¨\u0006&",
   d2 = {
         "Lnet/skidunion/V;",
         "Lnet/skidunion/aj;",
         "()V",
         "a",
         "",
         "event",
         "Lnet/skidunion/a7;",
         "onConfigDownloaded",
         "Lnet/skidunion/a0;",
         "a",
         "onConfigInfoReceived",
         "Lnet/skidunion/ak;",
         "a",
         "onConfigListReceived",
         "Lnet/skidunion/af;",
         "a",
         "a",
         "Lnet/skidunion/az;",
         "a",
         "Lnet/skidunion/au;",
         "a",
         "Lnet/skidunion/ac;",
         "a",
         "Lnet/skidunion/aE;",
         "a",
         "Lnet/skidunion/aH;",
         "a",
         "Lnet/skidunion/aT;",
         "a",
         "Lnet/skidunion/aK;",
         "a",
         "Lnet/skidunion/ai;",
         "a",
         "Lnet/skidunion/aO;",
         "a",
         "Lnet/skidunion/ad;",
         "a",
         "Lnet/skidunion/ah;",
         "client"
   }
)
public class IrcEventAdapter implements IrcEventListener {
   public void setPrivateMessageEvent(@NotNull PrivateMessageEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setPacketSentEvent(@NotNull PacketSentEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setServerMessageEvent(@NotNull ServerMessageEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setLoggedInEvent(@NotNull LoggedInEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setOpcode11Event(@NotNull Opcode11Event event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   @Override
   public void onIrcEvent(@NotNull IrcEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
      if (event instanceof ConfigDataEvent) {
         this.setConfigDataEvent((ConfigDataEvent)event);
      } else if (event instanceof ConfigEvent) {
         this.setConfigEvent((ConfigEvent)event);
      } else if (event instanceof ConfigListEvent) {
         this.setConfigListEvent((ConfigListEvent)event);
      } else if (event instanceof DisconnectEvent) {
         this.setDisconnectEvent((DisconnectEvent)event);
      } else if (event instanceof ErrorEvent) {
         this.setErrorEvent((ErrorEvent)event);
      } else if (event instanceof PacketSentEvent) {
         this.setPacketSentEvent((PacketSentEvent)event);
      } else if (event instanceof LoggedInEvent) {
         this.setLoggedInEvent((LoggedInEvent)event);
      } else if (event instanceof UserJoinEvent) {
         this.setUserJoinEvent((UserJoinEvent)event);
      } else if (event instanceof UserUpdateEvent) {
         this.setUserUpdateEvent((UserUpdateEvent)event);
      } else if (event instanceof UserLeaveEvent) {
         this.setUserLeaveEvent((UserLeaveEvent)event);
      } else if (event instanceof ChatEvent) {
         this.setChatEvent((ChatEvent)event);
      } else if (event instanceof PrivateMessageEvent) {
         this.setPrivateMessageEvent((PrivateMessageEvent)event);
      } else if (event instanceof Opcode11Event) {
         this.setOpcode11Event((Opcode11Event)event);
      } else {
         if (!(event instanceof ServerMessageEvent)) {
            throw (new IllegalArgumentException("Unregistered event: " + event));
         }

         this.setServerMessageEvent((ServerMessageEvent)event);
      }
   }

   public void setChatEvent(@NotNull ChatEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setUserJoinEvent(@NotNull UserJoinEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setConfigDataEvent(@NotNull ConfigDataEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setErrorEvent(@NotNull ErrorEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setConfigListEvent(@NotNull ConfigListEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setDisconnectEvent(@NotNull DisconnectEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setUserUpdateEvent(@NotNull UserUpdateEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setUserLeaveEvent(@NotNull UserLeaveEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }

   public void setConfigEvent(@NotNull ConfigEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }
}
