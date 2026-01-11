package com.example.moneytransferservice.service;

import com.example.moneytransferservice.dto.ConfirmRequest;
import com.example.moneytransferservice.dto.TransferRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TransferServiceTest {

    private TransferService service;

    @BeforeEach
    void setUp() {
        service = new TransferService();
    }

    @Test
    void testInitiateTransfer() {
        TransferRequest req = new TransferRequest();
        req.setCardFromNumber("1234567890123456");
        req.setCardToNumber("6543210987654321");
        var amount = new TransferRequest.Amount();
        amount.setValue(1000);
        amount.setCurrency("RUR");
        req.setAmount(amount);

        var response = service.initiateTransfer(req);
        assertNotNull(response.getOperationId());
    }

    @Test
    void testConfirmTransfer() {
        TransferRequest req = new TransferRequest();
        req.setCardFromNumber("1234567890123456");
        req.setCardToNumber("6543210987654321");
        var amount = new TransferRequest.Amount();
        amount.setValue(1000);
        amount.setCurrency("RUR");
        req.setAmount(amount);

        var init = service.initiateTransfer(req);
        String opId = init.getOperationId();

        ConfirmRequest confirm = new ConfirmRequest();
        confirm.setOperationId(opId);
        confirm.setCode("0000");

        var confirmed = service.confirmTransfer(confirm);
        assertEquals(opId, confirmed.getOperationId());
    }
}