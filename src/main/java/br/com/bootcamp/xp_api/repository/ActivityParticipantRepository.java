package br.com.bootcamp.xp_api.repository;

import br.com.bootcamp.xp_api.entity.Activity;
import br.com.bootcamp.xp_api.entity.ActivityParticipant;
import br.com.bootcamp.xp_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActivityParticipantRepository extends JpaRepository<ActivityParticipant, UUID> {
    Optional<ActivityParticipant> findByActivityAndUser(Activity activity, User user);
    boolean existsByActivityAndUser(Activity activity, User user);
}
