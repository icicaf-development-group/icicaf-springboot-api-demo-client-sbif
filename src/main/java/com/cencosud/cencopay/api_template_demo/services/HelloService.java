package com.cencosud.cencopay.api_template_demo.services;

import com.cencosud.cencopay.api_template_demo.dto.HelloTransactionRequest;
import com.cencosud.cencopay.api_template_demo.dto.HelloResponse;

import java.util.UUID;

public interface HelloService {
    HelloResponse processTransaction(UUID transactionId, HelloTransactionRequest request);
}
