package com.escl.controller;

import com.escl.model.*;
import com.escl.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/tournament-stages")
public class TournamentStageController {
    private final TournamentStageSettingsRepository settings;
    private final TournamentGroupRepository groups;
    private final GroupTeamStandingRepository standings;
    private final KnockoutMatchRepository knockout;
    public TournamentStageController(TournamentStageSettingsRepository settings, TournamentGroupRepository groups,
            GroupTeamStandingRepository standings, KnockoutMatchRepository knockout) {
        this.settings=settings; this.groups=groups; this.standings=standings; this.knockout=knockout;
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
        return settings.save(value);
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
        request.setGroupId(groupId); return standings.save(request);
    }
    @PutMapping("/teams/{id}")
    public GroupTeamStanding updateGroupTeam(@PathVariable Long id,@RequestBody GroupTeamStanding request) {
        GroupTeamStanding value=standings.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Group team not found"));
        if (request.getTeamName()!=null && !request.getTeamName().isBlank()) value.setTeamName(request.getTeamName());
        value.setPosition(request.getPosition()); value.setMatchesPlayed(request.getMatchesPlayed()); value.setWon(request.getWon());
        value.setLost(request.getLost()); value.setTie(request.getTie()); value.setNoResult(request.getNoResult());
        value.setNetRunRate(request.getNetRunRate()); value.setPoints(request.getPoints()); value.setManualOverride(request.isManualOverride());
        return standings.save(value);
    }
    @DeleteMapping("/teams/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroupTeam(@PathVariable Long id) { standings.delete(standings.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Group team not found"))); }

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
        value.setRoundName(request.getRoundName()); value.setMatchNumber(request.getMatchNumber());
        value.setTeam1Name(request.getTeam1Name()); value.setTeam2Name(request.getTeam2Name());
        value.setTeam1Score(request.getTeam1Score()); value.setTeam2Score(request.getTeam2Score());
        value.setWinner(request.getWinner()); value.setMatchDate(request.getMatchDate()); value.setVenue(request.getVenue()); value.setNextMatchId(request.getNextMatchId());
        return knockout.save(value);
    }
    @DeleteMapping("/knockout/matches/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteKnockoutMatch(@PathVariable Long id) { knockout.delete(knockout.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Knockout match not found"))); }
}