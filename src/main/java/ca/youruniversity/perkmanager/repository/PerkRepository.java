package ca.youruniversity.perkmanager.repository;

import ca.youruniversity.perkmanager.model.Perk;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerkRepository extends JpaRepository<Perk, Long> {
}
