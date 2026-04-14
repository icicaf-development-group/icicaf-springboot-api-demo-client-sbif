package com.cencosud.cencopay.api_demo_client_sbif.exception;

import com.cencosud.cencopay.api_demo_client_sbif.controllers.DolarController;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfDolarResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = DolarController.class)
public class DolarExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<CmfDolarResponse.DolarError> handleIllegalArgument(IllegalArgumentException ex) {
        var error = new CmfDolarResponse.DolarError(
                HttpStatus.BAD_REQUEST.value(),
                400,
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<CmfDolarResponse.DolarError> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CmfDolarResponse.DolarError(500, 500, "Error en Dólar: " + ex.getMessage()));
    }
}
