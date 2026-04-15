package com.cencosud.cencopay.api_demo_client_sbif.controllers;
import com.cencosud.cencopay.api_demo_client_sbif.dto.UtmResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UtmService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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


    @Operation(
            summary = "Obtiene valor de la UTM por mes ¡IMPORTANTE! Valor de la UTM se mantiene durante todo el mes  (CMF)",
            description = "Consulta UTM para un mes y año específico"
    )
    @GetMapping("/year-and-month")
    public ResponseEntity<UtmResponse> getUtmByMonthAndYear(

            @RequestParam
            @Pattern(regexp = "\\d{4}", message = "El año debe tener 4 dígitos")
            String year,

            @RequestParam
            @Pattern(regexp = "0[1-9]|1[0-2]", message = "El mes debe estar entre 01 y 12")
            String month
    ) {

        return ResponseEntity.ok(
                utmService.getUtmByMonthAndYear(year, month)

        );
    }
}
