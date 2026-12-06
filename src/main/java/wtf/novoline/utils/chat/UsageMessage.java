package wtf.novoline.utils.chat;

import org.jetbrains.annotations.NotNull;

public class UsageMessage extends ClientMessage {
   @NotNull
   public static UsageMessage createUsageMessage(@NotNull String string, @NotNull String string2, @NotNull DetailLine... detailLineArray) {
      return new UsageMessage(string, string2, detailLineArray);
   }

   private UsageMessage(@NotNull String string, @NotNull String string2, @NotNull DetailLine... detailLineArray) {
      super(string);
      this.computeClientMessage("\n\n");
      int n = 0;

      for (int i = detailLineArray.length; n < i; n++) {
         DetailLine detailLine = detailLineArray[n];
         this.computeClientMessage2(detailLine.computeDetailLine(string2 + " " + DetailLine.createText(detailLine)));
         if (n + 1 != i) {
            this.getClientMessage();
         }
      }
   }
}
