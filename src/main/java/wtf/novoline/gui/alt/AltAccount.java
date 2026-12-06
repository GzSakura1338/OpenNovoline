package wtf.novoline.gui.alt;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import fr.litarvan.openauth.microsoft.MicrosoftAuthResult;
import fr.litarvan.openauth.microsoft.MicrosoftAuthenticationException;
import fr.litarvan.openauth.microsoft.MicrosoftAuthenticator;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;
import novo.cookie.CookieAuthenticator;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.enums.AccountType;
import wtf.novoline.utils.notification.NotificationType;
import cc.novoline.synthetic.AnimationRenderCall;
import wtf.novoline.Novoline;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.font.ProfileIconsFont;
import wtf.novoline.gui.alt.preview.PreviewPlayer;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.RoundedRectShaderHolder;

public class AltAccount {
   private String text = null;
   private float hoverProgress;
   private AccountType accountType;
   private String text2;
   private ProfileManagerPanel profileManagerPanel;
   private CookieAuthenticator cookieAuthenticator;
   private boolean flag;
   private String text3;
   private String username;
   private String text5;
   private long lastClickTime;
   private PreviewPlayer previewPlayer;
   private String text6;
   private String text7;
   private String uuid;

   public AccountType getAccountType() {
      return this.accountType;
   }

   private boolean isHovered(float f, float f2, AltListPanel altListPanel) {
      return f > this.getX(altListPanel)
         && f < this.getX(altListPanel) + 205.0
         && f2 > this.getY(altListPanel)
         && f2 < this.getY(altListPanel) + this.getHeight();
   }

   private void handlePreviewPlayer(@NotNull PreviewPlayer previewPlayer, float f, float f2) {
      Minecraft.getMinecraft();
      Gui.handleAmount(f, f2, 8.0F, 8.0F, 8, 8, 23.0, 23.0, 64.0F, 64.0F);
   }

   public void useCurrentSession() {
      Minecraft minecraft = Minecraft.getMinecraft();
      this.uuid = minecraft.session.getProfile().getId().toString().replace("-", "");
      this.updatePreview(minecraft.session.getProfile(), true);
      Novoline.getInstance().getAltManager().saveAccounts();
   }

   public void updateHover(float f, float f2, AltListPanel altListPanel) {
      if (!this.isHovered(f, f2, altListPanel) && !this.flag) {
         this.hoverProgress = this.hoverProgress - this.hoverProgress * 0.02F;
      } else {
         this.hoverProgress = this.hoverProgress + (1.0F - this.hoverProgress) * 0.02F;
      }

      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(
            this.getX(altListPanel),
            this.getY(altListPanel),
            205.0,
            this.getHeight(),
            this.getHeight() / 4.0F,
            3.0,
            new Color(RenderUtils.interpolateColor(new Color(25, 25, 25), new Color(15, 15, 15), this.hoverProgress)),
            altListPanel.getAmountArray(),
            true
         );
      if (this.accountType == AccountType.MICROSOFT || this.accountType == AccountType.COOKIE) {
         RenderUtils.drawGridIcon(this.getX(altListPanel) + 191.0, this.getY(altListPanel) + 3.0, 4.0F, 2.0F, altListPanel.getAmountArray());
      }

      if (this.cookieAuthenticator != null && this.cookieAuthenticator.getErrorMessage() != null) {
         Novoline.getInstance()
            .getNotificationManager()
            .show("Cookie Login", this.cookieAuthenticator.getErrorMessage(), NotificationType.ERROR);
         this.cookieAuthenticator.setErrorMessage(null);
      }

      if (this.text != null) {
         Novoline.getInstance().getNotificationManager().show("Cookie Login", this.text, NotificationType.INFO);
         this.text = null;
      }
   }

