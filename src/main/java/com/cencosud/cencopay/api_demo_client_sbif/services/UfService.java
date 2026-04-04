package com.cencosud.cencopay.api_demo_client_sbif.services;

import com.cencosud.cencopay.api_demo_client_sbif.dto.UfResponse;

public interface UfService {
    UfResponse getUfToday();
    UfResponse getUfDayToYear(String year, String month, String day);
}
