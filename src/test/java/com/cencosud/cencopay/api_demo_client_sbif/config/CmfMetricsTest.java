package com.cencosud.cencopay.api_demo_client_sbif.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CmfMetricsTest {

    private SimpleMeterRegistry registry;
    private UfMetrics ufMetrics;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        ufMetrics = new UfMetrics(registry);
    }

    @Test
    void recordCall_incrementsUfApiCallsCounter() {
        ufMetrics.recordCall("UF");
        ufMetrics.recordCall("UF");

        Counter counter = registry.find("uf.api.calls").counter();
        assertThat(counter).isNotNull();
        assertThat(counter.count()).isEqualTo(2.0);
    }

    @Test
    void startTimer_returnsSample() {
        Timer.Sample sample = ufMetrics.startTimer();
        assertThat(sample).isNotNull();
    }

    @Test
    void constructor_registersMetrics() {
        assertThat(registry.find("uf.api.calls").counter()).isNotNull();
        assertThat(registry.find("uf.api.duration").timer()).isNotNull();
    }
}