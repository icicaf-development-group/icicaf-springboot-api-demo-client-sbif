package com.cencosud.cencopay.api_demo_client_sbif.controllers;
// Realizo import de librerias o dependencias a ser utilizadas


import com.cencosud.cencopay.api_demo_client_sbif.dto.DolarResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.DolarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/dolar")


public class DolarController {


    private final DolarService dolarService;


    public DolarController(DolarService dolarService) {
        this.dolarService = dolarService;
    }


    @GetMapping("/usdHoy")
    public ResponseEntity<DolarResponse> obtenerDolarhoy() {
        return ResponseEntity.ok(dolarService.obtenerDolarhoy());
    }

    @GetMapping("/usdfecha")
    public ResponseEntity<DolarResponse> obtenerDolarEspecif(@RequestParam String anho,@RequestParam String mes,@RequestParam String dia){
        return ResponseEntity.ok(dolarService.obtenerDolarEspecif(anho, mes , dia));
    }
}
