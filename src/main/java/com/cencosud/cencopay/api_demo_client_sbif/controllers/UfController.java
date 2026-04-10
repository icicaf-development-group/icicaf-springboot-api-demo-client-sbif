package com.cencosud.cencopay.api_demo_client_sbif.controllers;

import com.cencosud.cencopay.api_demo_client_sbif.dto.UfResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UfService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/uf")
@Validated
public class UfController {

    private final UfService ufService;

    public UfController(UfService ufService) {
        this.ufService = ufService;
    }

    @Operation(summary = "Obtiene valor del dia actual UF (Comisión Mercado Financiero)",
            description = "Consulta dia actual del diario oficial UF ajustado por IPC")
    @GetMapping("/today")
    public ResponseEntity<UfResponse> getUfToday() {
        return ResponseEntity.ok(ufService.getUfToday());
    }

    @Operation(summary = "Obtiene valor de la UF (Comisión Mercado Financiero)",
            description = "Consulta un dia en especifico del año, diario oficial UF ajustado por IPC")
    @GetMapping("/day-to-year")
    public ResponseEntity<UfResponse> getUfDayToYear(
            @RequestParam @Pattern(regexp = "\\d{4}", message = "El año debe tener 4 dígitos") String year,
            @RequestParam @Pattern(regexp = "0[1-9]|1[0-2]", message = "El mes debe estar entre 01 y 12") String month,
            @RequestParam @Pattern(regexp = "0[1-9]|[12]\\d|3[01]", message = "El día debe estar entre 01 y 31") String day) {

        return ResponseEntity.ok(ufService.getUfDayToYear(year, month, day));
    }
}