
// package com.discuss.discuss.config.init;

// import com.discuss.discuss.entity.User;
// import com.discuss.discuss.entity.UserPrivacySettings;
// import com.discuss.discuss.entity.UserProfile;
// import com.discuss.discuss.enums.Provider;
// import com.discuss.discuss.enums.UserRole;
// import com.discuss.discuss.enums.UserStatus;
// import com.discuss.discuss.repository.UserPrivacySettingsRepository;
// import com.discuss.discuss.repository.UserProfileRepository;
// import com.discuss.discuss.repository.UserRepository;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.core.annotation.Order;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;
// import org.springframework.context.annotation.Profile;

// @Component
// @RequiredArgsConstructor
// @Slf4j
// @Order(1)
// @Profile("!prod & !production")
// public class DefaultAccountDataInitializer implements CommandLineRunner {

//     private static final String DEFAULT_PASSWORD = "Tt171005@";

//     private final UserRepository userRepository;
//     private final UserProfileRepository userProfileRepository;
//     private final UserPrivacySettingsRepository userPrivacySettingsRepository;
//     private final PasswordEncoder passwordEncoder;

//     @Override
//     @Transactional
//     public void run(String... args) {
//         seedAccount("user", "user@seed.invalid", "Tài khoản dùng thử", UserRole.USER);
//         seedAccount("admin", "admin@seed.invalid", "Quản trị viên", UserRole.ADMIN);
//         log.info("Seeded local accounts: user and admin");
//     }

//     private void seedAccount(String username, String email, String displayName, UserRole role) {
//         User user = userRepository.findByUsername(username)
//                 .orElseGet(() -> User.builder()
//                         .username(username)
//                         .email(email)
//                         .build());

//         user.setEmail(email);
//         user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
//         user.setRole(role);
//         user.setStatus(UserStatus.ACTIVE);
//         user.setProvider(Provider.LOCAL);
//         user = userRepository.save(user);

//         if (userProfileRepository.findByUser(user).isEmpty()) {
//             userProfileRepository.save(UserProfile.builder()
//                     .user(user)
//                     .displayName(displayName)
//                     .bio("Tài khoản mẫu được tạo tự động cho môi trường phát triển DISCUSS.")
//                     .build());
//         }
//         if (userPrivacySettingsRepository.findByUser(user).isEmpty()) {
//             userPrivacySettingsRepository.save(UserPrivacySettings.builder()
//                     .user(user)
//                     .build());
//         }
//     }
// }
