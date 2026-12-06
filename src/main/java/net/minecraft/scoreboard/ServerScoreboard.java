/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S3BPacketScoreboardObjective;
import net.minecraft.network.play.server.S3CPacketUpdateScore;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardSaveData;
import net.minecraft.server.MinecraftServer;

public class ServerScoreboard
extends Scoreboard {
    private ScoreboardSaveData scoreboardSaveData;
    private final Set<ScoreObjective> trackedObjectives = Sets.newHashSet();
    private final MinecraftServer scoreboardMCServer;

    @Override
    public void onEntityScoreRemoved(String string) {
        super.onEntityScoreRemoved(string);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(string));
        this.markSaveDataDirty();
    }

    @Override
    public void onScoreUpdated(Score score) {
        super.onScoreUpdated(score);
        if (this.trackedObjectives.contains(score.getObjective())) {
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(score));
        }
        this.markSaveDataDirty();
    }

    public List<Packet> getCreatePackets(ScoreObjective scoreObjective) {
        ArrayList<Packet> arrayList = Lists.newArrayList();
        arrayList.add(new S3BPacketScoreboardObjective(scoreObjective, 0));
        for (int i = 0; i < 19; ++i) {
            if (this.getObjectiveInDisplaySlot(i) != scoreObjective) continue;
            arrayList.add(new S3DPacketDisplayScoreboard(i, scoreObjective));
        }
        for (Score score : this.getSortedScores(scoreObjective)) {
            arrayList.add(new S3CPacketUpdateScore(score));
        }
        return arrayList;
    }

    @Override
    public void setObjectiveInDisplaySlot(int n, ScoreObjective scoreObjective) {
        ScoreObjective scoreObjective2 = this.getObjectiveInDisplaySlot(n);
        super.setObjectiveInDisplaySlot(n, scoreObjective);
        if (scoreObjective2 != scoreObjective && scoreObjective2 != null) {
            if (this.getObjectiveDisplaySlotCount(scoreObjective2) > 0) {
                this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3DPacketDisplayScoreboard(n, scoreObjective));
            } else {
                this.sendDisplaySlotRemovalPackets(scoreObjective2);
            }
        }
        if (scoreObjective != null) {
            if (this.trackedObjectives.contains(scoreObjective)) {
                this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3DPacketDisplayScoreboard(n, scoreObjective));
            } else {
                this.startTrackingObjective(scoreObjective);
            }
        }
        this.markSaveDataDirty();
    }

    public int getObjectiveDisplaySlotCount(ScoreObjective scoreObjective) {
        int n = 0;
        for (int i = 0; i < 19; ++i) {
            if (this.getObjectiveInDisplaySlot(i) != scoreObjective) continue;
            ++n;
        }
        return n;
    }

    @Override
    public void removePlayerFromTeam(String string, ScorePlayerTeam scorePlayerTeam) {
        super.removePlayerFromTeam(string, scorePlayerTeam);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, Arrays.asList(string), 4));
        this.markSaveDataDirty();
    }

    @Override
    public void onObjectiveDisplayNameChanged(ScoreObjective scoreObjective) {
        super.onObjectiveDisplayNameChanged(scoreObjective);
        if (this.trackedObjectives.contains(scoreObjective)) {
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3BPacketScoreboardObjective(scoreObjective, 2));
        }
        this.markSaveDataDirty();
    }

    @Override
    public void onScoreObjectiveRemoved(ScoreObjective scoreObjective) {
        super.onScoreObjectiveRemoved(scoreObjective);
        if (this.trackedObjectives.contains(scoreObjective)) {
            this.sendDisplaySlotRemovalPackets(scoreObjective);
        }
        this.markSaveDataDirty();
    }

    public void markSaveDataDirty() {
        if (this.scoreboardSaveData != null) {
            this.scoreboardSaveData.markDirty();
        }
    }

    @Override
    public boolean addPlayerToTeam(String string, String string2) {
        if (super.addPlayerToTeam(string, string2)) {
            ScorePlayerTeam scorePlayerTeam = this.getTeam(string2);
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, Arrays.asList(string), 3));
            this.markSaveDataDirty();
            return true;
        }
        return false;
    }

    @Override
    public void broadcastTeamCreated(ScorePlayerTeam scorePlayerTeam) {
        super.broadcastTeamCreated(scorePlayerTeam);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, 0));
        this.markSaveDataDirty();
    }

    public void startTrackingObjective(ScoreObjective scoreObjective) {
        List<Packet> list = this.getCreatePackets(scoreObjective);
        for (EntityPlayerMP entityPlayerMP : this.scoreboardMCServer.getConfigurationManager().getPlayerList()) {
            for (Packet packet : list) {
                entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }
        }
        this.trackedObjectives.add(scoreObjective);
    }

    @Override
    public void onEntityScoreRemoved(String string, ScoreObjective scoreObjective) {
        super.onEntityScoreRemoved(string, scoreObjective);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(string, scoreObjective));
        this.markSaveDataDirty();
    }

    @Override
    public void broadcastTeamRemoved(ScorePlayerTeam scorePlayerTeam) {
        super.broadcastTeamRemoved(scorePlayerTeam);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, 1));
        this.markSaveDataDirty();
    }

    public ServerScoreboard(MinecraftServer scoreboardMCServer) {
        this.scoreboardMCServer = scoreboardMCServer;
    }

    public List<Packet> getDestroyPackets(ScoreObjective scoreObjective) {
        ArrayList<Packet> arrayList = Lists.newArrayList();
        arrayList.add(new S3BPacketScoreboardObjective(scoreObjective, 1));
        for (int i = 0; i < 19; ++i) {
            if (this.getObjectiveInDisplaySlot(i) != scoreObjective) continue;
            arrayList.add(new S3DPacketDisplayScoreboard(i, scoreObjective));
        }
        return arrayList;
    }

    public void setScoreboardSaveData(ScoreboardSaveData scoreboardSaveData) {
        this.scoreboardSaveData = scoreboardSaveData;
    }

    @Override
    public void onScoreObjectiveAdded(ScoreObjective scoreObjective) {
        super.onScoreObjectiveAdded(scoreObjective);
        this.markSaveDataDirty();
    }

    public void sendDisplaySlotRemovalPackets(ScoreObjective scoreObjective) {
        List<Packet> list = this.getDestroyPackets(scoreObjective);
        for (EntityPlayerMP entityPlayerMP : this.scoreboardMCServer.getConfigurationManager().getPlayerList()) {
            for (Packet packet : list) {
                entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }
        }
        this.trackedObjectives.remove(scoreObjective);
    }

    @Override
    public void sendTeamUpdate(ScorePlayerTeam scorePlayerTeam) {
        super.sendTeamUpdate(scorePlayerTeam);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, 2));
        this.markSaveDataDirty();
    }
}

