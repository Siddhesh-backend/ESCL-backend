package com.escl.repository;
import com.escl.model.GroupStageMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface GroupStageMatchRepository extends JpaRepository<GroupStageMatch, Long> {
    List<GroupStageMatch> findByGroupId(Long groupId);
}