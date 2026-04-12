package org.example.cpro2221universityworkshopregistrationsystem.config;

import org.example.cpro2221universityworkshopregistrationsystem.model.User;
import org.example.cpro2221universityworkshopregistrationsystem.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(100)
@ConditionalOnProperty(name = "app.dev.rehash-plaintext-passwords", havingValue = "true")
public class PlaintextPasswordRehashRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PlaintextPasswordRehashRunner.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PlaintextPasswordRehashRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        int updated = 0;
        for (User user : userRepository.findAll()) {
            String hash = user.getPassword_hash();
            if (hash == null || hash.isBlank()) {
                continue;
            }
            if (looksLikeBcrypt(hash)) {
                continue;
            }
            user.setPassword_hash(passwordEncoder.encode(hash));
            userRepository.save(user);
            updated++;
            log.warn("Re-hashed password for user id={} email={}", user.getId(), user.getEmail());
        }
        if (updated > 0) {
            log.warn("Re-hashed {} user(s).", updated);
        } else {
            log.info("Password re-hash: nothing to do.");
        }
    }

    private static boolean looksLikeBcrypt(String value) {
        return value.length() >= 4
                && value.charAt(0) == '$'
                && (value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$"));
    }
}
