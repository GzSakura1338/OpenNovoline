package net.minecraft.client.stream;

import com.google.common.collect.Lists;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.Core;
import tv.twitch.ErrorCode;
import tv.twitch.StandardCoreAPI;
import tv.twitch.chat.Chat;
import tv.twitch.chat.ChatBadgeData;
import tv.twitch.chat.ChatChannelInfo;
import tv.twitch.chat.ChatEmoticonData;
import tv.twitch.chat.ChatEvent;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizationOption;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.IChatAPIListener;
import tv.twitch.chat.IChatChannelListener;
import tv.twitch.chat.StandardChatAPI;

public class ChatController {
   private static final Logger logger = LogManager.getLogger();
   public Core core;
   public AuthToken authToken;
   public int intValue;
   public String text;
   public int intValue2;
   public ChatController.NoneType noneType;
   public Chat chat;
   public ChatEmoticonData chatEmoticonData;
   public HashMap<String, ChatController.IChatChannelListenerImpl> hashMap;
   public ChatController.UninitializedType uninitializedType;
   public int intValue3;
   public IChatAPIListener iChatAPIListener;
   public String text2;
   public ChatController.Contract contract = null;
   public String text3;
   public ChatController.NoneType noneType2;

   public void setContract(ChatController.Contract contract) {
      this.contract = contract;
   }

   public void update2() {
      if (this.uninitializedType != ChatController.UninitializedType.Uninitialized) {
         ErrorCode errorCode = this.chat.flushEvents();
         if (ErrorCode.failed(errorCode)) {
            String string = ErrorCode.getString(errorCode);
            this.handleString(String.format("Error flushing chat events: %s", string));
         }
      }
   }

   public boolean checkString4(String string) {
      if (!this.hashMap.containsKey(string)) {
         return false;
      } else {
         ChatController.IChatChannelListenerImpl iChatChannelListenerImpl = (ChatController.IChatChannelListenerImpl)this.hashMap.get(string);
         return iChatChannelListenerImpl.getCreatedType() == ChatController.CreatedType.Connected;
      }
   }

   public void setText(String string) {
      this.text = string;
   }

   public boolean isActive() {
      if (this.uninitializedType != ChatController.UninitializedType.Initialized) {
         return false;
      } else {
         ErrorCode errorCode = this.chat.shutdown();
         if (ErrorCode.failed(errorCode)) {
            String string = ErrorCode.getString(errorCode);
            this.handleString(String.format("Error shutting down chat: %s", string));
            return false;
         } else {
            this.update();
            this.handleUninitializedType(ChatController.UninitializedType.ShuttingDown);
            return true;
         }
      }
   }

   public void update4() {
      if (this.chatEmoticonData == null) {
         this.chatEmoticonData = new ChatEmoticonData();
         ErrorCode errorCode = this.chat.getEmoticonData(this.chatEmoticonData);
         if (ErrorCode.succeeded(errorCode)) {
            try {
               if (this.contract != null) {
                  this.contract.update14();
               }
            } catch (Exception exception) {
               this.handleString(exception.toString());
            }
         } else {
            this.handleString("Error preparing emoticon data: " + ErrorCode.getString(errorCode));
         }
      }
   }

   public boolean checkString(String string) {
      if (this.uninitializedType != ChatController.UninitializedType.Initialized) {
         return false;
      } else if (!this.hashMap.containsKey(string)) {
         this.handleString("Not in channel: " + string);
         return false;
      } else {
         ChatController.IChatChannelListenerImpl iChatChannelListenerImpl = (ChatController.IChatChannelListenerImpl)this.hashMap.get(string);
         return iChatChannelListenerImpl.isActive2();
      }
   }

   public boolean checkString3(String string) {
      return this.checkText(string, false);
   }

   public ChatController.UninitializedType getUninitializedType() {
      return this.uninitializedType;
   }

   public void update() {
      if (this.chatEmoticonData != null) {
         ErrorCode errorCode = this.chat.clearEmoticonData();
         if (ErrorCode.succeeded(errorCode)) {
            this.chatEmoticonData = null;

            try {
               if (this.contract != null) {
                  this.contract.update17();
               }
            } catch (Exception exception) {
               this.handleString(exception.toString());
            }
         } else {
            this.handleString("Error clearing emoticon data: " + ErrorCode.getString(errorCode));
         }
      }
   }

   public void setAuthToken(AuthToken authToken) {
      this.authToken = authToken;
   }

