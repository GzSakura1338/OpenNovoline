package com.thealtening.auth.service;

import java.net.URL;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wtf.novoline.gui.alt.AltService;

public final class ServiceSwitcher {
   private static final Logger LOGGER = LogManager.getLogger();
   private final FieldAdapter userAuthentication;
   private final FieldAdapter minecraftSessionService = new FieldAdapter("com.mojang.authlib.yggdrasil.YggdrasilMinecraftSessionService");

   public ServiceSwitcher() {
      this.userAuthentication = new FieldAdapter("com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication");

      try {
         String[] stringArray = new String[]{".minecraft.net", ".mojang.com", ".thealtening.com"};
         this.minecraftSessionService.set("WHITELISTED_DOMAINS", stringArray);
      } catch (Throwable throwable) {
         LOGGER.warn(throwable);
      }
   }

   public AltService switchToService(AltService altService) {
      try {
         String string = altService.getText2();
         FieldAdapter fieldAdapter = this.userAuthentication;
         fieldAdapter.set("BASE_URL", string);
         fieldAdapter.set("ROUTE_AUTHENTICATE", new URL(string + "authenticate"));
         fieldAdapter.set("ROUTE_INVALIDATE", new URL(string + "invalidate"));
         fieldAdapter.set("ROUTE_REFRESH", new URL(string + "refresh"));
         fieldAdapter.set("ROUTE_VALIDATE", new URL(string + "validate"));
         fieldAdapter.set("ROUTE_SIGNOUT", new URL(string + "signout"));
         String string2 = altService.getText();
         FieldAdapter fieldAdapter2 = this.minecraftSessionService;
         fieldAdapter2.set("BASE_URL", string2 + "session/minecraft/");
         fieldAdapter2.set("JOIN_URL", new URL(string2 + "session/minecraft/join"));
         fieldAdapter2.set("CHECK_URL", new URL(string2 + "session/minecraft/hasJoined"));
         return altService;
      } catch (Exception exception) {
         LOGGER.warn(exception);
         return AltService.MOJANG;
      }
   }
}
