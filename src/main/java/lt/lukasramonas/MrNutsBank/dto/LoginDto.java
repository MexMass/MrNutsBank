package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginDto {

    @NotBlank(message = "Email or username is mandatory")
    private String emailOrUsername;

    @NotBlank(message = "Password is mandatory")
    private String password;

    public String getEmailOrUsername() {
        return emailOrUsername;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}