package com.cencosud.cencopay.api_template_demo.services.impl;

import com.cencosud.cencopay.api_template_demo.dto.HelloOkResponse;
import com.cencosud.cencopay.api_template_demo.dto.HelloResponse;
import com.cencosud.cencopay.api_template_demo.dto.HelloTransactionRequest;
import com.cencosud.cencopay.api_template_demo.services.HelloService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class HelloServiceImpl implements HelloService {

    @Override
    public HelloResponse processTransaction(UUID transactionId, HelloTransactionRequest request) {
        var mensaje = "Transacción [%s] recibida para tarjeta %s (%s) por %s en %d cuotas"
                .formatted(transactionId, request.cardId(), request.cardType(), request.amount(), request.installments());

        return new HelloOkResponse(mensaje, "ok");
    }
}