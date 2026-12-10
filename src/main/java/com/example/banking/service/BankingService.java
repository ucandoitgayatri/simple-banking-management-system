package com.example.banking.service;

import com.example.banking.dto.*;
import com.example.banking.model.BankTransaction;
import com.example.banking.model.BankUser;
import com.example.banking.repository.TransactionRepository;
import com.example.banking.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BankingService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public BankingService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }


    public UserResponse register(RegisterRequest request) {

        if (request.getFullName() == null || request.getFullName().isBlank() || request.getEmail() == null
                || request.getEmail().isBlank() || request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Please fill in all registration fields.");
        }

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("This email is already registered.");
        }

        BankUser user = new BankUser();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(request.getPassword());
        user.setBalance(BigDecimal.ZERO);

        BankUser savedUser = userRepository.save(user);

        return new UserResponse(savedUser);
    }


    public UserResponse login(LoginRequest request) {

        if (request.getEmail() == null || request.getPassword() == null) {
            throw new IllegalArgumentException("Enter email and password.");
        }

        String email = request.getEmail().trim().toLowerCase();

        BankUser user = userRepository.findByEmail(email).orElseThrow(() ->
                new IllegalArgumentException("Invalid email or password."));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        return new UserResponse(user);
    }


    public UserResponse getUser(Long userId) {
        return new UserResponse(findUser(userId));
    }


    @Transactional
    public UserResponse deposit(AmountRequest request) {

        validateAmount(request.getAmount());
        BankUser user = findUser(request.getUserId());
        user.setBalance(user.getBalance().add(request.getAmount()));
        userRepository.save(user);


        saveTransaction(user.getUserId(), "DEPOSIT", request.getAmount(), null);

        return new UserResponse(user);
    }


    @Transactional
    public UserResponse withdraw(AmountRequest request) {

        validateAmount(request.getAmount());

        BankUser user = findUser(request.getUserId());

        if (user.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance.");
        }

        user.setBalance(user.getBalance().subtract(request.getAmount()));

        userRepository.save(user);

        saveTransaction(user.getUserId(), "WITHDRAWAL", request.getAmount(), null);

        return new UserResponse(user);
    }

    // Transfer money
    @Transactional
    public void transfer(TransferRequest request) {

        validateAmount(request.getAmount());

        if (request.getFromUserId() == null || request.getToUserId() == null
                || request.getFromUserId().equals(request.getToUserId())) {

            throw new IllegalArgumentException("Enter two different valid User IDs.");
        }

        BankUser sender = findUser(request.getFromUserId());
        BankUser receiver = findUser(request.getToUserId());

        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance.");
        }

        sender.setBalance(sender.getBalance().subtract(request.getAmount()));

        receiver.setBalance(receiver.getBalance().add(request.getAmount()));

        userRepository.save(sender);
        userRepository.save(receiver);


        saveTransaction(sender.getUserId(), "TRANSFER_SENT", request.getAmount(), receiver.getUserId());


        saveTransaction(receiver.getUserId(), "TRANSFER_RECEIVED", request.getAmount(), sender.getUserId());
    }


    public List<BankTransaction> getTransactions(Long userId) {

        findUser(userId);

        return transactionRepository.findByUserIdOrderByTransactionDateDesc(userId);
    }


    private BankUser findUser(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required.");
        }

        return userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found."));
    }


    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount can have at most two decimal places.");
        }
    }


    private void saveTransaction(Long userId, String type, BigDecimal amount, Long relatedUserId) {

        BankTransaction transaction = new BankTransaction();

        transaction.setUserId(userId);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setRelatedUserId(relatedUserId);

        transactionRepository.save(transaction);
    }
}