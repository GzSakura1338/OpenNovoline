package wtf.novoline.command;

import com.google.gson.reflect.TypeToken;
import java.util.List;
import wtf.novoline.command.MojangCommand;
import wtf.novoline.command.NameHistoryEntry;

public class NameHistoryListToken extends TypeToken<List<NameHistoryEntry>> {
   public final MojangCommand mojangCommand;

   public NameHistoryListToken(MojangCommand mojangCommand) {
      this.mojangCommand = mojangCommand;
   }
}
