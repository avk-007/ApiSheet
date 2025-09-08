package com.example.serviceexercises.wallet;

import com.example.serviceexercises.common.BusinessException;
import com.example.serviceexercises.wallet.dto.TransferRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class WalletServiceTest {
    private WalletRepository repo;
    private WalletService service;

    @BeforeEach
    void setup() {
        repo = Mockito.mock(WalletRepository.class);
        service = new WalletService(repo);
    }

    @Test
    void successfulTransfer() {
        Wallet from = new Wallet();
        from.setId(1L);
        from.setBalance(BigDecimal.valueOf(100));
        Wallet to = new Wallet();
        to.setId(2L);
        to.setBalance(BigDecimal.valueOf(50));
        when(repo.findById(1L)).thenReturn(Optional.of(from));
        when(repo.findById(2L)).thenReturn(Optional.of(to));
        TransferRequest req = new TransferRequest();
        req.setFromWalletId(1L);
        req.setToWalletId(2L);
        req.setAmount(BigDecimal.valueOf(30));
        var resp = service.transfer(req);
        assertEquals("SUCCESS", resp.getMessage());
        assertEquals(BigDecimal.valueOf(70), resp.getFromBalance());
        assertEquals(BigDecimal.valueOf(80), resp.getToBalance());
        verify(repo, times(2)).save(any(Wallet.class));
    }

    @Test
    void insufficientBalance() {
        Wallet from = new Wallet();
        from.setId(1L);
        from.setBalance(BigDecimal.valueOf(10));
        when(repo.findById(1L)).thenReturn(Optional.of(from));
        when(repo.findById(2L)).thenReturn(Optional.of(new Wallet()));
        TransferRequest req = new TransferRequest();
        req.setFromWalletId(1L);
        req.setToWalletId(2L);
        req.setAmount(BigDecimal.valueOf(20));
        assertThrows(BusinessException.class, () -> service.transfer(req));
    }
}