   public double getX(AltListPanel altListPanel) {
      return altListPanel.getParent().getRight() - 200.0 - altListPanel.getParent().getAmount5() - 5.0;
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public List<String> wrapText(CustomFontRenderer customFontRenderer, String string) {
      ArrayList arrayList = new ArrayList();
      StringBuilder stringBuilder = new StringBuilder();
      float f = 0.0F;

      for (char c : string.toCharArray()) {
         if (f + customFontRenderer.getStringWidth(c + "") >= 140.0F) {
            arrayList.add(stringBuilder.toString() + c);
            stringBuilder = new StringBuilder(c);
            f = 0.0F;
         } else {
            stringBuilder.append(c);
         }

         f += customFontRenderer.getStringWidth(c + "");
      }

      if (!stringBuilder.toString().isEmpty()) {
         arrayList.add(stringBuilder.toString());
      }

      return arrayList.subList(0, Math.max(0, arrayList.size()));
   }

   public AltAccount computeAltAccount(AccountType accountType) {
      this.accountType = accountType;
      return this;
   }

   public double getY(AltListPanel altListPanel) {
      float f = 0.0F;

      for (AltAccount altAccount : this.profileManagerPanel.getAccounts()) {
         if (altAccount == this) {
            break;
         }

         f += altAccount.getHeight() + 5.0F;
      }

      return this.profileManagerPanel.getTop() + 12.0 + f - altListPanel.getAltListScrollbar().getSmoothScroll();
   }

   public String getText2() {
      return this.text5;
   }

   public AltAccount computeAltAccount3(String string) {
      this.username = string;
      return this;
   }

   public AltAccount computeAltAccount(String string) {
      this.text5 = string;
      return this;
   }

   public String toString() {
      return "AltEntity{, customName='"
         + this.text5
         + '\''
         + ", description='"
         + this.text2
         + '\''
         + ", store="
         + this.accountType
         + ", username='"
         + this.username
         + '\''
         + ", refreshToken='"
         + this.text3
         + '\''
         + '}';
   }

   public AltAccount computeAltAccount2(String string) {
      this.text7 = string;
      return this;
   }

   public static AltAccount createAltAccount(ProfileManagerPanel profileManagerPanel, NBTTagCompound nbtTagCompound) {
      AltAccount altAccount = new AltAccount(profileManagerPanel);
      if (nbtTagCompound.hasKey("custom_name")) {
         altAccount = altAccount.computeAltAccount(nbtTagCompound.getString("custom_name"));
      }

      if (nbtTagCompound.hasKey("description")) {
         altAccount = altAccount.computeAltAccount4(nbtTagCompound.getString("description"));
      }

      if (nbtTagCompound.hasKey("cookie")) {
         altAccount = altAccount.computeAltAccount2(nbtTagCompound.getString("cookie"));
      }

      if (nbtTagCompound.hasKey("refresh_token")) {
         altAccount = altAccount.computeAltAccount6(nbtTagCompound.getString("refresh_token"));
      }

      if (nbtTagCompound.hasKey("uuid")) {
         altAccount = altAccount.computeAltAccount5(nbtTagCompound.getString("uuid"));
      }

      return altAccount.computeAltAccount3(nbtTagCompound.getString("username")).computeAltAccount(AccountType.valueOf(nbtTagCompound.getString("store")));
   }

   public float getHeight() {
      return this.text2 != null ? 25 + this.wrapText(PosteramaFont.FAMILY.ofSize(19), this.text2).size() * 10 : 30.0F;
   }

   public void login() throws MicrosoftAuthenticationException {
      Minecraft minecraft = Minecraft.getMinecraft();
      switch (this.accountType) {
         case CRACKED:
            minecraft.session = new Session(this.username, UUID.randomUUID().toString(), "gastgay", "minecraft");
            this.useCurrentSession();
            Novoline.getInstance()
               .getNotificationManager()
               .show("Cracked Login", "Username: " + minecraft.session.getUsername(), NotificationType.INFO);
            break;
         case MICROSOFT:
            this.getCompletableFuture()
               .whenCompleteAsync(
                  (microsoftAuthResult, throwable) -> {
                     if (microsoftAuthResult != null) {
                        minecraft.session = new Session(microsoftAuthResult.getProfile().getName(), microsoftAuthResult.getProfile().getId(), microsoftAuthResult.getAccessToken(), "minecraft");
                        Novoline.getInstance()
                           .getNotificationManager()
                           .show("Microsoft Login", "Logged in as " + microsoftAuthResult.getProfile().getName(), NotificationType.INFO);
                        this.useCurrentSession();
                     }
                  }
               );
            break;
         case COOKIE:
            this.cookieAuthenticator = new CookieAuthenticator();
            this.cookieAuthenticator.authenticateAsync(this.text7, jsonObject -> {
               minecraft.session = new Session(jsonObject.get("username").getAsString(), jsonObject.get("uuid").getAsString(), jsonObject.get("token").getAsString(), "mojang");
               this.text = "Logged in as " + minecraft.session.getUsername();
            });
      }
   }

   private CompletableFuture<MicrosoftAuthResult> getCompletableFuture() {
      return CompletableFuture.supplyAsync(() -> {
         MicrosoftAuthenticator microsoftAuthenticator = new MicrosoftAuthenticator();
         MicrosoftAuthResult microsoftAuthResult = null;

         try {
            microsoftAuthResult = microsoftAuthenticator.loginWithRefreshToken(this.text3);
         } catch (MicrosoftAuthenticationException microsoftAuthenticationException) {
         }

         return microsoftAuthResult;
      }, ForkJoinPool.commonPool());
   }

   public AltAccount computeAltAccount4(String string) {
      this.text2 = string;
      return this;
   }

   public String getUsername() {
      return this.username;
   }

   public AltAccount(ProfileManagerPanel profileManagerPanel) {
      this.profileManagerPanel = profileManagerPanel;
      this.previewPlayer = new PreviewPlayer(new GameProfile(UUID.randomUUID(), this.username), null);
   }

   public NBTBase getNBTBase() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      if (this.text5 != null) {
         nbtTagCompound.setString("custom_name", this.text5);
      }

      if (this.text2 != null) {
         nbtTagCompound.setString("description", this.text2);
      }

      if (this.username != null) {
         nbtTagCompound.setString("username", this.username);
      }

      if (this.text3 != null) {
         nbtTagCompound.setString("refresh_token", this.text3);
      }

      if (this.text7 != null) {
         nbtTagCompound.setString("cookie", this.text7);
      }

      if (this.uuid != null) {
         nbtTagCompound.setString("uuid", this.uuid);
      }

      nbtTagCompound.setString("store", this.accountType.toString());
      return nbtTagCompound;
   }

