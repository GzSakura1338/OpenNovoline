package cc.novoline.auth.minecraft.user;

import cc.novoline.auth.minecraft.MicrosoftOAuthCodeExchanger;
import cc.novoline.auth.minecraft.user.gos.GameOwnershipValidator;
import cc.novoline.auth.minecraft.user.mcsauth.MinecraftServicesAuthenticator;
import cc.novoline.auth.minecraft.user.mcsauth.MinecraftServicesToken;
import cc.novoline.auth.minecraft.user.preq.MinecraftOAuthProfile;
import cc.novoline.auth.minecraft.user.preq.MinecraftProfileRequester;
import cc.novoline.auth.minecraft.user.xb.XboxServiceAuthenticationResponse;
import cc.novoline.auth.minecraft.user.xb.auth.XboxLiveAuthenticator;
import cc.novoline.auth.minecraft.user.xb.xsts.XSTSAuthenticator;
import java.io.IOException;

public class MinecraftOAuthAuthenticate {
   private final MicrosoftOAuthCodeExchanger microsoftOAuthCodeExchanger;
   private final XboxLiveAuthenticator xboxLiveAuthenticator;
   private final XSTSAuthenticator xstsAuthenticator;
   private final MinecraftServicesAuthenticator minecraftServicesAuthenticator;
   private final GameOwnershipValidator gameOwnershipValidator;
   private final MinecraftProfileRequester minecraftProfileRequester;
   private final MinecraftProfileConverter minecraftProfileConverter;

   public MinecraftOAuthAuthenticate(
      MicrosoftOAuthCodeExchanger microsoftOAuthCodeExchanger,
      XboxLiveAuthenticator xboxLiveAuthenticator,
      XSTSAuthenticator xstsAuthenticator,
      MinecraftServicesAuthenticator minecraftServicesAuthenticator,
      GameOwnershipValidator gameOwnershipValidator,
      MinecraftProfileRequester minecraftProfileRequester,
      MinecraftProfileConverter minecraftProfileConverter
   ) {
      this.microsoftOAuthCodeExchanger = microsoftOAuthCodeExchanger;
      this.xboxLiveAuthenticator = xboxLiveAuthenticator;
      this.xstsAuthenticator = xstsAuthenticator;
      this.minecraftServicesAuthenticator = minecraftServicesAuthenticator;
      this.gameOwnershipValidator = gameOwnershipValidator;
      this.minecraftProfileRequester = minecraftProfileRequester;
      this.minecraftProfileConverter = minecraftProfileConverter;
   }

   public MinecraftUser authenticate(MicrosoftOAuthExchangeCode code) throws MinecraftAuthenticationException, IOException {
      MicrosoftOAuthToken oaex = this.microsoftOAuthCodeExchanger.exchangeMicrosoftOAuthCode(code);
      XboxServiceAuthenticationResponse xbAuth = this.xboxLiveAuthenticator.xboxLiveAuthenticate(oaex.getAccessToken());
      XboxServiceAuthenticationResponse xbXsts = this.xstsAuthenticator.xstsAuthenticate(xbAuth.getToken());
      MinecraftServicesToken mcsToken = this.minecraftServicesAuthenticator.minecraftServicesAuthenticate(xbXsts);
      this.gameOwnershipValidator.checkGameOwnership(mcsToken);
      MinecraftOAuthProfile preq = this.minecraftProfileRequester.requestProfile(mcsToken);
      return this.minecraftProfileConverter.convertToMinecraftUser(oaex, mcsToken, preq);
   }
}
