package net.minecraft.client.stream;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.Core;
import tv.twitch.ErrorCode;
import tv.twitch.MessageLevel;
import tv.twitch.StandardCoreAPI;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.AudioDeviceType;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.DesktopStreamAPI;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.StatType;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.StreamInfoForSetting;
import tv.twitch.broadcast.UserInfo;
import tv.twitch.broadcast.VideoParams;
import wtf.novoline.util.RingBuffer;

public class BroadcastController {
   private static final Logger logger = LogManager.getLogger();
   private static final RingBuffer<String> ringBuffer = new RingBuffer<>(String.class, 50);
   public List<FrameBuffer> list;
   public IngestServer ingestServer;
   public String text3;
   public UserInfo userInfo;
   public boolean flag3;
   public IStatCallbacks iStatCallbacks;
   private ErrorCode errorCode;
   private String text;
   public boolean flag2;
   public Core core;
   public VideoParams videoParams;
   public AuthToken authToken;
   public Stream stream;
   public ChannelInfo channelInfo;
   public final int intValue = 30;
   public IngestList ingestList;
   public BroadcastController.Contract contract;
   public BroadcastController.UninitializedType uninitializedType;
   public boolean flag;
   public IStreamCallbacks iStreamCallbacks;
   public StreamInfo streamInfo;
   public List<FrameBuffer> list2;
   public boolean flag4;
   public String text2;
   public long longValue;
   public ArchivingState archivingState;
   public IngestServerTester ingestServerTester;
   public AudioParams audioParams;
   public String text5;
   public String text4;
   public final int intValue2 = 3;

   public void update2() {
      long l = System.nanoTime();
      long l2 = (l - this.longValue) / 1000000000L;
      if (l2 >= 30L) {
         this.longValue = l;
         ErrorCode errorCode = this.stream.getStreamInfo(this.authToken, this.text5);
         if (ErrorCode.failed(errorCode)) {
            String string = ErrorCode.getString(errorCode);
            this.handleString2(String.format("Error in TTV_GetStreamInfo: %s", string));
         }
      }
   }

   public void update() {
      for (FrameBuffer frameBuffer : this.list) {
         frameBuffer.free();
      }

      this.list2.clear();
      this.list.clear();
   }

   public boolean checkString3(String string, long l, long l2, String string2, String string3) {
      if (l2 == -1L) {
         this.handleString2(String.format("Invalid sequence id: %d\n", l2));
         return false;
      } else {
         ErrorCode errorCode = this.stream.sendEndSpanMetaData(this.authToken, string, l, l2, string2, string3);
         if (ErrorCode.failed(errorCode)) {
            String string4 = ErrorCode.getString(errorCode);
            this.handleString2(String.format("Error in SendStopSpanMetaData: %s\n", string4));
            return false;
         } else {
            return true;
         }
      }
   }

   public boolean isActive5() {
      if (!this.isActive6()) {
         return false;
      } else {
         ErrorCode errorCode = this.stream.stop(true);
         if (ErrorCode.failed(errorCode)) {
            String string = ErrorCode.getString(errorCode);
            this.handleString2(String.format("Error while stopping the broadcast: %s", string));
            return false;
         } else {
            this.handleUninitializedType(BroadcastController.UninitializedType.Stopping);
            return ErrorCode.succeeded(errorCode);
         }
      }
   }

   public void handleFloat(float f) {
      this.stream.setVolume(AudioDeviceType.TTV_RECORDER_DEVICE, f);
   }

   public FrameBuffer getFrameBuffer() {
      if (this.list2.isEmpty()) {
         this.handleString2(String.format("Out of free buffers, this should never happen"));
         return null;
      } else {
         FrameBuffer frameBuffer = (FrameBuffer)this.list2.get(this.list2.size() - 1);
         this.list2.remove(this.list2.size() - 1);
         return frameBuffer;
      }
   }

   public boolean isActive6() {
      return this.uninitializedType == BroadcastController.UninitializedType.Broadcasting
         || this.uninitializedType == BroadcastController.UninitializedType.Paused;
   }

