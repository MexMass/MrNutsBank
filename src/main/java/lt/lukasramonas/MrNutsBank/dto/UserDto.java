package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;

public class UserDto {

    @NotBlank(message = "Name is mandatory")
    @Size(min = 6, max = 32)
    private String name;

    @NotBlank(message = "Username is mandatory")
    @Size(min = 6, max = 36)
    private String username;

    @NotBlank(message = "Password is mandatory")
    @Size(min = 8, max = 36)
    private String password;

    @NotBlank(message = "Email is mandatory")
    @Pattern(regexp = ValidationUtil.emailPattern, message = "Invalid Email pattern")
    @Size(min = 12, max = 254)
    private String email;

    private String bio;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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
}
