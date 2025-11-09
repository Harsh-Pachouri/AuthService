package org.example.controllers;

import lombok.AllArgsConstructor;
import org.example.entities.RefreshToken;
import org.example.model.UserInfoDto;
import org.example.responses.JwtResponse;
import org.example.services.JwtService;
import org.example.services.RefreshTokenService;
import org.example.services.UserDetailsServiceImplementation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
public class AuthController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private UserDetailsServiceImplementation userDetailsServiceImplementation;

    @PostMapping("/auth/v1/signup")
    public ResponseEntity<?> SignUp(@RequestBody UserInfoDto userInfoDto) {
        try {
            System.out.println("=== START SIGNUP ===");
            System.out.println("Input DTO: " + userInfoDto);
            System.out.println("Username: " + userInfoDto.getUsername());
            System.out.println("Password: " + userInfoDto.getPassword());

            Boolean isSignedUp = userDetailsServiceImplementation.signUpUser(userInfoDto);
            System.out.println("SignUp result: " + isSignedUp);

            if (Boolean.FALSE.equals(isSignedUp)) {
                return new ResponseEntity<>("User Already Exists", HttpStatus.BAD_REQUEST);
            }

            System.out.println("Creating refresh token...");
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userInfoDto.getUsername());
            System.out.println("Refresh token created: " + refreshToken);

            System.out.println("Generating JWT token...");
            String jwtToken = jwtService.GenerateToken(userInfoDto.getUsername());
            System.out.println("JWT token generated");

            return new ResponseEntity<>(
                    JwtResponse.builder()
                            .accessToken(jwtToken)
                            .token(refreshToken.getToken())
                            .build(),
                    HttpStatus.OK
            );

        } catch (Exception e) {
            System.out.println("=== ERROR ===");
            e.printStackTrace();  // This will show the FULL stack trace
            return new ResponseEntity<>("Exception: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
