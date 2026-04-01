package com.cencosud.cencopay.api_template_demo.dto;

/**
 * Sealed interface (Java 17+): solo Ok y Error son implementaciones válidas.
 * Garantiza exhaustividad en pattern matching al no poder agregar subtipos externos.
 */
public sealed interface HelloResponse permits HelloOkResponse, HelloErrorResponse {
}