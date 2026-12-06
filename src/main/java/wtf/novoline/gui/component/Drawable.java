package wtf.novoline.gui.component;

public interface Drawable {
   void setVisible(boolean flag);

   default void setPosition(int n, int n2) {
      this.setX(n);
      this.setY(n2);
   }

   int getY();

   void setY(int n);

   void setX(int n);

   boolean isVisible();

   void draw(int n, int n2);

   void drawBody(int n, int n2);

   int getX();
}
