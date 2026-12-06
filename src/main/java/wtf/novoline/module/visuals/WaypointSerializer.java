package wtf.novoline.module.visuals;

import com.google.common.reflect.TypeToken;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;
import wtf.novoline.command.Waypoint;

public class WaypointSerializer implements TypeSerializer<Waypoint> {
   public static final TypeToken<Waypoint> TYPE_TOKEN = TypeToken.of(Waypoint.class);

   public void serialize(@NonNull TypeToken<?> typeToken, Waypoint waypoint, @NonNull ConfigurationNode configurationNode) {
      if (waypoint != null) {
         configurationNode.getNode("name").setValue(waypoint.getName());
         configurationNode.getNode("x").setValue(waypoint.getX());
         configurationNode.getNode("y").setValue(waypoint.getY());
         configurationNode.getNode("z").setValue(waypoint.getZ());
      }
   }

   public Waypoint deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) {
      String string = configurationNode.getNode("name").getString();
      int n = configurationNode.getNode("x").getInt();
      int n2 = configurationNode.getNode("y").getInt();
      int n3 = configurationNode.getNode("z").getInt();
      return Waypoint.createWaypoint(string, n, n2, n3);
   }
}
