package wtf.novoline.gui.component;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.font.CustomFontRenderer;

public abstract class AbstractLabel extends AbstractDrawable implements TextDrawable {
   public int color;
   public @NonNull CustomFontRenderer fontRenderer;
   public @Nullable String text;

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AbstractLabel)) {
         return false;
      } else {
         AbstractLabel abstractLabel = (AbstractLabel)object;
         return Objects.equals(this.text, abstractLabel.text) && this.fontRenderer.equals(abstractLabel.fontRenderer);
      }
   }

   public AbstractLabel(@Nullable String text, int color, @NonNull CustomFontRenderer fontRenderer) {
      this(text, color, fontRenderer, 0, 0);
   }

   @Override
   public void setTextColor(int n) {
      this.color = n;
   }

   @Override
   public String toString() {
      return "AbstractLabel{text='" + this.text + '\'' + ", color=" + this.color + ", fontRenderer=" + this.fontRenderer + '}';
   }

   @Override
   public void drawBody(int n, int n2) {
      this.fontRenderer.drawString(this.text, (float)this.x, (float)this.y, this.color);
   }

   @Override
   public int getTextColor() {
      return this.color;
   }

   @Override
   public void setCustomFontRenderer(@NonNull CustomFontRenderer customFontRenderer) {
      this.fontRenderer = customFontRenderer;
   }

   @Override
   public int hashCode() {
      return Objects.hash(new Object[]{this.text, this.fontRenderer});
   }

   @Override
   public @Nullable String getText() {
      return this.text;
   }

   @Override
   public void setText(@Nullable String string) {
      this.text = string;
   }

   @Override
   public @NonNull CustomFontRenderer getCustomFontRenderer() {
      return this.fontRenderer;
   }

   public AbstractLabel(@Nullable String text, int color, @NonNull CustomFontRenderer fontRenderer, int x, int y) {
      super(x, y);
      this.text = text;
      this.color = color;
      this.fontRenderer = fontRenderer;
   }
}
