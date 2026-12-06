package wtf.novoline.utils.pathfinding;

import java.util.Comparator;

public class PathHubComparator implements Comparator<PathHub> {
   public final AStarPathFinder aStarPathFinder;

   public int compare(PathHub pathHub, PathHub pathHub2) {
      return (int)(pathHub.getAmount3() + pathHub.getAmount2() - (pathHub2.getAmount3() + pathHub2.getAmount2()));
   }

   public PathHubComparator(AStarPathFinder aStarPathFinder) {
      this.aStarPathFinder = aStarPathFinder;
   }
}
