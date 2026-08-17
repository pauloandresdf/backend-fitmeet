package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.dto.AchievementDTO;
import br.com.bootcamp.xp_api.dto.UserResponseDTO;
import br.com.bootcamp.xp_api.dto.UserUpdateDTO;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.ConflictException;
import br.com.bootcamp.xp_api.repository.UserAchievementRepository;
import br.com.bootcamp.xp_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    public UserResponseDTO getUserData(User user) {
        List<AchievementDTO> achievements = userAchievementRepository.findByUser(user).stream()
                .map(ua -> new AchievementDTO(
                        ua.getAchievement().getName(),
                        ua.getAchievement().getCriterion()
                ))
                .collect(Collectors.toList());

        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCpf(),
                user.getAvatar(),
                user.getXp() != null ? user.getXp() : 0,
                user.getLevel() != null ? user.getLevel() : 1,
                achievements
        );
    }

    @Transactional
    public void updateProfile(User user, UserUpdateDTO request) {
        // Validação E3: Novo e-mail não pode pertencer a outro usuário
        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new ConflictException("O e-mail informado já pertence a outro usuário.");
        }

        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));

        userRepository.save(user);
    }

    @Transactional
    public void deactivateUser(User user) {
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public void updateAvatar(User user, MultipartFile file) {
        String avatarUrl = fileStorageService.uploadFile(file);
        user.setAvatar(avatarUrl);
        userRepository.save(user);
    }
}
