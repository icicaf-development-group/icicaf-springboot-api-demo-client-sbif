package com.cencosud.cencopay.api_template_demo.controllers;

import com.cencosud.cencopay.api_template_demo.dto.HelloErrorResponse;
import com.cencosud.cencopay.api_template_demo.dto.HelloOkResponse;
import com.cencosud.cencopay.api_template_demo.dto.HelloResponse;
import com.cencosud.cencopay.api_template_demo.dto.HelloTransactionRequest;
import com.cencosud.cencopay.api_template_demo.services.HelloService;
import io.opentelemetry.api.trace.Span;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ApiTemplateDemoController {

    private final HelloService helloService;

    public ApiTemplateDemoController(HelloService helloService) {
        this.helloService = helloService;
    }

    @PostMapping("/hello-transaction/{transactionId}")
    public ResponseEntity<HelloResponse> helloTransaction(
            @PathVariable UUID transactionId,
            @Valid @RequestBody HelloTransactionRequest request) {

        Span.current().setAttribute("transaction.id", transactionId.toString());

        var response = helloService.processTransaction(transactionId, request);

        return switch (response) {
            case HelloOkResponse ok     -> ResponseEntity.ok(ok);
            case HelloErrorResponse err -> ResponseEntity.internalServerError().body(err);
        };
    }
}