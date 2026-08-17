package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.entity.Achievement;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.entity.UserAchievement;
import br.com.bootcamp.xp_api.repository.AchievementRepository;
import br.com.bootcamp.xp_api.repository.UserAchievementRepository;
import br.com.bootcamp.xp_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GamificationService {

    private final UserRepository userRepository;
    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;

    @Transactional
    public void addXp(User user, int amount) {
        int currentXp = user.getXp() != null ? user.getXp() : 0;
        int newXp = currentXp + amount;
        user.setXp(newXp);

        // Lógica de Level: 1000 XP por nível
        int newLevel = (newXp / 1000) + 1;
        if (user.getLevel() == null || newLevel > user.getLevel()) {
            user.setLevel(newLevel);
            if (newLevel >= 2) {
                grantAchievement(user, "Primeiro Nível Alcançado", "Alcançou o nível 2");
            }
        }

        userRepository.save(user);
    }

    @Transactional
    public void grantAchievement(User user, String name, String criterion) {
        Achievement achievement = achievementRepository.findByName(name)
                .orElseGet(() -> achievementRepository.save(
                        Achievement.builder().name(name).criterion(criterion).build()
                ));

        if (!userAchievementRepository.existsByUserAndAchievement(user, achievement)) {
            UserAchievement userAchievement = UserAchievement.builder()
                    .user(user)
                    .achievement(achievement)
                    .build();
            userAchievementRepository.save(userAchievement);
        }
    }
}
