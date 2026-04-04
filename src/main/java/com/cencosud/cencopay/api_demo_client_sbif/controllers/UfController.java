package com.cencosud.cencopay.api_demo_client_sbif.controllers;

import com.cencosud.cencopay.api_demo_client_sbif.dto.UfTodayResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UfService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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
    @Operation(summary = "Obtiene valor del dia actual UF (Comisión Mercado Financiero)",
            description = "Consulta dia actual del diario oficial UF ajustado por IPC")
    @GetMapping("/today")
    public ResponseEntity<UfTodayResponse> getUfToday() {
        return ResponseEntity.ok(ufService.getUfToday());
    }

    /**
     *
     * @param year
     * @param month
     * @param day
     * @return
     */
    @Operation(summary = "Obtiene valor de la UF (Comisión Mercado Financiero)",
            description = "Consulta un dia en especifico del año, diario oficial UF ajustado por IPC")
    @GetMapping("/day-to-year")
    public ResponseEntity<UfTodayResponse> getUfDayToYear(
            @RequestParam String year,
            @RequestParam String month,
            @RequestParam String day)
    {

        return ResponseEntity.ok(ufService.getUfDayToYear(year,month,day));
    }
}
