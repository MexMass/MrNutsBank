package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordResetDto {

    @NotBlank(message = "Email is mandatory")
    private String email;

    @NotBlank(message = "New password is mandatory")
    @Size(min = 8, max = 36)
    private String password;

    @NotBlank(message = "Code is mandatory")
    private String code;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}