package wtf.novoline.module.visuals;

import wtf.novoline.module.ConfigKey;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.input.Mouse;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;

public class Camera extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("view-clip")
   public BooleanValue viewClip;
   @ConfigKey("no-hurt-cam")
   public BooleanValue noHurtCam;
   @ConfigKey("rotate-camera")
   private BooleanValue rotateCamera;
   private boolean flag;
   @ConfigKey("camera-button")
   private StringValue cameraButton;
   @ConfigKey("mc-lock")
   public BooleanValue mcLock = BooleanValue.createBooleanValue(true);
   @ConfigKey("smooth-zoom")
   private BooleanValue smoothZoom;
   @ConfigKey("amount")
   private final IntegerValue amount;

   public BooleanValue getRotateCamera() {
      return this.rotateCamera;
   }

   public BooleanValue getNoHurtCam() {
      return this.noHurtCam;
   }

   public Camera(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.viewClip = BooleanValue.createBooleanValue(true);
      this.noHurtCam = BooleanValue.createBooleanValue(true);
      this.amount = IntegerValue.createIntegerValue(1).minimum(1).maximum(10);
      this.smoothZoom = BooleanValue.createBooleanValue(false);
      this.cameraButton = StringValue.createStringValue("MButton").computeStringValue("MButton", "RButton", "XButton1", "XButton2");
      this.rotateCamera = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("CAMERA_SMOOTH_ZOOM", "Smooth Zoom", SettingType.CHECKBOX, this, this.smoothZoom));
      ModuleSettings.register(new ModuleSetting("CAMERA_VC", "View Clip", SettingType.CHECKBOX, this, this.viewClip));
      ModuleSettings.register(new ModuleSetting("CAMERA_NHC", "No Hurt Cam", SettingType.CHECKBOX, this, this.noHurtCam));
      ModuleSettings.register(new ModuleSetting("CAMERA_LOCK", "Camera Lock", SettingType.CHECKBOX, this, this.mcLock));
      ModuleSettings.register(new ModuleSetting("CAMERA_LOCK_BUTTON", "Lock Button", SettingType.COMBOBOX, this, this.cameraButton, this.mcLock::getValue));
      ModuleSettings.register(new ModuleSetting("CAMERA_ROTATE", "Rotate Camera", SettingType.CHECKBOX, this, this.rotateCamera, this.mcLock::getValue));
   }

   public boolean isEnabled3() {
      return this.isEnabled() && this.mcLock.getValue() && Mouse.isButtonDown(this.getNumber());
   }

   private int getNumber() {
      if (this.cameraButton.checkText2("XButton2")) {
         return 4;
      } else if (this.cameraButton.checkText2("XButton1")) {
         return 3;
      } else {
         return this.cameraButton.checkText2("RButton") ? 1 : 2;
      }
   }

   public BooleanValue getViewClip() {
      return this.viewClip;
   }

   public BooleanValue getSmoothZoom() {
      return this.smoothZoom;
   }

   public boolean isEnabled2() {
      return this.isEnabled() && this.smoothZoom.getValue();
   }
}