   public boolean isActive() {
      if (this.flag2) {
         return false;
      } else {
         this.stream.setStreamCallbacks(this.iStreamCallbacks);
         ErrorCode errorCode = this.core.initialize(this.text2, System.getProperty("java.library.path"));
         if (!this.checkErrorCode(errorCode)) {
            this.stream.setStreamCallbacks(null);
            this.errorCode = errorCode;
            return false;
         } else {
            errorCode = this.core.setTraceLevel(MessageLevel.TTV_ML_ERROR);
            if (!this.checkErrorCode(errorCode)) {
               this.stream.setStreamCallbacks(null);
               this.core.shutdown();
               this.errorCode = errorCode;
               return false;
            } else if (ErrorCode.succeeded(errorCode)) {
               this.flag2 = true;
               this.handleUninitializedType(BroadcastController.UninitializedType.Initialized);
               return true;
            } else {
               this.errorCode = errorCode;
               this.core.shutdown();
               return false;
            }
         }
      }
   }

   public void update4() {
      if (this.uninitializedType != BroadcastController.UninitializedType.Uninitialized) {
         if (this.ingestServerTester != null) {
            this.ingestServerTester.update5();
         }

         for (; this.ingestServerTester != null; this.update3()) {
            try {
               Thread.sleep(200L);
            } catch (Exception exception) {
               this.handleString2(exception.toString());
            }
         }

         this.isActive7();
      }
   }

   public boolean alwaysTrue() {
      return true;
   }

   public boolean checkString(String string, long l, String string2, String string3) {
      ErrorCode errorCode = this.stream.sendActionMetaData(this.authToken, string, l, string2, string3);
      if (ErrorCode.failed(errorCode)) {
         String string4 = ErrorCode.getString(errorCode);
         this.handleString2(String.format("Error while sending meta data: %s\n", string4));
         return false;
      } else {
         return true;
      }
   }

   public void handleFloat2(float f) {
      this.stream.setVolume(AudioDeviceType.TTV_PLAYBACK_DEVICE, f);
   }

   public ErrorCode getErrorCode(FrameBuffer frameBuffer) {
      if (this.isActive12()) {
         this.isActive9();
      } else if (!this.isActive6()) {
         return ErrorCode.TTV_EC_STREAM_NOT_STARTED;
      }

      ErrorCode errorCode = this.stream.submitVideoFrame(frameBuffer);
      if (errorCode != ErrorCode.TTV_EC_SUCCESS) {
         String string = ErrorCode.getString(errorCode);
         if (ErrorCode.succeeded(errorCode)) {
            this.handleString(String.format("Warning in SubmitTexturePointer: %s\n", string));
         } else {
            this.handleString2(String.format("Error in SubmitTexturePointer: %s\n", string));
            this.isActive5();
         }

         if (this.contract != null) {
            this.contract.handleErrorCode(errorCode);
         }
      }

      return errorCode;
   }

