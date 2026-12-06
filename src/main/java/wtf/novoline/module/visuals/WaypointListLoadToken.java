package wtf.novoline.module.visuals;

import com.google.common.reflect.TypeToken;
import java.util.List;
import wtf.novoline.module.visuals.Waypoints;
import wtf.novoline.command.Waypoint;

public class WaypointListLoadToken extends TypeToken<List<Waypoint>> {
   public final Waypoints waypoints;

   public WaypointListLoadToken(Waypoints waypoints) {
      this.waypoints = waypoints;
   }
}
