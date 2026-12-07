package com.example.UrlShortener.Controller;

import com.example.UrlShortener.Security.JwtUtil;
import com.example.UrlShortener.Service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@WithMockUser
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    // JwtUtil is @MockBean to satisfy JwtFilter which is loaded by SecurityConfig
    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void signup_returns200OnSuccess() throws Exception {
        doNothing().when(authService).signUp(any());

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("Signup successful"));
    }

    @Test
    void signup_returns500WhenServiceThrows() throws Exception {
        doThrow(new RuntimeException("DB error")).when(authService).signUp(any());

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void login_returns200WithToken() throws Exception {
        when(authService.loginIn(any())).thenReturn("mock-token");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("mock-token"));
    }

    @Test
    void login_returns500WhenUserNotFound() throws Exception {
        when(authService.loginIn(any())).thenThrow(new RuntimeException("User not found"));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"ghost\",\"password\":\"pass\"}"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void login_returns500WhenBadPassword() throws Exception {
        when(authService.loginIn(any())).thenThrow(new RuntimeException("Invalid username or password"));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"alice\",\"password\":\"wrong\"}"))
                .andExpect(status().isInternalServerError());
    }
}
