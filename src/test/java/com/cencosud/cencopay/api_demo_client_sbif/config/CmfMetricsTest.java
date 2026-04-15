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

        Counter counter = registry.find("cmf.api.calls").counter();
        assertThat(counter).isNotNull();
        assertThat(counter.count()).isEqualTo(2.0);
    }

    @Test
    void startTimer_returnsSample() {
        Timer.Sample sample = ufMetrics.startTimer();
        assertThat(sample).isNotNull();
    }

    @Test
    void stopTimer_recordsDurationForType() {
        Timer.Sample sample = ufMetrics.startTimer();
        ufMetrics.stopTimer(sample, "UF");

        assertThat(registry.find("cmf.api.duration").tag("type", "UF").timer()).isNotNull();
        assertThat(registry.find("cmf.api.duration").tag("type", "UF").timer().count()).isEqualTo(1);
    }
}