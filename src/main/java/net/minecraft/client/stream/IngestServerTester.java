package net.minecraft.client.stream;

import com.google.common.collect.Lists;
import java.util.List;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.StatType;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.UserInfo;
import tv.twitch.broadcast.VideoParams;

public class IngestServerTester {
   public boolean flag2;
   public int intValue;
   public RTMPState rTMPState;
   public long longValue5;
   public int intValue2;
   public IStreamCallbacks iStreamCallbacks;
   public IngestServerTester.UninitalizedType uninitalizedType;
   public boolean flag5;
   public long longValue3;
   public AudioParams audioParams;
   public boolean flag6;
   public IStreamCallbacks iStreamCallbacks2;
   public long longValue4;
   public VideoParams videoParams;
   public IngestList ingestList;
   public long longValue;
   public float floatValue2;
   public Stream stream;
   public boolean flag4;
   public long longValue2;
   public List<FrameBuffer> list;
   public IStatCallbacks iStatCallbacks2;
   public IStatCallbacks iStatCallbacks;
   public IngestServer ingestServer;
   public float floatValue;
   public boolean flag;
   public boolean flag3;
   public IngestServerTester.Contract contract = null;

   public int getIntValue() {
      return this.intValue;
   }

   public IngestServerTester(Stream stream, IngestList ingestList2) {
      this.stream = null;
      this.ingestList = null;
      this.uninitalizedType = IngestServerTester.UninitalizedType.Uninitalized;
      this.longValue = 8000L;
      this.longValue2 = 2000L;
      this.longValue3 = 0L;
      this.rTMPState = RTMPState.Invalid;
      this.videoParams = null;
      this.audioParams = null;
      this.longValue4 = 0L;
      this.list = null;
      this.flag = false;
      this.iStreamCallbacks = null;
      this.iStatCallbacks = null;
      this.ingestServer = null;
      this.flag2 = false;
      this.flag3 = false;
      this.intValue = -1;
      this.intValue2 = 0;
      this.longValue5 = 0L;
      this.floatValue = 0.0F;
      this.floatValue2 = 0.0F;
      this.flag4 = false;
      this.flag5 = false;
      this.flag6 = false;
      this.iStreamCallbacks2 = new IStreamCallbacks() {
         @Override
         public void getArchivingStateCallback(ErrorCode errorCode, ArchivingState archivingState) {
         }

         @Override
         public void runCommercialCallback(ErrorCode errorCode2) {
         }

         @Override
         public void sendActionMetaDataCallback(ErrorCode errorCode3) {
         }

         @Override
         public void stopCallback(ErrorCode errorCode4) {
            if (ErrorCode.failed(errorCode4)) {
               System.out.println("IngestTester.stopCallback failed to stop - " + IngestServerTester.this.ingestServer.serverName + ": " + errorCode4.toString());
            }

            IngestServerTester.this.flag6 = false;
            IngestServerTester.this.flag4 = false;
            IngestServerTester.this.handleUninitalizedType(IngestServerTester.UninitalizedType.DoneTestingServer);
            IngestServerTester.this.ingestServer = null;
            if (IngestServerTester.this.flag2) {
               IngestServerTester.this.handleUninitalizedType(IngestServerTester.UninitalizedType.Cancelling);
            }
         }

         @Override
         public void sendEndSpanMetaDataCallback(ErrorCode errorCode5) {
         }

         @Override
         public void getIngestServersCallback(ErrorCode errorCode6, IngestList ingestList) {
         }

         @Override
         public void requestAuthTokenCallback(ErrorCode errorCode7, AuthToken authToken) {
         }

         @Override
         public void loginCallback(ErrorCode errorCode8, ChannelInfo channelInfo) {
         }

         @Override
         public void sendStartSpanMetaDataCallback(ErrorCode errorCode9) {
         }

         @Override
         public void setStreamInfoCallback(ErrorCode errorCode10) {
         }

         @Override
         public void bufferUnlockCallback(long l) {
         }

         @Override
         public void getGameNameListCallback(ErrorCode errorCode11, GameInfoList gameInfoList) {
         }

         @Override
         public void getUserInfoCallback(ErrorCode errorCode12, UserInfo userInfo) {
         }

         @Override
         public void getStreamInfoCallback(ErrorCode errorCode13, StreamInfo streamInfo) {
         }

         @Override
         public void startCallback(ErrorCode errorCode14) {
            IngestServerTester.this.flag5 = false;
            if (ErrorCode.succeeded(errorCode14)) {
               IngestServerTester.this.flag4 = true;
               IngestServerTester.this.longValue4 = System.currentTimeMillis();
               IngestServerTester.this.handleUninitalizedType(IngestServerTester.UninitalizedType.ConnectingToServer);
            } else {
               IngestServerTester.this.flag = false;
               IngestServerTester.this.handleUninitalizedType(IngestServerTester.UninitalizedType.DoneTestingServer);
            }
         }
      };
      this.iStatCallbacks2 = new IStatCallbacks() {
         @Override
         public void statCallback(StatType statType, long l2) {
            switch (statType) {
               case TTV_ST_RTMPSTATE:
                  IngestServerTester.this.rTMPState = RTMPState.lookupValue((int)l2);
                  break;
               case TTV_ST_RTMPDATASENT:
                  IngestServerTester.this.longValue3 = l2;
            }
         }
      };
      this.stream = stream;
      this.ingestList = ingestList2;
   }

