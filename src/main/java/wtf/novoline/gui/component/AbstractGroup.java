package wtf.novoline.gui.component;

import java.util.Objects;

public abstract class AbstractGroup extends AbstractDrawableWithBody implements ColoredDrawable {
   public int color;

   @Override
   public int hashCode() {
      return Objects.hash(new Object[]{super.hashCode(), this.color});
   }

   @Override
   public void setColorRgb(int n) {
      this.color = n;
   }

   @Override
   public int getColorRgb() {
      return this.color;
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AbstractGroup)) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         AbstractGroup abstractGroup = (AbstractGroup)object;
         return this.color == abstractGroup.color;
      }
   }

   @Override
   public String toString() {
      return "AbstractGroup{color=" + this.color + '}';
   }

   public AbstractGroup(int color, int x, int y, int intValue, int intValue2) {
      super(x, y, intValue, intValue2);
      this.color = color;
   }
}
