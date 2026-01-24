package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;

public class VerifyEmailDto {

    @NotBlank(message = "Email or username is mandatory")
    private String emailOrUsername;

    @NotBlank(message = "Code is mandatory")
    private String code;

    public String getEmailOrUsername() {
        return emailOrUsername;
    }

    public void setEmailOrUsername(String emailOrUsername) {
        this.emailOrUsername = emailOrUsername;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
