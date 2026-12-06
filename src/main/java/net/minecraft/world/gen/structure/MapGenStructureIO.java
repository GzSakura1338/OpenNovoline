package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MapGenStructureIO {
   private static final Logger logger = LogManager.getLogger();
   private static final Map<String, Class<? extends StructureStart>> startNameToClassMap = Maps.<String, Class<? extends StructureStart>>newHashMap();
   private static final Map<Class<? extends StructureStart>, String> startClassToNameMap = Maps.<Class<? extends StructureStart>, String>newHashMap();
   private static final Map<String, Class<? extends StructureComponent>> componentNameToClassMap = Maps.<String, Class<? extends StructureComponent>>newHashMap();
   private static final Map<Class<? extends StructureComponent>, String> componentClassToNameMap = Maps.<Class<? extends StructureComponent>, String>newHashMap();

   private static void registerStructure(Class<? extends StructureStart> clazz, String string) {
      startNameToClassMap.put(string, clazz);
      startClassToNameMap.put(clazz, string);
   }

   public static String getStructureStartName(StructureStart structureStart) {
      return (String)startClassToNameMap.get(structureStart.getClass());
   }

   public static StructureStart getStructureStart(NBTTagCompound nbtTagCompound, World world) {
      StructureStart structureStart = null;

      try {
         Class clazz = (Class)startNameToClassMap.get(nbtTagCompound.getString("id"));
         if (clazz != null) {
            structureStart = (StructureStart)clazz.newInstance();
         }
      } catch (Exception exception) {
         logger.warn("Failed Start with id " + nbtTagCompound.getString("id"));
         exception.printStackTrace();
      }

      if (structureStart != null) {
         structureStart.readStructureComponentsFromNBT(world, nbtTagCompound);
      } else {
         logger.warn("Skipping Structure with id " + nbtTagCompound.getString("id"));
      }

      return structureStart;
   }

   public static StructureComponent getStructureComponent(NBTTagCompound nbtTagCompound, World world) {
      StructureComponent structureComponent = null;

      try {
         Class clazz = (Class)componentNameToClassMap.get(nbtTagCompound.getString("id"));
         if (clazz != null) {
            structureComponent = (StructureComponent)clazz.newInstance();
         }
      } catch (Exception exception) {
         logger.warn("Failed Piece with id " + nbtTagCompound.getString("id"));
         exception.printStackTrace();
      }

      if (structureComponent != null) {
         structureComponent.readStructureBaseNBT(world, nbtTagCompound);
      } else {
         logger.warn("Skipping Piece with id " + nbtTagCompound.getString("id"));
      }

      return structureComponent;
   }

   public static void registerStructureComponent(Class<? extends StructureComponent> clazz, String string) {
      componentNameToClassMap.put(string, clazz);
      componentClassToNameMap.put(clazz, string);
   }

   static {
      registerStructure(StructureMineshaftStart.class, "Mineshaft");
      registerStructure(MapGenVillage.Start.class, "Village");
      registerStructure(MapGenNetherBridge.Start.class, "Fortress");
      registerStructure(MapGenStronghold.Start.class, "Stronghold");
      registerStructure(MapGenScatteredFeature.Start.class, "Temple");
      registerStructure(StructureOceanMonument.StartMonument.class, "Monument");
      registerStructureComponent(StructureMineshaftPieces.Corridor.class, "MSCorridor");
      registerStructureComponent(StructureMineshaftPieces.Cross.class, "MSCrossing");
      registerStructureComponent(StructureMineshaftPieces.Room.class, "MSRoom");
      registerStructureComponent(StructureMineshaftPieces.Stairs.class, "MSStairs");
      registerStructureComponent(StructureVillagePiecesHouse1.class, "ViBH");
      registerStructureComponent(StructureVillagePieces.Field1.class, "ViDF");
      registerStructureComponent(StructureVillagePieces.Field2.class, "ViF");
      registerStructureComponent(StructureVillagePieces.Torch.class, "ViL");
      registerStructureComponent(StructureVillagePiecesHall.class, "ViPH");
      registerStructureComponent(StructureVillagePieces.House4Garden.class, "ViSH");
      registerStructureComponent(StructureVillagePieces.WoodHut.class, "ViSmH");
      registerStructureComponent(StructureVillagePiecesChurch.class, "ViST");
      registerStructureComponent(StructureVillagePieces.House2.class, "ViS");
      registerStructureComponent(StructureVillagePieces.Start.class, "ViStart");
      registerStructureComponent(StructureVillagePieces.Path.class, "ViSR");
      registerStructureComponent(StructureVillagePieces.House3.class, "ViTRH");
      registerStructureComponent(StructureVillagePieces.Well.class, "ViW");
      registerStructureComponent(StructureNetherBridgePieces.Crossing3.class, "NeBCr");
      registerStructureComponent(StructureNetherBridgePieces.End.class, "NeBEF");
      registerStructureComponent(StructureNetherBridgePiecesStraight.class, "NeBS");
      registerStructureComponent(StructureNetherBridgePiecesCorridor3.class, "NeCCS");
      registerStructureComponent(StructureNetherBridgePiecesCorridor4.class, "NeCTB");
      registerStructureComponent(StructureNetherBridgePiecesEntrance.class, "NeCE");
      registerStructureComponent(StructureNetherBridgePiecesCrossing2.class, "NeSCSC");
      registerStructureComponent(StructureNetherBridgePiecesCorridor2.class, "NeSCLT");
      registerStructureComponent(StructureNetherBridgePiecesCorridor5.class, "NeSC");
      registerStructureComponent(StructureNetherBridgePiecesCorridor.class, "NeSCRT");
      registerStructureComponent(StructureNetherBridgePiecesNetherStalkRoom.class, "NeCSR");
      registerStructureComponent(StructureNetherBridgePieces.Throne.class, "NeMT");
      registerStructureComponent(StructureNetherBridgePiecesCrossing.class, "NeRC");
      registerStructureComponent(StructureNetherBridgePieces.Stairs.class, "NeSR");
      registerStructureComponent(StructureNetherBridgePieces.Start.class, "NeStart");
      registerStructureComponent(StructureStrongholdPieces.ChestCorridor.class, "SHCC");
      registerStructureComponent(StructureStrongholdPieces.Corridor.class, "SHFC");
      registerStructureComponent(StructureStrongholdPieces.Crossing.class, "SH5C");
      registerStructureComponent(StructureStrongholdPieces.LeftTurn.class, "SHLT");
      registerStructureComponent(StructureStrongholdPieces.Library.class, "SHLi");
      registerStructureComponent(StructureStrongholdPieces.PortalRoom.class, "SHPR");
      registerStructureComponent(StructureStrongholdPiecesPrison.class, "SHPH");
      registerStructureComponent(StructureStrongholdPieces.RightTurn.class, "SHRT");
      registerStructureComponent(StructureStrongholdPieces.RoomCrossing.class, "SHRC");
      registerStructureComponent(StructureStrongholdPieces.Stairs.class, "SHSD");
      registerStructureComponent(StructureStrongholdPieces.Stairs2.class, "SHStart");
      registerStructureComponent(StructureStrongholdPieces.Straight.class, "SHS");
      registerStructureComponent(StructureStrongholdPiecesStairsStraight.class, "SHSSD");
      registerStructureComponent(ComponentScatteredFeaturePieces$DesertPyramid.class, "TeDP");
      registerStructureComponent(ComponentScatteredFeaturePieces$JunglePyramid.class, "TeJP");
      registerStructureComponent(ComponentScatteredFeaturePieces$SwampHut.class, "TeSH");
      registerStructureComponent(StructureOceanMonumentPieces$MonumentBuilding.class, "OMB");
      registerStructureComponent(StructureOceanMonumentPieces$MonumentCoreRoom.class, "OMCR");
      registerStructureComponent(StructureOceanMonumentPiecesDoubleXRoom.class, "OMDXR");
      registerStructureComponent(StructureOceanMonumentPiecesDoubleZRoom.class, "OMDXYR");
      registerStructureComponent(StructureOceanMonumentPiecesDoubleYRoom.class, "OMDYR");
      registerStructureComponent(StructureOceanMonumentPiecesDoubleYZRoom.class, "OMDYZR");
      registerStructureComponent(StructureOceanMonumentPiecesDoubleXYRoom.class, "OMDZR");
      registerStructureComponent(StructureOceanMonumentPieces$EntryRoom.class, "OMEntry");
      registerStructureComponent(StructureOceanMonumentPieces$Penthouse.class, "OMPenthouse");
      registerStructureComponent(StructureOceanMonumentPieces$SimpleRoom.class, "OMSimple");
      registerStructureComponent(StructureOceanMonumentPiecesSimpleTopRoom.class, "OMSimpleT");
   }

   public static String getStructureComponentName(StructureComponent structureComponent) {
      return (String)componentClassToNameMap.get(structureComponent.getClass());
   }
}
