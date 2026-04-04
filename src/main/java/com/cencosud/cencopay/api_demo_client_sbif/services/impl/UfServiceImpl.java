package com.cencosud.cencopay.api_demo_client_sbif.services.impl;

import com.cencosud.cencopay.api_demo_client_sbif.client.CmfSbifClient;
import com.cencosud.cencopay.api_demo_client_sbif.dto.UfTodayResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UfService;
import org.springframework.stereotype.Service;

@Service
public class UfServiceImpl implements UfService {

    private final CmfSbifClient cmfSbifClient;

    public UfServiceImpl(CmfSbifClient cmfSbifClient) {
        this.cmfSbifClient = cmfSbifClient;
    }

    @Override
    public UfTodayResponse getUfToday() {
        var response = cmfSbifClient.getUfToday();
        var uf = response.ufs().getFirst();
        return new UfTodayResponse(uf.valor(), uf.fecha());
    }
}
