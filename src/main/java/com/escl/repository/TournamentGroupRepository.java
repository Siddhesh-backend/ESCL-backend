package com.escl.repository;
import com.escl.model.TournamentGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TournamentGroupRepository extends JpaRepository<TournamentGroup, Long> {
    List<TournamentGroup> findBySeasonOrderByGroupNameAsc(String season);
}