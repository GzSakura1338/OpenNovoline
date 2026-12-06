package com.thealtening.auth;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import org.checkerframework.checker.nullness.qual.NonNull;
import com.thealtening.auth.service.ServiceSwitcher;
import wtf.novoline.gui.alt.AltService;

public final class TheAlteningAuthentication {
   private final SSLController sslController;
   private static TheAlteningAuthentication instance;
   private final ServiceSwitcher serviceSwitcher = new ServiceSwitcher();
   private AltService service;

   public void updateService(@NonNull AltService altService) {
      String[] stringArray = SSLController.createTextArray();
      if (this.service != altService) {
         switch (altService) {
            case MOJANG:
               this.sslController.enableCertificateValidation();
               break;
            case THEALTENING:
               this.sslController.disableCertificateValidation();
         }

         this.service = this.serviceSwitcher.switchToService(altService);
      }
   }

   private TheAlteningAuthentication(@NonNull AltService altService) throws Throwable {
      this.sslController = new SSLController();
      this.updateService(altService);
   }

   private static TheAlteningAuthentication getInstance(@NonNull AltService altService) {
      String[] stringArray = SSLController.createTextArray();
      if (instance == null) {
         try {
            instance = new TheAlteningAuthentication(altService);
         } catch (KeyManagementException | NoSuchAlgorithmException object) {
            SSLController.LOGGER.warn(object);
         } catch (Throwable throwable) {
            SSLController.LOGGER.warn("Unexpected error occurred while executing...", throwable);
         }
      } else if (instance.getService() != altService) {
         instance.updateService(altService);
      }

      return instance;
   }

   public @NonNull AltService getService() {
      return this.service;
   }
}
