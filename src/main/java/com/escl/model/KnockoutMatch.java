package com.escl.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "knockout_matches")
public class KnockoutMatch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String season;
    @Column(nullable = false) private String roundName;
    private Integer matchNumber;
    private String team1Name;
    private String team2Name;
    private Integer team1Score;
    private Integer team2Score;
    private String winner;
    private LocalDate matchDate;
    private String venue;
    private Long nextMatchId;
    @Column(name = "next_match_slot") private String nextMatchSlot;
    public Long getId(){return id;} public String getSeason(){return season;} public void setSeason(String v){season=v;}
    public String getRoundName(){return roundName;} public void setRoundName(String v){roundName=v;}
    public Integer getMatchNumber(){return matchNumber;} public void setMatchNumber(Integer v){matchNumber=v;}
    public String getTeam1Name(){return team1Name;} public void setTeam1Name(String v){team1Name=v;}
    public String getTeam2Name(){return team2Name;} public void setTeam2Name(String v){team2Name=v;}
    public Integer getTeam1Score(){return team1Score;} public void setTeam1Score(Integer v){team1Score=v;}
    public Integer getTeam2Score(){return team2Score;} public void setTeam2Score(Integer v){team2Score=v;}
    public String getWinner(){return winner;} public void setWinner(String v){winner=v;}
    public LocalDate getMatchDate(){return matchDate;} public void setMatchDate(LocalDate v){matchDate=v;}
    public String getVenue(){return venue;} public void setVenue(String v){venue=v;}
    public Long getNextMatchId(){return nextMatchId;} public void setNextMatchId(Long v){nextMatchId=v;}
    public String getNextMatchSlot(){return nextMatchSlot;} public void setNextMatchSlot(String v){nextMatchSlot=v;}
}