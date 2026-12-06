package wtf.novoline.utils.chat;

import net.minecraft.util.ChatComponentStyle;
import net.minecraft.util.IChatComponent;

public class AbstractChatComponent extends ChatComponentStyle {
   @Override
   public String getUnformattedTextForChat() {
      return null;
   }

   @Override
   public IChatComponent createCopy() {
      return null;
   }
}
