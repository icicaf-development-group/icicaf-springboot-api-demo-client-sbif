package com.cencosud.cencopay.api_demo_client_sbif.services;

import com.cencosud.cencopay.api_demo_client_sbif.dto.DolarResponse;

public interface DolarService {
    DolarResponse obtenerDolarhoy();
    DolarResponse obtenerDolarEspecif(String year, String month, String day);
}
