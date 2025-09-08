package com.example.serviceexercises.wallet;

import com.example.serviceexercises.common.ApiResponse;
import com.example.serviceexercises.wallet.dto.TransferRequest;
import com.example.serviceexercises.wallet.dto.TransferResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * WalletController - thin, delegates to WalletService.
 */
@RestController
@RequestMapping("/api/wallets")
public class WalletController {
    private final WalletService service;

    public WalletController(WalletService service) {
        this.service = service;
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(@Valid @RequestBody TransferRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(service.transfer(req)));
    }
}
