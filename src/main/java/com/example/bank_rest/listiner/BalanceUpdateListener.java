package com.example.bank_rest.listiner;

import com.example.bank_rest.event.TransferEvent;
import com.example.bank_rest.service.transfer.TransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class BalanceUpdateListener {

    private final TransferService transferService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleSuccessfulTransaction(TransferEvent event) {
        if (!event.isSuccessful()) return;

        transferService.transferMoney(event.getTransfer());
    }
}
