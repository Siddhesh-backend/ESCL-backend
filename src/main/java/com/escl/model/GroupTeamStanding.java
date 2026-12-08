package com.escl.model;

import jakarta.persistence.*;

@Entity
@Table(name = "group_team_standings", uniqueConstraints = @UniqueConstraint(columnNames = {"group_id", "team_name"}))
public class GroupTeamStanding {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "group_id", nullable = false) private Long groupId;
    @Column(name = "team_name", nullable = false) private String teamName;
    private int position;
    private int matchesPlayed;
    private int won;
    private int lost;
    private int tie;
    private int noResult;
    private double netRunRate;
    private int points;
    @Column(nullable = false) private boolean manualOverride = false;\n    private int totalRunsScored;\n    private int totalRunsConceded;\n    private int totalBallsFaced;\n    private int totalBallsBowled;
    public Long getId(){return id;} public Long getGroupId(){return groupId;} public void setGroupId(Long v){groupId=v;}
    public String getTeamName(){return teamName;} public void setTeamName(String v){teamName=v;}
    public int getPosition(){return position;} public void setPosition(int v){position=v;}
    public int getMatchesPlayed(){return matchesPlayed;} public void setMatchesPlayed(int v){matchesPlayed=v;}
    public int getWon(){return won;} public void setWon(int v){won=v;}
    public int getLost(){return lost;} public void setLost(int v){lost=v;}
    public int getTie(){return tie;} public void setTie(int v){tie=v;}
    public int getNoResult(){return noResult;} public void setNoResult(int v){noResult=v;}
    public double getNetRunRate(){return netRunRate;} public void setNetRunRate(double v){netRunRate=v;}
    public int getPoints(){return points;} public void setPoints(int v){points=v;}
    public boolean isManualOverride(){return manualOverride;} public void setManualOverride(boolean v){manualOverride=v;}\n    public int getTotalRunsScored(){return totalRunsScored;} public void setTotalRunsScored(int v){totalRunsScored=v;}\n    public int getTotalRunsConceded(){return totalRunsConceded;} public void setTotalRunsConceded(int v){totalRunsConceded=v;}\n    public int getTotalBallsFaced(){return totalBallsFaced;} public void setTotalBallsFaced(int v){totalBallsFaced=v;}\n    public int getTotalBallsBowled(){return totalBallsBowled;} public void setTotalBallsBowled(int v){totalBallsBowled=v;}
}