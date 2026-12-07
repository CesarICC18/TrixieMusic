package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.dto.request.ForgotPasswordRequest;
import com.trixie.trixie_music_api.dto.request.ResetPasswordRequest;
import com.trixie.trixie_music_api.dto.request.UserFilterRequest;
import com.trixie.trixie_music_api.dto.request.UserLoginRequest;
import com.trixie.trixie_music_api.dto.request.UserRegisterRequest;
import com.trixie.trixie_music_api.dto.request.UserUpdateRequest;
import com.trixie.trixie_music_api.dto.response.LoginResponse;
import com.trixie.trixie_music_api.model.PasswordResetToken;
import com.trixie.trixie_music_api.model.PlayList;
import com.trixie.trixie_music_api.model.Role;
import com.trixie.trixie_music_api.model.User;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.repository.PasswordResetTokenRepository;
import com.trixie.trixie_music_api.repository.PlayListRepository;
import com.trixie.trixie_music_api.repository.RoleRepository;
import com.trixie.trixie_music_api.repository.UserRepository;
import com.trixie.trixie_music_api.security.JwtService;
import com.trixie.trixie_music_api.service.EmailService;
import com.trixie.trixie_music_api.service.UserService;
import com.trixie.trixie_music_api.util.FileStorageUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.trixie.trixie_music_api.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.HashSet;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import com.trixie.trixie_music_api.util.SecurityUtil;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PlayListRepository playListRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final FileStorageUtil fileStorageUtil;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional
    public LoginResponse register(UserRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new EntityNotFoundException("Rol ROLE_USER no encontrado en la base de datos"));

        String pfpRoute = fileStorageUtil.saveImage(request.getProfilePicture(), FileStorageUtil.ImageFolder.USERS);

        User newUser = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .pfpRoute(pfpRoute)
                .roles(Set.of(userRole))
                .build();

        User savedUser = userRepository.save(newUser);

        PlayList favoritesPlaylist = PlayList.builder()
                .name("Me Gusta")
                .isFavorites(true)
                .user(savedUser)
                .build();
        playListRepository.save(favoritesPlaylist);

        String token = jwtService.generateToken(savedUser.getEmail());
        return LoginResponse.builder()
                .token(token)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(UserLoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalArgumentException("Esta cuenta se encuentra desactivada");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(user.getEmail());
        return LoginResponse.builder()
                .token(token)
                .build();
    }

    @Override
    @Transactional
    public LoginResponse updateProfile(UserUpdateRequest request) {
        User user = securityUtil.getAuthenticatedUser();

        if (userRepository.existsByUsernameAndIdNot(request.getUsername(), user.getId())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso por otra cuenta");
        }
        if (userRepository.existsByEmailAndIdNot(request.getEmail(), user.getId())) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado por otra cuenta");
        }

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        if (request.getProfilePicture() != null && !request.getProfilePicture().isEmpty()) {
            fileStorageUtil.deleteImage(user.getPfpRoute());
            String newPfpRoute = fileStorageUtil.saveImage(request.getProfilePicture(), FileStorageUtil.ImageFolder.USERS);
            user.setPfpRoute(newPfpRoute);
        }

        User updatedUser = userRepository.save(user);
        String newToken = jwtService.generateToken(updatedUser.getEmail());

        return LoginResponse.builder()
                .token(newToken)
                .build();
    }

    @Override
    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            if (!Boolean.TRUE.equals(user.getActive())) {
                return;
            }

            String rawToken = UUID.randomUUID().toString();
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .user(user)
                    .token(rawToken)
                    .expiryDate(LocalDateTime.now().plusMinutes(15))
                    .used(false)
                    .build();

            passwordResetTokenRepository.save(resetToken);

            emailService.sendPasswordResetEmail(user.getEmail(), rawToken);
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new IllegalArgumentException("El enlace de recuperación no es válido"));

        if (Boolean.TRUE.equals(resetToken.getUsed())) {
            throw new IllegalArgumentException("Este enlace de recuperación ya fue utilizado");
        }
        if (LocalDateTime.now().isAfter(resetToken.getExpiryDate())) {
            throw new IllegalArgumentException("El enlace de recuperación ha expirado, solicita uno nuevo");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getMyProfile() {
        User user = securityUtil.getAuthenticatedUser();
        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public void deleteProfilePicture() {
        User user = securityUtil.getAuthenticatedUser();
        if (user.getPfpRoute() != null) {
            fileStorageUtil.deleteImage(user.getPfpRoute());
            user.setPfpRoute(null);
            userRepository.save(user);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(UserFilterRequest filter) {
        UserFilterRequest f = (filter != null) ? filter : new UserFilterRequest();

        Pageable pageable = PageRequest.of(Math.max(f.getPage(), 0), 5);

        String cleanSearch = (f.getSearch() != null && !f.getSearch().isBlank()) ? f.getSearch().trim() : null;
        String cleanRole = (f.getRoleName() != null && !f.getRoleName().isBlank()) ? f.getRoleName().trim() : null;
        String cleanPermission = (f.getPermissionName() != null && !f.getPermissionName().isBlank()) ? f.getPermissionName().trim() : null;

        return userRepository.findUsersWithFilters(cleanSearch, f.getActive(), cleanRole, cleanPermission, pageable)
                .map(this::mapToUserResponse);
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.USER, detail = "Cambio de estado (activo/inactivo) de usuario")
    public void toggleUserStatus(UUID targetUserId) {
        User currentAdmin = securityUtil.getAuthenticatedUser();
        if (currentAdmin.getId().equals(targetUserId)) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta de administrador");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        targetUser.setActive(!Boolean.TRUE.equals(targetUser.getActive()));
        userRepository.save(targetUser);
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.USER, detail = "Actualización de roles de usuario")
    public void updateUserRoles(UUID targetUserId, Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            throw new IllegalArgumentException("El usuario debe tener al menos un rol asignado");
        }

        User currentAdmin = securityUtil.getAuthenticatedUser();
        if (currentAdmin.getId().equals(targetUserId) && !roleNames.contains("ROLE_ADMIN")) {
            throw new IllegalArgumentException("No puedes quitarte el rol de administrador a ti mismo");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        Set<Role> newRoles = new HashSet<>();
        for (String roleName : roleNames) {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new EntityNotFoundException("Rol no encontrado: " + roleName));
            newRoles.add(role);
        }

        targetUser.setRoles(newRoles);
        userRepository.save(targetUser);
    }

    private UserResponse mapToUserResponse(User user) {
        Set<String> roleNames = user.getRoles().stream()
            .map(role -> role.getName())
            .collect(Collectors.toSet());

        return UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .pfpRoute(user.getPfpRoute())
            .active(user.getActive())
            .roles(roleNames)
            .build();
    }
}