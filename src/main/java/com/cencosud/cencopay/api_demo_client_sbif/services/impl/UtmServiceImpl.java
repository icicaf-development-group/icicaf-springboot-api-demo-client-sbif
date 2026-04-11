package com.cencosud.cencopay.api_demo_client_sbif.services.impl;
import com.cencosud.cencopay.api_demo_client_sbif.client.CmfSbifClient;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfUtmResponse;
import com.cencosud.cencopay.api_demo_client_sbif.dto.UtmResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UtmService;
import org.springframework.stereotype.Service;

@Service
public class UtmServiceImpl implements UtmService {

    private final CmfSbifClient cmfSbifClient;

    public UtmServiceImpl(CmfSbifClient cmfSbifClient) {
        this.cmfSbifClient = cmfSbifClient;
    }

    @Override
    public UtmResponse getUtmToday() {
        var response = cmfSbifClient.getUtmToday();
        var utm = extractFirst(response);
       return new UtmResponse(utm.valor(), utm.fecha());
    }


    @Override
    public UtmResponse getUtmByMonthAndYear(String year, String month)  {

        var response = cmfSbifClient.getUtmByMonthAndYear(year, month);

        var utm = extractFirst(response);
        return new UtmResponse(utm.valor(), utm.fecha());
    }

    private CmfUtmResponse.UtmValue extractFirst(CmfUtmResponse response) {
        if (response.utm() == null || response.utm().isEmpty()) {
            throw new RuntimeException("CMF no retornó valores de UTM");
        }
        return response.utm().getFirst();
    }
}