   public String getText() {
      return this.text2;
   }

   public void mouseClicked(float f, float f2, int n, AltListPanel altListPanel) {
      if (this.isHovered(f, f2, altListPanel) && n == 0) {
         if (System.currentTimeMillis() - this.lastClickTime < 250L) {
            try {
               this.login();
            } catch (MicrosoftAuthenticationException microsoftAuthenticationException) {
               microsoftAuthenticationException.printStackTrace();
            }
         }

         this.flag = !this.flag;
         this.lastClickTime = System.currentTimeMillis();
      }
   }

   public void createPreviewPlayer(GameProfile gameProfile, ResourceLocation resourceLocation) {
      Minecraft minecraft = Minecraft.getMinecraft();
      this.previewPlayer = new PreviewPlayer(gameProfile, resourceLocation);
      minecraft.getRenderManager()
         .cacheActiveRenderInfo(
            this.previewPlayer.worldObj, minecraft.fontRendererObj, this.previewPlayer, this.previewPlayer, minecraft.gameSettings, 0.0F
         );
   }

   public void updatePreview(GameProfile gameProfile, boolean flag) {
      this.createPreviewPlayer(gameProfile, (net.minecraft.util.ResourceLocation) null);
      Minecraft minecraft = Minecraft.getMinecraft();
      gameProfile.getProperties().clear();
      if (flag) {
         gameProfile.getProperties().putAll(minecraft.getPropertyMap());
      } else {
         gameProfile.getProperties().putAll(minecraft.getItemStack(new Session("pidor", this.uuid, "", "minecraft").getProfile()));
      }

      MinecraftProfileTexture minecraftProfileTexture = (MinecraftProfileTexture)minecraft.getSessionService().getTextures(gameProfile, false).get(Type.SKIN);
      if (minecraftProfileTexture != null) {
         minecraft.addScheduledTask((Callable)(() -> minecraft.getSkinManager().loadSkin(minecraftProfileTexture, Type.SKIN, (var2xx, resourceLocation, minecraftProfileTexture2) -> this.createPreviewPlayer(gameProfile, resourceLocation))));
      }
   }

   public void setAltListPanel(AltListPanel altListPanel) {
      PosteramaFont.FAMILY
         .ofSize(23)
         .drawString(
            this.text5,
            this.getX(altListPanel) + 33.0,
            this.getY(altListPanel) + 3.0,
            Minecraft.getMinecraft().session.getUsername().equals(this.username) ? new Color(0, 123, 234).getRGB() : -1,
            true
         );
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      double d = this.getX(altListPanel) + 3.0;
      double d2 = this.getY(altListPanel) + 2.5;
      float f = 25.0F;
      AnimationRenderCall.handleRoundedRectShader(
         RoundedRectShaderHolder.get(RoundedRectShaderHolder.INSTANCE), d, d2, f, f, f, 1.5, 1.0F, new float[]{0.0F, 0.0F, 1920.0F, 1080.0F}, () -> {
            Minecraft.getMinecraft().getTextureManager().bindTexture(this.previewPlayer.getLocationSkin());
            Gui.handleAmount(d - 2.5, d2 - 4.0, 8.0F, 8.0F, 8, 8, f + 5.0F, f + 5.0F, 64.0F, 64.0F);
         }
      );
      if (this.text2 != null) {
         double d3 = this.getY(altListPanel) + 20.0;

         for (String string : this.wrapText(PosteramaFont.FAMILY.ofSize(19), this.text2)) {
            PosteramaFont.FAMILY
               .ofSize(19)
               .drawString(EnumChatFormatting.ITALIC + string, this.getX(altListPanel) + 33.0, d3, new Color(160, 160, 160).getRGB(), true);
            d3 += 10.0;
         }
      }

      if (this.accountType == AccountType.COOKIE) {
         ProfileIconsFont.FAMILY
            .ofSize(35)
            .drawString("C", this.getX(altListPanel) + 173.0, this.getY(altListPanel) + 3.5, new Color(250, 177, 83).getRGB(), true);
      } else if (this.accountType == AccountType.CRACKED) {
         ProfileIconsFont.FAMILY
            .ofSize(40)
            .drawString("D", this.getX(altListPanel) + 189.5, this.getY(altListPanel) + 3.5, new Color(172, 82, 220).darker().getRGB(), true);
      }
   }

   public AltAccount computeAltAccount5(String string) {
      this.uuid = string;
      this.updatePreview(Minecraft.getMinecraft().session.getProfile(), false);
      return this;
   }

   public AltAccount computeAltAccount6(String string) {
      this.text3 = string;
      return this;
   }
}
