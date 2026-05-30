package com.tulibreria.libreria.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class PaymentService {

    private final WebClient webClient;

    @Autowired
    public PaymentService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://analisis-sistema-backend-yqm9.onrender.com/api").build();
    }

    public Mono<Map> pagarConTarjeta(String cardNumber, String expirationDate, String securityCode, BigDecimal amount, String companyAccountNumber) {
        return webClient.post()
                .uri("/payments/card")
                .bodyValue(Map.of(
                        "card_number", cardNumber,
                        "expiration_date", expirationDate,
                        "security_code", securityCode,
                        "amount", amount,
                        "company_account_number", companyAccountNumber
                ))
                .retrieve()
                .bodyToMono(Map.class);
    }

    public Mono<Map> pagarConCuenta(String accountNumber, String securityPin, BigDecimal amount, String companyAccountNumber) {
        return webClient.post()
                .uri("/payments/account")
                .bodyValue(Map.of(
                        "account_number", accountNumber,
                        "security_pin", securityPin,
                        "amount", amount,
                        "company_account_number", companyAccountNumber
                ))
                .retrieve()
                .bodyToMono(Map.class);
    }
}
