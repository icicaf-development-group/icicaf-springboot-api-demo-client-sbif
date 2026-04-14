package com.cencosud.cencopay.api_demo_client_sbif.controllers;
// Realizo import de librerias o dependencias a ser utilizadas

import com.cencosud.cencopay.api_demo_client_sbif.dto.DolarResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.DolarService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usd")
@Validated

public class DolarController {

    private final DolarService dolarService;

    public DolarController(DolarService dolarService) {
        this.dolarService = dolarService;
    }

    @Operation(summary = "Obtiene el valor del dia para el dolar basado en CMF(Comisión Mercado Financiero)",
            description = "Corresponde al valor calculado para cada dia habil por el Banco Central de Chile")
    @GetMapping("/usd-Today")
    public ResponseEntity<DolarResponse> obtenerDolarhoy() {
        return ResponseEntity.ok(dolarService.obtenerDolarhoy());
    }

    @GetMapping("/day-to-year")
    public ResponseEntity<DolarResponse> obtenerDolarEspecif(
            @RequestParam @Size (min = 4, max = 4, message = "El año debe tener 4 dígitos") String year,
            @RequestParam @Pattern(regexp = "\\d{2}", message = "El mes debe estar dentro 1 y 12") String month,
            @RequestParam @Pattern(regexp = "\\d{2}", message = "El dia debe estar dentro 1 y 31") String day){
        return ResponseEntity.ok(dolarService.obtenerDolarEspecif(year, month , day));
    }
}
