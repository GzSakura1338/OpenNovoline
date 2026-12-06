package cc.novoline.auth.minecraft.user;

import cc.novoline.auth.minecraft.auth.UUIDTypeAdapter;
import cc.novoline.auth.minecraft.exceptions.ParseException;
import cc.novoline.auth.minecraft.user.preq.Validatable;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.lang.reflect.Type;
import java.util.UUID;
import org.apache.log4j.Logger;

public class GsonParser<V extends Validatable> implements Parser<V> {
   private final Gson gson;
   private final Type type;

   public GsonParser(Gson gson, Type type) {
      this.gson = gson;
      this.type = type;
   }

   public static <V extends Validatable> GsonParser<V> defaultParser(Type type) {
      return new GsonParser<>(new GsonBuilder().create(), type);
   }

   public static <V extends Validatable> GsonParser<V> withDashlessUUIDAdapter(Type type) {
      return new GsonParser<>(new GsonBuilder().registerTypeAdapter(UUID.class, new UUIDTypeAdapter()).create(), type);
   }

   public static <V extends Validatable> GsonParser<V> lowerCaseWithUnderscores(Type type) {
      return new GsonParser<>(new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create(), type);
   }

   public static <V extends Validatable> GsonParser<V> upperCamelCase(Type type) {
      return new GsonParser<>(new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE).create(), type);
   }

   public static <V extends Validatable> GsonParser<V> withDeserializer(Type type, Object typeAdapter) {
      return new GsonParser<>(new GsonBuilder().registerTypeAdapter(type, typeAdapter).create(), type);
   }

   @Override
   public V parseResponse(Logger logger, String response) throws ParseException {
      logger.trace("Parsing response");

      V result;
      try {
         result = this.gson.fromJson(response, this.type);
      } catch (RuntimeException runtimeException) {
         throw new ParseException(runtimeException);
      }

      logger.trace("Validating response");

      try {
         result.validate();
         return result;
      } catch (ParseException parseException) {
         throw parseException;
      } catch (RuntimeException runtimeException2) {
         throw new ParseException(runtimeException2);
      }
   }
}
