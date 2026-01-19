package com.example.moneytransferservice.service;

import com.example.moneytransferservice.dto.ConfirmRequest;
import com.example.moneytransferservice.dto.TransferRequest;
import com.example.moneytransferservice.dto.OperationResponse;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TransferService {

    private final Map<String, TransferRequest> pendingOperations = new ConcurrentHashMap<>();
    private final Map<String, String> operationCodes = new ConcurrentHashMap<>();
    private static final String LOG_FILE = "resources/transfers.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public OperationResponse initiateTransfer(TransferRequest request) {
        validateTransfer(request);

        String operationId = UUID.randomUUID().toString();
        pendingOperations.put(operationId, request);
        operationCodes.put(operationId, "0000");

        logTransfer(operationId, request, "INITIATED", BigDecimal.ZERO);

        return new OperationResponse(operationId);
    }

    public OperationResponse confirmTransfer(ConfirmRequest confirm) {
        String operationId = confirm.getOperationId();
        String code = confirm.getCode();

        if (!operationCodes.containsKey(operationId)) {
            throw new IllegalArgumentException("Operation not found");
        }

        if (!"0000".equals(code)) {
            throw new IllegalArgumentException("Invalid code");
        }

        TransferRequest request = pendingOperations.get(operationId);
        if (request == null) {
            throw new IllegalStateException("Transfer request missing");
        }

        BigDecimal amount = new BigDecimal(request.getAmount().getValue());
        BigDecimal fee = amount.multiply(BigDecimal.valueOf(0.01));
        BigDecimal total = amount.add(fee);

        logTransfer(operationId, request, "COMPLETED", fee);

        pendingOperations.remove(operationId);
        operationCodes.remove(operationId);

        return new OperationResponse(operationId);
    }

    private void validateTransfer(TransferRequest request) {
        if (request.getCardFromNumber() == null || request.getCardToNumber() == null ||
                request.getAmount() == null || request.getAmount().getValue() == null ||
                request.getAmount().getCurrency() == null) {
            throw new IllegalArgumentException("Missing required fields");
        }

        if (!"RUR".equals(request.getAmount().getCurrency())) {
            throw new IllegalArgumentException("Only RUR supported");
        }

        if (request.getAmount().getValue() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    private void logTransfer(String opId, TransferRequest req, String status, BigDecimal fee) {
        String logEntry = String.format(
                "[%s] Operation: %s | From: %s | To: %s | Amount: %d | Fee: %s | Status: %s%n",
                LocalDateTime.now().format(FORMATTER),
                opId,
                req.getCardFromNumber(),
                req.getCardToNumber(),
                req.getAmount().getValue(),
                fee,
                status
        );

        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            writer.print(logEntry);
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + e.getMessage());
            System.out.print(logEntry);
        }
    }
}