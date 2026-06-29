package com.badwallet.api.presentation.controller;

import com.badwallet.api.application.dto.response.ApiResponse;
import com.badwallet.api.application.dto.response.FactureResponse;
import com.badwallet.api.application.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/external")
@RequiredArgsConstructor
@Tag(name = "External Factures", description = "Proxy vers le payment-service")
public class ExternalFactureController {

    private final WalletService walletService;

    @GetMapping("/factures/{walletCode}/current")
    @Operation(summary = "Consulter les factures impayées du mois en cours")
    public ResponseEntity<ApiResponse<List<FactureResponse>>> getCurrentFactures(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {
        List<FactureResponse> factures = walletService.getCurrentFactures(walletCode, unite);
        return ResponseEntity.ok(ApiResponse.success(factures, "Factures du mois en cours"));
    }

    @GetMapping("/factures/{walletCode}/periode")
    @Operation(summary = "Consulter les factures sur une période")
    public ResponseEntity<ApiResponse<List<FactureResponse>>> getFacturesByPeriod(
            @PathVariable String walletCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<FactureResponse> factures = walletService.getFacturesByPeriod(walletCode, debut, fin);
        return ResponseEntity.ok(ApiResponse.success(factures, "Factures sur la période"));
    }
}
