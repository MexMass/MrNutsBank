package lt.lukasramonas.MrNutsBank.controller;

import jakarta.validation.Valid;
import lt.lukasramonas.MrNutsBank.dto.*;
import lt.lukasramonas.MrNutsBank.service.UserServiceImpl;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;
import lt.lukasramonas.MrNutsBank.util.ValidationUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/auth/register")
public class RegisterController {

    private final UserServiceImpl userService;

    public RegisterController(UserServiceImpl userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ResponseDto> register(@Valid @RequestBody RegisterDto registerDto){
        userService.register(registerDto, false);
        return ResponseEntity.status(201).body(
                new ResponseDto(201, Map.of("message", "User created")));
    }

    @PostMapping("/verify")
    public ResponseEntity<ResponseDto> verifyEmail(@Valid @RequestBody EmailCodeDto emailCodeDto){
        userService.verifyEmail(emailCodeDto);
        return ResponseEntity.status(200).body(
                new ResponseDto(200, Map.of("message", "Email verified")));
    }

    @PostMapping("/resendVerify")
    public ResponseEntity<ResponseDto> resendVerify(@Valid @RequestBody EmailDto emailDto){
        userService.resendVerificationEmail(emailDto.getEmail());
        return ResponseEntity.status(200).body(
                new ResponseDto(200, Map.of("message", "Email verification code resent")));
    }

    @PostMapping("/available/name")
    public ResponseEntity<ResponseDto> nameAvailable(@Valid @RequestBody NameDto nameDto){
        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("name-available",!ValidationUtil.validEmail(nameDto.getName()) && userService.findByName(nameDto.getName()) == null)));
    }

    @PostMapping("/available/email")
    public ResponseEntity<ResponseDto> emailAvailable(@Valid @RequestBody EmailDto emailDto){
        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("email-available", ValidationUtil.validEmail(emailDto.getEmail()) && userService.findByEmail(emailDto.getEmail()) == null)));
    }

    @PostMapping("/forgotPassword")
    public ResponseEntity<ResponseDto> sendForgotPassword(@Valid @RequestBody EmailDto emailDto){
        userService.forgotPassword(emailDto.getEmail());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/check/forgotPassword")
    public ResponseEntity<ResponseDto> checkForgotPasswordCode(@Valid @RequestBody EmailCodeDto emailCodeDto){
        userService.checkCode(emailCodeDto, CodeEmailType.PASSWORD_RESET);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<ResponseDto> resetPassword(@Valid @RequestBody PasswordResetDto passwordResetDto){
        userService.resetPassword(passwordResetDto);
        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("message", "Password reset")));
    }
}