package net.minecraft.client.gui;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.world.WorldSettings;
import cc.novoline.misc.Helper84;

public class PlayerComparator implements Comparator<NetworkPlayerInfo> {
   public PlayerComparator(Helper84 helper84) {
      this();
   }

   public int compare(NetworkPlayerInfo networkPlayerInfo, NetworkPlayerInfo networkPlayerInfo2) {
      ScorePlayerTeam playerTeam = networkPlayerInfo.getPlayerTeam();
      ScorePlayerTeam scorePlayerTeam = networkPlayerInfo2.getPlayerTeam();
      return ComparisonChain.start()
         .compareTrueFirst(networkPlayerInfo.getGameType() != WorldSettings.GameType.SPECTATOR, networkPlayerInfo2.getGameType() != WorldSettings.GameType.SPECTATOR)
         .compare(playerTeam != null ? playerTeam.getRegisteredName() : "", scorePlayerTeam != null ? scorePlayerTeam.getRegisteredName() : "")
         .compare(networkPlayerInfo.getGameProfile().getName(), networkPlayerInfo2.getGameProfile().getName())
         .result();
   }

   private PlayerComparator() {
   }
}
