package lt.lukasramonas.MrNutsBank.controller;

import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.service.UserServiceImpl;
import lt.lukasramonas.MrNutsBank.util.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    @Autowired
    private UserServiceImpl userService;

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAll(){
        return ResponseEntity.ok(
                userService.findAll().stream().map(UserMapper::toDto).toList());
    }
}