   public BroadcastController() {
      this.text = null;
      this.contract = null;
      this.text2 = "";
      this.text3 = "";
      this.text4 = "";
      this.flag = true;
      this.list = Lists.<FrameBuffer>newArrayList();
      this.list2 = Lists.<FrameBuffer>newArrayList();
      this.flag2 = false;
      this.flag3 = false;
      this.flag4 = false;
      this.uninitializedType = BroadcastController.UninitializedType.Uninitialized;
      this.text5 = null;
      this.videoParams = null;
      this.audioParams = null;
      this.ingestList = new IngestList(new IngestServer[0]);
      this.ingestServer = null;
      this.authToken = new AuthToken();
      this.channelInfo = new ChannelInfo();
      this.userInfo = new UserInfo();
      this.streamInfo = new StreamInfo();
      this.archivingState = new ArchivingState();
      this.longValue = 0L;
      this.ingestServerTester = null;
      this.iStreamCallbacks = new IStreamCallbacks() {
         @Override
         public void getGameNameListCallback(ErrorCode errorCode2, GameInfoList gameInfoList) {
            if (ErrorCode.failed(errorCode2)) {
               String string = ErrorCode.getString(errorCode2);
               BroadcastController.this.handleString2(String.format("GameNameListCallback got failure: %s", string));
            }

            try {
               if (BroadcastController.this.contract != null) {
                  BroadcastController.this.contract.handleErrorCode4(errorCode2, gameInfoList == null ? new GameInfo[0] : gameInfoList.list);
               }
            } catch (Exception exception) {
               BroadcastController.this.handleString2(exception.toString());
            }
         }

         @Override
         public void getUserInfoCallback(ErrorCode errorCode3, UserInfo userInfo) {
            BroadcastController.this.userInfo = userInfo;
            if (ErrorCode.failed(errorCode3)) {
               String string2 = ErrorCode.getString(errorCode3);
               BroadcastController.this.handleString2(String.format("UserInfoDoneCallback got failure: %s", string2));
            }
         }

         @Override
         public void getStreamInfoCallback(ErrorCode errorCode4, StreamInfo streamInfo) {
            if (ErrorCode.succeeded(errorCode4)) {
               BroadcastController.this.streamInfo = streamInfo;

               try {
                  if (BroadcastController.this.contract != null) {
                     BroadcastController.this.contract.handleStreamInfo(streamInfo);
                  }
               } catch (Exception exception2) {
                  BroadcastController.this.handleString2(exception2.toString());
               }
            } else {
               String string3 = ErrorCode.getString(errorCode4);
               BroadcastController.this.handleString(String.format("StreamInfoDoneCallback got failure: %s", string3));
            }
         }

         @Override
         public void runCommercialCallback(ErrorCode errorCode) {
            if (ErrorCode.failed(errorCode)) {
               String string4 = ErrorCode.getString(errorCode);
               BroadcastController.this.handleString(String.format("RunCommercialCallback got failure: %s", string4));
            }
         }

         @Override
         public void getIngestServersCallback(ErrorCode errorCode6, IngestList ingestList) {
            if (ErrorCode.succeeded(errorCode6)) {
               BroadcastController.this.ingestList = ingestList;
               BroadcastController.this.ingestServer = BroadcastController.this.ingestList.getDefaultServer();
               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.ReceivedIngestServers);

               try {
                  if (BroadcastController.this.contract != null) {
                     BroadcastController.this.contract.handleIngestList(ingestList);
                  }
               } catch (Exception exception3) {
                  BroadcastController.this.handleString2(exception3.toString());
               }
            } else {
               String string5 = ErrorCode.getString(errorCode6);
               BroadcastController.this.handleString2(String.format("IngestListCallback got failure: %s", string5));
               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.LoggingIn);
            }
         }

