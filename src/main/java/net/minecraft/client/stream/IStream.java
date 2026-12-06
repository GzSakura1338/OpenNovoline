package net.minecraft.client.stream;

import tv.twitch.ErrorCode;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.chat.ChatUserInfo;

public interface IStream {
   void update15();

   void update13();

   boolean isActive5();

   ErrorCode getErrorCode();

   boolean isActive3();

   void update16();

   void handleMetadata2(Metadata metadata, long l);

   void update12();

   IngestServer[] getArray();

   boolean isActive4();

   void handleMetadata(Metadata metadata, long l, long l2);

   void update3();

   boolean isActive9();

   int getInt();

   boolean isActive10();

   boolean isActive();

   void update6();

   void update11();

   boolean isActive7();

   boolean isActive6();

   IStream.ErrorType getErrorType();

   void handleBoolean(boolean flag);

   void update8();

   IngestServerTester getIngestServerTester();

   boolean isActive2();

   void update5();

   void handleString2(String string);

   String getString();

   void update();

   ChatUserInfo getChatUserInfo(String string);

   public static enum ErrorType {
      ERROR,
      INVALID_TOKEN;
   }
}
