package wtf.novoline.gui;

import java.nio.file.Path;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.Novoline;
import wtf.novoline.font.SfRegular17;
import wtf.novoline.utils.Checks;
import wtf.novoline.utils.render.RenderUtils;

public class WelcomeConfigEntry {
   private boolean selected;
   private final String name;
   private int offset;
   private int y = 0;

   public void setOffset(int n) {
      this.offset = n;
   }

   public boolean isSelected() {
      return this.selected;
   }

   public String getName() {
      return this.name;
   }

   public void draw(int n, int n2) {
      WelcomeConfigPanel.createText();
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      int panelX = welcomeScreen.getPanelX();
      int panelWidth = welcomeScreen.getPanelWidth();
      if (this.isHovered(n, n2)) {
         RenderUtils.drawRect(
            (float)(panelX + 45 + 110),
            (float)(this.y - 6),
            (float)(panelX + 45 + 105 + panelWidth),
            (float)(this.y + SfRegular17.FONT.getHeight() + 5),
            -13684426
         );
      }

      SfRegular17.FONT
         .drawCenteredString(this.name.replace(".txt", ""), panelX + 45 + 110 + panelWidth / 2.0F, (float)this.y, this.selected ? -1 : -7961722, false);
   }

   public int getY() {
      return this.y;
   }

   @NotNull
   public static WelcomeConfigEntry fromPath(@NotNull Path path) {
      Checks.notNull(path, "path");
      Checks.check(path.toString().endsWith(".novo"), "not config path:");
      String string = path.getFileName().toString();
      String string2 = string.substring(0, string.length() - ".novo".length());
      return new WelcomeConfigEntry(string2);
   }

   public void updatePosition() {
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      this.y = welcomeScreen.getPanelY() + this.offset + welcomeScreen.getConfigEntries().indexOf(this) * 20;
   }

   public void setSelected(boolean flag) {
      this.selected = flag;
   }

   public int getOffset() {
      return this.offset;
   }

   public boolean isOutOfView() {
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      int panelY = welcomeScreen.getPanelY();
      WelcomeConfigPanel.createText();
      int n = panelY + welcomeScreen.getPanelHeight();
      return this.y < panelY + 30 || this.y > n - 9;
   }

   private WelcomeConfigEntry(@NotNull String name) {
      this.offset = 30;
      this.name = name;
   }

   public boolean isHovered(int n, int n2) {
      WelcomeConfigPanel.createText();
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      int panelX = welcomeScreen.getPanelX();
      int panelWidth = welcomeScreen.getPanelWidth();
      return n >= panelX + 45 + 110
         && n <= panelX + 45 + 110 + panelWidth
         && n2 >= this.y - 6
         && n2 <= this.y + SfRegular17.FONT.getHeight() + 5;
   }
}
