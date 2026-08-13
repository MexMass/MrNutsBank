package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lt.lukasramonas.MrNutsBank.util.ValidationUtil;

import java.sql.Timestamp;

public class UserDto {

    @NotBlank(message = "Name is mandatory")
    @Size(min = 6, max = 32)
    private String name;

    @NotBlank(message = "Email is mandatory")
    @Pattern(regexp = ValidationUtil.emailPattern, message = "Invalid Email pattern")
    @Size(min = 12, max = 254)
    private String email;

    private String bio;
    private Timestamp lastLogin;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Timestamp getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(Timestamp lastLogin) {
        this.lastLogin = lastLogin;
    }
}