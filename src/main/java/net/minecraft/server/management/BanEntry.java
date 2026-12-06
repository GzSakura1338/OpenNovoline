package net.minecraft.server.management;

import com.google.gson.JsonObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class BanEntry<T> extends UserListEntry<T> {
   public static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
   public final Date banEndDate;
   public final String bannedBy;
   public final Date banStartDate;
   public final String reason;

   @Override
   public boolean hasBanExpired() {
      return this.banEndDate != null && this.banEndDate.before(new Date());
   }

   public BanEntry(T t, Date date, String string, Date banEndDate, String string2) {
      super((T)t);
      this.banStartDate = date == null ? new Date() : date;
      this.bannedBy = string == null ? "(Unknown)" : string;
      this.banEndDate = banEndDate;
      this.reason = string2 == null ? "Banned by an operator." : string2;
   }

   public BanEntry(T t, JsonObject jsonObject) {
      super((T)t, jsonObject);

      Date date;
      try {
         date = jsonObject.has("created") ? dateFormat.parse(jsonObject.get("created").getAsString()) : new Date();
      } catch (ParseException parseException) {
         date = new Date();
      }

      this.banStartDate = date;
      this.bannedBy = jsonObject.has("source") ? jsonObject.get("source").getAsString() : "(Unknown)";

      Date date2;
      try {
         date2 = jsonObject.has("expires") ? dateFormat.parse(jsonObject.get("expires").getAsString()) : null;
      } catch (ParseException parseException2) {
         date2 = null;
      }

      this.banEndDate = date2;
      this.reason = jsonObject.has("reason") ? jsonObject.get("reason").getAsString() : "Banned by an operator.";
   }

   public Date getBanEndDate() {
      return this.banEndDate;
   }

   public String getBanReason() {
      return this.reason;
   }

   @Override
   public void onSerialization(JsonObject jsonObject) {
      jsonObject.addProperty("created", dateFormat.format(this.banStartDate));
      jsonObject.addProperty("source", this.bannedBy);
      jsonObject.addProperty("expires", this.banEndDate == null ? "forever" : dateFormat.format(this.banEndDate));
      jsonObject.addProperty("reason", this.reason);
   }
}
