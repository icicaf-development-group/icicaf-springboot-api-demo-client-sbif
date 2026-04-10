package com.cencosud.cencopay.api_demo_client_sbif.services.impl;

import com.cencosud.cencopay.api_demo_client_sbif.client.CmfSbifClient;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfUfResponse;
import com.cencosud.cencopay.api_demo_client_sbif.dto.UfResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UfService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class UfServiceImpl implements UfService {

    private final CmfSbifClient cmfSbifClient;

    public UfServiceImpl(CmfSbifClient cmfSbifClient) {
        this.cmfSbifClient = cmfSbifClient;
    }

    @Override
    public UfResponse getUfToday() {
        var response = cmfSbifClient.getUfToday();
        var uf = extractFirst(response);
        return new UfResponse(uf.valor(), uf.fecha());
    }

    @Override
    @Cacheable(
            value = "uf",
            key = "T(String).format('%s-%02d-%02d', #year, T(Integer).parseInt(#month), T(Integer).parseInt(#day))",
            cacheManager = "ufCacheManager"
    )
    public UfResponse getUfDayToYear(String year, String month, String day) {
        var response = cmfSbifClient.getUfDayToYear(year, month, day);
        var uf = extractFirst(response);
        return new UfResponse(uf.valor(), uf.fecha());
    }

    private CmfUfResponse.UfValue extractFirst(CmfUfResponse response) {
        if (response.ufs() == null || response.ufs().isEmpty()) {
            throw new RuntimeException("CMF no retornó valores de UF");
        }
        return response.ufs().getFirst();
    }
}