package wtf.novoline.gui.component;

import java.util.Objects;

public abstract class AbstractDrawableWithBody extends AbstractDrawable implements Sized {
   public int width;
   public int height;

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int hashCode() {
      return Objects.hash(new Object[]{super.hashCode(), this.width, this.height});
   }

   public AbstractDrawableWithBody(int x, int y, int intValue, int intValue2) {
      super(x, y);
      this.width = intValue;
      this.height = intValue2;
   }

   @Override
   public String toString() {
      return "AbstractDrawableWithBody{width="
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
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AbstractDrawableWithBody)) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         AbstractDrawableWithBody abstractDrawableWithBody = (AbstractDrawableWithBody)object;
         return this.width == abstractDrawableWithBody.width && this.height == abstractDrawableWithBody.height;
      }
   }

   @Override
   public void setHeight(int n) {
      this.height = n;
   }

   @Override
   public boolean contains(int n, int n2) {
      return n >= this.x && n <= this.x + this.width && n2 >= this.y && n2 <= this.y + this.height;
   }

   @Override
   public void setWidth(int n) {
      this.width = n;
   }

   @Override
   public int getHeight() {
      return this.height;
   }
}
