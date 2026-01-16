package lt.lukasramonas.MrNutsBank.controller;

import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.service.TokenService;
import lt.lukasramonas.MrNutsBank.service.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private TokenService tokenService;

    @GetMapping("/users")
    public ResponseEntity<ResponseDto> getAllUsers(){
        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("users", userService.findAll())));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ResponseDto> getUserById(@PathVariable Long id){
        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("user", userService.findById(id))));
    }

    @GetMapping("/refreshTokens")
    public ResponseEntity<ResponseDto> getAllRefreshTokens(){
        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("refreshTokens", tokenService.getAllRefreshTokens())));
    }

    @DeleteMapping("/refreshTokens/{id}")
    public ResponseEntity<ResponseDto> deleteRefreshToken(@PathVariable Long id){
        tokenService.deleteRefreshToken(id);
        return ResponseEntity.ok(
                new ResponseDto(200, Map.of("message", "Refresh token with id " + id + " has been deleted."))
        );
    }
}