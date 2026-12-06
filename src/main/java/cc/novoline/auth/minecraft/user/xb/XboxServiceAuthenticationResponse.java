package cc.novoline.auth.minecraft.user.xb;

import cc.novoline.auth.minecraft.user.preq.Validatable;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Objects;

public class XboxServiceAuthenticationResponse implements Validatable {
   private final String token;
   private final String uhs;

   public XboxServiceAuthenticationResponse(String token, String uhs) {
      this.token = token;
      this.uhs = uhs;
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         XboxServiceAuthenticationResponse that = (XboxServiceAuthenticationResponse)o;
         return Objects.equals(this.token, that.token) && Objects.equals(this.uhs, that.uhs);
      } else {
         return false;
      }
   }

   public int hashCode() {
      int result = this.token != null ? this.token.hashCode() : 0;
      return 31 * result + (this.uhs != null ? this.uhs.hashCode() : 0);
   }

   public String getToken() {
      return this.token;
   }

   public String getUHS() {
      return this.uhs;
   }

   public String toString() {
      return "XboxServiceAuthenticationResponse{token='" + this.token + '\'' + ", uhs='" + this.uhs + '\'' + '}';
   }

   @Override
   public void validate() {
      Validatable.notEmpty(this.token, "token");
      Validatable.notEmpty(this.uhs, "uhs");
   }

   public static class Deserializer implements JsonDeserializer<XboxServiceAuthenticationResponse> {
      public XboxServiceAuthenticationResponse deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
         JsonObject o = json.getAsJsonObject();
         return new XboxServiceAuthenticationResponse(
            o.get("Token").getAsString(),
            o.get("DisplayClaims").getAsJsonObject().get("xui").getAsJsonArray().get(0).getAsJsonObject().get("uhs").getAsString()
         );
      }
   }
}
