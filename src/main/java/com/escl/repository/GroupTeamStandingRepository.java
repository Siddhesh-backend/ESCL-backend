package com.escl.repository;
import com.escl.model.GroupTeamStanding;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface GroupTeamStandingRepository extends JpaRepository<GroupTeamStanding, Long> {
    List<GroupTeamStanding> findByGroupIdOrderByPositionAscPointsDesc(Long groupId);
    boolean existsByGroupIdAndTeamNameIgnoreCase(Long groupId, String teamName);
}