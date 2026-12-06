package wtf.novoline.gui.component;

import org.checkerframework.checker.nullness.qual.Nullable;

public interface NamedColoredDrawable extends Drawable {
   @Nullable TextDrawable getName();

   void setName(@Nullable TextDrawable hasValue12);

   void setNumber3(int n);
}
