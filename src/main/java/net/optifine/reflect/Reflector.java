package net.optifine.reflect;

import wtf.novoline.gui.NovolineMainMenu;
import cc.novoline.misc.HasText8;
import com.google.common.base.Optional;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import javax.vecmath.Matrix4f;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelBanner;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBat;
import net.minecraft.client.model.ModelBlaze;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelEnderCrystal;
import net.minecraft.client.model.ModelEnderMite;
import net.minecraft.client.model.ModelGhast;
import net.minecraft.client.model.ModelGuardian;
import net.minecraft.client.model.ModelHorse;
import net.minecraft.client.model.ModelHumanoidHead;
import net.minecraft.client.model.ModelLeashKnot;
import net.minecraft.client.model.ModelMagmaCube;
import net.minecraft.client.model.ModelOcelot;
import net.minecraft.client.model.ModelRabbit;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.model.ModelSilverfish;
import net.minecraft.client.model.ModelSkeletonHead;
import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.model.ModelWitch;
import net.minecraft.client.model.ModelWither;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.client.multiplayer.ChunkProviderClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderLeashKnot;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.tileentity.RenderEnderCrystal;
import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.client.renderer.tileentity.RenderWitherSkull;
import net.minecraft.client.renderer.tileentity.TileEntityBannerRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityChestRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityEnchantmentTableRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityEnderChestRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySignRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.potion.PotionEffect;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.LongHashMap;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeGenBase;

