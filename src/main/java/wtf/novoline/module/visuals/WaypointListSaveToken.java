package wtf.novoline.module.visuals;

import com.google.common.reflect.TypeToken;
import java.util.List;
import wtf.novoline.module.visuals.Waypoints;
import wtf.novoline.command.Waypoint;

public class WaypointListSaveToken extends TypeToken<List<Waypoint>> {
   public final Waypoints waypoints;

   public WaypointListSaveToken(Waypoints waypoints) {
      this.waypoints = waypoints;
   }
}
