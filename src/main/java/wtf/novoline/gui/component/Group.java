package wtf.novoline.gui.component;

import wtf.novoline.utils.render.RenderUtils;

public final class Group extends AbstractGroup {
   public Group(int color, int x, int y, int intValue, int intValue2) {
      super(color, x, y, intValue, intValue2);
   }

   @Override
   public void drawBody(int n, int n2) {
      RenderUtils.drawRect((float)this.x, (float)this.y, (float)this.width, (float)this.height, this.color);
   }
}
