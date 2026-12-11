package com.escl.controller;

import com.escl.model.*;
import com.escl.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Comparator;

@RestController
@RequestMapping("/tournament-stages")
public class TournamentStageController {
    private final TournamentStageSettingsRepository settings;
    private final TournamentGroupRepository groups;
    private final GroupTeamStandingRepository standings;
    private final KnockoutMatchRepository knockout;
    private final GroupStageMatchRepository groupMatches;
    private final ScheduleRepository schedules;
    public TournamentStageController(TournamentStageSettingsRepository settings, TournamentGroupRepository groups,
            GroupTeamStandingRepository standings, KnockoutMatchRepository knockout, GroupStageMatchRepository groupMatches, ScheduleRepository schedules) {
        this.settings=settings; this.groups=groups; this.standings=standings; this.knockout=knockout; this.groupMatches=groupMatches; this.schedules=schedules;
    }

    @GetMapping("/settings")
    public TournamentStageSettings getSettings(@RequestParam String season) {
        return settings.findBySeason(season).orElseGet(() -> {
            TournamentStageSettings value = new TournamentStageSettings(); value.setSeason(season); return value;
        });
    }
    @PutMapping("/settings")
    public TournamentStageSettings saveSettings(@RequestBody TournamentStageSettings request) {
        if (request.getSeason()==null || request.getSeason().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Season is required");
        if (request.getWinPoints()<0 || request.getTiePoints()<0 || request.getNoResultPoints()<0 || request.getLossPoints()<0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Points cannot be negative");
        TournamentStageSettings value=settings.findBySeason(request.getSeason()).orElseGet(TournamentStageSettings::new);
        value.setSeason(request.getSeason()); value.setWinPoints(request.getWinPoints()); value.setTiePoints(request.getTiePoints());
        value.setNoResultPoints(request.getNoResultPoints()); value.setLossPoints(request.getLossPoints());
        TournamentStageSettings saved = settings.save(value);
        for (TournamentGroup group : groups.findBySeasonOrderByGroupNameAsc(saved.getSeason())) recalculateGroup(group.getId());
        return saved;
    }

    @GetMapping("/groups")
    public List<TournamentGroup> getGroups(@RequestParam String season) { return groups.findBySeasonOrderByGroupNameAsc(season); }
    @PostMapping("/groups")
    @ResponseStatus(HttpStatus.CREATED)
    public TournamentGroup createGroup(@RequestBody TournamentGroup request) {
        if (request.getSeason()==null || request.getSeason().isBlank() || request.getGroupName()==null || request.getGroupName().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Season and group name are required");
        return groups.save(request);
    }
    @PutMapping("/groups/{id}")
    public TournamentGroup updateGroup(@PathVariable Long id,@RequestBody TournamentGroup request) {
        TournamentGroup value=groups.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Group not found"));
        if (request.getGroupName()!=null && !request.getGroupName().isBlank()) value.setGroupName(request.getGroupName());
        if (request.getSeason()!=null && !request.getSeason().isBlank()) value.setSeason(request.getSeason());
        return groups.save(value);
    }
    @DeleteMapping("/groups/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroup(@PathVariable Long id) {
        if (!groups.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Group not found");
        groupMatches.deleteAll(groupMatches.findByGroupId(id));
        standings.deleteAll(standings.findByGroupIdOrderByPositionAscPointsDesc(id)); groups.deleteById(id);
    }

    @GetMapping("/groups/{groupId}/teams")
    public List<GroupTeamStanding> getGroupTeams(@PathVariable Long groupId) {
        return standings.findByGroupIdOrderByPositionAscPointsDesc(groupId);
    }
    @PostMapping("/groups/{groupId}/teams")
    @ResponseStatus(HttpStatus.CREATED)
    public GroupTeamStanding addGroupTeam(@PathVariable Long groupId,@RequestBody GroupTeamStanding request) {
        if (!groups.existsById(groupId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Group not found");
        if (request.getTeamName()==null || request.getTeamName().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Team name is required");
        if (standings.existsByGroupIdAndTeamNameIgnoreCase(groupId,request.getTeamName())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Team already exists in this group");
        request.setGroupId(groupId);
        GroupTeamStanding saved=standings.save(request);
        recalculateGroup(groupId);
        return standings.findById(saved.getId()).orElse(saved);
    }
    @PutMapping("/teams/{id}")
    public GroupTeamStanding updateGroupTeam(@PathVariable Long id,@RequestBody GroupTeamStanding request) {
        GroupTeamStanding value=standings.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Group team not found"));
        String previousName=value.getTeamName();
        if (request.getTeamName()!=null && !request.getTeamName().isBlank()) {
            value.setTeamName(request.getTeamName());
            List<GroupStageMatch> teamMatches = groupMatches.findByGroupId(value.getGroupId());
            for (GroupStageMatch match : teamMatches) {
                if (match.getTeam1Name().equalsIgnoreCase(previousName)) match.setTeam1Name(request.getTeamName());
                if (match.getTeam2Name().equalsIgnoreCase(previousName)) match.setTeam2Name(request.getTeamName());
            }
            groupMatches.saveAll(teamMatches);
        }
        value.setPosition(request.getPosition()); value.setMatchesPlayed(request.getMatchesPlayed()); value.setWon(request.getWon());
        value.setLost(request.getLost()); value.setTie(request.getTie()); value.setNoResult(request.getNoResult());
        value.setNetRunRate(request.getNetRunRate()); value.setPoints(request.getPoints()); value.setManualOverride(request.isManualOverride());
        standings.save(value);
        recalculateGroup(value.getGroupId());
        return standings.findById(id).orElse(value);
    }
    @DeleteMapping("/teams/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroupTeam(@PathVariable Long id) {
        GroupTeamStanding value=standings.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Group team not found"));
        Long groupId=value.getGroupId();
        List<GroupStageMatch> affected=groupMatches.findByGroupId(groupId).stream()
                .filter(match -> match.getTeam1Name().equalsIgnoreCase(value.getTeamName()) || match.getTeam2Name().equalsIgnoreCase(value.getTeamName())).toList();
        groupMatches.deleteAll(affected);
        standings.delete(value);
        recalculateGroup(groupId);
    }

    @GetMapping("/groups/{groupId}/matches")
    public List<GroupStageMatch> getGroupMatches(@PathVariable Long groupId) {
        return groupMatches.findByGroupId(groupId);
    }

    @PostMapping("/groups/{groupId}/matches")
    @ResponseStatus(HttpStatus.CREATED)
    public GroupStageMatch createGroupMatch(@PathVariable Long groupId, @RequestBody GroupStageMatch request) {
        validateGroupMatch(groupId, request);
        request.setGroupId(groupId);
        GroupStageMatch saved = groupMatches.save(request);
        recalculateGroup(groupId);
        return saved;
    }

    @PutMapping("/matches/{id}")
    public GroupStageMatch updateGroupMatch(@PathVariable Long id, @RequestBody GroupStageMatch request) {
        GroupStageMatch value = groupMatches.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group match not found"));
        validateGroupMatch(value.getGroupId(), request);
        value.setMatchTitle(request.getMatchTitle()); value.setTeam1Name(request.getTeam1Name());
        value.setTeam2Name(request.getTeam2Name()); value.setTeam1Runs(request.getTeam1Runs());
        value.setTeam2Runs(request.getTeam2Runs()); value.setTeam1Balls(request.getTeam1Balls());
        value.setTeam2Balls(request.getTeam2Balls()); value.setNoResult(request.isNoResult());
        value.setScheduleId(request.getScheduleId());
        GroupStageMatch saved = groupMatches.save(value);
        recalculateGroup(value.getGroupId());
        return saved;
    }

    @DeleteMapping("/matches/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroupMatch(@PathVariable Long id) {
        GroupStageMatch value = groupMatches.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group match not found"));
        Long groupId = value.getGroupId();
        groupMatches.delete(value);
        recalculateGroup(groupId);
    }

    private void validateGroupMatch(Long groupId, GroupStageMatch match) {
        if (!groups.existsById(groupId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        if (match.getScheduleId()!=null && !schedules.existsById(match.getScheduleId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected schedule was not found");
        if (match.getTeam1Name() == null || match.getTeam1Name().isBlank()
                || match.getTeam2Name() == null || match.getTeam2Name().isBlank()
                || match.getTeam1Name().equalsIgnoreCase(match.getTeam2Name()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Two different team names are required");
        boolean team1Exists = standings.existsByGroupIdAndTeamNameIgnoreCase(groupId, match.getTeam1Name());
        boolean team2Exists = standings.existsByGroupIdAndTeamNameIgnoreCase(groupId, match.getTeam2Name());
        if (!team1Exists || !team2Exists) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Both teams must be added to this group first");
        if (match.getTeam1Runs() < 0 || match.getTeam2Runs() < 0 || match.getTeam1Balls() < 0 || match.getTeam2Balls() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Scores and balls cannot be negative");
        if (!match.isNoResult() && (match.getTeam1Balls() == 0 || match.getTeam2Balls() == 0))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completed matches require balls faced for both innings");
    }

    private void recalculateGroup(Long groupId) {
        List<GroupTeamStanding> rows = standings.findByGroupIdOrderByPositionAscPointsDesc(groupId);
        TournamentGroup group = groups.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        TournamentStageSettings rules = settings.findBySeason(group.getSeason()).orElseGet(() -> {
            TournamentStageSettings defaults = new TournamentStageSettings(); defaults.setSeason(group.getSeason()); return defaults;
        });
        for (GroupTeamStanding row : rows) {
            row.setPosition(0); row.setMatchesPlayed(0); row.setWon(0); row.setLost(0);
            row.setTie(0); row.setNoResult(0); row.setNetRunRate(0);
            row.setTotalRunsScored(0); row.setTotalRunsConceded(0);
            row.setTotalBallsFaced(0); row.setTotalBallsBowled(0);
            if (!row.isManualOverride()) row.setPoints(0);
        }
        for (GroupStageMatch match : groupMatches.findByGroupId(groupId)) {
            GroupTeamStanding first = findTeam(rows, match.getTeam1Name());
            GroupTeamStanding second = findTeam(rows, match.getTeam2Name());
            if (first == null || second == null) continue;
            first.setMatchesPlayed(first.getMatchesPlayed()+1); second.setMatchesPlayed(second.getMatchesPlayed()+1);
            if (match.isNoResult()) {
                first.setNoResult(first.getNoResult()+1); second.setNoResult(second.getNoResult()+1);
                if (!first.isManualOverride()) first.setPoints(first.getPoints()+rules.getNoResultPoints());
                if (!second.isManualOverride()) second.setPoints(second.getPoints()+rules.getNoResultPoints());
                continue;
            }
            first.setTotalRunsScored(first.getTotalRunsScored()+match.getTeam1Runs());
            first.setTotalRunsConceded(first.getTotalRunsConceded()+match.getTeam2Runs());
            first.setTotalBallsFaced(first.getTotalBallsFaced()+match.getTeam1Balls());
            first.setTotalBallsBowled(first.getTotalBallsBowled()+match.getTeam2Balls());
            second.setTotalRunsScored(second.getTotalRunsScored()+match.getTeam2Runs());
            second.setTotalRunsConceded(second.getTotalRunsConceded()+match.getTeam1Runs());
            second.setTotalBallsFaced(second.getTotalBallsFaced()+match.getTeam2Balls());
            second.setTotalBallsBowled(second.getTotalBallsBowled()+match.getTeam1Balls());
            if (match.getTeam1Runs()==match.getTeam2Runs()) {
                first.setTie(first.getTie()+1); second.setTie(second.getTie()+1);
                if (!first.isManualOverride()) first.setPoints(first.getPoints()+rules.getTiePoints());
                if (!second.isManualOverride()) second.setPoints(second.getPoints()+rules.getTiePoints());
            } else if (match.getTeam1Runs()>match.getTeam2Runs()) {
                first.setWon(first.getWon()+1); second.setLost(second.getLost()+1);
                if (!first.isManualOverride()) first.setPoints(first.getPoints()+rules.getWinPoints());
                if (!second.isManualOverride()) second.setPoints(second.getPoints()+rules.getLossPoints());
            } else {
                second.setWon(second.getWon()+1); first.setLost(first.getLost()+1);
                if (!second.isManualOverride()) second.setPoints(second.getPoints()+rules.getWinPoints());
                if (!first.isManualOverride()) first.setPoints(first.getPoints()+rules.getLossPoints());
            }
        }
        for (GroupTeamStanding row : rows) {
            if (row.getTotalBallsFaced()>0 && row.getTotalBallsBowled()>0) {
                double scoredRate = row.getTotalRunsScored() / (row.getTotalBallsFaced()/6.0);
                double concededRate = row.getTotalRunsConceded() / (row.getTotalBallsBowled()/6.0);
                row.setNetRunRate(Math.round((scoredRate-concededRate)*1000.0)/1000.0);
            }
        }
        rows.sort(Comparator.comparingInt(GroupTeamStanding::getPoints).reversed()
                .thenComparing(Comparator.comparingDouble(GroupTeamStanding::getNetRunRate).reversed()));
        for (int i=0;i<rows.size();i++) rows.get(i).setPosition(i+1);
        standings.saveAll(rows);
    }

    private GroupTeamStanding findTeam(List<GroupTeamStanding> rows, String name) {
        return rows.stream().filter(row -> row.getTeamName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @GetMapping("/knockout/matches")
    public List<KnockoutMatch> getKnockoutMatches(@RequestParam String season) { return knockout.findBySeasonOrderByRoundNameAscMatchNumberAsc(season); }
    @PostMapping("/knockout/matches")
    @ResponseStatus(HttpStatus.CREATED)
    public KnockoutMatch createKnockoutMatch(@RequestBody KnockoutMatch request) {
        if (request.getSeason()==null || request.getSeason().isBlank() || request.getRoundName()==null || request.getRoundName().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Season and round are required");
        return knockout.save(request);
    }
    @PutMapping("/knockout/matches/{id}")
    public KnockoutMatch updateKnockoutMatch(@PathVariable Long id,@RequestBody KnockoutMatch request) {
        KnockoutMatch value=knockout.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Knockout match not found"));
        String previousWinner=value.getWinner();
        value.setRoundName(request.getRoundName()); value.setMatchNumber(request.getMatchNumber());
        value.setTeam1Name(request.getTeam1Name()); value.setTeam2Name(request.getTeam2Name());
        value.setTeam1Score(request.getTeam1Score()); value.setTeam2Score(request.getTeam2Score());
        if (request.getWinner()!=null && !request.getWinner().isBlank()
                && !(request.getWinner().equalsIgnoreCase(request.getTeam1Name()==null?"":request.getTeam1Name())
                || request.getWinner().equalsIgnoreCase(request.getTeam2Name()==null?"":request.getTeam2Name())))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Winner must be one of the participating teams");
        value.setWinner(request.getWinner()); value.setMatchDate(request.getMatchDate()); value.setVenue(request.getVenue());
        value.setNextMatchId(request.getNextMatchId()); value.setNextMatchSlot(request.getNextMatchSlot());
        if (value.getNextMatchSlot()!=null && !value.getNextMatchSlot().equalsIgnoreCase("TEAM1") && !value.getNextMatchSlot().equalsIgnoreCase("TEAM2"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Next match slot must be TEAM1 or TEAM2");
        KnockoutMatch saved=knockout.save(value);
        if (saved.getNextMatchId()!=null) {
            KnockoutMatch next=knockout.findById(saved.getNextMatchId())
                    .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Next knockout match not found"));
            String slot=saved.getNextMatchSlot();
            if (slot!=null) {
                if ("TEAM1".equalsIgnoreCase(slot)) {
                    if (previousWinner!=null && previousWinner.equalsIgnoreCase(next.getTeam1Name()==null?"":next.getTeam1Name())) next.setTeam1Name(null);
                    if (saved.getWinner()!=null && !saved.getWinner().isBlank()) next.setTeam1Name(saved.getWinner());
                } else {
                    if (previousWinner!=null && previousWinner.equalsIgnoreCase(next.getTeam2Name()==null?"":next.getTeam2Name())) next.setTeam2Name(null);
                    if (saved.getWinner()!=null && !saved.getWinner().isBlank()) next.setTeam2Name(saved.getWinner());
                }
                knockout.save(next);
            }
        }
        return saved;
    }
    @DeleteMapping("/knockout/matches/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteKnockoutMatch(@PathVariable Long id) { knockout.delete(knockout.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Knockout match not found"))); }
}