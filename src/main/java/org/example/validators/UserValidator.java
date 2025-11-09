package org.example.validators;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

import org.example.model.UserInfoDto;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {
    private final static Pattern emailPattern = Pattern.compile("^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$");

    private final static Pattern passwordPattern = Pattern.compile("\"^(?=.*[a-z])(?=.*[A-Z])(?=.*\\\\d)(?=.*[@$!%*?&])[A-Za-z\\\\d@$!%*?&]{8,}$\"");

    public void isValidUser(UserInfoDto userInfoDto){
        return;
    }
}