   public float getFloatValue2() {
      return this.floatValue2;
   }

   public boolean checkIngestServer2(IngestServer ingestServer) {
      if (this.flag3 || this.flag2 || this.getLong() >= this.longValue) {
         this.handleUninitalizedType(IngestServerTester.UninitalizedType.DoneTestingServer);
         return true;
      } else if (!this.flag5 && !this.flag6) {
         ErrorCode errorCode = this.stream.submitVideoFrame((FrameBuffer)this.list.get(this.intValue2));
         if (ErrorCode.failed(errorCode)) {
            this.flag = false;
            this.handleUninitalizedType(IngestServerTester.UninitalizedType.DoneTestingServer);
            return false;
         } else {
            this.intValue2 = (this.intValue2 + 1) % this.list.size();
            this.stream.pollStats();
            if (this.rTMPState == RTMPState.SendVideo) {
               this.handleUninitalizedType(IngestServerTester.UninitalizedType.TestingServer);
               long l = this.getLong();
               if (l > 0L && this.longValue3 > this.longValue5) {
                  ingestServer.bitrateKbps = (float)(this.longValue3 * 8L) / (float)this.getLong();
                  this.longValue5 = this.longValue3;
               }
            }

            return true;
         }
      } else {
         return true;
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public void update4() {
      if (!this.isActive() && this.uninitalizedType != IngestServerTester.UninitalizedType.Uninitalized && !this.flag5 && !this.flag6) {
         switch (this.uninitalizedType) {
            case Starting:
            case DoneTestingServer:
               if (this.ingestServer == null) {
                  this.longValue4 = 0L;
                  this.flag3 = false;
                  this.flag = true;
                  if (this.uninitalizedType != IngestServerTester.UninitalizedType.Starting) {
                     this.intValue++;
                  }

                  if (this.intValue < this.ingestList.getServers().length) {
                     this.ingestServer = this.ingestList.getServers()[this.intValue];
                     this.checkIngestServer(this.ingestServer);
                  } else {
                     this.handleUninitalizedType(IngestServerTester.UninitalizedType.Finished);
                  }
                  break;
               }

               if (this.flag3 || !this.flag) {
                  this.ingestServer.bitrateKbps = 0.0F;
               }

               this.handleIngestServer(this.ingestServer);
               break;
            case ConnectingToServer:
            case TestingServer:
               this.checkIngestServer2(this.ingestServer);
               break;
            case Cancelling:
               this.handleUninitalizedType(IngestServerTester.UninitalizedType.Cancelled);
         }

         this.update();
         if (this.uninitalizedType == IngestServerTester.UninitalizedType.Cancelled || this.uninitalizedType == IngestServerTester.UninitalizedType.Finished) {
            this.update2();
         }
      }
   }

   public void setContract(IngestServerTester.Contract contract) {
      this.contract = contract;
   }

   public long getLong() {
      return System.currentTimeMillis() - this.longValue4;
   }

   public void update3() {
      if (this.uninitalizedType == IngestServerTester.UninitalizedType.Uninitalized) {
         this.intValue = 0;
         this.flag2 = false;
         this.flag3 = false;
         this.flag4 = false;
         this.flag5 = false;
         this.flag6 = false;
         this.iStatCallbacks = this.stream.getStatCallbacks();
         this.stream.setStatCallbacks(this.iStatCallbacks2);
         this.iStreamCallbacks = this.stream.getStreamCallbacks();
         this.stream.setStreamCallbacks(this.iStreamCallbacks2);
         this.videoParams = new VideoParams();
         this.videoParams.targetFps = 60;
         this.videoParams.maxKbps = 3500;
         this.videoParams.outputWidth = 1280;
         this.videoParams.outputHeight = 720;
         this.videoParams.pixelFormat = PixelFormat.TTV_PF_BGRA;
         this.videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
         this.videoParams.disableAdaptiveBitrate = true;
         this.videoParams.verticalFlip = false;
         this.stream.getDefaultParams(this.videoParams);
         this.audioParams = new AudioParams();
         this.audioParams.audioEnabled = false;
         this.audioParams.enableMicCapture = false;
         this.audioParams.enablePlaybackCapture = false;
         this.audioParams.enablePassthroughAudio = false;
         this.list = Lists.<FrameBuffer>newArrayList();
         int n = 3;

         for (int i = 0; i < n; i++) {
            FrameBuffer frameBuffer = this.stream.allocateFrameBuffer(this.videoParams.outputWidth * this.videoParams.outputHeight * 4);
            if (!frameBuffer.getIsValid()) {
               this.update2();
               this.handleUninitalizedType(IngestServerTester.UninitalizedType.Failed);
               return;
            }

            this.list.add(frameBuffer);
            this.stream.randomizeFrameBuffer(frameBuffer);
         }

         this.handleUninitalizedType(IngestServerTester.UninitalizedType.Starting);
         this.longValue4 = System.currentTimeMillis();
      }
   }

   public void update2() {
      this.ingestServer = null;
      if (this.list != null) {
         for (FrameBuffer frameBuffer : this.list) {
            frameBuffer.free();
         }

         this.list = null;
      }

      if (this.stream.getStatCallbacks() == this.iStatCallbacks2) {
         this.stream.setStatCallbacks(this.iStatCallbacks);
         this.iStatCallbacks = null;
      }

      if (this.stream.getStreamCallbacks() == this.iStreamCallbacks2) {
         this.stream.setStreamCallbacks(this.iStreamCallbacks);
         this.iStreamCallbacks = null;
      }
   }

   public boolean isActive() {
      return this.uninitalizedType == IngestServerTester.UninitalizedType.Finished
         || this.uninitalizedType == IngestServerTester.UninitalizedType.Cancelled
         || this.uninitalizedType == IngestServerTester.UninitalizedType.Failed;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public void update() {
      float f = (float)this.getLong();
      switch (this.uninitalizedType) {
         case Starting:
         case ConnectingToServer:
         case Uninitalized:
         case Finished:
         case Cancelled:
         case Failed:
            this.floatValue2 = 0.0F;
            break;
         case DoneTestingServer:
            this.floatValue2 = 1.0F;
            break;
         case TestingServer:
         case Cancelling:
         default:
            this.floatValue2 = f / (float)this.longValue;
      }

      switch (this.uninitalizedType) {
         case Finished:
         case Cancelled:
         case Failed:
            this.floatValue = 1.0F;
            break;
         default:
            this.floatValue = (float)this.intValue / this.ingestList.getServers().length;
            this.floatValue = this.floatValue + this.floatValue2 / this.ingestList.getServers().length;
      }
   }

   public void update5() {
      if (!this.isActive() && !this.flag2) {
         this.flag2 = true;
         if (this.ingestServer != null) {
            this.ingestServer.bitrateKbps = 0.0F;
         }
      }
   }

   public void handleIngestServer(IngestServer ingestServer) {
      if (this.flag5) {
         this.flag3 = true;
      } else if (this.flag4) {
         this.flag6 = true;
         ErrorCode errorCode = this.stream.stop(true);
         if (ErrorCode.failed(errorCode)) {
            this.iStreamCallbacks2.stopCallback(ErrorCode.TTV_EC_SUCCESS);
            System.out.println("Stop failed: " + errorCode.toString());
         }

         this.stream.pollStats();
      } else {
         this.iStreamCallbacks2.stopCallback(ErrorCode.TTV_EC_SUCCESS);
      }
   }

   public void handleUninitalizedType(IngestServerTester.UninitalizedType uninitalizedType) {
      if (uninitalizedType != this.uninitalizedType) {
         this.uninitalizedType = uninitalizedType;
         if (this.contract != null) {
            this.contract.handleIngestServerTester(this, uninitalizedType);
         }
      }
   }

   public boolean checkIngestServer(IngestServer ingestServer) {
      this.flag = true;
      this.longValue3 = 0L;
      this.rTMPState = RTMPState.Idle;
      this.ingestServer = ingestServer;
      this.flag5 = true;
      this.handleUninitalizedType(IngestServerTester.UninitalizedType.ConnectingToServer);
      ErrorCode errorCode = this.stream.start(this.videoParams, this.audioParams, ingestServer, StartFlags.TTV_Start_BandwidthTest, true);
      if (ErrorCode.failed(errorCode)) {
         this.flag5 = false;
         this.flag = false;
         this.handleUninitalizedType(IngestServerTester.UninitalizedType.DoneTestingServer);
         return false;
      } else {
         this.longValue5 = this.longValue3;
         ingestServer.bitrateKbps = 0.0F;
         this.intValue2 = 0;
         return true;
      }
   }

   public IngestServer getIngestServer() {
      return this.ingestServer;
   }

   public interface Contract {
      void handleIngestServerTester(IngestServerTester ingestServerTester, IngestServerTester.UninitalizedType uninitalizedType);
   }

   public static enum UninitalizedType {
      Uninitalized,
      Starting,
      ConnectingToServer,
      TestingServer,
      DoneTestingServer,
      Finished,
      Cancelling,
      Cancelled,
      Failed;
   }
}
