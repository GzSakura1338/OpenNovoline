package net.minecraft.client.gui;

import net.minecraft.client.stream.NullStream;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.stream.IStream;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Session;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import tv.twitch.ErrorCode;

public class GuiStreamUnavailable extends GuiScreen {
   private static final Logger logger = LogManager.getLogger();
   private final GuiStreamUnavailable.NoFboType noFboType;
   private final List<ChatComponentTranslation> list2;
   private final GuiScreen guiScreen;
   private final IChatComponent iChatComponent = new ChatComponentTranslation("stream.unavailable.title");
   private final List<String> list = Lists.<String>newArrayList();

   @Override
   public void initGui() {
      if (this.list.isEmpty()) {
         this.list.addAll(this.fontRendererObj.listFormattedStringToWidth(this.noFboType.getIChatComponent().getFormattedText(), (int)(this.width * 0.75F)));
         if (this.list2 != null) {
            this.list.add("");

            for (ChatComponentTranslation chatComponentTranslation : this.list2) {
               this.list.add(chatComponentTranslation.getUnformattedTextForChat());
            }
         }
      }

      if (this.noFboType.getIChatComponent2() != null) {
         this.buttonList.add(new GuiButton(0, this.width / 2 - 155, this.height - 50, 150, 20, I18n.format("gui.cancel")));
         this.buttonList
            .add(new GuiButton(1, this.width / 2 - 155 + 160, this.height - 50, 150, 20, I18n.format(this.noFboType.getIChatComponent2().getFormattedText())));
      } else {
         this.buttonList.add(new GuiButton(0, this.width / 2 - 75, this.height - 50, 150, 20, I18n.format("gui.cancel")));
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      int n3 = Math.max((int)(this.height * 0.85 / 2.0 - this.list.size() * this.fontRendererObj.getHeight() / 2.0F), 50);
      this.drawCenteredString(
         this.fontRendererObj, this.iChatComponent.getFormattedText(), this.width / 2, n3 - this.fontRendererObj.getHeight() * 2, 16777215
      );

      for (String string : this.list) {
         this.drawCenteredString(this.fontRendererObj, string, this.width / 2, n3, 10526880);
         n3 += this.fontRendererObj.getHeight();
      }

      super.drawScreen(n, n2, f);
   }

   private void handleString(String string) {
      try {
         Class clazz = Class.forName("java.awt.Desktop");
         Class[] clazzArray = new Class[0];
         Object object = clazz.getMethod("getDesktop", clazzArray).invoke(null);
         clazzArray = new Class[]{URI.class};
         clazz.getMethod("browse", clazzArray).invoke(object, new URI(string));
      } catch (Throwable throwable) {
         logger.error("Couldn't open link", throwable);
      }
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id == 1) {
            switch (this.noFboType) {
               case ACCOUNT_NOT_BOUND:
               case FAILED_TWITCH_AUTH:
                  this.handleString("https://account.mojang.com/me/settings");
                  break;
               case ACCOUNT_NOT_MIGRATED:
                  this.handleString("https://account.mojang.com/migrate");
                  break;
               case UNSUPPORTED_OS_MAC:
                  this.handleString("http://www.apple.com/osx/");
                  break;
               case UNKNOWN:
               case LIBRARY_FAILURE:
               case INITIALIZATION_FAILURE:
                  this.handleString("http://bugs.mojang.com/browse/MC");
            }
         }

         this.mc.displayGuiScreen(this.guiScreen);
      }
   }

   public GuiStreamUnavailable(GuiScreen guiScreen, GuiStreamUnavailable.NoFboType noFboType) {
      this(guiScreen, noFboType, null);
   }

   public static void handleGuiScreen(GuiScreen guiScreen) {
      Minecraft minecraft = Minecraft.getMinecraft();
      IStream iStream = minecraft.getIStream();
      if (!OpenGlHelper.framebufferSupported) {
         ArrayList arrayList = Lists.newArrayList();
         arrayList.add(new ChatComponentTranslation("stream.unavailable.no_fbo.version", GL11.glGetString(7938)));
         arrayList.add(new ChatComponentTranslation("stream.unavailable.no_fbo.blend", GLContext.getCapabilities().GL_EXT_blend_func_separate));
         arrayList.add(new ChatComponentTranslation("stream.unavailable.no_fbo.arb", GLContext.getCapabilities().GL_ARB_framebuffer_object));
         arrayList.add(new ChatComponentTranslation("stream.unavailable.no_fbo.ext", GLContext.getCapabilities().GL_EXT_framebuffer_object));
         minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.NO_FBO, arrayList));
      } else if (iStream instanceof NullStream) {
         if (((NullStream)iStream).getThrowable().getMessage().contains("Can't load AMD 64-bit .dll on a IA 32-bit platform")) {
            minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.LIBRARY_ARCH_MISMATCH));
         } else {
            minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.LIBRARY_FAILURE));
         }
      } else if (!iStream.isActive6() && iStream.getErrorCode() == ErrorCode.TTV_EC_OS_TOO_OLD) {
         switch (Util.getOSType()) {
            case WINDOWS:
               minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.UNSUPPORTED_OS_WINDOWS));
               break;
            case OSX:
               minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.UNSUPPORTED_OS_MAC));
               break;
            default:
               minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.UNSUPPORTED_OS_OTHER));
         }
      } else if (!minecraft.getPropertyMap2().containsKey("twitch_access_token")) {
         if (minecraft.getSession().getSessionType() == Session.Type.LEGACY) {
            minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.ACCOUNT_NOT_MIGRATED));
         } else {
            minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.ACCOUNT_NOT_BOUND));
         }
      } else if (!iStream.isActive3()) {
         switch (iStream.getErrorType()) {
            case INVALID_TOKEN:
               minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.FAILED_TWITCH_AUTH));
               break;
            case ERROR:
            default:
               minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.FAILED_TWITCH_AUTH_ERROR));
         }
      } else if (iStream.getErrorCode() != null) {
         List list = Arrays.asList(new ChatComponentTranslation("stream.unavailable.initialization_failure.extra", ErrorCode.getString(iStream.getErrorCode())));
         minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.INITIALIZATION_FAILURE, list));
      } else {
         minecraft.displayGuiScreen(new GuiStreamUnavailable(guiScreen, GuiStreamUnavailable.NoFboType.UNKNOWN));
      }
   }

   @Override
   public void startClosing() {
   }

   public GuiStreamUnavailable(GuiScreen guiScreen, GuiStreamUnavailable.NoFboType noFboType, List<ChatComponentTranslation> list2) {
      this.guiScreen = guiScreen;
      this.noFboType = noFboType;
      this.list2 = list2;
   }

   public static enum NoFboType {
      NO_FBO(new ChatComponentTranslation("stream.unavailable.no_fbo")),
      LIBRARY_ARCH_MISMATCH(new ChatComponentTranslation("stream.unavailable.library_arch_mismatch")),
      LIBRARY_FAILURE(new ChatComponentTranslation("stream.unavailable.library_failure"), new ChatComponentTranslation("stream.unavailable.report_to_mojang")),
      UNSUPPORTED_OS_WINDOWS(new ChatComponentTranslation("stream.unavailable.not_supported.windows")),
      UNSUPPORTED_OS_MAC(
         new ChatComponentTranslation("stream.unavailable.not_supported.mac"), new ChatComponentTranslation("stream.unavailable.not_supported.mac.okay")
      ),
      UNSUPPORTED_OS_OTHER(new ChatComponentTranslation("stream.unavailable.not_supported.other")),
      ACCOUNT_NOT_MIGRATED(
         new ChatComponentTranslation("stream.unavailable.account_not_migrated"), new ChatComponentTranslation("stream.unavailable.account_not_migrated.okay")
      ),
      ACCOUNT_NOT_BOUND(
         new ChatComponentTranslation("stream.unavailable.account_not_bound"), new ChatComponentTranslation("stream.unavailable.account_not_bound.okay")
      ),
      FAILED_TWITCH_AUTH(new ChatComponentTranslation("stream.unavailable.failed_auth"), new ChatComponentTranslation("stream.unavailable.failed_auth.okay")),
      FAILED_TWITCH_AUTH_ERROR(new ChatComponentTranslation("stream.unavailable.failed_auth_error")),
      INITIALIZATION_FAILURE(
         new ChatComponentTranslation("stream.unavailable.initialization_failure"), new ChatComponentTranslation("stream.unavailable.report_to_mojang")
      ),
      UNKNOWN(new ChatComponentTranslation("stream.unavailable.unknown"), new ChatComponentTranslation("stream.unavailable.report_to_mojang"));

      private final IChatComponent iChatComponent2;
      private final IChatComponent iChatComponent;

      public IChatComponent getIChatComponent2() {
         return this.iChatComponent2;
      }

      private NoFboType(IChatComponent iChatComponent) {
         this(iChatComponent, null);
      }

      public IChatComponent getIChatComponent() {
         return this.iChatComponent;
      }

      private NoFboType(IChatComponent iChatComponent, IChatComponent iChatComponent2) {
         this.iChatComponent = iChatComponent;
         this.iChatComponent2 = iChatComponent2;
      }
   }
}
