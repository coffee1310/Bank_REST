package com.example.bank_rest.controller;

import com.example.bank_rest.dto.TransferDTO;
import com.example.bank_rest.service.transfer.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/transfer")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    public ResponseEntity<?> createTransfer(@RequestBody TransferDTO transferDTO) {
        TransferDTO transfer = transferService.processTransfer(transferDTO);
        return new ResponseEntity<>(transfer, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTransfer(@PathVariable Long id) {
        TransferDTO transfer = transferService.getTransfer(id);
        return new ResponseEntity<>(transfer, HttpStatus.OK);
    }
}
