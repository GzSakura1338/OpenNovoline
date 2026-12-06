package wtf.novoline.gui.component;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.utils.Checks;
import wtf.novoline.utils.render.RenderUtils;

public abstract class AbstractGroupWithTitle extends AbstractGroup implements TitledDrawable {
   public @Nullable TextDrawable title;

   @Override
   public void drawBody(int n, int n2) {
      RenderUtils.drawRect((float)this.x, (float)this.y, (float)this.width, (float)this.height, this.color);
      if (this.title != null) {
         this.title.draw(n, n2);
      }
   }

   @Override
   public String toString() {
      return "AbstractGroupWithTitle{title="
         + this.title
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
   public int hashCode() {
      return Objects.hash(new Object[]{super.hashCode(), this.title});
   }

   @Override
   public void setTitle(@Nullable TextDrawable hasValue122) {
      if (hasValue122 != null) {
         this.title = hasValue122;
         this.run();
      }
   }

   @Override
   public @Nullable TextDrawable getTitle() {
      return this.title;
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AbstractGroupWithTitle)) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         AbstractGroupWithTitle abstractGroupWithTitle = (AbstractGroupWithTitle)object;
         return Objects.equals(this.title, abstractGroupWithTitle.title);
      }
   }

   public AbstractGroupWithTitle(@Nullable TextDrawable hasValue122, int color, int x, int y, int intValue, int intValue2) {
      super(color, x, y, intValue, intValue2);
      this.setTitle(hasValue122);
   }

   public void run() throws NullPointerException {
      Checks.notNull(this.title, "title");
      int n = (int)(this.x + (this.width - this.title.getTextWidth()) / 2.0F);
      int n2 = this.y + 4;
      this.title.setPosition(n, n2);
   }
}
