package com.example.bank_rest.event;

import com.example.bank_rest.dto.CardDTO;
import com.example.bank_rest.dto.TransferDTO;
import com.example.bank_rest.entity.Transfer;
import lombok.Getter;

@Getter
public class TransferEvent extends BankEvent {

    private final TransferDTO transfer;
    private final boolean isSuccessful;


    public TransferEvent(Object source, TransferDTO transfer, boolean isSuccessful) {
        super(source);
        this.transfer = transfer;
        this.isSuccessful = isSuccessful;
    }
}
