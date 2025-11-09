package org.example.services;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.entities.UserInfo;
import org.example.model.UserInfoDto;
import org.example.repositories.UserRepository;
import org.example.validators.UserValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

@Component
@Data
@AllArgsConstructor
public class UserDetailsServiceImplementation implements org.springframework.security.core.userdetails.UserDetailsService {

    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private final UserValidator userValidator;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserInfo user = userRepository.findByUsername(username);
        if(user == null){
            throw new UsernameNotFoundException("Count not find user!");
        }
        return new CustomUserDetails(user);
    }

    public UserInfo checkIfUserAlreadyExists(UserInfoDto userInfoDto){
        return userRepository.findByUsername(userInfoDto.getUsername());
    }

    public Boolean signUpUser(UserInfoDto userInfoDto) {
        System.out.println("=== signUpUser START ===");
        System.out.println("DTO username: " + userInfoDto.getUsername());
        System.out.println("DTO password: " + userInfoDto.getPassword());
        System.out.println("DTO password length: " + (userInfoDto.getPassword() != null ? userInfoDto.getPassword().length() : "NULL"));

        // Validator check
        System.out.println("Running validator...");
        userValidator.isValidUser(userInfoDto);
        System.out.println("Validator passed");

        // Encode password
        System.out.println("Encoding password...");
        String encodedPassword = passwordEncoder.encode(userInfoDto.getPassword());
        System.out.println("Password encoded successfully");
        userInfoDto.setPassword(encodedPassword);

        // Check existing user
        System.out.println("Checking if user exists...");
        UserInfo existingUser = checkIfUserAlreadyExists(userInfoDto);
        if (Objects.nonNull(existingUser)) {
            System.out.println("User already exists");
            return false;
        }

        // Save user
        System.out.println("Saving new user...");
        String userId = UUID.randomUUID().toString();
        UserInfo newUser = new UserInfo(userId, userInfoDto.getUsername(), userInfoDto.getPassword(), new HashSet<>());
        System.out.println("New user object: " + newUser);
        userRepository.saveAndFlush(newUser);
        System.out.println("User saved successfully");

        return true;
    }

}
