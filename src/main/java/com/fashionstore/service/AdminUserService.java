package com.fashionstore.service;

import com.fashionstore.entity.Role;
import com.fashionstore.entity.User;
import com.fashionstore.repository.RoleRepository;
import com.fashionstore.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminUserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public AdminUserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public UserList search(String keyword) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        List<Role> allRoles = roleRepository.findAll();
        List<Role> assignableRoles = allRoles.stream()
                .filter(role -> List.of("CUSTOMER", "STAFF").contains(role.getRoleName().toUpperCase(Locale.ROOT)))
                .toList();
        Map<Integer, String> roleNames = allRoles.stream()
                .collect(Collectors.toMap(Role::getRoleId, Role::getRoleName));
        return new UserList(userRepository.searchUsers(safeKeyword), assignableRoles, roleNames, safeKeyword);
    }

    @Transactional
    public void changeRole(Integer userId, String roleName, String actorEmail) {
        User user = findUser(userId);
        String currentRole = roleNameFor(user.getRoleId());
        if ("ADMIN".equalsIgnoreCase(currentRole)) {
            throw new IllegalArgumentException("Không thể thay đổi quyền của tài khoản Admin.");
        }
        if (actorEmail != null && actorEmail.equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("Bạn không thể thay đổi quyền của tài khoản đang đăng nhập.");
        }

        String requested = roleName == null ? "" : roleName.trim().toUpperCase(Locale.ROOT);
        if (!List.of("CUSTOMER", "STAFF").contains(requested)) {
            throw new IllegalArgumentException("Quyền được chọn không hợp lệ.");
        }
        Role role = roleRepository.findByRoleName(requested)
                .orElseThrow(() -> new IllegalArgumentException("Chưa cấu hình quyền " + requested + " trong database."));
        user.setRoleId(role.getRoleId());
        userRepository.save(user);
    }

    @Transactional
    public void toggleStatus(Integer userId, String actorEmail) {
        User user = findUser(userId);
        if ("ADMIN".equalsIgnoreCase(roleNameFor(user.getRoleId()))) {
            throw new IllegalArgumentException("Không thể khóa tài khoản Admin.");
        }
        if (actorEmail != null && actorEmail.equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("Bạn không thể khóa tài khoản đang đăng nhập.");
        }
        user.setStatus("ACTIVE".equalsIgnoreCase(user.getStatus()) ? "INACTIVE" : "ACTIVE");
        userRepository.save(user);
    }

    @Transactional
    public void deleteCustomer(Integer userId, String actorEmail) {
        User user = findUser(userId);
        if (!"CUSTOMER".equalsIgnoreCase(roleNameFor(user.getRoleId()))) {
            throw new IllegalArgumentException("Chỉ có thể xóa tài khoản khách hàng.");
        }
        if (actorEmail != null && actorEmail.equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("Không thể xóa tài khoản đang đăng nhập.");
        }
        try {
            userRepository.delete(user);
            userRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Không thể xóa vì khách hàng đã có dữ liệu liên quan. Hãy khóa tài khoản thay thế.");
        }
    }

    private User findUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
    }

    private String roleNameFor(Integer roleId) {
        return roleRepository.findById(roleId).map(Role::getRoleName).orElse("");
    }

    public record UserList(List<User> users, List<Role> roles, Map<Integer, String> roleNames, String keyword) { }
}
