/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;

public class Scoreboard {
    private static String[] displaySlots = null;
    private final Map<String, ScorePlayerTeam> teamMemberships;
    private final Map<IScoreObjectiveCriteria, List<ScoreObjective>> scoreObjectiveCriterias;
    private final Map<String, ScorePlayerTeam> teams;
    private final Map<String, ScoreObjective> scoreObjectives = Maps.newHashMap();
    private final ScoreObjective[] objectiveDisplaySlots;
    private final Map<String, Map<ScoreObjective, Score>> entitiesScoreObjectives;

    public void onEntityScoreRemoved(String string, ScoreObjective scoreObjective) {
    }

    public void sendTeamUpdate(ScorePlayerTeam scorePlayerTeam) {
    }

    public void setObjectiveInDisplaySlot(int n, ScoreObjective scoreObjective) {
        this.objectiveDisplaySlots[n] = scoreObjective;
    }

    public Collection<ScorePlayerTeam> getTeams() {
        return this.teams.values();
    }

    public Score getValueFromObjective(String string2, ScoreObjective scoreObjective) {
        if (string2.length() > 40) {
            throw new IllegalArgumentException("The player name '" + string2 + "' is too long!");
        }
        Map map = this.entitiesScoreObjectives.computeIfAbsent(string2, string -> Maps.newHashMap());
        Score score = (Score)map.get(scoreObjective);
        if (score == null) {
            score = new Score(this, scoreObjective, string2);
            map.put(scoreObjective, score);
        }
        return score;
    }

    public void onObjectiveDisplayNameChanged(ScoreObjective scoreObjective) {
    }

    public ScoreObjective getObjectiveInDisplaySlot(int n) {
        return this.objectiveDisplaySlots[n];
    }

    public ScorePlayerTeam createTeam(String string) {
        if (string.length() > 16) {
            throw new IllegalArgumentException("The team name '" + string + "' is too long!");
        }
        ScorePlayerTeam scorePlayerTeam = this.getTeam(string);
        if (scorePlayerTeam != null) {
            throw new IllegalArgumentException("A team with the name '" + string + "' already exists!");
        }
        scorePlayerTeam = new ScorePlayerTeam(this, string);
        this.teams.put(string, scorePlayerTeam);
        this.broadcastTeamCreated(scorePlayerTeam);
        return scorePlayerTeam;
    }

    public Collection<ScoreObjective> getScoreObjectives() {
        return this.scoreObjectives.values();
    }

    public static String[] getDisplaySlotStrings() {
        if (displaySlots == null) {
            displaySlots = new String[19];
            for (int i = 0; i < 19; ++i) {
                Scoreboard.displaySlots[i] = Scoreboard.getObjectiveDisplaySlot(i);
            }
        }
        return displaySlots;
    }

    public ScorePlayerTeam getTeam(String string) {
        return this.teams.get(string);
    }

    public static String getObjectiveDisplaySlot(int n) {
        EnumChatFormatting enumChatFormatting;
        switch (n) {
            case 0: {
                return "list";
            }
            case 1: {
                return "sidebar";
            }
            case 2: {
                return "belowName";
            }
        }
        if (n >= 3 && n <= 18 && (enumChatFormatting = EnumChatFormatting.getByColorIndex(n - 3)) != null && enumChatFormatting != EnumChatFormatting.RESET) {
            return "sidebar.team." + enumChatFormatting.getFriendlyName();
        }
        return null;
    }

    public static int getObjectiveDisplaySlotNumber(String string) {
        String string2;
        EnumChatFormatting enumChatFormatting;
        if (string.equalsIgnoreCase("list")) {
            return 0;
        }
        if (string.equalsIgnoreCase("sidebar")) {
            return 1;
        }
        if (string.equalsIgnoreCase("belowName")) {
            return 2;
        }
        if (string.startsWith("sidebar.team.") && (enumChatFormatting = EnumChatFormatting.getValueByName(string2 = string.substring("sidebar.team.".length()))) != null && enumChatFormatting.getColorIndex() >= 0) {
            return enumChatFormatting.getColorIndex() + 3;
        }
        return -1;
    }

    public Collection<Score> getScores() {
        Collection<Map<ScoreObjective, Score>> collection = this.entitiesScoreObjectives.values();
        ArrayList<Score> arrayList = Lists.newArrayList();
        for (Map<ScoreObjective, Score> map : collection) {
            arrayList.addAll(map.values());
        }
        return arrayList;
    }

    public void onScoreObjectiveAdded(ScoreObjective scoreObjective) {
    }

    public void onScoreObjectiveRemoved(ScoreObjective scoreObjective) {
    }

    public Collection<String> getTeamNames() {
        return this.teams.keySet();
    }

    public Collection<Score> getSortedScores(ScoreObjective scoreObjective) {
        ArrayList<Score> arrayList = Lists.newArrayList();
        for (Map<ScoreObjective, Score> map : this.entitiesScoreObjectives.values()) {
            Score score = map.get(scoreObjective);
            if (score == null) continue;
            arrayList.add(score);
        }
        arrayList.sort(Score.scoreComparator);
        return arrayList;
    }

    public ScoreObjective getObjective(String string) {
        return this.scoreObjectives.get(string);
    }

    public void onScoreUpdated(Score score) {
    }

    public boolean entityHasObjective(String string, ScoreObjective scoreObjective) {
        Map<ScoreObjective, Score> map = this.entitiesScoreObjectives.get(string);
        if (map == null) {
            return false;
        }
        Score score = map.get(scoreObjective);
        return score != null;
    }

