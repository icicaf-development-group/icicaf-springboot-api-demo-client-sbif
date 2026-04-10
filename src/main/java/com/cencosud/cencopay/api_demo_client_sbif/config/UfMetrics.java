package com.cencosud.cencopay.api_demo_client_sbif.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class UfMetrics {
    private final MeterRegistry registry;
    private final Counter ufCalls;
    private final Timer ufTimer;

    public UfMetrics(MeterRegistry registry) {
        this.registry = registry;
        this.ufCalls = Counter.builder("uf.api.calls")
                .description("Llamadas totales API CMF UF")
                .register(registry);
        this.ufTimer = Timer.builder("uf.api.duration")
                .description("Tiempo respuesta CMF UF")
                .register(registry);
    }

    public void recordCall() {
        ufCalls.increment();
    }

    public Timer.Sample startTimer() {
        return Timer.start(registry);
    }

    public void stopTimer(Timer.Sample sample) {
        sample.stop(ufTimer);
    }
}