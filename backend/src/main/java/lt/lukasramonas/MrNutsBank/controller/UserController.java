package lt.lukasramonas.MrNutsBank.controller;

import jakarta.validation.Valid;
import lt.lukasramonas.MrNutsBank.dto.EmailDto;
import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.dto.VerifyEmailDto;
import lt.lukasramonas.MrNutsBank.service.UserServiceImpl;
import lt.lukasramonas.MrNutsBank.util.UserMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserServiceImpl userService;

    public UserController(UserServiceImpl userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ResponseDto> getDetails(Authentication authentication){
        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("user", UserMapper.toDto(userService.findByEmail((String) authentication.getPrincipal())))));
    }

    @PostMapping("/update")
    public ResponseEntity<ResponseDto> updateDetails(@RequestBody UserDto userDto, Authentication authentication){

        userDto.setEmail((String) authentication.getPrincipal());

        userService.updateDetails(userDto);

        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("message", "User details updated")));
    }

    @PostMapping("/sendChangeEmail")
    public ResponseEntity<ResponseDto> sendChangeEmail(@RequestBody @Valid EmailDto emailDto, Authentication authentication){
        userService.sendChangeEmail(emailDto, authentication);
        return ResponseEntity.status(200).body(
                new ResponseDto(200, Map.of("message", "Email verification code sent")));
    }

    @PostMapping("/changeEmail")
    public ResponseEntity<ResponseDto> changeEmail(@RequestBody @Valid VerifyEmailDto verifyEmailDto, Authentication authentication){
        userService.changeEmail(verifyEmailDto, authentication);
        return ResponseEntity.status(200).body(
                new ResponseDto(200, Map.of("message", "Email changed")));
    }
}
