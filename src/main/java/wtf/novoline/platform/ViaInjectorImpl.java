package wtf.novoline.platform;

import com.viaversion.viaversion.api.platform.ViaInjector;
import com.viaversion.viaversion.libs.gson.JsonObject;

public class ViaInjectorImpl implements ViaInjector {
   @Override
   public void uninject() {
   }

   @Override
   public int getServerProtocolVersion() {
      return 47;
   }

   @Override
   public String getDecoderName() {
      return "via-decoder";
   }

   @Override
   public JsonObject getDump() {
      return new JsonObject();
   }

   @Override
   public void inject() {
   }

   @Override
   public String getEncoderName() {
      return "via-encoder";
   }
}
