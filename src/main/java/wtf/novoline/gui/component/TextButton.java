package wtf.novoline.gui.component;

import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class TextButton extends AbstractButton {
   private final @Nullable Consumer<Integer> onClick;

   public TextButton(@Nullable TextDrawable hasValue12, int x, int y) {
      this(hasValue12, x, y, null);
   }

   @Override
   public void setNumber3(int n) {
      if (this.onClick != null) {
         this.onClick.accept(n);
      }
   }

   public TextButton(@Nullable TextDrawable hasValue12, int x, int y, int intValue, int intValue2) {
      this(hasValue12, x, y, intValue, intValue2, null);
   }

   public TextButton(@Nullable TextDrawable hasValue12, int x, int y, int intValue, int intValue2, @Nullable Consumer<Integer> onClick) {
      super(hasValue12, x, y, intValue, intValue2);
      this.onClick = onClick;
   }

   public TextButton(@Nullable TextDrawable hasValue12, int x, int y, @Nullable Consumer<Integer> onClick) {
      super(hasValue12, x, y);
      this.onClick = onClick;
   }
}
