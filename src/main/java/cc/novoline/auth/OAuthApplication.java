package cc.novoline.auth;

public class OAuthApplication {
   public static OAuthApplication NOVOLINE_APP_PARAMETERS = new OAuthApplication(
      "1f2e7916-9ecf-4495-a87b-f9f54ae7b707",
      "Xboxlive.signin offline_access",
      "https://login.live.com/oauth20_authorize.srf",
      "https://login.live.com/oauth20_token.srf",
      "http://localhost:28562",
      "https://login.microsoftonline.com/common/oauth2/nativeclient?error=access_denied"
   );
   private final String clientId;
   private final String scope;
   private final boolean useWeirdXboxTokenPrefix = true;
   private String basicURL;
   private String tokenURL;
   private String redirectURL;
   private String backButtonURL;

   public String getClientId() {
      return this.clientId;
   }

   public String getScope() {
      return this.scope;
   }

   public boolean isUseWeirdXboxTokenPrefix() {
      return true;
   }

   public String getBasicURL() {
      return this.basicURL;
   }

   public String getTokenURL() {
      return this.tokenURL;
   }

   public String getRedirectURL() {
      return this.redirectURL;
   }

   public String getBackButtonURL() {
      return this.backButtonURL;
   }

   public void setBasicURL(String basicURL) {
      this.basicURL = basicURL;
   }

   public void setTokenURL(String tokenURL) {
      this.tokenURL = tokenURL;
   }

   public void setRedirectURL(String redirectURL) {
      this.redirectURL = redirectURL;
   }

   public void setBackButtonURL(String backButtonURL) {
      this.backButtonURL = backButtonURL;
   }

   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof OAuthApplication)) {
         return false;
      } else {
         OAuthApplication other = (OAuthApplication)o;
         if (!other.canEqual(this)) {
            return false;
         } else {
            String this$clientId = this.getClientId();
            String other$clientId = other.getClientId();
            if (this$clientId == null ? other$clientId == null : this$clientId.equals(other$clientId)) {
               String this$scope = this.getScope();
               String other$scope = other.getScope();
               if (this$scope == null ? other$scope == null : this$scope.equals(other$scope)) {
                  if (this.isUseWeirdXboxTokenPrefix() != other.isUseWeirdXboxTokenPrefix()) {
                     return false;
                  } else {
                     String this$basicURL = this.getBasicURL();
                     String other$basicURL = other.getBasicURL();
                     if (this$basicURL == null ? other$basicURL == null : this$basicURL.equals(other$basicURL)) {
                        String this$tokenURL = this.getTokenURL();
                        String other$tokenURL = other.getTokenURL();
                        if (this$tokenURL == null ? other$tokenURL == null : this$tokenURL.equals(other$tokenURL)) {
                           String this$redirectURL = this.getRedirectURL();
                           String other$redirectURL = other.getRedirectURL();
                           if (this$redirectURL == null ? other$redirectURL == null : this$redirectURL.equals(other$redirectURL)) {
                              String this$backButtonURL = this.getBackButtonURL();
                              String other$backButtonURL = other.getBackButtonURL();
                              return this$backButtonURL == null ? other$backButtonURL == null : this$backButtonURL.equals(other$backButtonURL);
                           } else {
                              return false;
                           }
                        } else {
                           return false;
                        }
                     } else {
                        return false;
                     }
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof OAuthApplication;
   }

   public int hashCode() {
      int result = 1;
      String $clientId = this.getClientId();
      result = result * 59 + ($clientId == null ? 43 : $clientId.hashCode());
      String $scope = this.getScope();
      result = result * 59 + ($scope == null ? 43 : $scope.hashCode());
      result = result * 59 + (this.isUseWeirdXboxTokenPrefix() ? 79 : 97);
      String $basicURL = this.getBasicURL();
      result = result * 59 + ($basicURL == null ? 43 : $basicURL.hashCode());
      String $tokenURL = this.getTokenURL();
      result = result * 59 + ($tokenURL == null ? 43 : $tokenURL.hashCode());
      String $redirectURL = this.getRedirectURL();
      result = result * 59 + ($redirectURL == null ? 43 : $redirectURL.hashCode());
      String $backButtonURL = this.getBackButtonURL();
      return result * 59 + ($backButtonURL == null ? 43 : $backButtonURL.hashCode());
   }

   public String toString() {
      return "OAuthApplication(clientId="
         + this.getClientId()
         + ", scope="
         + this.getScope()
         + ", useWeirdXboxTokenPrefix="
         + this.isUseWeirdXboxTokenPrefix()
         + ", basicURL="
         + this.getBasicURL()
         + ", tokenURL="
         + this.getTokenURL()
         + ", redirectURL="
         + this.getRedirectURL()
         + ", backButtonURL="
         + this.getBackButtonURL()
         + ")";
   }

   public OAuthApplication(String clientId, String scope, String basicURL, String tokenURL, String redirectURL, String backButtonURL) {
      this.clientId = clientId;
      this.scope = scope;
      this.basicURL = basicURL;
      this.tokenURL = tokenURL;
      this.redirectURL = redirectURL;
      this.backButtonURL = backButtonURL;
   }
}