    public void removePlayerFromTeam(String string, ScorePlayerTeam scorePlayerTeam) {
        if (this.getPlayersTeam(string) != scorePlayerTeam) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + scorePlayerTeam.getRegisteredName() + "'.");
        }
        this.teamMemberships.remove(string);
        scorePlayerTeam.getMembershipCollection().remove(string);
    }

    public void removeEntity(Entity entity) {
        if (entity != null && !(entity instanceof EntityPlayer) && !entity.isEntityAlive()) {
            String string = entity.getUUID().toString();
            this.removeObjectiveFromEntity(string, null);
            this.removePlayerFromTeams(string);
        }
    }

    public ScoreObjective addScoreObjective(String string, IScoreObjectiveCriteria iScoreObjectiveCriteria2) {
        if (string.length() > 16) {
            throw new IllegalArgumentException("The objective name '" + string + "' is too long!");
        }
        ScoreObjective scoreObjective = this.getObjective(string);
        if (scoreObjective != null) {
            throw new IllegalArgumentException("An objective with the name '" + string + "' already exists!");
        }
        scoreObjective = new ScoreObjective(this, string, iScoreObjectiveCriteria2);
        List list = this.scoreObjectiveCriterias.computeIfAbsent(iScoreObjectiveCriteria2, iScoreObjectiveCriteria -> Lists.newArrayList());
        list.add(scoreObjective);
        this.scoreObjectives.put(string, scoreObjective);
        this.onScoreObjectiveAdded(scoreObjective);
        return scoreObjective;
    }

    public Collection<ScoreObjective> getObjectivesFromCriteria(IScoreObjectiveCriteria iScoreObjectiveCriteria) {
        Collection collection = this.scoreObjectiveCriterias.get(iScoreObjectiveCriteria);
        return collection == null ? Lists.newArrayList() : Lists.newArrayList(collection);
    }

    public void onEntityScoreRemoved(String string) {
    }

    public void removeObjective(ScoreObjective scoreObjective) {
        this.scoreObjectives.remove(scoreObjective.getName());
        for (int i = 0; i < 19; ++i) {
            if (this.getObjectiveInDisplaySlot(i) != scoreObjective) continue;
            this.setObjectiveInDisplaySlot(i, null);
        }
        List<ScoreObjective> list = this.scoreObjectiveCriterias.get(scoreObjective.getCriteria());
        if (list != null) {
            list.remove(scoreObjective);
        }
        for (Map<ScoreObjective, Score> map : this.entitiesScoreObjectives.values()) {
            map.remove(scoreObjective);
        }
        this.onScoreObjectiveRemoved(scoreObjective);
    }

    public void removeTeam(ScorePlayerTeam scorePlayerTeam) {
        this.teams.remove(scorePlayerTeam.getRegisteredName());
        for (String string : scorePlayerTeam.getMembershipCollection()) {
            this.teamMemberships.remove(string);
        }
        this.broadcastTeamRemoved(scorePlayerTeam);
    }

    public Map<ScoreObjective, Score> getObjectivesForEntity(String string) {
        Map<ScoreObjective, Score> map = this.entitiesScoreObjectives.get(string);
        if (map == null) {
            map = Maps.newHashMap();
        }
        return map;
    }

    public boolean addPlayerToTeam(String string, String string2) {
        if (string.length() > 40) {
            throw new IllegalArgumentException("The player name '" + string + "' is too long!");
        }
        if (!this.teams.containsKey(string2)) {
            return false;
        }
        ScorePlayerTeam scorePlayerTeam = this.getTeam(string2);
        if (this.getPlayersTeam(string) != null) {
            this.removePlayerFromTeams(string);
        }
        this.teamMemberships.put(string, scorePlayerTeam);
        scorePlayerTeam.getMembershipCollection().add(string);
        return true;
    }

    public Scoreboard() {
        this.scoreObjectiveCriterias = Maps.newHashMap();
        this.entitiesScoreObjectives = Maps.newHashMap();
        this.objectiveDisplaySlots = new ScoreObjective[19];
        this.teams = Maps.newHashMap();
        this.teamMemberships = Maps.newHashMap();
    }

    public ScorePlayerTeam getPlayersTeam(String string) {
        return this.teamMemberships.get(string);
    }

    public Collection<String> getObjectiveNames() {
        return this.entitiesScoreObjectives.keySet();
    }

    public void broadcastTeamCreated(ScorePlayerTeam scorePlayerTeam) {
    }

    public void broadcastTeamRemoved(ScorePlayerTeam scorePlayerTeam) {
    }

    public boolean removePlayerFromTeams(String string) {
        ScorePlayerTeam scorePlayerTeam = this.getPlayersTeam(string);
        if (scorePlayerTeam != null) {
            this.removePlayerFromTeam(string, scorePlayerTeam);
            return true;
        }
        return false;
    }

    public void removeObjectiveFromEntity(String string, ScoreObjective scoreObjective) {
        if (scoreObjective == null) {
            Map<ScoreObjective, Score> map = this.entitiesScoreObjectives.remove(string);
            if (map != null) {
                this.onEntityScoreRemoved(string);
            }
        } else {
            Map<ScoreObjective, Score> map = this.entitiesScoreObjectives.get(string);
            if (map != null) {
                Score score = map.remove(scoreObjective);
                if (map.size() < 1) {
                    Map<ScoreObjective, Score> map2 = this.entitiesScoreObjectives.remove(string);
                    if (map2 != null) {
                        this.onEntityScoreRemoved(string);
                    }
                } else if (score != null) {
                    this.onEntityScoreRemoved(string, scoreObjective);
                }
            }
        }
    }
}

