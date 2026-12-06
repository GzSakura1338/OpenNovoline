package wtf.novoline.gui.alt;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import java.awt.Color;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.opengl.GL11;
import cc.novoline.misc.IterableImpl2;
import wtf.novoline.Novoline;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.ProfileIconsFont;
import wtf.novoline.font.SfBold28;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class ProfileManagerPanel {
   private AltListPanel altListPanel = new AltListPanel(this);
   private IterableImpl2<AltAccount, AltAccount> accounts = new IterableImpl2<>(ObjectLists.synchronize(new ObjectArrayList<>()), altAccount -> {
      if (this.getAltSearchField() == null || StringUtils.isBlank(this.getAltSearchField().getText())) {
         return altAccount;
      } else if (altAccount == null) {
         return null;
      } else {
         return altAccount.getUsername().toLowerCase().startsWith(this.getAltSearchField().getText().trim().toLowerCase()) ? altAccount : null;
      }
   }, () -> Comparator.comparing(AltAccount::getUsername));
   private double height;
   private boolean flag;
   private List<ProfileComponent> components = new CopyOnWriteArrayList();
   private double width;
   private Novoline novoline;
   private double right;
   private double top;
   private double doubleValue5;

   public Novoline getNovoline() {
      return this.novoline;
   }

   public void saveAccounts() {
      try {
         NBTTagList nbtTagList = new NBTTagList();

         for (AltAccount altAccount : this.accounts) {
            nbtTagList.appendTag(altAccount.getNBTBase());
         }

         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         nbtTagCompound.setTag("alts", nbtTagList);
         CompressedStreamTools.safeWrite(nbtTagCompound, new File(Novoline.getInstance().getDataDirectoryPath(), "alts.novo"));
      } catch (Exception exception) {
      }
   }

   public void draw(int n, int n2) {
      this.right = new ScaledResolution(this.novoline.getMinecraft()).getNumber() - 20;
      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(
            this.right - this.width + 15.0,
            this.top - 15.0,
            this.width,
            this.height,
            30.0,
            2.0,
            new Color(33, 33, 33, 255),
            true
         );
      if (this.flag) {
         this.width = this.width + (230.0 - this.width) * 0.025F;
         this.height = this.height + (270.0 - this.height) * 0.025F;
      } else {
         this.width = this.width + (30.0 - this.width) * 0.04F;
         this.height = this.height + (30.0 - this.height) * 0.04F;
      }

      CustomFontRenderer customFontRenderer = ProfileIconsFont.FAMILY.ofSize(30);
      customFontRenderer.drawString(
         "A",
         this.right - customFontRenderer.getStringWidth("A") / 2,
         this.top - customFontRenderer.getHeight() / 2,
         this.isMouseOverCloseButton(n, n2) ? new Color(0, 150, 255).getRGB() : -1,
         true
      );
      if (this.flag || this.width > 32.0 || this.height > 32.0) {
         for (ProfileComponent profileComponent : this.components) {
            profileComponent.update(n, n2);
         }

         StencilUtil.beginWrite(false);
         RenderUtils.drawRoundedRect(this.right - this.width + 15.0, this.top - 15.0, this.width, this.height, 15.0, -1);
         StencilUtil.beginRead(true);
         SfBold28.FONT.drawOutlinedString("Novoline Profile Manager", this.right - 220.0 + 15.0, this.top - 7.0, -1, 2.0F);
         GL11.glDisable(2960);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);

         for (ProfileComponent profileComponent2 : this.components) {
            profileComponent2.draw(n, n2);
         }
      }

      this.doubleValue5 = this.doubleValue5 + (this.components.indexOf(this.getProfileComponent()) * this.getWidth() - this.doubleValue5) * 0.05F;
      boolean flag = false;

      for (ProfileComponent profileComponent3 : this.components) {
         if (!flag) {
            if (profileComponent3.isActive()) {
               flag = true;
            }
         } else if (Math.abs(this.components.indexOf(profileComponent3) * this.getWidth() - this.doubleValue5) >= this.getWidth() - 2.0) {
            this.components.remove(profileComponent3);
         }
      }
   }

   public void mouseReleased(int n, int n2) {
      if (this.flag) {
         for (ProfileComponent profileComponent : this.components) {
            if (profileComponent.isActive()) {
               profileComponent.mouseReleased(n, n2);
            }
         }
      }
   }

   public boolean isMouseOverCloseButton(int n, int n2) {
      return Math.pow(this.right - n, 2.0) + Math.pow(this.top - n2, 2.0) <= 225.0;
   }

   public IterableImpl2<AltAccount, AltAccount> createFilteredAccounts() {
      return new IterableImpl2<>(ObjectLists.synchronize(new ObjectArrayList<>()), altAccount -> {
         if (this.getAltSearchField() == null || StringUtils.isBlank(this.getAltSearchField().getText())) {
            return altAccount;
         } else if (altAccount == null) {
            return null;
         } else {
            return altAccount.getUsername().toLowerCase().startsWith(this.getAltSearchField().getText().trim().toLowerCase()) ? altAccount : null;
         }
      }, () -> Comparator.comparing(AltAccount::getUsername));
   }

   public void initPanels() {
      this.loadAccounts();
      AltListPanel altListPanel = new AltListPanel(this);
      altListPanel.setActive(true);
      this.components.add(altListPanel);
   }

   public double[] getBounds() {
      return new double[]{
         this.right - this.width + 15.0 + 5.0,
         this.top,
         this.right - this.width + 15.0 + this.width,
         this.top + this.height - 15.0
      };
   }

   public void mouseClicked(int n, int n2, int n3) {
      if (this.flag) {
         for (ProfileComponent profileComponent : this.components) {
            if (profileComponent.isActive()) {
               profileComponent.mouseClicked(n, n2, n3);
            }
         }
      }

      if (this.isMouseOverCloseButton(n, n2) && n3 == 0) {
         this.flag = !this.flag;
      }
   }

   public List<ProfileComponent> getComponents() {
      return this.components;
   }

   public double getAmount5() {
      return this.doubleValue5;
   }

   public ProfileManagerPanel(Novoline novoline) {
      this.novoline = novoline;
      this.right = new ScaledResolution(novoline.getMinecraft()).getNumber() - 20;
      this.top = 20.0;
      this.width = 30.0;
      this.height = 30.0;
   }

   public double getRight() {
      return this.right;
   }

   public double getHeight() {
      return this.height;
   }

   public AltListPanel getAltListPanel() {
      return this.altListPanel;
   }

   public double getWidth() {
      return this.width;
   }

   public void loadAccounts() {
      this.accounts.run();

      try {
         NBTTagCompound nbtTagCompound = CompressedStreamTools.read(new File(Novoline.getInstance().getDataDirectoryPath(), "alts.novo"));
         if (nbtTagCompound == null) {
            return;
         }

         NBTTagList nbtTagList = nbtTagCompound.getTagList("alts", 10);

         for (int i = 0; i < nbtTagList.tagCount(); i++) {
            AltAccount altAccount;
            try {
               altAccount = AltAccount.createAltAccount(this, nbtTagList.getCompoundTagAt(i));
            } catch (Throwable throwable) {
               continue;
            }

            this.accounts.setValue(altAccount);
         }
      } catch (Exception exception) {
      }
   }

   public void setAccounts(IterableImpl2<AltAccount, AltAccount> iterableImpl22) {
      this.accounts = iterableImpl22;
   }

   public IterableImpl2<AltAccount, AltAccount> getAccounts() {
      return this.accounts;
   }

   public void keyTyped(char c, int n) {
      for (ProfileComponent profileComponent : this.components) {
         if (profileComponent.isActive()) {
            profileComponent.keyTyped(c, n);
         }
      }
   }

   public ProfileComponent getProfileComponent() {
      return (ProfileComponent)this.components.stream().filter(ProfileComponent::isActive).findFirst().orElse(null);
   }

   public AltSearchField getAltSearchField() {
      for (ProfileComponent profileComponent : this.components) {
         if (profileComponent instanceof AltListPanel) {
            AltListPanel altListPanel = (AltListPanel)profileComponent;
            return altListPanel.getAltSearchField();
         }
      }

      return null;
   }

   public double getTop() {
      return this.top;
   }
}
