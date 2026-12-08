package com.escl.repository;
import com.escl.model.TournamentStageSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface TournamentStageSettingsRepository extends JpaRepository<TournamentStageSettings, Long> {
    Optional<TournamentStageSettings> findBySeason(String season);
}