         @Override
         public void requestAuthTokenCallback(ErrorCode errorCode7, AuthToken authToken) {
            if (ErrorCode.succeeded(errorCode7)) {
               BroadcastController.this.authToken = authToken;
               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.Authenticated);
            } else {
               BroadcastController.this.authToken.data = "";
               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.Initialized);
               String string6 = ErrorCode.getString(errorCode7);
               BroadcastController.this.handleString2(String.format("RequestAuthTokenDoneCallback got failure: %s", string6));
            }

            try {
               if (BroadcastController.this.contract != null) {
                  BroadcastController.this.contract.handleErrorCode8(errorCode7, authToken);
               }
            } catch (Exception exception4) {
               BroadcastController.this.handleString2(exception4.toString());
            }
         }

         @Override
         public void stopCallback(ErrorCode errorCode8) {
            if (ErrorCode.succeeded(errorCode8)) {
               BroadcastController.this.videoParams = null;
               BroadcastController.this.audioParams = null;
               BroadcastController.this.update();

               try {
                  if (BroadcastController.this.contract != null) {
                     BroadcastController.this.contract.update4();
                  }
               } catch (Exception exception5) {
                  BroadcastController.this.handleString2(exception5.toString());
               }

               if (BroadcastController.this.flag3) {
                  BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.ReadyToBroadcast);
               } else {
                  BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.Initialized);
               }
            } else {
               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.ReadyToBroadcast);
               String string7 = ErrorCode.getString(errorCode8);
               BroadcastController.this.handleString2(String.format("stopCallback got failure: %s", string7));
            }
         }

         @Override
         public void loginCallback(ErrorCode errorCode9, ChannelInfo channelInfo) {
            if (ErrorCode.succeeded(errorCode9)) {
               BroadcastController.this.channelInfo = channelInfo;
               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.LoggedIn);
               BroadcastController.this.flag3 = true;
            } else {
               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.Initialized);
               BroadcastController.this.flag3 = false;
               String string8 = ErrorCode.getString(errorCode9);
               BroadcastController.this.handleString2(String.format("LoginCallback got failure: %s", string8));
            }

            try {
               if (BroadcastController.this.contract != null) {
                  BroadcastController.this.contract.handleErrorCode2(errorCode9);
               }
            } catch (Exception exception6) {
               BroadcastController.this.handleString2(exception6.toString());
            }
         }

         @Override
         public void getArchivingStateCallback(ErrorCode errorCode10, ArchivingState archivingState) {
            BroadcastController.this.archivingState = archivingState;
            if (ErrorCode.failed(errorCode10)) {
            }
         }

         @Override
         public void bufferUnlockCallback(long l) {
            FrameBuffer frameBuffer = FrameBuffer.lookupBuffer(l);
            BroadcastController.this.list2.add(frameBuffer);
         }

         @Override
         public void setStreamInfoCallback(ErrorCode errorCode11) {
            if (ErrorCode.failed(errorCode11)) {
               String string9 = ErrorCode.getString(errorCode11);
               BroadcastController.this.handleString(String.format("SetStreamInfoCallback got failure: %s", string9));
            }
         }

         @Override
         public void sendEndSpanMetaDataCallback(ErrorCode errorCode12) {
            if (ErrorCode.failed(errorCode12)) {
               String string10 = ErrorCode.getString(errorCode12);
               BroadcastController.this.handleString2(String.format("sendEndSpanMetaDataCallback got failure: %s", string10));
            }
         }

         @Override
         public void startCallback(ErrorCode errorCode13) {
            if (ErrorCode.succeeded(errorCode13)) {
               try {
                  if (BroadcastController.this.contract != null) {
                     BroadcastController.this.contract.update10();
                  }
               } catch (Exception exception7) {
                  BroadcastController.this.handleString2(exception7.toString());
               }

               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.Broadcasting);
            } else {
               BroadcastController.this.videoParams = null;
               BroadcastController.this.audioParams = null;
               BroadcastController.this.handleUninitializedType(BroadcastController.UninitializedType.ReadyToBroadcast);

               try {
                  if (BroadcastController.this.contract != null) {
                     BroadcastController.this.contract.handleErrorCode3(errorCode13);
                  }
               } catch (Exception exception8) {
                  BroadcastController.this.handleString2(exception8.toString());
               }

               String string11 = ErrorCode.getString(errorCode13);
               BroadcastController.this.handleString2(String.format("startCallback got failure: %s", string11));
            }
         }

         @Override
         public void sendStartSpanMetaDataCallback(ErrorCode errorCode14) {
            if (ErrorCode.failed(errorCode14)) {
               String string12 = ErrorCode.getString(errorCode14);
               BroadcastController.this.handleString2(String.format("sendStartSpanMetaDataCallback got failure: %s", string12));
            }
         }

         @Override
         public void sendActionMetaDataCallback(ErrorCode errorCode15) {
            if (ErrorCode.failed(errorCode15)) {
               String string13 = ErrorCode.getString(errorCode15);
               BroadcastController.this.handleString2(String.format("sendActionMetaDataCallback got failure: %s", string13));
            }
         }
      };
      this.iStatCallbacks = new IStatCallbacks() {
         @Override
         public void statCallback(StatType statType, long l2) {
         }
      };
      this.core = Core.getInstance();
      if (Core.getInstance() == null) {
         this.core = new Core(new StandardCoreAPI());
      }

      this.stream = new Stream(new DesktopStreamAPI());
   }

   public void setText2(String string) {
      this.text2 = string;
   }

   public boolean checkString2(String string, AuthToken authToken) {
      if (this.isActive11()) {
         return false;
      } else {
         this.isActive10();
         if (string == null || string.isEmpty()) {
            this.handleString2("Username must be valid");
            return false;
         } else if (authToken != null && authToken.data != null && !authToken.data.isEmpty()) {
            this.text5 = string;
            this.authToken = authToken;
            if (this.isFlag2()) {
               this.handleUninitializedType(BroadcastController.UninitializedType.Authenticated);
            }

            return true;
         } else {
            this.handleString2("Auth token must be valid");
            return false;
         }
      }
   }

   public boolean isFlag2() {
      return this.flag2;
   }

   public boolean isActive12() {
      return this.uninitializedType == BroadcastController.UninitializedType.Paused;
   }

   public boolean checkErrorCode(ErrorCode errorCode) {
      if (ErrorCode.failed(errorCode)) {
         this.handleString2(ErrorCode.getString(errorCode));
         return false;
      } else {
         return true;
      }
   }

   public void handleFrameBuffer(FrameBuffer frameBuffer) {
      try {
         this.stream.captureFrameBuffer_ReadPixels(frameBuffer);
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Trying to submit a frame to Twitch");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Broadcast State");
         crashReportCategory.addCrashSection("Last reported errors", Arrays.toString(ringBuffer.toArray()));
         crashReportCategory.addCrashSection("Buffer", frameBuffer);
         crashReportCategory.addCrashSection("Free buffer count", this.list2.size());
         crashReportCategory.addCrashSection("Capture buffer count", this.list.size());
         throw new ReportedException(crashReport);
      }
   }

   public void setContract(BroadcastController.Contract contract) {
      this.contract = contract;
   }

   public boolean isActive9() {
      if (!this.isActive12()) {
         return false;
      } else {
         this.handleUninitializedType(BroadcastController.UninitializedType.Broadcasting);
         return true;
      }
   }

   public void update3() {
      if (this.stream != null && this.flag2) {
         ErrorCode errorCode = this.stream.pollTasks();
         this.checkErrorCode(errorCode);
         if (this.isActive11()) {
            this.ingestServerTester.update4();
            if (this.ingestServerTester.isActive()) {
               this.ingestServerTester = null;
               this.handleUninitializedType(BroadcastController.UninitializedType.ReadyToBroadcast);
            }
         }

         switch (this.uninitializedType) {
            case Authenticated:
               this.handleUninitializedType(BroadcastController.UninitializedType.LoggingIn);
               errorCode = this.stream.login(this.authToken);
               if (ErrorCode.failed(errorCode)) {
                  String string = ErrorCode.getString(errorCode);
                  this.handleString2(String.format("Error in TTV_Login: %s\n", string));
               }
               break;
            case LoggedIn:
               this.handleUninitializedType(BroadcastController.UninitializedType.FindingIngestServer);
               errorCode = this.stream.getIngestServers(this.authToken);
               if (ErrorCode.failed(errorCode)) {
                  this.handleUninitializedType(BroadcastController.UninitializedType.LoggedIn);
                  String string2 = ErrorCode.getString(errorCode);
                  this.handleString2(String.format("Error in TTV_GetIngestServers: %s\n", string2));
               }
               break;
            case ReceivedIngestServers:
               this.handleUninitializedType(BroadcastController.UninitializedType.ReadyToBroadcast);
               errorCode = this.stream.getUserInfo(this.authToken);
               if (ErrorCode.failed(errorCode)) {
                  String string3 = ErrorCode.getString(errorCode);
                  this.handleString2(String.format("Error in TTV_GetUserInfo: %s\n", string3));
               }

               this.update2();
               errorCode = this.stream.getArchivingState(this.authToken);
               if (ErrorCode.failed(errorCode)) {
                  String string4 = ErrorCode.getString(errorCode);
                  this.handleString2(String.format("Error in TTV_GetArchivingState: %s\n", string4));
               }
            case Starting:
            case Stopping:
            case FindingIngestServer:
            case Authenticating:
            case Initialized:
            case Uninitialized:
            case IngestTesting:
            default:
               break;
            case Paused:
            case Broadcasting:
               this.update2();
         }
      }
   }

   public IngestServer getIngestServer() {
      return this.ingestServer;
   }

   public boolean isFlag3() {
      return this.flag3;
   }

   public boolean isActive3() {
      for (int i = 0; i < 3; i++) {
         FrameBuffer frameBuffer = this.stream.allocateFrameBuffer(this.videoParams.outputWidth * this.videoParams.outputHeight * 4);
         if (!frameBuffer.getIsValid()) {
            this.handleString2(String.format("Error while allocating frame buffer"));
            return false;
         }

         this.list.add(frameBuffer);
         this.list2.add(frameBuffer);
      }

      return true;
   }

   public StreamInfo getStreamInfo() {
      return this.streamInfo;
   }

   public IngestServerTester getIngestServerTester() {
      return this.ingestServerTester;
   }

   public boolean isActive11() {
      return this.uninitializedType == BroadcastController.UninitializedType.IngestTesting;
   }

   public long getLong(String string, long l, String string2, String string3) {
      long l2 = this.stream.sendStartSpanMetaData(this.authToken, string, l, string2, string3);
      if (l2 == -1L) {
         this.handleString2(String.format("Error in SendStartSpanMetaData\n"));
      }

      return l2;
   }

   public void handleUninitializedType(BroadcastController.UninitializedType uninitializedType) {
      if (uninitializedType != this.uninitializedType) {
         this.uninitializedType = uninitializedType;

         try {
            if (this.contract != null) {
               this.contract.handleUninitializedType2(uninitializedType);
            }
         } catch (Exception exception) {
            this.handleString2(exception.toString());
         }
      }
   }

   public ChannelInfo getChannelInfo() {
      return this.channelInfo;
   }

   public void handleString2(String string) {
      this.text = string;
      ringBuffer.add("<Error> " + string);
      logger.error(TwitchStream.marker, "[Broadcast controller] {}", string);
   }

   public boolean isActive7() {
      if (!this.flag2) {
         return true;
      } else if (this.isActive11()) {
         return false;
      } else {
         this.flag4 = true;
         this.isActive10();
         this.stream.setStreamCallbacks(null);
         this.stream.setStatCallbacks(null);
         ErrorCode errorCode = this.core.shutdown();
         this.checkErrorCode(errorCode);
         this.flag2 = false;
         this.flag4 = false;
         this.handleUninitializedType(BroadcastController.UninitializedType.Uninitialized);
         return true;
      }
   }

   public PixelFormat getPixelFormat() {
      return PixelFormat.TTV_PF_RGBA;
   }

   public void handleString(String string) {
      ringBuffer.add("<Warning> " + string);
      logger.warn(TwitchStream.marker, "[Broadcast controller] {}", string);
   }

   public VideoParams getVideoParams(int n, int n2, float f, float f2) {
      int[] nArray = this.stream.getMaxResolution(n, n2, f, f2);
      VideoParams videoParams = new VideoParams();
      videoParams.maxKbps = n;
      videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
      videoParams.pixelFormat = this.getPixelFormat();
      videoParams.targetFps = n2;
      videoParams.outputWidth = nArray[0];
      videoParams.outputHeight = nArray[1];
      videoParams.disableAdaptiveBitrate = false;
      videoParams.verticalFlip = false;
      return videoParams;
   }

   public boolean isActive2() {
      if (!this.isActive6()) {
         return false;
      } else {
         ErrorCode errorCode = this.stream.pauseVideo();
         if (ErrorCode.failed(errorCode)) {
            this.isActive5();
            String string = ErrorCode.getString(errorCode);
            this.handleString2(String.format("Error pausing stream: %s\n", string));
         } else {
            this.handleUninitializedType(BroadcastController.UninitializedType.Paused);
         }

         return ErrorCode.succeeded(errorCode);
      }
   }

   public IngestServerTester getIngestServerTester2() {
      if (!this.isActive8() || this.ingestList == null) {
         return null;
      } else if (this.isActive11()) {
         return null;
      } else {
         this.ingestServerTester = new IngestServerTester(this.stream, this.ingestList);
         this.ingestServerTester.update3();
         this.handleUninitializedType(BroadcastController.UninitializedType.IngestTesting);
         return this.ingestServerTester;
      }
   }

   public long getLong2() {
      return this.stream.getStreamTime();
   }

   public boolean isActive8() {
      return this.uninitializedType == BroadcastController.UninitializedType.ReadyToBroadcast;
   }

   public IngestList getIngestList() {
      return this.ingestList;
   }

   public boolean isActive4() {
      if (!this.isActive6()) {
         return false;
      } else {
         ErrorCode errorCode = this.stream.runCommercial(this.authToken);
         this.checkErrorCode(errorCode);
         return ErrorCode.succeeded(errorCode);
      }
   }

   public boolean isActive10() {
      if (this.isActive11()) {
         return false;
      } else {
         if (this.isActive6()) {
            this.stream.stop(false);
         }

         this.text5 = "";
         this.authToken = new AuthToken();
         if (!this.flag3) {
            return false;
         } else {
            this.flag3 = false;
            if (!this.flag4) {
               try {
                  if (this.contract != null) {
                     this.contract.update7();
                  }
               } catch (Exception exception) {
                  this.handleString2(exception.toString());
               }
            }

            this.handleUninitializedType(BroadcastController.UninitializedType.Initialized);
            return true;
         }
      }
   }

   public ErrorCode getErrorCode2() {
      return this.errorCode;
   }

   public boolean checkString4(String string, String string2, String string3) {
      if (!this.flag3) {
         return false;
      } else {
         if (string == null || string.equals("")) {
            string = this.text5;
         }

         if (string2 == null) {
            string2 = "";
         }

         if (string3 == null) {
            string3 = "";
         }

         StreamInfoForSetting streamInfoForSetting = new StreamInfoForSetting();
         streamInfoForSetting.streamTitle = string3;
         streamInfoForSetting.gameName = string2;
         ErrorCode errorCode = this.stream.setStreamInfo(this.authToken, string, streamInfoForSetting);
         this.checkErrorCode(errorCode);
         return ErrorCode.succeeded(errorCode);
      }
   }

   public void setIngestServer(IngestServer ingestServer) {
      this.ingestServer = ingestServer;
   }

   public boolean checkVideoParams(VideoParams videoParams) {
      if (videoParams != null && this.isActive8()) {
         this.videoParams = videoParams.clone();
         this.audioParams = new AudioParams();
         this.audioParams.audioEnabled = this.flag && this.alwaysTrue();
         this.audioParams.enableMicCapture = this.audioParams.audioEnabled;
         this.audioParams.enablePlaybackCapture = this.audioParams.audioEnabled;
         this.audioParams.enablePassthroughAudio = false;
         if (!this.isActive3()) {
            this.videoParams = null;
            this.audioParams = null;
            return false;
         } else {
            ErrorCode errorCode = this.stream.start(videoParams, this.audioParams, this.ingestServer, StartFlags.None, true);
            if (ErrorCode.failed(errorCode)) {
               this.update();
               String string = ErrorCode.getString(errorCode);
               this.handleString2(String.format("Error while starting to broadcast: %s", string));
               this.videoParams = null;
               this.audioParams = null;
               return false;
            } else {
               this.handleUninitializedType(BroadcastController.UninitializedType.Starting);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public interface Contract {
      void handleIngestList(IngestList ingestList);

      void handleErrorCode2(ErrorCode errorCode);

      void handleErrorCode4(ErrorCode errorCode, GameInfo[] gameInfoArray);

      void handleErrorCode(ErrorCode errorCode);

      void handleStreamInfo(StreamInfo streamInfo);

      void handleErrorCode8(ErrorCode errorCode, AuthToken authToken);

      void handleErrorCode3(ErrorCode errorCode);

      void handleUninitializedType2(BroadcastController.UninitializedType uninitializedType);

      void update10();

      void update4();

      void update7();
   }

   public static enum UninitializedType {
      Uninitialized,
      Initialized,
      Authenticating,
      Authenticated,
      LoggingIn,
      LoggedIn,
      FindingIngestServer,
      ReceivedIngestServers,
      ReadyToBroadcast,
      Starting,
      Broadcasting,
      Stopping,
      Paused,
      IngestTesting;
   }
}
