package cc.novoline.auth.minecraft.user;

public class MicrosoftOAuthExchangeCode {
   private final RedirectUrl redirectUrl;
   private String code;

   public MicrosoftOAuthExchangeCode(String code, RedirectUrl redirectUrl) {
      this.code = code;
      this.redirectUrl = redirectUrl;
   }

   public RedirectUrl getRedirectUrl() {
      return this.redirectUrl;
   }

   public String getCode() {
      return this.code;
   }

   public void setCode(String code) {
      this.code = code;
   }

   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof MicrosoftOAuthExchangeCode)) {
         return false;
      } else {
         MicrosoftOAuthExchangeCode other = (MicrosoftOAuthExchangeCode)o;
         if (!other.canEqual(this)) {
            return false;
         } else {
            RedirectUrl this$redirectUrl = this.getRedirectUrl();
            RedirectUrl other$redirectUrl = other.getRedirectUrl();
            if (this$redirectUrl == null ? other$redirectUrl == null : this$redirectUrl.equals(other$redirectUrl)) {
               String this$code = this.getCode();
               String other$code = other.getCode();
               return this$code == null ? other$code == null : this$code.equals(other$code);
            } else {
               return false;
            }
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof MicrosoftOAuthExchangeCode;
   }

   public int hashCode() {
      int result = 1;
      RedirectUrl $redirectUrl = this.getRedirectUrl();
      result = result * 59 + ($redirectUrl == null ? 43 : $redirectUrl.hashCode());
      String $code = this.getCode();
      return result * 59 + ($code == null ? 43 : $code.hashCode());
   }

   public String toString() {
      return "MicrosoftOAuthExchangeCode(redirectUrl=" + this.getRedirectUrl() + ", code=" + this.getCode() + ")";
   }
}
