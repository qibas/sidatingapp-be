package io.qibas.sidating_app_be.restservice;

import io.qibas.sidating_app_be.model.Role;
import io.qibas.sidating_app_be.repository.RoleRepository;
import io.qibas.sidating_app_be.restservice.RoleRestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoleRestServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleRestServiceImpl roleRestService;

    private Role adminRole;
    private Role userRole;

    @BeforeEach
    void setUp() {
        adminRole = new Role();
        adminRole.setId(1L);
        adminRole.setRoleName("Admin");

        userRole = new Role();
        userRole.setId(2L);
        userRole.setRoleName("User");
    }

    @Test
    void getAllRoles_Success() {
        List<Role> roles = Arrays.asList(adminRole, userRole);
        when(roleRepository.findAll()).thenReturn(roles);

        List<Role> result = roleRestService.getAllRoles();

        assertEquals(2, result.size());
        assertEquals("Admin", result.get(0).getRoleName());
        assertEquals("User", result.get(1).getRoleName());
        verify(roleRepository, times(1)).findAll();
    }

    @Test
    void getRoleByRoleName_Found() {
        when(roleRepository.findByRoleName("Admin")).thenReturn(Optional.of(adminRole));

        Role result = roleRestService.getRoleByRoleName("Admin");

        assertNotNull(result);
        assertEquals("Admin", result.getRoleName());
        assertEquals(1L, result.getId());
        verify(roleRepository, times(1)).findByRoleName("Admin");
    }

    @Test
    void getRoleByRoleName_NotFound() {
        when(roleRepository.findByRoleName("NonExistent")).thenReturn(Optional.empty());

        Role result = roleRestService.getRoleByRoleName("NonExistent");

        assertNull(result);
        verify(roleRepository, times(1)).findByRoleName("NonExistent");
    }
}
