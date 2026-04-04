package com.cencosud.cencopay.api_demo_client_sbif.services;

import com.cencosud.cencopay.api_demo_client_sbif.dto.UfTodayResponse;

public interface UfService {
    UfTodayResponse getUfToday();
    UfTodayResponse getUfDayToYear(String year, String month, String day);
}
