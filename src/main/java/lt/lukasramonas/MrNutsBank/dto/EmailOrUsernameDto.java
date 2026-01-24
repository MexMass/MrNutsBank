package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;

public class EmailOrUsernameDto {

    @NotBlank(message = "Email or username is mandatory")
    private String emailOrUsername;

    public String getEmailOrUsername() {
        return emailOrUsername;
    }
}