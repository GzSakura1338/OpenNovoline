package wtf.novoline.gui.component;

import org.checkerframework.checker.nullness.qual.Nullable;

public interface TitledDrawable extends ColoredDrawable {
   void setTitle(@Nullable TextDrawable hasValue12);

   @Nullable TextDrawable getTitle();
}
