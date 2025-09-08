package com.example.serviceexercises.wallet;

import com.example.serviceexercises.common.BusinessException;
import com.example.serviceexercises.common.ResourceNotFoundException;
import com.example.serviceexercises.wallet.dto.TransferRequest;
import com.example.serviceexercises.wallet.dto.TransferResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * WalletService:
 * - Handles money transfers between wallets.
 * - Enforces business rules (existence, balance validation).
 * - Ensures atomicity using @Transactional.
 */
@Service
public class WalletService {

    // Repository for performing persistence operations on Wallet entity
    private final WalletRepository repo;

    // Constructor-based injection (ensures immutability and testability)
    public WalletService(WalletRepository repo) {
        this.repo = repo;
    }

    /**
     * Perform a money transfer between two wallets.
     *
     * Flow:
     *  1. Load source and target wallets (fail if not found).
     *  2. Validate sufficient balance in source wallet.
     *  3. Debit source, credit target.
     *  4. Save both wallet states.
     *  5. Return transfer result.
     *
     * @param req TransferRequest containing source, target, and amount
     * @return TransferResponse with result status and updated balances
     */
    @Transactional // ensures atomicity: either both debit+credit succeed or rollback
    public TransferResponse transfer(TransferRequest req) {

        // 1. Load source wallet, throw exception if not found
        Wallet from = repo.findById(req.getFromWalletId())
                .orElseThrow(() -> new ResourceNotFoundException("Source wallet not found"));

        // 2. Load target wallet, throw exception if not found
        Wallet to = repo.findById(req.getToWalletId())
                .orElseThrow(() -> new ResourceNotFoundException("Target wallet not found"));

        // 3. Extract transfer amount
        BigDecimal amt = req.getAmount();

        // 4. Validate sufficient balance in source wallet
        if (from.getBalance().compareTo(amt) < 0) {
            throw new BusinessException("Insufficient balance");
        }

        // 5. Debit source wallet (subtract funds)
        from.debit(amt);

        // 6. Credit target wallet (add funds)
        to.credit(amt);

        // 7. Persist updated wallet balances in DB
        repo.save(from);
        repo.save(to);

        // 8. Build and return success response DTO
        return new TransferResponse(
                "SUCCESS",       // transfer status
                from.getBalance(), // updated source wallet balance
                to.getBalance()    // updated target wallet balance
        );
    }
}
