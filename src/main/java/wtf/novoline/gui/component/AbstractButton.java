package wtf.novoline.gui.component;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.utils.Checks;
import wtf.novoline.utils.render.RenderUtils;

public abstract class AbstractButton extends AbstractDrawableWithBody implements NamedColoredDrawable {
   public @Nullable TextDrawable name;

   public void run() throws NullPointerException {
      Checks.notNull(this.name, "name");
      int n = (int)(this.x + (this.width - this.name.getTextWidth()) / 2.0F);
      int n2 = (int)(this.y + (this.height - this.name.getCustomFontRenderer().getHeight()) / 2.0F);
      this.name.setPosition(n, n2);
   }

   @Override
   public int hashCode() {
      return Objects.hash(new Object[]{super.hashCode(), this.name});
   }

   public AbstractButton(@Nullable TextDrawable hasValue12, int x, int y) {
      super(x, y, 200, 20);
      this.setName(hasValue12);
   }

   @Override
   public void drawBody(int n, int n2) {
      if (this.visible) {
         int n3 = !this.contains(n, n2) ? 210 : 125;
         RenderUtils.drawRoundedRectF((float)this.x, (float)this.y, (float)this.width, (float)this.height, 15.0F, 3158326 | n3 << 24);
         if (this.name != null) {
            this.name.draw(n, n2);
         }
      }
   }

   @Override
   public @Nullable TextDrawable getName() {
      return this.name;
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AbstractButton)) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         AbstractButton abstractButton = (AbstractButton)object;
         return Objects.equals(this.name, abstractButton.name);
      }
   }

   public AbstractButton(@Nullable TextDrawable hasValue12, int x, int y, int intValue, int intValue2) {
      super(x, y, intValue, intValue2);
      this.setName(hasValue12);
   }

   @Override
   public void setName(@Nullable TextDrawable hasValue12) {
      if (hasValue12 != null) {
         this.name = hasValue12;
         this.run();
      }
   }

   @Override
   public String toString() {
      return "AbstractButton{name=" + this.name + '}';
   }
}
