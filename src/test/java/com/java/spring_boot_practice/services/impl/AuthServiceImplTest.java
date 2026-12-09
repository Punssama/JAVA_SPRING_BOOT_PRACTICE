package com.java.spring_boot_practice.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.java.spring_boot_practice.DTOs.JwtInfo;
import com.java.spring_boot_practice.DTOs.TokenPayload;
import com.java.spring_boot_practice.DTOs.requests.AuthRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.LogoutRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.RefreshTokenDTO;
import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.AuthReponseDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.exceptions.DuplicateResourceException;
import com.java.spring_boot_practice.exceptions.UnauthorizedException;
import com.java.spring_boot_practice.mappers.UserMapper;
import com.java.spring_boot_practice.models.RedisToken;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.RedisRepo;
import com.java.spring_boot_practice.repositories.UserRepo;
import com.java.spring_boot_practice.services.JwtServices;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepo userRepo;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UserMapper userMapper;
    @Mock
    private JwtServices jwtServices;
    @Mock
    private RedisRepo redisRepo;

    @InjectMocks
    private AuthServiceImpl authService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        activeUser = new User();
        activeUser.setUserId(1L);
        activeUser.setUserName("phong");
        activeUser.setEmail("phong@example.com");
        activeUser.setUserPasswordHash("$2a$10$hashedPassword");
        activeUser.setUserRole("CUSTOMER");
        activeUser.setUserStatus("ACTIVE");
    }

    @Test
    void login_Success_ReturnsTokensAndStoresRefreshWhitelist() {
        AuthRequestDTO req = new AuthRequestDTO();
        req.setUserName(" phong ");
        req.setUserPassword("123456");

        Date future = new Date(System.currentTimeMillis() + 600_000);
        TokenPayload accessPayload = TokenPayload.builder().token("acc-token").jwtId("at:1").expiredTime(future)
                .build();
        TokenPayload refreshPayload = TokenPayload.builder().token("ref-token").jwtId("rt:1").expiredTime(future)
                .build();

        when(userRepo.findByUserName("phong")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("123456", activeUser.getUserPasswordHash())).thenReturn(true);
        when(jwtServices.generateToken(activeUser, false)).thenReturn(accessPayload);
        when(jwtServices.generateToken(activeUser, true)).thenReturn(refreshPayload);

        AuthReponseDTO res = authService.login(req);

        assertThat(res.getAccessToken()).isEqualTo("acc-token");
        assertThat(res.getRefreshToken()).isEqualTo("ref-token");
        verify(redisRepo).save(any(RedisToken.class));
    }

    @Test
    void login_ThrowsUnauthorized_WhenPasswordWrong() {
        AuthRequestDTO req = new AuthRequestDTO();
        req.setUserName("phong");
        req.setUserPassword("wrong");

        when(userRepo.findByUserName("phong")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("wrong", activeUser.getUserPasswordHash())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(req)).isInstanceOf(UnauthorizedException.class);
        verify(redisRepo, never()).save(any());
    }

    @Test
    void login_ThrowsDisabled_WhenUserInactive() {
        activeUser.setUserStatus("INACTIVE");
        AuthRequestDTO req = new AuthRequestDTO();
        req.setUserName("phong");
        req.setUserPassword("123456");

        when(userRepo.findByUserName("phong")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("123456", activeUser.getUserPasswordHash())).thenReturn(true);

        assertThatThrownBy(() -> authService.login(req)).isInstanceOf(DisabledException.class);
    }

    @Test
    void register_Success_CreatesCustomerWithEncodedPassword() {
        UserRequestDTO req = new UserRequestDTO();
        req.setFullName("Dang Huy Phong");
        req.setUserName(" newuser ");
        req.setEmail(" NewUser@Example.com ");
        req.setUserPassword("secret");

        User mappedUser = new User();
        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setUserName("newuser");
        responseDTO.setUserRole("CUSTOMER");

        when(userRepo.findByUserName("newuser")).thenReturn(Optional.empty());
        when(userRepo.findByEmail("newuser@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");
        when(userMapper.toUser(req)).thenReturn(mappedUser);
        when(userMapper.toUserResponseDto(mappedUser)).thenReturn(responseDTO);

        UserResponseDTO actual = authService.register(req);

        assertThat(actual.getUserName()).isEqualTo("newuser");
        assertThat(mappedUser.getEmail()).isEqualTo("newuser@example.com");
        assertThat(mappedUser.getUserPasswordHash()).isEqualTo("encoded-secret");
        assertThat(mappedUser.getUserRole()).isEqualTo("CUSTOMER");
        verify(userRepo).save(mappedUser);
    }

    @Test
    void register_ThrowsDuplicate_WhenUsernameTaken() {
        UserRequestDTO req = new UserRequestDTO();
        req.setUserName("phong");
        req.setEmail("other@example.com");

        when(userRepo.findByUserName("phong")).thenReturn(Optional.of(activeUser));

        assertThatThrownBy(() -> authService.register(req)).isInstanceOf(DuplicateResourceException.class);
        verify(userRepo, never()).save(any());
    }

    @Test
    void refreshToken_ThrowsUnauthorized_WhenRevokedFromRedis() {
        RefreshTokenDTO dto = new RefreshTokenDTO();
        dto.setRefreshToken("ref-token");

        JwtInfo jwtInfo = JwtInfo.builder().jwtId("rt:1").userName("phong").type("REFRESH")
                .expiredTime(new Date(System.currentTimeMillis() + 60_000)).build();

        when(jwtServices.parseAndVerifyRefreshToken("ref-token")).thenReturn(jwtInfo);
        when(userRepo.findByUserName("phong")).thenReturn(Optional.of(activeUser));
        when(redisRepo.findById("rt:1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.refreshToken(dto)).isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void logout_DeletesRefreshTokenAndBlacklistsActiveAccessToken() {
        LogoutRequestDTO dto = new LogoutRequestDTO();
        dto.setRefreshToken("ref-token");

        Date future = new Date(System.currentTimeMillis() + 120_000);
        JwtInfo refreshInfo = JwtInfo.builder().jwtId("rt:1").type("REFRESH").expiredTime(future).build();
        JwtInfo accessInfo = JwtInfo.builder().jwtId("at:1").type("ACCESS").expiredTime(future).build();

        when(jwtServices.parseAndVerifySignatureAllowExpired("ref-token", "REFRESH")).thenReturn(refreshInfo);
        when(jwtServices.parseAndVerifySignatureAllowExpired("acc-token", "ACCESS")).thenReturn(accessInfo);

        authService.logout("acc-token", dto);

        verify(redisRepo).deleteById("rt:1");
        verify(redisRepo).save(any(RedisToken.class));
    }

}