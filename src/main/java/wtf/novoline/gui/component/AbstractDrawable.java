package wtf.novoline.gui.component;

import java.util.Objects;

public abstract class AbstractDrawable implements Drawable {
   public boolean visible = true;
   public int x;
   public int y;

   @Override
   public int getX() {
      return this.x;
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.visible, this.x, this.y});
   }

   @Override
   public boolean isVisible() {
      return this.visible;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AbstractDrawable)) {
         return false;
      } else {
         AbstractDrawable abstractDrawable = (AbstractDrawable)object;
         return this.visible == abstractDrawable.visible && this.x == abstractDrawable.x && this.y == abstractDrawable.y;
      }
   }

   @Override
   public void setY(int n) {
      this.y = n;
   }

   @Override
   public void setVisible(boolean flag) {
      this.visible = flag;
   }

   @Override
   public void setX(int n) {
      this.x = n;
   }

   @Override
   public final void draw(int n, int n2) {
      if (this.visible) {
         this.drawBody(n, n2);
      }
   }

   public AbstractDrawable(int x, int y) {
      this.x = x;
      this.y = y;
   }

   public String toString() {
      return "AbstractDrawable{visible=" + this.visible + ", x=" + this.x + ", y=" + this.y + '}';
   }

   @Override
   public int getY() {
      return this.y;
   }
}
