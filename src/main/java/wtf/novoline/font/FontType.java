package wtf.novoline.font;

public enum FontType {
   DM("diramight.ttf"),
   FIXEDSYS("tahoma.ttf"),
   ICONFONT("stylesicons.ttf"),
   OXIDE("diramight.ttf"),
   VERDANA("VERDANA.ttf"),
   NOTIFICATIONS("NOTIFICATIONS.ttf"),
   JETBRAINS("JetBrainsMono-Bold.ttf"),
   CONFIGS("configs.ttf"),
   POSTERAMA("PosteramaText-Regular.ttf"),
   ARIALMEDIUM("ArialMdm.ttf"),
   MUSEOREGULAR("MuseoSansCyrl-500.ttf"),
   MUSEOMEDIUM("MuseoSansCyrl-700.ttf"),
   MUSEOBOLD("MuseoSansCyrl-900.ttf"),
   ROBOTO("Roboto-Regular.ttf"),
   ROBOTOMED("Roboto-Medium.ttf"),
   ROBOTOBOLD("Roboto-Bold.ttf"),
   MONTSERRAT("Montserrat.ttf"),
   POPPIN("Poppin.ttf"),
   WEXICONS("in.ttf"),
   ICONFONT2("Icons-Regular.ttf"),
   NOTIF("Notif-Regular.ttf"),
   PROFILES("Profiles-Regular.ttf"),
   NOVOGUI("novogui.ttf"),
   NOTIFICATIONS_OLD("NOTIFICATIONS_OLD.ttf"),
   SF_REGULAR("SFUIDisplay-Regular.ttf"),
   SF_MEDIUM("SFUIDisplay-Medium.ttf"),
   SF_BOLD("SFUIDisplay-Bold.ttf"),
   VOLTE_BOLD("Volte-Bold.otf"),
   VOLTE_MEDIUM("Volte-Medium.otf"),
   VOLTE_REGULAR("Volte-Regular.otf"),
   INTER_REGULAR("Inter-Regular.ttf"),
   INTER_MEDIUM("Inter-Medium.ttf"),
   INTER_BOLD("Inter-Bold.ttf"),
   POPPING_REGULAR("Poppins-Regular.ttf"),
   POPPING_MEDIUM("Poppins-Medium.ttf"),
   POPPING_BOLD("Poppins-Bold.ttf"),
   JETBRAINS_REGULAR("JetBrainsMono-Regular.ttf"),
   JETBRAINS_MEDIUM("JetBrainsMono-Medium.ttf"),
   JETBRAINS_BOLD("JetBrainsMono-Bold.ttf"),
   MINECRAFT("minecraft.ttf"),
   SESSION_ICONS("Session-Icons.ttf");

   private final String assetKey;

   public String getAssetKey() {
      return this.assetKey;
   }

   private FontType(String assetKey) {
      this.assetKey = assetKey;
   }
}
