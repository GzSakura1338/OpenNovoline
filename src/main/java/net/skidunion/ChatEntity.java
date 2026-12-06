package net.skidunion;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007B\u0015\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\nJ\t\u0010\u000f\u001a\u00020\tHÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\u001d\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\u0004\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u0018",
   d2 = {
         "Lnet/skidunion/aD;",
         "",
         "username",
         "",
         "b",
         "ircClient",
         "Lnet/skidunion/S;",
         "(Ljava/lang/String;Ljava/lang/String;Lnet/skidunion/S;)V",
         "a",
         "Lnet/skidunion/aF;",
         "(Lnet/skidunion/aF;Ljava/lang/String;)V",
         "d",
         "()Lnet/skidunion/aF;",
         "a",
         "()Ljava/lang/String;",
         "c",
         "b",
         "a",
         "equals",
         "",
         "other",
         "hashCode",
         "",
         "toString",
         "client"
   }
)
public final class ChatEntity {
   @NotNull
   private final UserEntity from;
   @NotNull
   private final String message;

   @NotNull
   public final ChatEntity computeChatEntity(@NotNull UserEntity from, @NotNull String message) {
      Intrinsics.checkParameterIsNotNull(from, "from");
      Intrinsics.checkParameterIsNotNull(message, "message");
      return new ChatEntity(from, message);
   }

   @NotNull
   public final UserEntity getFrom() {
      return this.from;
   }

   @NotNull
   public final String getMessage() {
      return this.message;
   }

   @NotNull
   public String toString() {
      return "ChatEntity(from=" + this.from + ", message=" + this.message + ")";
   }

   public int hashCode() {
      return (this.from != null ? this.from.hashCode() : 0) * 31 + (this.message != null ? this.message.hashCode() : 0);
   }

   public boolean equals(@Nullable Object object) {
      if (this != object) {
         if (object instanceof ChatEntity) {
            ChatEntity chatEntity = (ChatEntity)object;
            if (Intrinsics.areEqual(this.from, chatEntity.from) && Intrinsics.areEqual(this.message, chatEntity.message)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @NotNull
   public final String getMessage2() {
      return this.message;
   }

   public ChatEntity(@NotNull String string, @NotNull String message, @NotNull IrcClient ircClient) {
      this(computeHelper2Holder(string, message, ircClient), message);
   }

   private static UserEntity computeHelper2Holder(String username, String message, IrcClient ircClient) {
      Intrinsics.checkParameterIsNotNull(username, "username");
      Intrinsics.checkParameterIsNotNull(message, "message");
      Intrinsics.checkParameterIsNotNull(ircClient, "ircClient");
      Object object = ircClient.getIrcState().getConcurrentHashMap2().get(username);
      if (object == null) {
         Intrinsics.throwNpe();
      }

      Intrinsics.checkExpressionValueIsNotNull(object, "ircClient.userManager.users[username]!!");
      return (UserEntity)object;
   }

   public ChatEntity(@NotNull UserEntity from, @NotNull String message) {
      super();
      Intrinsics.checkParameterIsNotNull(from, "from");
      Intrinsics.checkParameterIsNotNull(message, "message");
      this.from = from;
      this.message = message;
   }

   @NotNull
   public final UserEntity getFrom2() {
      return this.from;
   }
}
