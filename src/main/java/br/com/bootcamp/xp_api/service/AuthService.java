package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.dto.AuthResponseDTO;
import br.com.bootcamp.xp_api.dto.LoginRequestDTO;
import br.com.bootcamp.xp_api.dto.RegisterRequestDTO;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.ConflictException;
import br.com.bootcamp.xp_api.exception.InvalidCredentialsException;
import br.com.bootcamp.xp_api.exception.NotFoundException;
import br.com.bootcamp.xp_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Registra um novo usuário.
     * Lança E3 (ConflictException) se o e-mail ou CPF já estiverem cadastrados.
     * A senha é armazenada com hash BCrypt.
     */
    public void register(RegisterRequestDTO request) {
        if (userRepository.existsByEmail(request.email()) || userRepository.existsByCpf(request.cpf())) {
            throw new ConflictException("O e-mail ou CPF informado já pertence a outro usuário.");
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .cpf(request.cpf())
                .password(passwordEncoder.encode(request.password()))
                .avatar("https://ui-avatars.com/api/?name=" + request.name().replace(" ", "+"))
                .xp(0)
                .level(1)
                .build();

        userRepository.save(user);
    }

    /**
     * Autentica um usuário e retorna um token JWT.
     * Lança E4 (NotFoundException) se o e-mail não for encontrado.
     * Lança E5 (InvalidCredentialsException) se a senha estiver incorreta.
     */
    public AuthResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Senha incorreta.");
        }

        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponseDTO(token);
    }
}
