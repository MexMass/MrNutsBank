package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;

public class EmailDto {

    @NotBlank(message = "Email is mandatory")
    private String email;

    public String getEmail() {
        return email;
    }
}