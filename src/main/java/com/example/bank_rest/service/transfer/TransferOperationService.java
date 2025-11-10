package com.example.bank_rest.service.transfer;

import com.example.bank_rest.dto.TransferDTO;
import com.example.bank_rest.entity.Card;
import com.example.bank_rest.entity.Transfer;
import com.example.bank_rest.exception.CardNotFound;
import com.example.bank_rest.exception.TransferFailedException;
import com.example.bank_rest.repository.CardRepository;
import com.example.bank_rest.repository.TransferRepository;
import com.example.bank_rest.service.CardService;
import com.example.bank_rest.util.converter.DTOConverterFactory;
import com.example.bank_rest.util.converter.EntityConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferOperationService {

    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;

    private final DTOConverterFactory converterFactory;

    public TransferDTO transferMoney(TransferDTO transferDTO) {
        int maxRetries = 3;

        for (int attempt = 0; attempt < maxRetries; attempt++) {
            try {
                return attemptTransfer(transferDTO);

            } catch (OptimisticLockingFailureException e) {
                if (attempt == maxRetries - 1) {
                    log.error("Transfer failed after {} attempts due to version conflict", maxRetries);
                    throw new TransferFailedException("Transfer failed. Please try again.");
                }
                log.warn("Optimistic lock conflict, attempt {}/{}. Retrying...",
                        attempt + 1, maxRetries);

                try { Thread.sleep(100 * (attempt + 1)); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        throw new TransferFailedException("Unexpected error");
    }

    public TransferDTO attemptTransfer(TransferDTO transferDTO) {
        List<Card> lockedCards = lockCards(transferDTO.getCard_from_id(), transferDTO.getCard_to_id());
        Card fromCard = lockedCards.get(0);
        Card toCard = lockedCards.get(1);

        fromCard.withdraw(transferDTO.getAmount());
        toCard.deposit(transferDTO.getAmount());

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        Transfer transfer = createTransfer(fromCard, toCard, transferDTO.getAmount());
        Transfer savedTransfer = transferRepository.save(transfer);

        return getConverter().toDto(savedTransfer);
    }

    private Transfer createTransfer(Card fromCard, Card toCard, BigDecimal amount) {
        Transfer transfer = new Transfer();
        transfer.setCard_from(fromCard);
        transfer.setCard_to(toCard);
        transfer.setAmount(amount);
        transfer.setCreated_at(LocalDateTime.now());
        return transfer;
    }

    public List<Card> lockCards(Long fromCardId, Long toCardId) {
        List<Long> sortedIds = Stream.of(fromCardId, toCardId)
                .sorted()
                .collect(Collectors.toList());

        Card firstCard = cardRepository.findCardByIdWithPessimisticLock(sortedIds.get(0))
                .orElseThrow(() -> new CardNotFound("Card not found: " + sortedIds.get(0)));

        Card secondCard = cardRepository.findCardByIdWithPessimisticLock(sortedIds.get(1))
                .orElseThrow(() -> new CardNotFound("Card not found: " + sortedIds.get(1)));

        return fromCardId.equals(sortedIds.get(0)) ?
                Arrays.asList(firstCard, secondCard) : Arrays.asList(secondCard, firstCard);
    }

    private EntityConverter<Transfer, TransferDTO> getConverter() {
        return converterFactory.getConverter(Transfer.class, TransferDTO.class);
    }
}
