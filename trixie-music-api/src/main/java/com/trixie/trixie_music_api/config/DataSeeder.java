package com.trixie.trixie_music_api.config;

import com.trixie.trixie_music_api.model.Permission;
import com.trixie.trixie_music_api.model.PlayList;
import com.trixie.trixie_music_api.model.Role;
import com.trixie.trixie_music_api.model.User;
import com.trixie.trixie_music_api.repository.PermissionRepository;
import com.trixie.trixie_music_api.repository.PlayListRepository;
import com.trixie.trixie_music_api.repository.RoleRepository;
import com.trixie.trixie_music_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PlayListRepository playListRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Ejecutando DataSeeder: verificando permisos, roles y usuario administrador inicial...");

        List<String> permissionNames = List.of(
                "SONG_MANAGE",
                "ALBUM_MANAGE",
                "ARTIST_MANAGE",
                "CATEGORY_MANAGE",
                "USER_MANAGE",
                "AUDIT_READ"
        );

        Set<Permission> allPermissions = new HashSet<>();
        for (String permName : permissionNames) {
            Permission permission = permissionRepository.findByName(permName)
                    .orElseGet(() -> permissionRepository.save(
                            Permission.builder()
                                    .name(permName)
                                    .build()
                    ));
            allPermissions.add(permission);
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("ROLE_USER")
                                .permissions(new HashSet<>())
                                .build()
                ));

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("ROLE_ADMIN")
                                .permissions(allPermissions)
                                .build()
                ));

        if (!userRepository.existsByEmail(adminEmail) && !userRepository.existsByUsername(adminUsername)) {
            User adminUser = User.builder()
                    .username(adminUsername)
                    .email(adminEmail)
                    .password(passwordEncoder.encode("adminPassword"))
                    .active(true)
                    .roles(Set.of(adminRole, userRole))
                    .build();

            User savedAdmin = userRepository.save(adminUser);

            PlayList favoritesPlaylist = PlayList.builder()
                    .name("Me Gusta")
                    .isFavorites(true)
                    .user(savedAdmin)
                    .build();
            playListRepository.save(favoritesPlaylist);

            log.info("Cuenta administrador inicial '{}' creada correctamente.", adminUsername);
        } else {
            log.info("La cuenta administrador '{}' ya existe, se omite su creación.", adminUsername);
        }
    }
}
