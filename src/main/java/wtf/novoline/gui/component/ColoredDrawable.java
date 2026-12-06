package wtf.novoline.gui.component;

import java.awt.Color;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface ColoredDrawable extends Drawable {
   void setColorRgb(int n);

   int getColorRgb();

   default void setColor(@NonNull Color color) {
      this.setColorRgb(color.getRGB());
   }
}
