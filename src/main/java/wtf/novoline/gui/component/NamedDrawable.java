package wtf.novoline.gui.component;

import org.checkerframework.checker.nullness.qual.Nullable;

public interface NamedDrawable extends Drawable {
   @Nullable TextDrawable getName();

   void setName(@Nullable TextDrawable hasValue12);
}
