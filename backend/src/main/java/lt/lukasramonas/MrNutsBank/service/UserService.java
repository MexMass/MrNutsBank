package lt.lukasramonas.MrNutsBank.service;

import jakarta.validation.Valid;
import lt.lukasramonas.MrNutsBank.dto.*;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;
import org.springframework.security.core.Authentication;

import java.util.List;

interface UserService {
    User register(RegisterDto registerDto, boolean enabled);
    void verifyEmail(EmailCodeDto emailCodeDto);
    void resendVerificationEmail(String emailOrUsername);
    void checkCode(EmailCodeDto emailCodeDto, CodeEmailType codeType);
    void forgotPassword(String email);
    void resetPassword(@Valid PasswordResetDto passwordResetDto);
    void updateDetails(UserDto userDto);
    void sendChangeEmail(@Valid EmailDto emailDto, Authentication authentication);
    void changeEmail(@Valid EmailCodeDto emailCodeDto, Authentication authentication);
    void writeLastLogin(String email);
    List<UserDto> findAll();
    UserDto findById(Long id);
    User findByEmail(String email);
    User findByName(String name);
    void delete(Long id);


}