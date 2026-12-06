package wtf.novoline.module.visuals;

import wtf.novoline.event.RenderNameTagEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.Novoline;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.enums.RelationType;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.player.Freecam;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;

public final class Nametags extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("font-size")
   private IntegerValue fontSize;
   @ConfigKey("content")
   private final MultiSelectValue<String> content;
   private Timer timer;
   @ConfigKey("health-type")
   private final StringValue healthType;
   @ConfigKey("tag-font")
   private final StringValue tagFont;
   private final List<NametagRenderer> list = new CopyOnWriteArrayList();
   @ConfigKey("only-targets")
   private final BooleanValue onlyTargets;
   @ConfigKey("additions")
   private final MultiSelectValue<String> additions;
   @ConfigKey("render-distance")
   private final IntegerValue renderDistance = IntegerValue.createIntegerValue(192).minimum(4).maximum(256);
   @ConfigKey("background-alpha")
   private final IntegerValue backgroundAlpha;

   public static StringValue tagFontOf(Nametags nametags) {
      return nametags.tagFont;
   }

   public MultiSelectValue<String> getAdditions() {
      return this.additions;
   }

   public static Minecraft minecraftOf(Nametags nametags) {
      return nametags.minecraft;
   }

   public MultiSelectValue<String> getContent() {
      return this.content;
   }

   public IntegerValue getRenderDistance() {
      return this.renderDistance;
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      this.list.forEach(NametagRenderer::run);
   }

   public static IntegerValue fontSizeOf(Nametags nametags) {
      return nametags.fontSize;
   }

   public Nametags(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.tagFont = StringValue.createStringValue("Client").computeStringValue("Client", "Vanilla");
      this.content = MultiSelectValue.of("Distance").withAcceptableValues("Distance", "Armor");
      this.additions = MultiSelectValue.of("Background").withAcceptableValues("Background", "Health");
      this.healthType = StringValue.createStringValue("Bar").computeStringValue("Bar", "Value");
      this.backgroundAlpha = IntegerValue.createIntegerValue(100).minimum(50).maximum(255);
      this.onlyTargets = BooleanValue.createBooleanValue(false);
      this.fontSize = IntegerValue.createIntegerValue(20).minimum(18).maximum(30);
      this.timer = new Timer();
      ModuleSettings.register(new ModuleSetting("NAMETAGS_FONT", "Nametags Font", SettingType.COMBOBOX, this, this.tagFont));
      ModuleSettings.register(
         new ModuleSetting(
            "NAMETAGS_FONT_SIZE", "Font Size", SettingType.SLIDER, this, this.fontSize, 1.0, (Supplier<Boolean>)(() -> this.tagFont.checkText2("Client"))
         )
      );
      ModuleSettings.register(new ModuleSetting("NAMETAGS_RENDER_DIST", "Render distance", SettingType.SLIDER, this, this.renderDistance, 4.0));
      ModuleSettings.register(new ModuleSetting("NAMETAGS_CONTENT", "Content", SettingType.SELECTBOX, this, this.content));
      ModuleSettings.register(new ModuleSetting("NAMETAGS_ADDITIONS", "Additions", SettingType.SELECTBOX, this, this.additions));
      ModuleSettings.register(
         new ModuleSetting(
            "NAMETAGS_BG_ALPHA",
            "Background Alpha",
            SettingType.SLIDER,
            this,
            this.backgroundAlpha,
            5.0,
            (Supplier<Boolean>)(() -> this.additions.getValue().contains("Background"))
         )
      );
      ModuleSettings.register(
         new ModuleSetting("NAMETAGS_HEALTH", "Health Type", SettingType.COMBOBOX, this, this.healthType, () -> this.additions.getValue().contains("Health"))
      );
      ModuleSettings.register(new ModuleSetting("ONLY_TAR", "Only targets", SettingType.CHECKBOX, this, this.onlyTargets));
   }

   private NametagRenderer/* @Nullable */ computeNametagRenderer(EntityLivingBase entityLivingBase) {
      return (NametagRenderer)this.list
         .stream()
         .filter(nametagRenderer -> NametagRenderer.createEntityLivingBase(nametagRenderer).equals(entityLivingBase))
         .findFirst()
         .orElse(null);
   }

   public BooleanValue getOnlyTargets() {
      return this.onlyTargets;
   }

   @EventTarget
   private void onRender3D(Render3DEvent render3DEvent) {
      this.minecraft
         .theWorld
         .getLoadedEntityList()
         .stream()
         .filter(EntityPlayer.class::isInstance)
         .filter(entity -> !entity.isInvisible())
         .filter(Entity::isEntityAlive)
         .map(EntityLivingBase.class::cast)
         .filter(entityLivingBase -> !this.list.contains(this.computeNametagRenderer(entityLivingBase)))
         .forEach(entityLivingBase2 -> this.list.add(new NametagRenderer(this, entityLivingBase2)));
      this.list
         .forEach(
            nametagRenderer -> {
               if (!NametagRenderer.createEntityLivingBase(nametagRenderer).isEntityAlive()
                  || this.minecraft.thePlayer.getDistanceToEntity(NametagRenderer.createEntityLivingBase(nametagRenderer))
                        > this.renderDistance.getValue().intValue()
                     && Novoline.getInstance()
                           .getRelationManager()
                           .getRelation(NametagRenderer.createEntityLivingBase(nametagRenderer).getName())
                        != RelationType.TARGET) {
                  this.list.remove(nametagRenderer);
               }

               if (!this.minecraft.theWorld.getLoadedEntityList().contains(NametagRenderer.createEntityLivingBase(nametagRenderer))
                  || this.onlyTargets.getValue()
                     && Novoline.getInstance()
                           .getRelationManager()
                           .getRelation(NametagRenderer.createEntityLivingBase(nametagRenderer).getName())
                        != RelationType.TARGET
                  || NametagRenderer.createEntityLivingBase(nametagRenderer).getEntityId() == this.minecraft.thePlayer.getEntityId()
                  || NametagRenderer.createEntityLivingBase(nametagRenderer).getDisplayName().getFormattedText().contains("NPC")
                  || NametagRenderer.createEntityLivingBase(nametagRenderer)
                     .getDisplayName()
                     .getUnformattedText()
                     .equalsIgnoreCase(NametagRenderer.createEntityLivingBase(nametagRenderer).getName())) {
                  this.list.remove(nametagRenderer);
               }

               float f = (float)(
                  NametagRenderer.createEntityLivingBase(nametagRenderer).lastTickPosX
                     + (NametagRenderer.createEntityLivingBase(nametagRenderer).posX - NametagRenderer.createEntityLivingBase(nametagRenderer).lastTickPosX)
                        * render3DEvent.getPartialTicks()
                     - this.minecraft.getRenderManager().renderPosX
               );
               float f2 = (float)(
                  NametagRenderer.createEntityLivingBase(nametagRenderer).lastTickPosY
                     + 2.3
                     + (
                           NametagRenderer.createEntityLivingBase(nametagRenderer).posY
                              + 2.3
                              - (NametagRenderer.createEntityLivingBase(nametagRenderer).lastTickPosY + 2.3)
                        )
                        * render3DEvent.getPartialTicks()
                     - this.minecraft.getRenderManager().renderPosY
               );
               float f3 = (float)(
                  NametagRenderer.createEntityLivingBase(nametagRenderer).lastTickPosZ
                     + (NametagRenderer.createEntityLivingBase(nametagRenderer).posZ - NametagRenderer.createEntityLivingBase(nametagRenderer).lastTickPosZ)
                        * render3DEvent.getPartialTicks()
                     - this.minecraft.getRenderManager().renderPosZ
               );
               NametagRenderer.createAmountArray(nametagRenderer, NametagRenderer.createAmountArray(nametagRenderer, f, f2, f3));
            }
         );
   }

   @EventTarget
   public void onRenderNameTag(RenderNameTagEvent renderNameTagEvent) {
      if (renderNameTagEvent.getEntity() != Modules.FREECAM.<Freecam>getModule().getEntityOtherPlayerMP()) {
         PlayerESP module = Modules.PLAYERESP.getModule();
         renderNameTagEvent.setCancelled(
            this.novoline.getRelationManager().getRelation(renderNameTagEvent.getEntity().getName()) == RelationType.TARGET
               || this.minecraft.thePlayer.getDistanceToEntity(renderNameTagEvent.getEntity()) <= this.renderDistance.getValue().intValue()
                  && !this.onlyTargets.getValue()
                  && !(renderNameTagEvent.getEntity() instanceof EntityArmorStand)
               || module.isEnabled() && module.getPESPFilter().getValue().contains("Name")
         );
      }
   }

   public IntegerValue getBackgroundAlpha() {
      return this.backgroundAlpha;
   }

   public List<NametagRenderer> getList() {
      return this.list;
   }

   @Override
   public void onDisable() {
      this.list.clear();
   }

   public static Minecraft minecraftOf2(Nametags nametags) {
      return nametags.minecraft;
   }

   public StringValue getHealthType() {
      return this.healthType;
   }

   public static Minecraft minecraftOf3(Nametags nametags) {
      return nametags.minecraft;
   }

   public static Minecraft minecraftOf4(Nametags nametags) {
      return nametags.minecraft;
   }
}
