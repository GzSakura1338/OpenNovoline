package wtf.novoline.command;

import wtf.novoline.Novoline;
import wtf.novoline.utils.Checks;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.EnumChatFormatting;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.utils.http.HttpExecutor;

public final class MojangCommand extends Command {
   private final Cache<String, MojangPlayer> cache = CacheBuilder.newBuilder().expireAfterAccess(5L, TimeUnit.MINUTES).build();
   private final SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd.MM.yyyy");

   private @NonNull String computeText(@NonNull MojangPlayer mojangPlayer) {
      List names = mojangPlayer.getNames();
      if (names.isEmpty()) {
         throw new RuntimeException();
      } else if (names.size() == 1) {
         return "\n  " + EnumChatFormatting.GOLD + EnumChatFormatting.BOLD + ((NameHistoryEntry)names.get(0)).getName() + "\n";
      } else {
         NameHistoryEntry nameHistoryEntry = (NameHistoryEntry)names.get(0);
         String string = "\n  " + EnumChatFormatting.GOLD.toString() + EnumChatFormatting.BOLD + nameHistoryEntry.getName() + EnumChatFormatting.GOLD + " (Original name)\n";
         StringBuilder stringBuilder = new StringBuilder(string);
         int n = 1;

         while (n < names.size() - 1) {
            nameHistoryEntry = (NameHistoryEntry)names.get(n++);
            stringBuilder.append("  ")
               .append(EnumChatFormatting.GOLD)
               .append(" - ")
               .append(nameHistoryEntry.getName())
               .append(" (")
               .append(this.computeText(nameHistoryEntry.getChangedToAt()))
               .append(")\n");
         }

         nameHistoryEntry = (NameHistoryEntry)names.get(n);
         stringBuilder.append("  ")
            .append(EnumChatFormatting.GOLD)
            .append(" - ")
            .append(nameHistoryEntry.getName())
            .append(" (")
            .append(this.computeText(nameHistoryEntry.getChangedToAt()))
            .append(")");
         return stringBuilder.toString();
      }
   }

   public MojangCommand(@NonNull Novoline novoline, String text3, String string) {
      super(novoline, text3, string);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) {
      if (stringArray.length < 1) {
         this.notifyError("Use .name (name)");
      } else {
         String string = stringArray[0];
         this.handleText4(string, 0);
      }
   }

   public MojangPlayer computeMojangPlayer(@NonNull String string) throws ExecutionException {
      Checks.notBlank(string, "name");
      return this.cache
         .get(
            string.toLowerCase(),
            () -> {
               HttpURLConnection httpURLConnection = HttpExecutor.createHttpURLConnection("https://api.mojang.com/users/profiles/minecraft/" + string);
               boolean flag = false;
               JsonElement jsonElement = HttpExecutor.createJsonElement(httpURLConnection, httpURLConnection2 -> {
                  try {
                     this.printChat(EnumChatFormatting.RED + "Could not find name " + string + "! (" + httpURLConnection2.getResponseCode() + ")");
                  } catch (IOException ioException) {
                     this.printChat(EnumChatFormatting.RED + "Could not find name " + string + "!");
                     this.getLogger().warn("An I/O error occurred while trying to get response code!", ioException);
                  }
               }, JsonElement.class);
               if (jsonElement == null) {
                  return null;
               } else {
                  jsonElement = jsonElement.getAsJsonObject().get("id");
                  if (jsonElement != null && jsonElement.isJsonPrimitive()) {
                     String asString = jsonElement.getAsString();
                     httpURLConnection = HttpExecutor.createHttpURLConnection("https://api.mojang.com/user/profiles/" + asString + "/names");
                     JsonArray jsonArray = HttpExecutor.createJsonElement(
                        httpURLConnection, var1xx -> this.printChat(EnumChatFormatting.RED + "Mojang API schema has been changed. Let the developers know!"), JsonArray.class
                     );
                     return new MojangPlayer(HttpExecutor.createGson().fromJson(jsonArray, new NameHistoryListToken(this).getType()), null);
                  } else {
                     throw new RuntimeException("Mojang API schema has been changed!");
                  }
               }
            }
         );
   }

   private @NonNull String computeText(long l) {
      return this.simpleDateFormat.format(new Date(l));
   }

   public void handleText4(String string, int n) {
      ForkJoinPool.commonPool().execute(() -> {
         try {
            MojangPlayer mojangPlayer = this.computeMojangPlayer(string);
            if (mojangPlayer == null) {
               return;
            }

            try {
               this.printChat(this.computeText(mojangPlayer));
            } catch (Throwable throwable) {
               if (n < 1) {
                  this.handleText4(string, n + 1);
               } else {
                  this.printChat(EnumChatFormatting.RED + "Could not find name " + string + "!");
               }
            }
         } catch (Throwable throwable2) {
            this.getLogger().warn("An error occurred while trying to reach Mojang API!", throwable2);
         }
      });
   }
}
