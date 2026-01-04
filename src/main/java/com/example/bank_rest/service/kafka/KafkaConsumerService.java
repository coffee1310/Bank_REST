package com.example.bank_rest.service.kafka;

import com.example.bank_rest.dto.TransferDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@Slf4j
@Service
public class KafkaConsumerService {

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "transactions", containerFactory = "singleFactory")
    public void consumeTransfer(String jsonMessage) {
        try {
            TransferDTO transferDTO = objectMapper.readValue(jsonMessage, TransferDTO.class);

        } catch (Exception e) {
            log.error("Failed to parse message: {}", jsonMessage, e);
        }
    }


}
