package com.escl.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tournament_groups", uniqueConstraints = @UniqueConstraint(columnNames = {"season", "groupName"}))
public class TournamentGroup {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String season;
    @Column(nullable = false) private String groupName;
    public Long getId(){return id;} public String getSeason(){return season;} public void setSeason(String v){season=v;}
    public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
}