   public void handleString(String string) {
      logger.error(TwitchStream.marker, "[Chat controller] {}", string);
   }

   public void setText2(String string) {
      this.text2 = string;
   }

   public boolean checkText(String string, boolean flag) {
      if (this.uninitializedType != ChatController.UninitializedType.Initialized) {
         return false;
      } else if (this.hashMap.containsKey(string)) {
         this.handleString("Already in channel: " + string);
         return false;
      } else if (string != null && !string.equals("")) {
         ChatController.IChatChannelListenerImpl iChatChannelListenerImpl = new ChatController.IChatChannelListenerImpl(string);
         this.hashMap.put(string, iChatChannelListenerImpl);
         boolean flag2 = iChatChannelListenerImpl.checkState(flag);
         if (!flag2) {
            this.hashMap.remove(string);
         }

         return flag2;
      } else {
         return false;
      }
   }

   public boolean isActive2() {
      if (this.uninitializedType != ChatController.UninitializedType.Uninitialized) {
         return false;
      } else {
         this.handleUninitializedType(ChatController.UninitializedType.Initializing);
         ErrorCode errorCode = this.core.initialize(this.text2, null);
         if (ErrorCode.failed(errorCode)) {
            this.handleUninitializedType(ChatController.UninitializedType.Uninitialized);
            String string = ErrorCode.getString(errorCode);
            this.handleString(String.format("Error initializing Twitch sdk: %s", string));
            return false;
         } else {
            this.noneType2 = this.noneType;
            HashSet hashSet = new HashSet();
            switch (this.noneType) {
               case None:
                  hashSet.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_NONE);
                  break;
               case Url:
                  hashSet.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_URLS);
                  break;
               case TextureAtlas:
                  hashSet.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_TEXTURES);
            }

