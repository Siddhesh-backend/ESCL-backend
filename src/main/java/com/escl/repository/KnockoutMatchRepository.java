package com.escl.repository;
import com.escl.model.KnockoutMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface KnockoutMatchRepository extends JpaRepository<KnockoutMatch, Long> {
    List<KnockoutMatch> findBySeasonOrderByRoundNameAscMatchNumberAsc(String season);
}