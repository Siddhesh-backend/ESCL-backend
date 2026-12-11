package com.escl.model;

import jakarta.persistence.*;

@Entity
@Table(name = "group_stage_matches")
public class GroupStageMatch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long groupId;
    @Column(nullable = false) private String matchTitle;
    private Long scheduleId;
    @Column(nullable = false) private String team1Name;
    @Column(nullable = false) private String team2Name;
    @Column(nullable = false) private int team1Runs;
    @Column(nullable = false) private int team2Runs;
    @Column(nullable = false) private int team1Balls;
    @Column(nullable = false) private int team2Balls;
    @Column(nullable = false) private boolean noResult;
    public Long getId(){return id;} public Long getGroupId(){return groupId;} public void setGroupId(Long v){groupId=v;}
    public String getMatchTitle(){return matchTitle;} public void setMatchTitle(String v){matchTitle=v;}
    public Long getScheduleId(){return scheduleId;} public void setScheduleId(Long v){scheduleId=v;}
    public String getTeam1Name(){return team1Name;} public void setTeam1Name(String v){team1Name=v;}
    public String getTeam2Name(){return team2Name;} public void setTeam2Name(String v){team2Name=v;}
    public int getTeam1Runs(){return team1Runs;} public void setTeam1Runs(int v){team1Runs=v;}
    public int getTeam2Runs(){return team2Runs;} public void setTeam2Runs(int v){team2Runs=v;}
    public int getTeam1Balls(){return team1Balls;} public void setTeam1Balls(int v){team1Balls=v;}
    public int getTeam2Balls(){return team2Balls;} public void setTeam2Balls(int v){team2Balls=v;}
    public boolean isNoResult(){return noResult;} public void setNoResult(boolean v){noResult=v;}
}