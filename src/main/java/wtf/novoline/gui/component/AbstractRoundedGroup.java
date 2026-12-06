package wtf.novoline.gui.component;

import java.util.Objects;
import wtf.novoline.utils.render.RenderUtils;

public abstract class AbstractRoundedGroup extends AbstractGroup implements RoundedDrawable {
   public int radius;

   public AbstractRoundedGroup(int intValue3, int color, int x, int y, int intValue, int intValue2) {
      super(color, x, y, intValue, intValue2);
      this.radius = intValue3;
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AbstractRoundedGroup)) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         AbstractRoundedGroup abstractRoundedGroup = (AbstractRoundedGroup)object;
         return this.radius == abstractRoundedGroup.radius;
      }
   }

   @Override
   public void setRadius(int n) {
      this.radius = n;
   }

   @Override
   public int hashCode() {
      return Objects.hash(new Object[]{super.hashCode(), this.radius});
   }

   @Override
   public String toString() {
      return "AbstractRoundedGroup{radius="
         + this.radius
         + ", color="
         + this.color
         + ", width="
         + this.width
         + ", height="
         + this.height
         + ", visible="
         + this.visible
         + ", x="
         + this.x
         + ", y="
         + this.y
         + '}';
   }

   @Override
   public int getRadius() {
      return this.radius;
   }

   @Override
   public void drawBody(int n, int n2) {
      RenderUtils.drawRoundedRectF((float)this.x, (float)this.y, (float)this.width, (float)this.height, (float)this.radius, this.color);
   }
}
