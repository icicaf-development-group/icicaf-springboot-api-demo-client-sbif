package com.cencosud.cencopay.api_demo_client_sbif.controllers;

import com.cencosud.cencopay.api_demo_client_sbif.dto.UfResponse;
import com.cencosud.cencopay.api_demo_client_sbif.dto.UtmResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UtmService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/utm")
@Validated
public class UtmController {

    private final UtmService utmService;

    public UtmController(UtmService utmService) {
        this.utmService = utmService;
    }

    @Operation(summary = "Obtiene valor del dia actual UTM (Comisión Mercado Financiero)",
            description = "Consulta dia actual del diario oficial UTM ajustado por IPC")
    @GetMapping("/today")
    public ResponseEntity<UtmResponse> getUtmToday() {
        return ResponseEntity.ok(utmService.getUtmToday());
    }

}
