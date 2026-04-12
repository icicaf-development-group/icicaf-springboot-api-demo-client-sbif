package com.cencosud.cencopay.api_demo_client_sbif.services.impl;




import com.cencosud.cencopay.api_demo_client_sbif.client.CmfSbifClient;
import com.cencosud.cencopay.api_demo_client_sbif.dto.DolarResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.DolarService;
import org.springframework.stereotype.Service;


@Service
public class DolarServiceImple implements DolarService {


    private final CmfSbifClient cmfSbifClient;


    public DolarServiceImple(CmfSbifClient cmfSbifClient) {
        this.cmfSbifClient = cmfSbifClient;
    }


    @Override
    public DolarResponse obtenerDolarhoy() {
        var response = cmfSbifClient.obtenerDolarhoy();
        var dolar = response.dolar().getFirst();
        return new DolarResponse(dolar.valordolar(), dolar.fechadolar());
    }


    @Override
    public DolarResponse obtenerDolarEspecif(String anho, String mes, String dia){
        var response = cmfSbifClient.obtenerDolarEspecif(anho,mes,dia);
        var dolar = response.dolar().getFirst();
        return new DolarResponse(dolar.valordolar(), dolar.fechadolar());


    }
}
