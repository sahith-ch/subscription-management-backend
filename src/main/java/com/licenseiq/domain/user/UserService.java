package com.licenseiq.domain.user;

import com.licenseiq.common.BusinessException;
import com.licenseiq.common.ResourceNotFoundException;
import com.licenseiq.domain.license.License;
import com.licenseiq.domain.license.LicenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository    userRepository;
    private final LicenseRepository licenseRepository;
    private final PasswordEncoder   passwordEncoder;

    public List<UserDTO.Response> findAll() {
        return userRepository.findAll().stream()
                .map(u -> {
                    UserDTO.Response r = UserDTO.Response.from(u);
                    r.setToolCount(licenseRepository.countByUserIdAndStatus(u.getId(), License.LicenseStatus.ACTIVE));
                    return r;
                })
                .collect(Collectors.toList());
    }

    public UserDTO.Response findById(UUID id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        UserDTO.Response r = UserDTO.Response.from(u);
        r.setToolCount(licenseRepository.countByUserIdAndStatus(u.getId(), License.LicenseStatus.ACTIVE));
        return r;
    }

    @Transactional
    public UserDTO.Response invite(UserDTO.InviteRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BusinessException("Email already registered: " + req.getEmail());
        }
        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode("Welcome@123"))  // temp password
                .role(req.getRole())
                .department(req.getDepartment())
                .status(User.UserStatus.ACTIVE)
                .build();
        return UserDTO.Response.from(userRepository.save(user));
    }

    @Transactional
    public UserDTO.Response update(UUID id, UserDTO.UpdateRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        if (req.getName()       != null) user.setName(req.getName());
        if (req.getDepartment() != null) user.setDepartment(req.getDepartment());
        if (req.getRole()       != null) user.setRole(req.getRole());
        if (req.getStatus()     != null) user.setStatus(req.getStatus());
        return UserDTO.Response.from(userRepository.save(user));
    }

    @Transactional
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", id);
        }
        userRepository.deleteById(id);
    }
}
