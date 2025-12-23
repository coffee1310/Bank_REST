package com.example.bank_rest.service.transfer;

import com.example.bank_rest.dto.FraudRisk;
import com.example.bank_rest.dto.TransferDTO;
import com.example.bank_rest.entity.Card;
import com.example.bank_rest.entity.Transfer;
import com.example.bank_rest.event.TransferEvent;
import com.example.bank_rest.exception.CardNotFound;
import com.example.bank_rest.exception.TransferFailedException;
import com.example.bank_rest.exception.TransferNotFound;
import com.example.bank_rest.repository.CardRepository;
import com.example.bank_rest.repository.TransferRepository;
import com.example.bank_rest.service.FraudDetectionService;
import com.example.bank_rest.util.converter.DTOConverterFactory;
import com.example.bank_rest.util.converter.EntityConverter;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
@Transactional
public class TransferService {

    private final TransferRepository transferRepository;
    private final DTOConverterFactory converterFactory;

    private final ApplicationEventPublisher eventPublisher;
    private final TransferOperationService transferOperationService;

    private FraudDetectionService fraudDetectionService;


    public TransferDTO processTransfer(TransferDTO transferDTO) {
        try {
            FraudRisk fraudRisk = fraudDetectionService.assessTransferRisk(transferDTO);
            log.debug(String.valueOf(fraudRisk));

            TransferDTO transfer = transferOperationService.transferMoney(transferDTO);
            eventPublisher.publishEvent(new TransferEvent(this, transfer, true));
            return transfer;
        } catch (Exception e) {
            eventPublisher.publishEvent(new TransferEvent(this, transferDTO, false));
            throw e;
        }
    }

    public TransferDTO getTransfer(Long id) {
        Transfer transfer = transferRepository.findById(id).orElseThrow(() ->
                new TransferNotFound("Transfer with this id was not found"));
        return getConverter().toDto(transfer);
    }

    private EntityConverter<Transfer, TransferDTO> getConverter() {
        return converterFactory.getConverter(Transfer.class, TransferDTO.class);
    }
}
