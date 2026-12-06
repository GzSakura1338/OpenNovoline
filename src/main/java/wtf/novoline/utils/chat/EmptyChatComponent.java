package wtf.novoline.utils.chat;

import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.Spliterator;
import java.util.Spliterators;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class EmptyChatComponent extends AbstractChatComponent {
   private static EmptyChatComponent emptyChatComponent;

   public Spliterator<IChatComponent> spliterator() {
      return Spliterators.emptySpliterator();
   }

   @Override
   public @NonNull String toString() {
      return "Message{}";
   }

   @Override
   public IChatComponent setChatStyle(ChatStyle chatStyle) {
      throw new UnsupportedOperationException();
   }

   @Override
   public @NonNull Iterator<IChatComponent> iterator() {
      return Iterators.emptyIterator();
   }

   @Override
   public IChatComponent appendSibling(IChatComponent iChatComponent) {
      throw new UnsupportedOperationException();
   }

   public static EmptyChatComponent createEmptyChatComponent() {
      if (emptyChatComponent == null) {
         emptyChatComponent = new EmptyChatComponent();
      }

      return emptyChatComponent;
   }

   @Override
   public IChatComponent appendText(String string) {
      throw new UnsupportedOperationException();
   }
}
