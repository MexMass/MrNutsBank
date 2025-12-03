package lt.lukasramonas.MrNutsBank.controller;

import lt.lukasramonas.MrNutsBank.model.RefreshToken;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.service.TokenService;
import lt.lukasramonas.MrNutsBank.service.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private TokenService tokenService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers(){
        return ResponseEntity.ok(
                userService.findAll());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id){
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/refreshTokens")
    public ResponseEntity<List<RefreshToken>> getAllRefreshTokens(){
        return ResponseEntity.ok(tokenService.getAllRefreshTokens());
    }

    @DeleteMapping("/refreshTokens/{id}")
    public ResponseEntity<String> deleteRefreshToken(@PathVariable Long id){
        tokenService.deleteRefreshToken(id);
        return ResponseEntity.ok("Refresh token deleted.");
    }
}