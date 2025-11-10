package com.example.bank_rest.listiner;

import com.example.bank_rest.event.TransferEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TransferComplianceListener {

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void validateTransferCompliance(TransferEvent transferEvent) {
        if (!transferEvent.isSuccessful()) return;

    }
}
