package com.example.moneytransferservice.dto;

import lombok.Data;

@Data
public class ConfirmRequest {
    private String operationId;
    private String code;
}