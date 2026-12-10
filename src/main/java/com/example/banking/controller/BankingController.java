
package com.example.banking.controller;

import com.example.banking.dto.*;
import com.example.banking.model.BankTransaction;
import com.example.banking.service.BankingService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/banking")
@CrossOrigin(origins = "*")
public class BankingController {

    private final BankingService bankingService;

    public BankingController(BankingService bankingService) {
        this.bankingService = bankingService;
    }


    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(bankingService.register(request));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        try {
            return ResponseEntity.ok(bankingService.login(request));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", ex.getMessage()));
        }
    }


    @GetMapping("/users/{userId}")
    public ResponseEntity<?> getUser(@PathVariable Long userId) {

        try {
            return ResponseEntity.ok(bankingService.getUser(userId));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
        }
    }


    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody AmountRequest request) {

        try {
            return ResponseEntity.ok(bankingService.deposit(request));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }


    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody AmountRequest request) {

        try {
            return ResponseEntity.ok(bankingService.withdraw(request));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }


    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequest request) {

        try {
            bankingService.transfer(request);
            return ResponseEntity.ok(Map.of("message", "Transfer successful."));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }


    @GetMapping("/users/{userId}/transactions")
    public ResponseEntity<?> transactions(@PathVariable Long userId) {

        try {
            List<BankTransaction> transactions = bankingService.getTransactions(userId);
            return ResponseEntity.ok(transactions);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
        }
    }


    @GetMapping("/users/{userId}/statement")
    public ResponseEntity<?> statement(@PathVariable Long userId) {

        try {
            List<BankTransaction> transactions = bankingService.getTransactions(userId);
            StringBuilder csv = new StringBuilder();
            csv.append("Transaction ID,Type,Amount,Related User ID,Date\n");

            for (BankTransaction transaction : transactions) {

                csv.append(transaction.getTransactionId()).append(',').append(transaction.getType()).append(',')
                        .append(transaction.getAmount()).append(',').append(transaction.getRelatedUserId() == null
                                ? "" : transaction.getRelatedUserId()).append(',').append(transaction.getTransactionDate())
                        .append('\n');
            }

            return ResponseEntity.ok().header(
                            HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=account-statement-"
                                    + userId + ".csv"
                    ).contentType(MediaType.parseMediaType("text/csv")).body(csv.toString());

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
        }
    }
}
