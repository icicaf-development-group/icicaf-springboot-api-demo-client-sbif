package com.cencosud.cencopay.api_demo_client_sbif.services;

import com.cencosud.cencopay.api_demo_client_sbif.dto.UtmResponse;

public interface UtmService {
    UtmResponse getUtmToday();
    UtmResponse getUtmByMonthAndYear(String year, String month);

}
