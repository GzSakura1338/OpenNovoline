package wtf.novoline.module.visuals;

import ninja.leaping.configurate.objectmapping.serialize.TypeSerializerCollection;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import wtf.novoline.event.EventTarget;
import wtf.novoline.command.Waypoint;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.utils.Checks;
import com.viaversion.viaversion.libs.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;

public final class Waypoints extends Module {
   private List<Waypoint> list = new ObjectArrayList<>();
   private final List<Waypoint> list2 = Collections.unmodifiableList(this.list);

   public boolean checkText(String string) {
      Checks.notBlank(string, "name");
      boolean flag = false;
      boolean flag2 = this.list.removeIf(waypoint -> waypoint.getName().equalsIgnoreCase(string));
      boolean flag3 = flag2;

      ObjectMappingException objectMappingException;
      try {
         if (!flag3) {
            return flag2;
         }

         try {
            this.run2();
            return flag2;
         } catch (ObjectMappingException objectMappingException2) {
            objectMappingException = objectMappingException2;
         }
      } catch (RuntimeException runtimeException) {
         throw createException(runtimeException);
      }

      this.logger.warn("An error occurred while saving friends list", objectMappingException);
      return flag2;
   }

   private void run() {
      try {
         this.list.addAll(this.configFile.getRoot().getNode("waypoints").<Waypoint>getList(new WaypointListLoadToken(this), new ArrayList()));
      } catch (ObjectMappingException objectMappingException) {
         throw new RuntimeException("An error occurred while deserialization of the waypoints file", objectMappingException);
      }
   }

   public void setWaypoint(@NonNull Waypoint waypoint) {
      this.list.add(waypoint);

      try {
         this.run2();
      } catch (ObjectMappingException objectMappingException) {
         this.logger.warn("An error occurred while saving friends list", objectMappingException);
      }
   }

   private static <T extends Exception> T createException(T t) {
      return t;
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      Iterator iterator = this.list.iterator();
      boolean flag = false;

      while (iterator.hasNext()) {
         Waypoint waypoint = (Waypoint)iterator.next();
         float f = (float)(waypoint.getX() + 0.0F * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosX);
         float f2 = (float)(waypoint.getY() + 0.0F * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosY);
         float f3 = (float)(waypoint.getZ() + 0.0F * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosZ);
         waypoint.setScreenPosition(waypoint.computeAmountArray(f, f2, f3));
      }
   }

   public @Nullable Waypoint computeWaypoint(String string) {
      return (Waypoint)this.list.stream().filter(waypoint -> waypoint.getName().equalsIgnoreCase(string)).findFirst().orElse(null);
   }

   @Override
   public void configureSerializers(@NonNull TypeSerializerCollection typeSerializerCollection) {
      typeSerializerCollection.computeTypeSerializerCollection(WaypointSerializer.TYPE_TOKEN, new WaypointSerializer());
   }

   public List<Waypoint> getList() {
      return this.list2;
   }

   public Waypoints(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName, String description, String string) {
      super(moduleManager, displayName, moduleCategory, description, string);
      this.run();
   }

   private void run2() throws ObjectMappingException {
      this.configFile.getRoot().getNode("waypoints").setValue(new WaypointListSaveToken(this), this.list);
   }

   public List<Waypoint> getList2() {
      return this.list;
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      this.list.forEach(Waypoint::run);
   }
}
