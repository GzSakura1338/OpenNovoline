package wtf.novoline.gui.component;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.font.CustomFontRenderer;

public final class TextLabel extends AbstractLabel {
   public TextLabel(@Nullable String text, int color, @NonNull CustomFontRenderer fontRenderer, int x, int y) {
      super(text, color, fontRenderer, x, y);
   }

   public TextLabel(@Nullable String text, int color, @NonNull CustomFontRenderer fontRenderer) {
      super(text, color, fontRenderer);
   }
}
