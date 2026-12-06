package wtf.novoline.gui.component;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.utils.Checks;
import wtf.novoline.utils.render.RenderUtils;

public abstract class AbstractRoundedGroupWithTitle extends AbstractGroup implements RoundedTitledDrawable {
   public int intValue3;
   public @Nullable TextDrawable textDrawable;

   @Override
   public String toString() {
      return "AbstractRoundedGroupWithTitle{title="
         + this.textDrawable
         + ", radius="
         + this.intValue3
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
   public void drawBody(int n, int n2) {
      RenderUtils.drawRoundedRectF((float)this.x, (float)this.y, (float)this.width, (float)this.height, (float)this.intValue3, this.color);
      if (this.textDrawable != null) {
         this.textDrawable.draw(n, n2);
      }
   }

   @Override
   public void setTitle(@Nullable TextDrawable hasValue122) {
      if (hasValue122 != null) {
         this.textDrawable = hasValue122;
         this.run();
      }
   }

   @Override
   public @Nullable TextDrawable getTitle() {
      return this.textDrawable;
   }

   public AbstractRoundedGroupWithTitle(@Nullable TextDrawable hasValue122, int intValue3, int color, int x, int y, int intValue, int intValue2) {
      super(color, x, y, intValue, intValue2);
      this.setTitle(hasValue122);
      this.intValue3 = intValue3;
   }

   public void run() throws NullPointerException {
      Checks.notNull(this.textDrawable, "title");
      int n = (int)(this.x + (this.width - this.textDrawable.getTextWidth()) / 2.0F);
      int n2 = this.y + 4;
      this.textDrawable.setPosition(n, n2);
   }

   @Override
   public int getRadius() {
      return this.intValue3;
   }

   @Override
   public int hashCode() {
      return Objects.hash(new Object[]{super.hashCode(), this.textDrawable, this.intValue3});
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AbstractRoundedGroupWithTitle)) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         AbstractRoundedGroupWithTitle abstractRoundedGroupWithTitle = (AbstractRoundedGroupWithTitle)object;
         return this.intValue3 == abstractRoundedGroupWithTitle.intValue3 && Objects.equals(this.textDrawable, abstractRoundedGroupWithTitle.textDrawable);
      }
   }

   @Override
   public void setRadius(int n) {
      this.intValue3 = n;
   }
}
