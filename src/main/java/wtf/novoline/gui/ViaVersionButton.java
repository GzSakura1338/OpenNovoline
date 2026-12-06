package wtf.novoline.gui;

import java.awt.Color;
import net.minecraft.util.EnumChatFormatting;
import wtf.novoline.enums.ViaProtocol;
import wtf.novoline.platform.ViaMCP;
import wtf.novoline.font.SfBold20;
import wtf.novoline.font.SfRegular21;
import wtf.novoline.utils.render.RenderUtils;

public class ViaVersionButton {
   private int protocolVersion;
   private int x;
   private String name;
   private int y;

   public int getProtocolVersion() {
      return this.protocolVersion;
   }

   public void mouseClicked(int n, int n2) {
      if (n >= this.x && n <= this.x + 80 && n2 >= this.y && n2 <= this.y + 20) {
         ViaMCP.getViaMCP().setVersion(this.protocolVersion);
      }
   }

   public ViaVersionButton(int n) {
      this.protocolVersion = n;
      this.name = ViaProtocol.createProtocolVersion(n).getName();
   }

   public void draw(int n, int n2, int n3, int n4) {
      this.x = n;
      this.y = n2;
      RenderUtils.drawRoundedRectF((float)n, (float)n2, 80.0F, 20.0F, 10.0F, new Color(20, 20, 20, 255).getRGB());
      if (n3 >= n && n3 <= n + 80 && n4 >= n2 && n4 <= n2 + 20) {
         if (ViaMCP.getViaMCP().getVersion() == this.protocolVersion) {
            SfBold20.FONT
               .drawCenteredString(EnumChatFormatting.ITALIC + "" + EnumChatFormatting.UNDERLINE + this.name, (float)(n + 40), n2 + 6.5F, -1, false);
         } else {
            SfBold20.FONT.drawCenteredString(this.name, (float)(n + 40), n2 + 6.5F, -1, false);
         }
      } else if (ViaMCP.getViaMCP().getVersion() == this.protocolVersion) {
         SfRegular21.FONT
            .drawCenteredString(EnumChatFormatting.ITALIC + "" + EnumChatFormatting.UNDERLINE + this.name, (float)(n + 40), n2 + 6.5F, -1, false);
      } else {
         SfRegular21.FONT.drawCenteredString(this.name, (float)(n + 40), n2 + 6.5F, -1, false);
      }
   }
}
