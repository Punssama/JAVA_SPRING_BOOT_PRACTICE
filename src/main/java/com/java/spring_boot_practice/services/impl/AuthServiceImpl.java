package com.java.spring_boot_practice.services.impl;

import java.text.ParseException;
import java.util.Date;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.JwtInfo;
import com.java.spring_boot_practice.DTOs.TokenPayload;
import com.java.spring_boot_practice.DTOs.requests.AuthRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.LogoutRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.RefreshTokenDTO;
import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.AuthReponseDTO;
import com.java.spring_boot_practice.exceptions.DuplicateResourceException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.exceptions.UnauthorizedException;
import com.java.spring_boot_practice.mappers.UserMapper;
import com.java.spring_boot_practice.models.RedisToken;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.RedisRepo;
import com.java.spring_boot_practice.repositories.UserRepo;
import com.java.spring_boot_practice.services.AuthServices;
import com.java.spring_boot_practice.services.JwtServices;
import com.nimbusds.jwt.SignedJWT;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthServices {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtServices jwtServices;
    private final RedisRepo redisRepo;

    @Override
    public AuthReponseDTO login(AuthRequestDTO authRequestDTO) {
        String errorMessage = "Invalid username or password";// khai báo error message
        User user = userRepo.findByUserName(authRequestDTO.getUserName().trim())
                .orElseThrow(() -> new UnauthorizedException(errorMessage));// lấy ra user tương ứng với username
        /**
         * Luồng hoạt động của login như sau: Lấy ra user bằng username->so sánh mật
         * khẩu người dùng gửi thông qua request với mật khẩu đã hash lưu trong DB ->
         * kiểm tra xem tài khoản còn hoạt động không -> tạo ra tokenPayload(Token,
         * expiredTime) cho accessToken và refreshToken -> tính thời gian ttl(time to
         * live) của refreshToken trong redis (lấy thời gian hết hạn trừ đi thời gian
         * người dùng login) -> lưu refresh token vào white list trong redis để cấp lại
         * access token sau này -> trả ra authResponseDTO gồm access và refresh token
         */
        if (!passwordEncoder.matches(authRequestDTO.getUserPassword(), user.getUserPasswordHash())) {
            throw new UnauthorizedException(errorMessage);
        }
        if (!"ACTIVE".equalsIgnoreCase(user.getUserStatus())) {
            throw new DisabledException("This account has been deactivated");
        }
        TokenPayload accessToken = jwtServices.generateToken(user, false);
        TokenPayload refreshToken = jwtServices.generateToken(user, true);
        Long refreshTokenExpiredTime = (refreshToken.getExpiredTime().getTime() - System.currentTimeMillis()) / 1000;
        redisRepo.save(RedisToken.builder().jwtId(refreshToken.getJwtId()).ttl(refreshTokenExpiredTime).build());
        return AuthReponseDTO.builder().accessToken(accessToken.getToken()).refreshToken(refreshToken.getToken())
                .build();

    }

    @Override
    public void logout(String accessToken, LogoutRequestDTO logoutRequestDTO) {
        /**
         * Luồng hoạt động hàm logout: nhận vào accessToken và logoutRequestDTO gồm
         * refresh token -> parse access token ra để lấy id và thời gian hết hạn -> lấy
         * ra refresh token từ request body -> lấy id của refresh token -> kiểm tra xem
         * access token hết hạn chưa -> nếu chưa hết hạn, tính time to live của access
         * token để lưu vào black list của redis -> lưu acccess token vào redis (chỉ lưu
         * id của token) -> xoá refresh token ra khỏi redis
         */
        try {
            JwtInfo accessJwtInfo = jwtServices.parseAndVerifyToken(accessToken);
            String accessJwtId = accessJwtInfo.getJwtId();
            Date accessTokenExpirationTime = accessJwtInfo.getExpiredTime();

            JwtInfo refreshJwtInfo = jwtServices.parseToken(logoutRequestDTO.getRefreshToken());
            String refreshJwtId = refreshJwtInfo.getJwtId();

            redisRepo.deleteById(refreshJwtId); // xoa refreshToken ra khoi redis
            if (accessTokenExpirationTime.before(new Date())) {
                return;
            }
            Long ttl = (accessTokenExpirationTime.getTime() - System.currentTimeMillis()) / 1000;
            RedisToken redisToken = RedisToken.builder().jwtId(accessJwtId).ttl(ttl).build();
            if (accessTokenExpirationTime.after(new Date())) {
                redisRepo.save(redisToken);// them accessToken vao blacklist cua redis
            }
        } catch (ParseException e) {
            // TODO: handle exception
            throw new RuntimeException(e);
        }
    }

    @Override
    @Transactional
    public UserResponseDTO register(UserRequestDTO userRequestDTO) {
        String getCleanUserName = userRequestDTO.getUserName().trim();
        String getCleanEmail = userRequestDTO.getEmail().trim().toLowerCase();

        if (userRepo.findByUserName(getCleanUserName).isPresent()) {
            throw new DuplicateResourceException("Username is already taken");
        }
        if (userRepo.findByEmail(getCleanEmail).isPresent()) {
            throw new DuplicateResourceException("Email is already regitered");
        }
        String encodedPassword = passwordEncoder.encode(userRequestDTO.getUserPassword());
        User registerdUser = userMapper.toUser(userRequestDTO);
        registerdUser.setUserName(getCleanUserName);
        registerdUser.setEmail(getCleanEmail);
        registerdUser.setUserPasswordHash(encodedPassword);
        registerdUser.setUserRole("CUSTOMER");

        userRepo.save(registerdUser);
        return userMapper.toUserResponseDto(registerdUser);
    }

    @Override
    public AuthReponseDTO refreshToken(RefreshTokenDTO refreshTokenDTO) {
        /**
         * Luồng hoạt động của hàm refresh token tạo ra
         * jwtInfo(jwtId,username,expiredtime) sau khi đã parse và verify token ->tìm
         * user với username -> kiểm tra xem tài khoản còn hoạt động không -> kiểm tra
         * xem refresh token còn trong whitelist của redis không -> nếu có thì tạo ra
         * access token mới rồi trả ra access token mới cùng refresh token cũ
         */
        JwtInfo jwtInfo = jwtServices.parseAndVerifyToken(refreshTokenDTO.getRefreshToken());
        String userName = jwtInfo.getUserName();
        User user = userRepo.findByUserName(userName)
                .orElseThrow(() -> new ResourceNotFoundException("User not found!"));
        if (!"ACTIVE".equalsIgnoreCase(user.getUserStatus())) {
            throw new DisabledException("This account has been deactived");
        }
        if (redisRepo.findById(jwtInfo.getJwtId()).isEmpty()) {
            throw new ResourceNotFoundException("Invalid Token");
        }
        TokenPayload newAccesToken = jwtServices.generateToken(user, false);

        return AuthReponseDTO.builder().accessToken(newAccesToken.getToken())
                .refreshToken(refreshTokenDTO.getRefreshToken()).build();
    }

}
