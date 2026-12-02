package com.rishit.financetracker.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AIRequest {

    @NotBlank
    @Size(max = 4000)
    private String question;

}
