package com.smartbiz;

import com.smartbiz.entity.User;
import com.smartbiz.entity.enums.Role;
import com.smartbiz.repository.UserRepository;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RoleAuthorizationAndAuditTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtTokenProvider jwtTokenProvider;

    private String adminToken;
    private String employeeToken;

    @BeforeEach
    void initUsers() {
        userRepository.deleteAll();

        User admin = new User();
        admin.setFullName("Admin User");
        admin.setEmail("rbac.admin@smartbiz.local");
        admin.setPasswordHash(passwordEncoder.encode("Password123!"));
        admin.setRole(Role.ADMIN);
        admin = userRepository.save(admin);

        User emp = new User();
        emp.setFullName("Employee User");
        emp.setEmail("rbac.emp@smartbiz.local");
        emp.setPasswordHash(passwordEncoder.encode("Password123!"));
        emp.setRole(Role.EMPLOYEE);
        emp = userRepository.save(emp);

        adminToken = jwtTokenProvider.generateToken(new CustomUserDetails(admin));
        employeeToken = jwtTokenProvider.generateToken(new CustomUserDetails(emp));
    }

    @Test
    void auditLogsShouldBeAccessibleOnlyToAdmin() throws Exception {
        mockMvc.perform(get("/api/audit-logs")
                .header("Authorization", "Bearer " + employeeToken))
            .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/audit-logs")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk());
    }

    @Test
    void analyticsShouldBeForbiddenToEmployee() throws Exception {
        mockMvc.perform(get("/api/analytics/revenue")
                .header("Authorization", "Bearer " + employeeToken))
            .andExpect(status().isForbidden());
    }
}
