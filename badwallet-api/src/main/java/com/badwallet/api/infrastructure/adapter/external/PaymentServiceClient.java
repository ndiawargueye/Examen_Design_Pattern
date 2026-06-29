package com.badwallet.api.infrastructure.adapter.external;

import com.badwallet.api.application.dto.response.FactureResponse;
import com.badwallet.api.application.dto.response.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Adapter Pattern - Client Feign vers payment-service
 */
@FeignClient(name = "payment-service", url = "${payment.service.url:http://localhost:8081}")
public interface PaymentServiceClient {

    @GetMapping("/api/factures/{walletCode}/current")
    List<FactureResponse> getCurrentFactures(
            @PathVariable("walletCode") String walletCode,
            @RequestParam(value = "unite", required = false) String unite);

    @GetMapping("/api/factures/{walletCode}/periode")
    List<FactureResponse> getFacturesByPeriod(
            @PathVariable("walletCode") String walletCode,
            @RequestParam("debut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin);

    @PostMapping("/api/payments/process")
    PaymentResponse processPayment(
            @RequestParam("walletCode") String walletCode,
            @RequestParam("serviceName") String serviceName,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("factureRef") String factureRef);
}