public class Reflector {
   public static ReflectorClass reflectorClass36 = new ReflectorClass("net.minecraftforge.client.model.Attributes");
   public static ReflectorField reflectorClass210 = new ReflectorField(reflectorClass36, "DEFAULT_BAKED_FORMAT");
   public static ReflectorClass reflectorMethod27 = new ReflectorClass("mods.betterfoliage.client.BetterFoliageClient");
   public static ReflectorClass reflectorClass32 = new ReflectorClass("net.minecraftforge.fml.common.asm.transformers.BlamingTransformer");
   public static ReflectorMethod reflectorConstructor = new ReflectorMethod(reflectorClass32, "onCrash");
   public static ReflectorClass reflectorClass42 = new ReflectorClass("net.minecraftforge.event.world.ChunkWatchEvent$UnWatch");
   public static ReflectorConstructor reflectorMethod23 = new ReflectorConstructor(reflectorClass42, new Class[]{ChunkCoordIntPair.class, EntityPlayerMP.class});
   public static ReflectorClass reflectorClass8 = new ReflectorClass("net.minecraftforge.fml.relauncher.CoreModManager");
   public static ReflectorMethod reflectorMethod32 = new ReflectorMethod(reflectorClass8, "onCrash");
   public static ReflectorClass reflectorClass52 = new ReflectorClass("net.minecraftforge.common.DimensionManager");
   public static ReflectorMethod reflectorClass610 = new ReflectorMethod(reflectorClass52, "createProviderFor");
   public static ReflectorMethod reflectorMethod4 = new ReflectorMethod(reflectorClass52, "getStaticDimensionIDs");
   public static ReflectorClass reflectorClass6 = new ReflectorClass("net.minecraftforge.client.event.GuiScreenEvent$DrawScreenEvent$Pre");
   public static ReflectorConstructor reflectorConstructor2 = new ReflectorConstructor(
      reflectorClass6, new Class[]{GuiScreen.class, int.class, int.class, float.class}
   );
   public static ReflectorClass reflectorClass7 = new ReflectorClass("net.minecraftforge.client.event.GuiScreenEvent$DrawScreenEvent$Post");
   public static ReflectorConstructor reflectorConstructor3 = new ReflectorConstructor(
      reflectorClass7, new Class[]{GuiScreen.class, int.class, int.class, float.class}
   );
   public static ReflectorClass reflectorClass82 = new ReflectorClass("net.minecraftforge.client.event.EntityViewRenderEvent$CameraSetup");
   public static ReflectorConstructor reflectorConstructor4 = new ReflectorConstructor(
      reflectorClass82, new Class[]{EntityRenderer.class, Entity.class, Block.class, double.class, float.class, float.class, float.class}
   );
   public static ReflectorField reflectorField6 = new ReflectorField(reflectorClass82, "yaw");
   public static ReflectorField reflectorField23 = new ReflectorField(reflectorClass82, "pitch");
   public static ReflectorField reflectorField3 = new ReflectorField(reflectorClass82, "roll");
   public static ReflectorClass reflectorClass92 = new ReflectorClass("net.minecraftforge.client.event.EntityViewRenderEvent$FogColors");
   public static ReflectorConstructor reflectorConstructor5 = new ReflectorConstructor(
      reflectorClass92, new Class[]{EntityRenderer.class, Entity.class, Block.class, double.class, float.class, float.class, float.class}
   );
   public static ReflectorField reflectorField4 = new ReflectorField(reflectorClass92, "red");
   public static ReflectorField reflectorField5 = new ReflectorField(reflectorClass92, "green");
   public static ReflectorField reflectorField62 = new ReflectorField(reflectorClass92, "blue");
   public static ReflectorClass reflectorClass10 = new ReflectorClass("net.minecraftforge.fml.common.eventhandler.Event");
   public static ReflectorMethod reflectorMethod52 = new ReflectorMethod(reflectorClass10, "isCanceled");
   public static ReflectorClass reflectorClass112 = new ReflectorClass("net.minecraftforge.fml.common.eventhandler.EventBus");
   public static ReflectorMethod reflectorMethod64 = new ReflectorMethod(reflectorClass112, "post");
   public static ReflectorClass reflectorClass12 = new ReflectorClass("net.minecraftforge.fml.common.eventhandler.Event$Result");
   public static ReflectorField reflectorField7 = new ReflectorField(reflectorClass12, "DENY");
   public static ReflectorField reflectorField8 = new ReflectorField(reflectorClass12, "ALLOW");
   public static ReflectorField reflectorField9 = new ReflectorField(reflectorClass12, "DEFAULT");
   public static ReflectorClass reflectorClass13 = new ReflectorClass("net.minecraftforge.common.property.ExtendedBlockState");
   public static ReflectorConstructor reflectorConstructor6 = new ReflectorConstructor(
      reflectorClass13, new Class[]{Block.class, IProperty[].class, HasText8[].class}
   );
   public static ReflectorClass reflectorClass14 = new ReflectorClass("net.minecraftforge.fml.client.FMLClientHandler");
   public static ReflectorMethod reflectorMethod7 = new ReflectorMethod(reflectorClass14, "instance");
   public static ReflectorMethod reflectorMethod = new ReflectorMethod(reflectorClass14, "isLoading");
   public static ReflectorMethod reflectorMethod10 = new ReflectorMethod(reflectorClass14, "trackBrokenTexture");
   public static ReflectorMethod reflectorMethod112 = new ReflectorMethod(reflectorClass14, "trackMissingTexture");
   public static ReflectorClass reflectorClass4 = new ReflectorClass("net.minecraftforge.fml.common.FMLCommonHandler");
   public static ReflectorMethod reflectorClass15 = new ReflectorMethod(reflectorClass4, "callFuture");
   public static ReflectorMethod reflectorMethod13 = new ReflectorMethod(reflectorClass4, "enhanceCrashReport");
   public static ReflectorMethod reflectorMethod14 = new ReflectorMethod(reflectorClass4, "getBrandings");
   public static ReflectorMethod reflectorMethod15 = new ReflectorMethod(reflectorClass4, "handleServerAboutToStart");
   public static ReflectorMethod reflectorMethod16 = new ReflectorMethod(reflectorClass4, "handleServerStarting");
   public static ReflectorMethod reflectorMethod17 = new ReflectorMethod(reflectorClass4, "instance");
   public static ReflectorClass reflectorClass9 = new ReflectorClass(BiomeGenBase.class);
   public static ReflectorMethod reflectorClass16 = new ReflectorMethod(reflectorClass9, "getWaterColorMultiplier");
   public static ReflectorClass reflectorClass17 = new ReflectorClass(Block.class);
   public static ReflectorMethod reflectorMethod12 = new ReflectorMethod(reflectorClass17, "addDestroyEffects");
   public static ReflectorMethod reflectorMethod19 = new ReflectorMethod(reflectorClass17, "addHitEffects");
   public static ReflectorMethod reflectorMethod20 = new ReflectorMethod(reflectorClass17, "canCreatureSpawn");
   public static ReflectorMethod reflectorMethod21 = new ReflectorMethod(reflectorClass17, "canRenderInLayer", new Class[]{EnumWorldBlockLayer.class});
   public static ReflectorMethod reflectorMethod22 = new ReflectorMethod(reflectorClass17, "doesSideBlockRendering");
   public static ReflectorMethod reflectorMethod232 = new ReflectorMethod(reflectorClass17, "getBedDirection");
   public static ReflectorMethod reflectorMethod24 = new ReflectorMethod(reflectorClass17, "getExtendedState");
   public static ReflectorMethod reflectorMethod25 = new ReflectorMethod(reflectorClass17, "getLightOpacity");
   public static ReflectorMethod reflectorMethod26 = new ReflectorMethod(reflectorClass17, "getLightValue");
   public static ReflectorMethod reflectorMethod28 = new ReflectorMethod(reflectorClass17, "hasTileEntity", new Class[]{IBlockState.class});
   public static ReflectorMethod reflectorMethod29 = new ReflectorMethod(reflectorClass17, "isAir");
   public static ReflectorMethod reflectorMethod18 = new ReflectorMethod(reflectorClass17, "isBed");
   public static ReflectorMethod reflectorMethod30 = new ReflectorMethod(reflectorClass17, "isBedFoot");
   public static ReflectorMethod reflectorMethod31 = new ReflectorMethod(reflectorClass17, "isSideSolid");
   public static ReflectorClass reflectorClass18 = new ReflectorClass(Entity.class);
   public static ReflectorMethod reflectorMethod34 = new ReflectorMethod(reflectorClass18, "canRiderInteract");
   public static ReflectorField reflectorMethod33 = new ReflectorField(reflectorClass18, "captureDrops");
   public static ReflectorField reflectorField11 = new ReflectorField(reflectorClass18, "capturedDrops");
   public static ReflectorMethod reflectorMethod35 = new ReflectorMethod(reflectorClass18, "shouldRenderInPass");
   public static ReflectorMethod reflectorMethod38 = new ReflectorMethod(reflectorClass18, "shouldRiderSit");
   public static ReflectorClass reflectorClass19 = new ReflectorClass("net.minecraftforge.event.ForgeEventFactory");
   public static ReflectorMethod reflectorMethod37 = new ReflectorMethod(reflectorClass19, "canEntityDespawn");
   public static ReflectorMethod reflectorMethod36 = new ReflectorMethod(reflectorClass19, "canEntitySpawn");
   public static ReflectorMethod reflectorMethod39 = new ReflectorMethod(reflectorClass19, "renderBlockOverlay");
   public static ReflectorMethod reflectorMethod5 = new ReflectorMethod(reflectorClass19, "renderFireOverlay");
   public static ReflectorMethod reflectorMethod3 = new ReflectorMethod(reflectorClass19, "renderWaterOverlay");
   public static ReflectorClass reflectorClass20 = new ReflectorClass("net.minecraftforge.common.ForgeHooks");
   public static ReflectorMethod reflectorMethod40 = new ReflectorMethod(reflectorClass20, "onLivingAttack");
   public static ReflectorMethod reflectorMethod41 = new ReflectorMethod(reflectorClass20, "onLivingDeath");
   public static ReflectorMethod reflectorMethod42 = new ReflectorMethod(reflectorClass20, "onLivingDrops");
   public static ReflectorMethod reflectorMethod43 = new ReflectorMethod(reflectorClass20, "onLivingFall");
   public static ReflectorMethod reflectorMethod47 = new ReflectorMethod(reflectorClass20, "onLivingHurt");
   public static ReflectorMethod reflectorMethod2 = new ReflectorMethod(reflectorClass20, "onLivingJump");
   public static ReflectorMethod reflectorMethod50 = new ReflectorMethod(reflectorClass20, "onLivingSetAttackTarget");
   public static ReflectorMethod reflectorMethod9 = new ReflectorMethod(reflectorClass20, "onLivingUpdate");
   public static ReflectorClass reflectorClass212 = new ReflectorClass("net.minecraftforge.client.ForgeHooksClient");
   public static ReflectorMethod reflectorMethod48 = new ReflectorMethod(reflectorClass212, "applyTransform", new Class[]{Matrix4f.class, Optional.class});
   public static ReflectorMethod reflectorMethod53 = new ReflectorMethod(reflectorClass212, "dispatchRenderLast");
   public static ReflectorMethod reflectorMethod54 = new ReflectorMethod(reflectorClass212, "drawScreen");
   public static ReflectorMethod reflectorMethod55 = new ReflectorMethod(reflectorClass212, "fillNormal");
   public static ReflectorMethod reflectorMethod56 = new ReflectorMethod(reflectorClass212, "handleCameraTransforms");
   public static ReflectorMethod reflectorMethod57 = new ReflectorMethod(reflectorClass212, "getArmorModel");
   public static ReflectorMethod reflectorMethod58 = new ReflectorMethod(reflectorClass212, "getArmorTexture");
   public static ReflectorMethod reflectorMethod59 = new ReflectorMethod(reflectorClass212, "getFogDensity");
   public static ReflectorMethod reflectorMethod60 = new ReflectorMethod(reflectorClass212, "getFOVModifier");
   public static ReflectorMethod reflectorMethod61 = new ReflectorMethod(reflectorClass212, "getMatrix", new Class[]{ModelRotation.class});
   public static ReflectorMethod reflectorMethod62 = new ReflectorMethod(reflectorClass212, "getOffsetFOV");
   public static ReflectorMethod reflectorMethod63 = new ReflectorMethod(reflectorClass212, "loadEntityShader");
   public static ReflectorMethod reflectorMethod642 = new ReflectorMethod(reflectorClass212, "onDrawBlockHighlight");
   public static ReflectorMethod reflectorMethod65 = new ReflectorMethod(reflectorClass212, "onFogRender");
   public static ReflectorMethod reflectorMethod66 = new ReflectorMethod(reflectorClass212, "onTextureStitchedPre");
   public static ReflectorMethod reflectorMethod67 = new ReflectorMethod(reflectorClass212, "onTextureStitchedPost");
   public static ReflectorMethod reflectorMethod68 = new ReflectorMethod(reflectorClass212, "orientBedCamera");
   public static ReflectorMethod reflectorMethod69 = new ReflectorMethod(reflectorClass212, "putQuadColor");
   public static ReflectorMethod reflectorMethod70 = new ReflectorMethod(reflectorClass212, "renderFirstPersonHand");
   public static ReflectorMethod reflectorMethod11 = new ReflectorMethod(reflectorClass212, "renderMainMenu");
   public static ReflectorMethod reflectorMethod72 = new ReflectorMethod(reflectorClass212, "setRenderLayer");
   public static ReflectorMethod reflectorMethod73 = new ReflectorMethod(reflectorClass212, "setRenderPass");
   public static ReflectorMethod reflectorMethod74 = new ReflectorMethod(reflectorClass212, "transform");
   public static ReflectorClass reflectorClass22 = new ReflectorClass(Item.class);
   public static ReflectorMethod reflectorMethod71 = new ReflectorMethod(reflectorClass22, "getDurabilityForDisplay");
   public static ReflectorMethod reflectorMethod76 = new ReflectorMethod(reflectorClass22, "getModel");
   public static ReflectorMethod reflectorMethod6 = new ReflectorMethod(reflectorClass22, "onEntitySwing");
   public static ReflectorMethod reflectorMethod78 = new ReflectorMethod(reflectorClass22, "shouldCauseReequipAnimation");
   public static ReflectorMethod reflectorMethod79 = new ReflectorMethod(reflectorClass22, "showDurabilityBar");
   public static ReflectorClass reflectorField12 = new ReflectorClass(ItemRecord.class);
   public static ReflectorMethod reflectorMethod75 = new ReflectorMethod(reflectorField12, "getRecordResource", new Class[]{String.class});
   public static ReflectorClass reflectorClass23 = new ReflectorClass("net.minecraftforge.common.ForgeModContainer");
   public static ReflectorField reflectorField13 = new ReflectorField(reflectorClass23, "forgeLightPipelineEnabled");
   public static ReflectorClass reflectorMethod77 = new ReflectorClass(PotionEffect.class);
   public static ReflectorMethod reflectorMethod80 = new ReflectorMethod(reflectorMethod77, "isCurativeItem");
   public static ReflectorClass reflectorClass3 = new ReflectorClass(TileEntity.class);
   public static ReflectorMethod reflectorMethod81 = new ReflectorMethod(reflectorClass3, "canRenderBreaking");
   public static ReflectorMethod reflectorMethod82 = new ReflectorMethod(reflectorClass3, "getRenderBoundingBox");
   public static ReflectorMethod reflectorClass25 = new ReflectorMethod(reflectorClass3, "hasFastRenderer");
   public static ReflectorMethod reflectorMethod84 = new ReflectorMethod(reflectorClass3, "shouldRenderInPass");
   public static ReflectorClass reflectorClass26 = new ReflectorClass(TileEntityRendererDispatcher.class);
   public static ReflectorMethod reflectorMethod83 = new ReflectorMethod(reflectorClass26, "preDrawBatch");
   public static ReflectorMethod reflectorMethod8 = new ReflectorMethod(reflectorClass26, "drawBatch");
   public static ReflectorClass reflectorClass27 = new ReflectorClass(VertexFormatElement.EnumUsage.class);
   public static ReflectorMethod reflectorMethod85 = new ReflectorMethod(reflectorClass27, "preDraw");
   public static ReflectorMethod reflectorMethod86 = new ReflectorMethod(reflectorClass27, "postDraw");
   public static ReflectorClass reflectorClass28 = new ReflectorClass(World.class);
   public static ReflectorMethod reflectorMethod87 = new ReflectorMethod(reflectorClass28, "countEntities", new Class[]{EnumCreatureType.class, boolean.class});
   public static ReflectorMethod reflectorMethod88 = new ReflectorMethod(reflectorClass28, "getPerWorldStorage");
   public static ReflectorClass reflectorClass29 = new ReflectorClass(WorldProvider.class);
   public static ReflectorMethod reflectorMethod89 = new ReflectorMethod(reflectorClass29, "getCloudRenderer");
   public static ReflectorMethod reflectorMethod90 = new ReflectorMethod(reflectorClass29, "getSkyRenderer");
   public static ReflectorMethod reflectorMethod91 = new ReflectorMethod(reflectorClass29, "getWeatherRenderer");
   public static ReflectorClass reflectorMethod92 = new ReflectorClass("net.minecraftforge.fml.client.GuiModList");
   public static ReflectorConstructor reflectorClass30 = new ReflectorConstructor(reflectorMethod92, new Class[]{GuiScreen.class});
   public static ReflectorClass reflectorClass31 = new ReflectorClass("net.minecraftforge.client.model.IColoredBakedQuad");
   public static ReflectorClass reflectorClass322 = new ReflectorClass("net.minecraftforge.common.property.IExtendedBlockState");
   public static ReflectorMethod reflectorMethod93 = new ReflectorMethod(reflectorClass322, "getClean");
   public static ReflectorClass reflectorClass33 = new ReflectorClass("net.minecraftforge.client.IRenderHandler");
   public static ReflectorMethod reflectorMethod95 = new ReflectorMethod(reflectorClass33, "render");
   public static ReflectorClass reflectorClass24 = new ReflectorClass("net.minecraftforge.client.model.ISmartBlockModel");
   public static ReflectorMethod reflectorClass34 = new ReflectorMethod(reflectorClass24, "handleBlockState");
   public static ReflectorClass reflectorClass = new ReflectorClass("net.minecraftforge.client.ItemModelMesherForge");
   public static ReflectorConstructor reflectorConstructor8 = new ReflectorConstructor(reflectorClass, new Class[]{ModelManager.class});
   public static ReflectorClass reflectorClass35 = new ReflectorClass("net.minecraft.launchwrapper.Launch");
   public static ReflectorField reflectorField14 = new ReflectorField(reflectorClass35, "blackboard");
   public static ReflectorClass reflectorClass37 = new ReflectorClass("net.minecraftforge.client.model.pipeline.LightUtil");
   public static ReflectorField reflectorField2 = new ReflectorField(reflectorClass37, "itemConsumer");
   public static ReflectorMethod reflectorField15 = new ReflectorMethod(reflectorClass37, "putBakedQuad");
   public static ReflectorMethod reflectorMethod96 = new ReflectorMethod(reflectorClass37, "renderQuadColor");
   public static ReflectorField reflectorMethod97 = new ReflectorField(reflectorClass37, "tessellator");
   public static ReflectorClass reflectorField16 = new ReflectorClass("net.minecraftforge.common.MinecraftForge");
   public static ReflectorField reflectorClass38 = new ReflectorField(reflectorField16, "EVENT_BUS");
   public static ReflectorClass reflectorClass2 = new ReflectorClass("net.minecraftforge.client.MinecraftForgeClient");
   public static ReflectorMethod reflectorMethod100 = new ReflectorMethod(reflectorClass2, "getRenderPass");
   public static ReflectorMethod reflectorClass39 = new ReflectorMethod(reflectorClass2, "onRebuildChunk");
   public static ReflectorClass reflectorField17 = new ReflectorClass("net.minecraftforge.client.model.ModelLoader");
   public static ReflectorMethod reflectorClass40 = new ReflectorMethod(reflectorField17, "onRegisterItems");
   public static ReflectorClass reflectorClass422 = new ReflectorClass("net.minecraftforge.client.event.RenderBlockOverlayEvent$OverlayType");
   public static ReflectorField reflectorField21 = new ReflectorField(reflectorClass422, "BLOCK");
   public static ReflectorClass reflectorClass21 = new ReflectorClass("net.minecraftforge.fml.client.registry.RenderingRegistry");
   public static ReflectorMethod reflectorMethod106 = new ReflectorMethod(reflectorClass21, "loadEntityRenderers", new Class[]{RenderManager.class, Map.class});
   public static ReflectorClass reflectorClass43 = new ReflectorClass("net.minecraftforge.client.event.RenderItemInFrameEvent");
   public static ReflectorConstructor reflectorConstructor9 = new ReflectorConstructor(
      reflectorClass43, new Class[]{EntityItemFrame.class, RenderItemFrame.class}
   );
   public static ReflectorClass reflectorClass47 = new ReflectorClass("net.minecraftforge.client.event.RenderLivingEvent$Pre");
   public static ReflectorConstructor reflectorConstructor10 = new ReflectorConstructor(
      reflectorClass47, new Class[]{EntityLivingBase.class, RendererLivingEntity.class, double.class, double.class, double.class}
   );
   public static ReflectorClass reflectorClass48 = new ReflectorClass("net.minecraftforge.client.event.RenderLivingEvent$Post");
   public static ReflectorConstructor reflectorConstructor11 = new ReflectorConstructor(
      reflectorClass48, new Class[]{EntityLivingBase.class, RendererLivingEntity.class, double.class, double.class, double.class}
   );
   public static ReflectorClass reflectorClass49 = new ReflectorClass("net.minecraftforge.client.event.RenderLivingEvent$Specials$Pre");
   public static ReflectorConstructor reflectorConstructor12 = new ReflectorConstructor(
      reflectorClass49, new Class[]{EntityLivingBase.class, RendererLivingEntity.class, double.class, double.class, double.class}
   );
   public static ReflectorClass reflectorClass50 = new ReflectorClass("net.minecraftforge.client.event.RenderLivingEvent$Specials$Post");
   public static ReflectorConstructor reflectorConstructor13 = new ReflectorConstructor(
      reflectorClass50, new Class[]{EntityLivingBase.class, RendererLivingEntity.class, double.class, double.class, double.class}
   );
   public static ReflectorClass reflectorClass51 = new ReflectorClass("net.minecraftforge.fml.client.SplashProgress");
   public static ReflectorClass reflectorClass522 = new ReflectorClass("net.minecraftforge.event.world.WorldEvent$Load");
   public static ReflectorConstructor reflectorConstructor14 = new ReflectorConstructor(reflectorClass522, new Class[]{World.class});
   public static ReflectorClass reflectorClass53 = new ReflectorClass(ChunkProviderClient.class);
   public static ReflectorField reflectorField22 = new ReflectorField(reflectorClass53, LongHashMap.class);
   public static ReflectorClass reflectorClass54 = new ReflectorClass(NovolineMainMenu.class);
   public static ReflectorField reflectorField24 = new ReflectorField(reflectorClass54, String.class);
   public static ReflectorClass reflectorClass55 = new ReflectorClass(Minecraft.class);
   public static ReflectorField reflectorField25 = new ReflectorField(reflectorClass55, DefaultResourcePack.class);
   public static ReflectorClass reflectorClass56 = new ReflectorClass(ModelHumanoidHead.class);
   public static ReflectorField reflectorField26 = new ReflectorField(reflectorClass56, ModelRenderer.class);
   public static ReflectorClass reflectorClass57 = new ReflectorClass(ModelBat.class);
   public static ReflectorFields reflectorField27 = new ReflectorFields(reflectorClass57, ModelRenderer.class, 6);
   public static ReflectorClass reflectorClass58 = new ReflectorClass(ModelBlaze.class);
   public static ReflectorField reflectorField28 = new ReflectorField(reflectorClass58, ModelRenderer.class);
   public static ReflectorField reflectorClass59 = new ReflectorField(reflectorClass58, ModelRenderer[].class);
   public static ReflectorClass reflectorField29 = new ReflectorClass(ModelDragon.class);
   public static ReflectorFields reflectorClass60 = new ReflectorFields(reflectorField29, ModelRenderer.class, 12);
   public static ReflectorClass reflectorField30 = new ReflectorClass(ModelEnderCrystal.class);
   public static ReflectorFields reflectorClass61 = new ReflectorFields(reflectorField30, ModelRenderer.class, 3);
   public static ReflectorClass reflectorField31 = new ReflectorClass(RenderEnderCrystal.class);
   public static ReflectorField reflectorClass62 = new ReflectorField(reflectorField31, ModelBase.class, 0);
   public static ReflectorClass reflectorField32 = new ReflectorClass(ModelEnderMite.class);
   public static ReflectorField reflectorClass63 = new ReflectorField(reflectorField32, ModelRenderer[].class);
   public static ReflectorClass reflectorClass5 = new ReflectorClass(ModelGhast.class);
   public static ReflectorField reflectorClass64 = new ReflectorField(reflectorClass5, ModelRenderer.class);
   public static ReflectorField reflectorClass65 = new ReflectorField(reflectorClass5, ModelRenderer[].class);
   public static ReflectorClass reflectorClass41 = new ReflectorClass(ModelGuardian.class);
   public static ReflectorField reflectorField = new ReflectorField(reflectorClass41, ModelRenderer.class, 0);
   public static ReflectorField reflectorClass66 = new ReflectorField(reflectorClass41, ModelRenderer.class, 1);
   public static ReflectorField reflectorField36 = new ReflectorField(reflectorClass41, ModelRenderer[].class, 0);
   public static ReflectorField reflectorField37 = new ReflectorField(reflectorClass41, ModelRenderer[].class, 1);
   public static ReflectorClass reflectorClass67 = new ReflectorClass(ModelHorse.class);
   public static ReflectorFields reflectorFields2 = new ReflectorFields(reflectorClass67, ModelRenderer.class, 39);
   public static ReflectorClass reflectorClass68 = new ReflectorClass(RenderLeashKnot.class);
   public static ReflectorField reflectorFields3 = new ReflectorField(reflectorClass68, ModelLeashKnot.class);
   public static ReflectorClass reflectorClass69 = new ReflectorClass(ModelMagmaCube.class);
   public static ReflectorField reflectorField38 = new ReflectorField(reflectorClass69, ModelRenderer.class);
   public static ReflectorField reflectorClass70 = new ReflectorField(reflectorClass69, ModelRenderer[].class);
   public static ReflectorClass reflectorField39 = new ReflectorClass(ModelOcelot.class);
   public static ReflectorFields reflectorClass71 = new ReflectorFields(reflectorField39, ModelRenderer.class, 8);
   public static ReflectorClass reflectorField40 = new ReflectorClass(ModelRabbit.class);
   public static ReflectorFields reflectorField41 = new ReflectorFields(reflectorField40, ModelRenderer.class, 12);
   public static ReflectorClass reflectorClass72 = new ReflectorClass(ModelSilverfish.class);
   public static ReflectorField reflectorField42 = new ReflectorField(reflectorClass72, ModelRenderer[].class, 0);
   public static ReflectorField reflectorField43 = new ReflectorField(reflectorClass72, ModelRenderer[].class, 1);
   public static ReflectorClass reflectorField44 = new ReflectorClass(ModelSlime.class);
   public static ReflectorFields reflectorFields = new ReflectorFields(reflectorField44, ModelRenderer.class, 4);
   public static ReflectorClass reflectorClass11 = new ReflectorClass(ModelSquid.class);
   public static ReflectorField reflectorClass73 = new ReflectorField(reflectorClass11, ModelRenderer.class);
   public static ReflectorField reflectorClass74 = new ReflectorField(reflectorClass11, ModelRenderer[].class);
   public static ReflectorClass reflectorField46 = new ReflectorClass(ModelWitch.class);
   public static ReflectorField reflectorClass75 = new ReflectorField(reflectorField46, ModelRenderer.class, 0);
   public static ReflectorField reflectorField47 = new ReflectorField(reflectorField46, ModelRenderer.class, 1);
   public static ReflectorClass reflectorField48 = new ReflectorClass(ModelWither.class);
   public static ReflectorField reflectorClass76 = new ReflectorField(reflectorField48, ModelRenderer[].class, 0);
   public static ReflectorField reflectorFields5 = new ReflectorField(reflectorField48, ModelRenderer[].class, 1);
   public static ReflectorClass reflectorClass77 = new ReflectorClass(ModelWolf.class);
   public static ReflectorField reflectorFields6 = new ReflectorField(reflectorClass77, ModelRenderer.class, 6);
   public static ReflectorField reflectorClass78 = new ReflectorField(reflectorClass77, ModelRenderer.class, 7);
   public static ReflectorClass reflectorField49 = new ReflectorClass("net.optifine.OptiFineClassTransformer");
   public static ReflectorField reflectorField59 = new ReflectorField(reflectorField49, "instance");
   public static ReflectorMethod reflectorClass79 = new ReflectorMethod(reflectorField49, "getOptiFineResource");
   public static ReflectorClass reflectorFields7 = new ReflectorClass(RenderBoat.class);
   public static ReflectorField reflectorClass80 = new ReflectorField(reflectorFields7, ModelBase.class);
   public static ReflectorClass reflectorField51 = new ReflectorClass(RenderMinecart.class);
   public static ReflectorField reflectorField52 = new ReflectorField(reflectorField51, ModelBase.class);
   public static ReflectorClass reflectorClass81 = new ReflectorClass(RenderWitherSkull.class);
   public static ReflectorField reflectorField53 = new ReflectorField(reflectorClass81, ModelSkeletonHead.class);
   public static ReflectorClass reflectorField54 = new ReflectorClass(ResourcePackRepository.class);
   public static ReflectorField reflectorField63 = new ReflectorField(reflectorField54, List.class, 1);
   public static ReflectorClass reflectorField55 = new ReflectorClass(TileEntityBannerRenderer.class);
   public static ReflectorField reflectorClass822 = new ReflectorField(reflectorField55, ModelBanner.class);
   public static ReflectorClass reflectorClass90 = new ReflectorClass(TileEntityChestRenderer.class);
   public static ReflectorField reflectorField65 = new ReflectorField(reflectorClass90, ModelChest.class, 0);
   public static ReflectorField reflectorClass83 = new ReflectorField(reflectorClass90, ModelChest.class, 1);
   public static ReflectorClass reflectorField58 = new ReflectorClass(TileEntityEnchantmentTableRenderer.class);
   public static ReflectorField reflectorClass84 = new ReflectorField(reflectorField58, ModelBook.class);
   public static ReflectorClass reflectorClass93 = new ReflectorClass(TileEntityEnderChestRenderer.class);
   public static ReflectorField reflectorMethod107 = new ReflectorField(reflectorClass93, ModelChest.class);
   public static ReflectorClass reflectorClass85 = new ReflectorClass(TileEntitySignRenderer.class);
   public static ReflectorField reflectorField60 = new ReflectorField(reflectorClass85, ModelSign.class);
   public static ReflectorClass reflectorClass86 = new ReflectorClass(TileEntitySkullRenderer.class);
   public static ReflectorField reflectorField61 = new ReflectorField(reflectorClass86, ModelSkeletonHead.class, 0);
   public static ReflectorField reflectorClass87 = new ReflectorField(reflectorClass86, ModelSkeletonHead.class, 1);
   private static String[] textArray;

