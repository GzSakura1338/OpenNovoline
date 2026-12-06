package wtf.novoline.command;

import java.util.List;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.utils.Checks;

public class MojangPlayer {
   private final List<NameHistoryEntry> names;

   public NameHistoryEntry getCurrentName() {
      return (NameHistoryEntry)this.names.get(this.names.size() - 1);
   }

   public List<NameHistoryEntry> getNames() {
      return this.names;
   }

   public String toString() {
      return "Player{names=" + this.names + '}';
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.names});
   }

   private MojangPlayer(@NonNull List<NameHistoryEntry> list) {
      Checks.notEmptyCollection(list, "names");
      this.names = list;
   }

   public MojangPlayer(List list, NameHistoryListToken typeTokenSub8) {
      this(list);
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof MojangPlayer)) {
         return false;
      } else {
         MojangPlayer mojangPlayer = (MojangPlayer)object;
         return Objects.equals(this.names, mojangPlayer.names);
      }
   }

   private static @NonNull MojangPlayer of(@NonNull List<NameHistoryEntry> list) {
      return new MojangPlayer(list);
   }
}
