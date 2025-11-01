package ca.youruniversity.perkmanager.repository;

import ca.youruniversity.perkmanager.model.Membership;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipRepository extends JpaRepository<Membership, Long> {
}