            errorCode = this.chat.initialize(hashSet, this.iChatAPIListener);
            if (ErrorCode.failed(errorCode)) {
               this.core.shutdown();
               this.handleUninitializedType(ChatController.UninitializedType.Uninitialized);
               String string2 = ErrorCode.getString(errorCode);
               this.handleString(String.format("Error initializing Twitch chat: %s", string2));
               return false;
            } else {
               this.handleUninitializedType(ChatController.UninitializedType.Initialized);
               return true;
            }
         }
      }
   }

   public void update5() {
      if (this.getUninitializedType() != ChatController.UninitializedType.Uninitialized) {
         this.isActive();
         if (this.getUninitializedType() == ChatController.UninitializedType.ShuttingDown) {
            while (this.getUninitializedType() != ChatController.UninitializedType.Uninitialized) {
               try {
                  Thread.sleep(200L);
                  this.update2();
               } catch (InterruptedException interruptedException) {
               }
            }
         }
      }
   }

   public ChatController.CreatedType getCreatedType(String string) {
      if (!this.hashMap.containsKey(string)) {
         return ChatController.CreatedType.Disconnected;
      } else {
         ChatController.IChatChannelListenerImpl iChatChannelListenerImpl = (ChatController.IChatChannelListenerImpl)this.hashMap.get(string);
         return iChatChannelListenerImpl.getCreatedType();
      }
   }

   public ChatController() {
      this.text = "";
      this.text2 = "";
      this.text3 = "";
      this.uninitializedType = ChatController.UninitializedType.Uninitialized;
      this.authToken = new AuthToken();
      this.hashMap = new HashMap();
      this.intValue = 128;
      this.noneType = ChatController.NoneType.None;
      this.noneType2 = ChatController.NoneType.None;
      this.chatEmoticonData = null;
      this.intValue2 = 500;
      this.intValue3 = 2000;
      this.iChatAPIListener = new IChatAPIListener() {
         @Override
         public void chatEmoticonDataDownloadCallback(ErrorCode errorCode) {
            if (ErrorCode.succeeded(errorCode)) {
               ChatController.this.update4();
            }
         }

         @Override
         public void chatShutdownCallback(ErrorCode errorCode2) {
            if (ErrorCode.succeeded(errorCode2)) {
               ErrorCode errorCode3 = ChatController.this.core.shutdown();
               if (ErrorCode.failed(errorCode3)) {
                  String string = ErrorCode.getString(errorCode3);
                  ChatController.this.handleString(String.format("Error shutting down the Twitch sdk: %s", string));
               }

               ChatController.this.handleUninitializedType(ChatController.UninitializedType.Uninitialized);
            } else {
               ChatController.this.handleUninitializedType(ChatController.UninitializedType.Initialized);
               ChatController.this.handleString(String.format("Error shutting down Twith chat: %s", errorCode2));
            }

            try {
               if (ChatController.this.contract != null) {
                  ChatController.this.contract.handleErrorCode6(errorCode2);
               }
            } catch (Exception exception) {
               ChatController.this.handleString(exception.toString());
            }
         }

         @Override
         public void chatInitializationCallback(ErrorCode errorCode4) {
            if (ErrorCode.succeeded(errorCode4)) {
               ChatController.this.chat.setMessageFlushInterval(ChatController.this.intValue2);
               ChatController.this.chat.setUserChangeEventInterval(ChatController.this.intValue3);
               ChatController.this.update3();
               ChatController.this.handleUninitializedType(ChatController.UninitializedType.Initialized);
            } else {
               ChatController.this.handleUninitializedType(ChatController.UninitializedType.Uninitialized);
            }

            try {
               if (ChatController.this.contract != null) {
                  ChatController.this.contract.handleErrorCode5(errorCode4);
               }
            } catch (Exception exception2) {
               ChatController.this.handleString(exception2.toString());
            }
         }
      };
      this.core = Core.getInstance();
      if (this.core == null) {
         this.core = new Core(new StandardCoreAPI());
      }

      this.chat = new Chat(new StandardChatAPI());
   }

   public void update3() {
      if (this.noneType2 != ChatController.NoneType.None && this.chatEmoticonData == null) {
         ErrorCode errorCode = this.chat.downloadEmoticonData();
         if (ErrorCode.failed(errorCode)) {
            String string = ErrorCode.getString(errorCode);
            this.handleString(String.format("Error trying to download emoticon data: %s", string));
         }
      }
   }

   public boolean checkString5(String string, String string2) {
      if (this.uninitializedType != ChatController.UninitializedType.Initialized) {
         return false;
      } else if (!this.hashMap.containsKey(string)) {
         this.handleString("Not in channel: " + string);
         return false;
      } else {
         ChatController.IChatChannelListenerImpl iChatChannelListenerImpl = (ChatController.IChatChannelListenerImpl)this.hashMap.get(string);
         return iChatChannelListenerImpl.checkString(string2);
      }
   }

   public void handleUninitializedType(ChatController.UninitializedType uninitializedType) {
      if (uninitializedType != this.uninitializedType) {
         this.uninitializedType = uninitializedType;

         try {
            if (this.contract != null) {
               this.contract.handleUninitializedType3(uninitializedType);
            }
         } catch (Exception exception) {
            this.handleString(exception.toString());
         }
      }
   }

   public interface Contract {
      void handleString5(String string);

      void handleUninitializedType3(ChatController.UninitializedType uninitializedType);

      void handleString11(String string, ChatUserInfo[] chatUserInfoArray, ChatUserInfo[] chatUserInfoArray2, ChatUserInfo[] chatUserInfoArray3);

      void handleString4(String string, String string2);

      void handleString6(String string);

      void update17();

      void handleString7(String string, ChatRawMessage[] chatRawMessageArray);

      void handleString10(String string, ChatTokenizedMessage[] chatTokenizedMessageArray);

      void handleErrorCode6(ErrorCode errorCode);

      void handleString3(String string);

      void handleErrorCode5(ErrorCode errorCode);

      void handleString(String string);

      void update14();
   }

   public static enum CreatedType {
      Created,
      Connecting,
      Connected,
      Disconnecting,
      Disconnected;
   }

   public class IChatChannelListenerImpl implements IChatChannelListener {
      public String text = null;
      public ChatBadgeData chatBadgeData;
      public ChatController.CreatedType createdType;
      public boolean flag = false;
      public LinkedList<ChatTokenizedMessage> linkedList2;
      public List<ChatUserInfo> list;
      public LinkedList<ChatRawMessage> linkedList;

      @Override
      public void chatClearCallback(String string, String string2) {
         this.handleString3(string2);
      }

      public void update2() {
         if (ChatController.this.noneType2 != ChatController.NoneType.None && this.chatBadgeData == null) {
            ErrorCode errorCode = ChatController.this.chat.downloadBadgeData(this.text);
            if (ErrorCode.failed(errorCode)) {
               String string = ErrorCode.getString(errorCode);
               ChatController.this.handleString(String.format("Error trying to download badge data: %s", string));
            }
         }
      }

      @Override
      public void chatChannelUserChangeCallback(String string, ChatUserInfo[] chatUserInfoArray, ChatUserInfo[] chatUserInfoArray2, ChatUserInfo[] chatUserInfoArray3) {
         for (ChatUserInfo chatUserInfo : chatUserInfoArray2) {
            int n = this.list.indexOf(chatUserInfo);
            if (n >= 0) {
               this.list.remove(n);
            }
         }

         for (ChatUserInfo chatUserInfo2 : chatUserInfoArray3) {
            int n2 = this.list.indexOf(chatUserInfo2);
            if (n2 >= 0) {
               this.list.remove(n2);
            }

            this.list.add(chatUserInfo2);
         }

         for (ChatUserInfo chatUserInfo3 : chatUserInfoArray) {
            this.list.add(chatUserInfo3);
         }

         try {
            if (ChatController.this.contract != null) {
               ChatController.this.contract.handleString11(this.text, chatUserInfoArray, chatUserInfoArray2, chatUserInfoArray3);
            }
         } catch (Exception exception) {
            ChatController.this.handleString(exception.toString());
         }
      }

      @Override
      public void chatChannelRawMessageCallback(String string, ChatRawMessage[] chatRawMessageArray) {
         for (ChatRawMessage chatRawMessage : chatRawMessageArray) {
            this.linkedList.addLast(chatRawMessage);
         }

         try {
            if (ChatController.this.contract != null) {
               ChatController.this.contract.handleString7(this.text, chatRawMessageArray);
            }
         } catch (Exception exception) {
            ChatController.this.handleString(exception.toString());
         }

         while (this.linkedList.size() > ChatController.this.intValue) {
            this.linkedList.removeFirst();
         }
      }

      public IChatChannelListenerImpl(String text) {
         this.createdType = ChatController.CreatedType.Created;
         this.list = Lists.<ChatUserInfo>newArrayList();
         this.linkedList = new LinkedList();
         this.linkedList2 = new LinkedList();
         this.chatBadgeData = null;
         this.text = text;
      }

      public boolean isActive2() {
         switch (this.createdType) {
            case Connected:
            case Connecting:
               ErrorCode errorCode = ChatController.this.chat.disconnect(this.text);
               if (ErrorCode.failed(errorCode)) {
                  String string = ErrorCode.getString(errorCode);
                  ChatController.this.handleString(String.format("Error disconnecting: %s", string));
                  return false;
               }

               this.handleCreatedType(ChatController.CreatedType.Disconnecting);
               return true;
            case Created:
            case Disconnected:
            case Disconnecting:
            default:
               return false;
         }
      }

      public void handleString2(String string) {
         try {
            if (ChatController.this.contract != null) {
               ChatController.this.contract.handleString(string);
            }
         } catch (Exception exception) {
            ChatController.this.handleString(exception.toString());
         }
      }

      public void handleString(String string) {
         try {
            if (ChatController.this.contract != null) {
               ChatController.this.contract.handleString5(string);
            }
         } catch (Exception exception) {
            ChatController.this.handleString(exception.toString());
         }
      }

      @Override
      public void chatStatusCallback(String string, ErrorCode errorCode) {
         if (!ErrorCode.succeeded(errorCode)) {
            ChatController.this.hashMap.remove(string);
            this.update3();
         }
      }

      @Override
      public void chatChannelTokenizedMessageCallback(String string, ChatTokenizedMessage[] chatTokenizedMessageArray) {
         for (ChatTokenizedMessage chatTokenizedMessage : chatTokenizedMessageArray) {
            this.linkedList2.addLast(chatTokenizedMessage);
         }

         try {
            if (ChatController.this.contract != null) {
               ChatController.this.contract.handleString10(this.text, chatTokenizedMessageArray);
            }
         } catch (Exception exception) {
            ChatController.this.handleString(exception.toString());
         }

         while (this.linkedList2.size() > ChatController.this.intValue) {
            this.linkedList2.removeFirst();
         }
      }

      public void update4() {
         if (this.chatBadgeData == null) {
            this.chatBadgeData = new ChatBadgeData();
            ErrorCode errorCode = ChatController.this.chat.getBadgeData(this.text, this.chatBadgeData);
            if (ErrorCode.succeeded(errorCode)) {
               try {
                  if (ChatController.this.contract != null) {
                     ChatController.this.contract.handleString6(this.text);
                  }
               } catch (Exception exception) {
                  ChatController.this.handleString(exception.toString());
               }
            } else {
               ChatController.this.handleString("Error preparing badge data: " + ErrorCode.getString(errorCode));
            }
         }
      }

      public boolean checkString(String string) {
         if (this.createdType != ChatController.CreatedType.Connected) {
            return false;
         } else {
            ErrorCode errorCode = ChatController.this.chat.sendMessage(this.text, string);
            if (ErrorCode.failed(errorCode)) {
               String string2 = ErrorCode.getString(errorCode);
               ChatController.this.handleString(String.format("Error sending chat message: %s", string2));
               return false;
            } else {
               return true;
            }
         }
      }

      public void handleCreatedType(ChatController.CreatedType createdType) {
         if (createdType != this.createdType) {
            this.createdType = createdType;
         }
      }

      @Override
      public void chatChannelMembershipCallback(String string, ChatEvent chatEvent, ChatChannelInfo chatChannelInfo) {
         switch (chatEvent) {
            case TTV_CHAT_JOINED_CHANNEL:
               this.handleCreatedType(ChatController.CreatedType.Connected);
               this.handleString(string);
               break;
            case TTV_CHAT_LEFT_CHANNEL:
               this.update3();
         }
      }

      private void update3() {
         if (this.createdType != ChatController.CreatedType.Disconnected) {
            this.handleCreatedType(ChatController.CreatedType.Disconnected);
            this.handleString2(this.text);
            this.update();
         }
      }

      public ChatController.CreatedType getCreatedType() {
         return this.createdType;
      }

      public void handleString3(String string) {
         if (ChatController.this.noneType2 == ChatController.NoneType.None) {
            this.linkedList.clear();
            this.linkedList2.clear();
         } else {
            if (!this.linkedList.isEmpty()) {
               ListIterator listIterator = this.linkedList.listIterator();

               while (listIterator.hasNext()) {
                  ChatRawMessage chatRawMessage = (ChatRawMessage)listIterator.next();
                  if (chatRawMessage.userName.equals(string)) {
                     listIterator.remove();
                  }
               }
            }

            if (!this.linkedList2.isEmpty()) {
               ListIterator listIterator2 = this.linkedList2.listIterator();

               while (listIterator2.hasNext()) {
                  ChatTokenizedMessage chatTokenizedMessage = (ChatTokenizedMessage)listIterator2.next();
                  if (chatTokenizedMessage.displayName.equals(string)) {
                     listIterator2.remove();
                  }
               }
            }
         }

         try {
            if (ChatController.this.contract != null) {
               ChatController.this.contract.handleString4(this.text, string);
            }
         } catch (Exception exception) {
            ChatController.this.handleString(exception.toString());
         }
      }

      public boolean checkState(boolean flag) {
         this.flag = flag;
         ErrorCode errorCode = ErrorCode.TTV_EC_SUCCESS;
         errorCode = ChatController.this.chat.connect(this.text, ChatController.this.text, ChatController.this.authToken.data, this);
         if (ErrorCode.failed(errorCode)) {
            String string = ErrorCode.getString(errorCode);
            ChatController.this.handleString(String.format("Error connecting: %s", string));
            this.handleString2(this.text);
            return false;
         } else {
            this.handleCreatedType(ChatController.CreatedType.Connecting);
            this.update2();
            return true;
         }
      }

      public void update() {
         if (this.chatBadgeData != null) {
            ErrorCode errorCode = ChatController.this.chat.clearBadgeData(this.text);
            if (ErrorCode.succeeded(errorCode)) {
               this.chatBadgeData = null;

               try {
                  if (ChatController.this.contract != null) {
                     ChatController.this.contract.handleString3(this.text);
                  }
               } catch (Exception exception) {
                  ChatController.this.handleString(exception.toString());
               }
            } else {
               ChatController.this.handleString("Error releasing badge data: " + ErrorCode.getString(errorCode));
            }
         }
      }

      @Override
      public void chatBadgeDataDownloadCallback(String string, ErrorCode errorCode) {
         if (ErrorCode.succeeded(errorCode)) {
            this.update4();
         }
      }
   }

   public static enum NoneType {
      None,
      Url,
      TextureAtlas;
   }

   public static enum UninitializedType {
      Uninitialized,
      Initializing,
      Initialized,
      ShuttingDown;
   }
}
