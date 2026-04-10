package com.cencosud.cencopay.api_demo_client_sbif.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class UfMetrics {

    private final MeterRegistry registry;

    public UfMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void recordCall(String type) {
        Counter.builder("cmf.api.calls")
                .description("Llamadas totales API CMF")
                .tag("type", type)
                .register(registry)
                .increment();
    }

    public Timer.Sample startTimer() {
        return Timer.start(registry);
    }

    public void stopTimer(Timer.Sample sample, String type) {
        Timer.builder("cmf.api.duration")
                .description("Tiempo respuesta API CMF")
                .tag("type", type)
                .register(registry);

        sample.stop(
                registry.timer("cmf.api.duration", "type", type)
        );
    }
}