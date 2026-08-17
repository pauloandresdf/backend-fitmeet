package br.com.bootcamp.xp_api.repository;

import br.com.bootcamp.xp_api.entity.Achievement;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.entity.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, UUID> {
    boolean existsByUserAndAchievement(User user, Achievement achievement);
    List<UserAchievement> findByUser(User user);
}
