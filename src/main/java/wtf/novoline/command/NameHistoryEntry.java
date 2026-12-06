package wtf.novoline.command;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class NameHistoryEntry {
   @Expose
   @SerializedName("changedToAt")
   private final long changedToAt;
   @Expose
   @SerializedName("name")
   private final String name;

   public long getChangedToAt() {
      return this.changedToAt;
   }

   public String getName() {
      return this.name;
   }

   public boolean isOriginalName() {
      return this.changedToAt == 0L;
   }

   public NameHistoryEntry(String name, long changedToAt) {
      this.name = name;
      this.changedToAt = changedToAt;
   }
}
