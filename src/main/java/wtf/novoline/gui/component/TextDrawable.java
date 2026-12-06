package wtf.novoline.gui.component;

import java.awt.Color;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.font.CustomFontRenderer;

public interface TextDrawable extends Drawable {
   void setText(@Nullable String string);

   @NonNull CustomFontRenderer getCustomFontRenderer();

   int getTextColor();

   default void setColor(@NonNull Color color) {
      this.setTextColor(color.getRGB());
   }

   void setCustomFontRenderer(@NonNull CustomFontRenderer customFontRenderer);

   void setTextColor(int n);

   default int getTextWidth() {
      return this.getCustomFontRenderer().getStringWidth(this.getText());
   }

   @Nullable String getText();
}
