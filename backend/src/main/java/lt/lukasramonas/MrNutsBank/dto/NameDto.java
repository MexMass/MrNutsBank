package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class NameDto {

    @NotBlank(message = "Name is mandatory")
    @Size(min = 3, max = 32)
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}