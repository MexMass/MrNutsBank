package lt.lukasramonas.MrNutsBank.controller;

import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.service.UserServiceImpl;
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

    @PostMapping
    public ResponseEntity<ResponseDto> updateUser(@RequestBody UserDto userDto, Authentication authentication){

        userDto.setEmail((String) authentication.getPrincipal());

        userService.update(userDto);

        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("message", "User updated")));
    }
}
