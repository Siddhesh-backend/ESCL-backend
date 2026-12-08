package com.escl.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tournament_stage_settings", uniqueConstraints = @UniqueConstraint(columnNames = "season"))
public class TournamentStageSettings {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String season;
    @Column(nullable = false) private int winPoints = 2;
    @Column(nullable = false) private int tiePoints = 1;
    @Column(nullable = false) private int noResultPoints = 1;
    @Column(nullable = false) private int lossPoints = 0;
    public Long getId(){return id;} public String getSeason(){return season;} public void setSeason(String v){season=v;}
    public int getWinPoints(){return winPoints;} public void setWinPoints(int v){winPoints=v;}
    public int getTiePoints(){return tiePoints;} public void setTiePoints(int v){tiePoints=v;}
    public int getNoResultPoints(){return noResultPoints;} public void setNoResultPoints(int v){noResultPoints=v;}
    public int getLossPoints(){return lossPoints;} public void setLossPoints(int v){lossPoints=v;}
}