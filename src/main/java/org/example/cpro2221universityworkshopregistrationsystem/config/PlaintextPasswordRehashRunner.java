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

/**
 * One-time local dev helper: if {@code password_hash} was stored as plain text (or any non-BCrypt
 * string), re-encode it with BCrypt so form login works. Enable with
 * {@code app.dev.rehash-plaintext-passwords=true}, start the app once, then set back to {@code false}.
 */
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
            log.warn("Re-hashed password for user id={} email={} (column was not BCrypt).", user.getId(), user.getEmail());
        }
        if (updated > 0) {
            log.warn("Re-hashed {} user password(s). Set app.dev.rehash-plaintext-passwords=false and restart.", updated);
        } else {
            log.info("Password re-hash scan: no users needed updating (all BCrypt or empty).");
        }
    }

    private static boolean looksLikeBcrypt(String value) {
        return value.length() >= 4
                && value.charAt(0) == '$'
                && (value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$"));
    }
}
