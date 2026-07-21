package com.email.AI_Email_Assistant.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class EmailRequestDto {
    private String emailContent;
    private String tone;
}
