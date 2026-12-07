package com.example.UrlShortener.Service;

import com.example.UrlShortener.DTO.UserCredentials;
import com.example.UrlShortener.Entity.User;
import com.example.UrlShortener.Repository.UserRepository;
import com.example.UrlShortener.Security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void signUp_savesUserWithHashedPassword() {
        when(passwordEncoder.encode("plaintext")).thenReturn("hashed");

        UserCredentials creds = new UserCredentials();
        creds.setUsername("alice");
        creds.setPassword("plaintext");

        authService.signUp(creds);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("hashed", captor.getValue().getPasswordHash());
    }

    @Test
    void signUp_setsRoleToUser() {
        when(passwordEncoder.encode(any())).thenReturn("hashed");

        UserCredentials creds = new UserCredentials();
        creds.setUsername("alice");
        creds.setPassword("plaintext");

        authService.signUp(creds);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("user", captor.getValue().getRole());
    }

    @Test
    void loginIn_returnsTokenForValidCredentials() {
        User user = new User();
        user.setUsername("alice");
        user.setPasswordHash("hashed");
        user.setRole("user");

        when(userRepository.findByUsername("alice")).thenReturn(user);
        when(passwordEncoder.matches("plaintext", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("alice", "user")).thenReturn("mock-token"); 
        UserCredentials creds = new UserCredentials();
        creds.setUsername("alice");
        creds.setPassword("plaintext");

        String token = authService.loginIn(creds);
        assertEquals("mock-token", token);
    }

    @Test
    void loginIn_throwsWhenUserNotFound() {
        when(userRepository.findByUsername("ghost")).thenReturn(null);

        UserCredentials creds = new UserCredentials();
        creds.setUsername("ghost");
        creds.setPassword("pass");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.loginIn(creds));
        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void loginIn_throwsWhenWrongPassword() {
        User user = new User();
        user.setUsername("alice");
        user.setPasswordHash("hashed");
        user.setRole("user");

        when(userRepository.findByUsername("alice")).thenReturn(user);
        when(passwordEncoder.matches("wrongpass", "hashed")).thenReturn(false);

        UserCredentials creds = new UserCredentials();
        creds.setUsername("alice");
        creds.setPassword("wrongpass");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.loginIn(creds));
        assertEquals("Invalid username or password", ex.getMessage());
    }
}
