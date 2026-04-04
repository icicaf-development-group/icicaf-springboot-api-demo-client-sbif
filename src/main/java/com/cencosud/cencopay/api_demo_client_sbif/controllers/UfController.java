package com.cencosud.cencopay.api_demo_client_sbif.controllers;

import com.cencosud.cencopay.api_demo_client_sbif.dto.UfTodayResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UfService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/uf")
public class UfController {

    private final UfService ufService;

    public UfController(UfService ufService) {
        this.ufService = ufService;
    }

    /**
        Unidad de Fomento (UF): Índice oficial chileno que se ajusta por inflación diaria. Usado en:
            - Contratos (arriendos, créditos hipotecarios)
            - Salarios ajustados IPC
            - Precios bienes raíces
            - APIs financieras
        Uso: Calcular valor UF del día actual.
     */
    @Operation(summary = "Obtiene valor actual UF (Comisión Mercado Financiero)",
            description = "Valor diario oficial UF ajustado por IPC")
    @GetMapping("/today")
    public ResponseEntity<UfTodayResponse> getUfToday() {
        return ResponseEntity.ok(ufService.getUfToday());
    }
}
