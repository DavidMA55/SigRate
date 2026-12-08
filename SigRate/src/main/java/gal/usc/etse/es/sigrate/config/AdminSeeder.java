package gal.usc.etse.es.sigrate.config;

import gal.usc.etse.es.sigrate.model.User;
import gal.usc.etse.es.sigrate.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AdminSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String username;
    @Value("${app.admin.email}")
    private String email;
    @Value("${app.admin.password}")
    private String password;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        User admin = userRepository.findByUsername(username).orElse(null);
        if (admin == null) {
            admin = new User();
            admin.setUsername(username);
            admin.setEmail(email);
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setActive(true);
            admin.getRoles().add("USER");
            admin.getRoles().add("ADMIN");
            userRepository.save(admin);
            log.info("Usuario administrador '{}' creado", username);
        } else if (!admin.getRoles().contains("ADMIN")) {
            admin.getRoles().add("ADMIN");
            userRepository.save(admin);
            log.info("El usuario '{}' ahora es administrador", username);
        }
    }
}