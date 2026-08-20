package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.*;
import lt.lukasramonas.MrNutsBank.util.ValidationUtil;

public class RegisterDto {

    private Long id;

    @NotBlank(message = "Name is mandatory")
    @Size(min = 6, max = 32)
    private String name;

    @NotBlank(message = "Password is mandatory")
    @Size(min = 8, max = 36)
    private String password;

    @NotBlank(message = "Email is mandatory")
    @Pattern(regexp = ValidationUtil.emailPattern, message = "Invalid Email pattern")
    @Size(min = 12, max = 254)
    private String email;

    private String bio;
    private boolean enabled;
    private String role;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}