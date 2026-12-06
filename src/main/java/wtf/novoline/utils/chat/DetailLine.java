package wtf.novoline.utils.chat;

import net.minecraft.util.EnumChatFormatting;
import org.jetbrains.annotations.NotNull;

public final class DetailLine extends ClientMessage {
   @NotNull
   private final String text2;
   @NotNull
   private final String text3;

   private DetailLine(@NotNull String text2, @NotNull String text3) {
      super("> ", EnumChatFormatting.GRAY);
      this.text2 = text2;
      this.text3 = text3;
      this.computeClientMessage(this.text2, EnumChatFormatting.GREEN);
      this.computeClientMessage(" - ", EnumChatFormatting.GRAY);
      this.computeClientMessage(this.text3 + (this.text3.endsWith(".") ? "" : "."), EnumChatFormatting.RESET);
   }

   @NotNull
   public static DetailLine createDetailLine(@NotNull String string, @NotNull String string2) {
      return new DetailLine(string, string2);
   }

   @NotNull
   public DetailLine computeDetailLine(@NotNull String string) {
      return new DetailLine(string, this.text3);
   }

   public static String createText(DetailLine detailLine) {
      return detailLine.text2;
   }
}