   public static double calculateAmount(ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return 0.0;
         } else {
            Double doubleValue = (Double)method.invoke(null, objectArray);
            return doubleValue;
         }
      } catch (Throwable throwable) {
         handleThrowable(throwable, null, reflectorMethod, objectArray);
         return 0.0;
      }
   }

   public static Object createObject2(ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         return method == null ? null : method.invoke(null, objectArray);
      } catch (Throwable throwable) {
         handleThrowable(throwable, null, reflectorMethod, objectArray);
         return null;
      }
   }

   public static float createFloat2(ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return 0.0F;
         } else {
            Float floatValue = (Float)method.invoke(null, objectArray);
            return floatValue;
         }
      } catch (Throwable throwable) {
         handleThrowable(throwable, null, reflectorMethod, objectArray);
         return 0.0F;
      }
   }

   public static boolean checkArray(Class[] clazzArray, Class[] clazzArray2) {
      if (clazzArray.length != clazzArray2.length) {
         return false;
      } else {
         for (int i = 0; i < clazzArray2.length; i++) {
            Class clazz = clazzArray[i];
            Class clazz2 = clazzArray2[i];
            if (clazz != clazz2) {
               return false;
            }
         }

         return true;
      }
   }

   private static void handleState(boolean flag, String string, ReflectorMethod reflectorMethod, Object[] objectArray, Object object) {
      String string2 = reflectorMethod.getMethod().getDeclaringClass().getName();
      String name = reflectorMethod.getMethod().getName();
      String string4 = "";
      if (flag) {
         string4 = " static";
      }

      Config.handleText(string + string4 + " " + string2 + "." + name + "(" + Config.arrayToString(objectArray) + ") => " + object);
   }

   public static Object createObject6(Object object, ReflectorField reflectorField) {
      try {
         Field field = reflectorField.getField();
         return field == null ? null : field.get(object);
      } catch (Throwable throwable) {
         throwable.printStackTrace();
         return null;
      }
   }

   private static void handleState(boolean flag, String string, ReflectorField reflectorField, Object object) {
      String string2 = reflectorField.getField().getDeclaringClass().getName();
      String name = reflectorField.getField().getName();
      String string4 = "";
      if (flag) {
         string4 = " static";
      }

      Config.handleText(string + string4 + " " + string2 + "." + name + " => " + object);
   }

   public static void handleObject(Object object, ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         if (object == null) {
            return;
         }

         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return;
         }

         method.invoke(object, objectArray);
      } catch (Throwable throwable) {
         handleThrowable(throwable, object, reflectorMethod, objectArray);
      }
   }

   public static boolean checkReflectorField(ReflectorField reflectorField, Object object) {
      return checkObject4(null, reflectorField, object);
   }

   public static boolean checkObject(Object object, ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return false;
         } else {
            Boolean booleanValue = (Boolean)method.invoke(object, objectArray);
            return booleanValue;
         }
      } catch (Throwable throwable) {
         handleThrowable(throwable, object, reflectorMethod, objectArray);
         return false;
      }
   }

   public static boolean checkReflectorMethod(ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return false;
         } else {
            Boolean booleanValue = (Boolean)method.invoke(null, objectArray);
            return booleanValue;
         }
      } catch (Throwable throwable) {
         handleThrowable(throwable, null, reflectorMethod, objectArray);
         return false;
      }
   }

   private static void handleThrowable(Throwable throwable, Object object, ReflectorMethod reflectorMethod, Object[] objectArray) {
      if (throwable instanceof InvocationTargetException) {
         Throwable cause = throwable.getCause();
         if (cause instanceof RuntimeException) {
            RuntimeException runtimeException = (RuntimeException)cause;
            throw runtimeException;
         }

         throwable.printStackTrace();
      } else {
         if (throwable instanceof IllegalArgumentException) {
            Config.warn("*** IllegalArgumentException ***");
            Config.warn("Method: " + reflectorMethod.getMethod());
            Config.warn("Object: " + object);
            Config.warn("Parameter classes: " + Config.arrayToString(createArray(objectArray)));
            Config.warn("Parameters: " + Config.arrayToString(objectArray));
         }

         Config.warn("*** Exception outside of method ***");
         Config.warn("Method deactivated: " + reflectorMethod.getMethod());
         reflectorMethod.update2();
         throwable.printStackTrace();
      }
   }

   public static float createFloat(Object object, ReflectorField reflectorField, float f) {
      Object object2 = createObject6(object, reflectorField);
      if (!(object2 instanceof Float)) {
         return f;
      } else {
         Float floatValue = (Float)object2;
         return floatValue;
      }
   }

   public static Object createObject(ReflectorField reflectorField) {
      return createObject6(null, reflectorField);
   }

   public static Object createObject5(ReflectorConstructor reflectorConstructor, Object... objectArray) {
      Constructor constructor = reflectorConstructor.getConstructor();
      if (constructor == null) {
         return null;
      } else {
         try {
            return constructor.newInstance(objectArray);
         } catch (Throwable throwable) {
            handleThrowable2(throwable, reflectorConstructor, objectArray);
            return null;
         }
      }
   }

   public static Object createObject3(Object object, ReflectorFields reflectorFields, int n) {
      ReflectorField reflectorField = reflectorFields.getReflectorField(n);
      return reflectorField == null ? null : createObject6(object, reflectorField);
   }

   public static void handleReflectorMethod(ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return;
         }

         method.invoke(null, objectArray);
      } catch (Throwable throwable) {
         handleThrowable(throwable, null, reflectorMethod, objectArray);
      }
   }

   public static String createString2(Object object, ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         return method == null ? null : (String)method.invoke(object, objectArray);
      } catch (Throwable throwable) {
         handleThrowable(throwable, object, reflectorMethod, objectArray);
         return null;
      }
   }

   public static float calculateAmount(Object object, ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return 0.0F;
         } else {
            Float floatValue = (Float)method.invoke(object, objectArray);
            return floatValue;
         }
      } catch (Throwable throwable) {
         handleThrowable(throwable, object, reflectorMethod, objectArray);
         return 0.0F;
      }
   }

   public static int createInt2(ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return 0;
         } else {
            Integer integer = (Integer)method.invoke(null, objectArray);
            return integer;
         }
      } catch (Throwable throwable) {
         handleThrowable(throwable, null, reflectorMethod, objectArray);
         return 0;
      }
   }

   private static void handleThrowable2(Throwable throwable, ReflectorConstructor reflectorConstructor, Object[] objectArray) {
      if (throwable instanceof InvocationTargetException) {
         throwable.printStackTrace();
      } else {
         if (throwable instanceof IllegalArgumentException) {
            Config.warn("*** IllegalArgumentException ***");
            Config.warn("Constructor: " + reflectorConstructor.getConstructor());
            Config.warn("Parameter classes: " + Config.arrayToString(createArray(objectArray)));
            Config.warn("Parameters: " + Config.arrayToString(objectArray));
         }

         Config.warn("*** Exception outside of constructor ***");
         Config.warn("Constructor deactivated: " + reflectorConstructor.getConstructor());
         reflectorConstructor.update();
         throwable.printStackTrace();
      }
   }

   private static void handleState(boolean flag, String string, ReflectorMethod reflectorMethod, Object[] objectArray) {
      String name = reflectorMethod.getMethod().getDeclaringClass().getName();
      String string3 = reflectorMethod.getMethod().getName();
      String string4 = "";
      if (flag) {
         string4 = " static";
      }

      Config.handleText(string + string4 + " " + name + "." + string3 + "(" + Config.arrayToString(objectArray) + ")");
   }

   public static boolean checkObject4(Object object, ReflectorField reflectorField, Object object2) {
      try {
         Field field = reflectorField.getField();
         if (field == null) {
            return false;
         } else {
            field.set(object, object2);
            return true;
         }
      } catch (Throwable throwable) {
         throwable.printStackTrace();
         return false;
      }
   }

   static {
      Config.handleText("*** Reflector Forge ***");
      String[] stringArray = new String[1];
      handleTextArray(stringArray);
      Config.handleText("*** Reflector Vanilla ***");
   }

   public static Object createObject4(Object object, ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         return method == null ? null : method.invoke(object, objectArray);
      } catch (Throwable throwable) {
         handleThrowable(throwable, object, reflectorMethod, objectArray);
         return null;
      }
   }

   public static int createInt3(Object object, ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return 0;
         } else {
            Integer integer = (Integer)method.invoke(object, objectArray);
            return integer;
         }
      } catch (Throwable throwable) {
         handleThrowable(throwable, object, reflectorMethod, objectArray);
         return 0;
      }
   }

   private static Object[] createArray(Object[] objectArray) {
      if (objectArray == null) {
         return new Class[0];
      } else {
         Class[] clazzArray = new Class[objectArray.length];

         for (int i = 0; i < clazzArray.length; i++) {
            Object object = objectArray[i];
            if (object != null) {
               clazzArray[i] = object.getClass();
            }
         }

         return clazzArray;
      }
   }

   public static String createString(ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         return method == null ? null : (String)method.invoke(null, objectArray);
      } catch (Throwable throwable) {
         handleThrowable(throwable, null, reflectorMethod, objectArray);
         return null;
      }
   }

   private static ReflectorField[] createReflectorFieldArray(ReflectorClass reflectorClass, Class clazz, int n) {
      ReflectorField[] reflectorFieldArray = new ReflectorField[n];

      for (int i = 0; i < reflectorFieldArray.length; i++) {
         reflectorFieldArray[i] = new ReflectorField(reflectorClass, clazz, i);
      }

      return reflectorFieldArray;
   }

   public static boolean checkObject2(Object object) {
      if (object == null) {
         return false;
      } else {
         Object object2 = createObject(reflectorClass38);
         if (object2 == null) {
            return false;
         } else {
            Object object3 = createObject4(object2, reflectorMethod64, object);
            if (!(object3 instanceof Boolean)) {
               return false;
            } else {
               Boolean booleanValue = (Boolean)object3;
               return booleanValue;
            }
         }
      }
   }

   public static Object createValue(ReflectorFields reflectorFields, int n) {
      ReflectorField reflectorField = reflectorFields.getReflectorField(n);
      return reflectorField == null ? null : createObject(reflectorField);
   }

   public static boolean checkReflectorConstructor(ReflectorConstructor reflectorConstructor, Object... objectArray) {
      Object object = createObject5(reflectorConstructor, objectArray);
      return object == null ? false : checkObject2(object);
   }

   public static void handleTextArray(String[] stringArray) {
      textArray = stringArray;
   }

   public static double createDouble(Object object, ReflectorMethod reflectorMethod, Object... objectArray) {
      try {
         Method method = reflectorMethod.getMethod();
         if (method == null) {
            return 0.0;
         } else {
            Double doubleValue = (Double)method.invoke(object, objectArray);
            return doubleValue;
         }
      } catch (Throwable throwable) {
         handleThrowable(throwable, object, reflectorMethod, objectArray);
         return 0.0;
      }
   }
}
