package com.cencosud.cencopay.api_demo_client_sbif.filter;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.context.propagation.TextMapGetter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class TraceFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TraceFilter.class);

    private static final TextMapGetter<HttpServletRequest> GETTER = new TextMapGetter<>() {
        @Override
        public Iterable<String> keys(HttpServletRequest carrier) {
            return Collections.list(carrier.getHeaderNames());
        }

        @Override
        public String get(HttpServletRequest carrier, String key) {
            return carrier.getHeader(key);
        }
    };

    private final OpenTelemetry openTelemetry;

    public TraceFilter(OpenTelemetry openTelemetry) {
        this.openTelemetry = openTelemetry;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Context parentContext = openTelemetry.getPropagators()
                .getTextMapPropagator()
                .extract(Context.current(), request, GETTER);

        Tracer tracer = openTelemetry.getTracer("api-demo-client-sbif");

        Span span = tracer.spanBuilder(request.getMethod() + " " + request.getRequestURI())
                .setParent(parentContext)
                .setSpanKind(SpanKind.SERVER)
                .startSpan();

        try (Scope ignored = span.makeCurrent()) {
            SpanContext spanContext = span.getSpanContext();
            String traceId = spanContext.getTraceId();
            String spanId  = spanContext.getSpanId();

            MDC.put("traceId", traceId);
            MDC.put("spanId", spanId);

            // W3C Trace Context standard
            response.setHeader("traceparent",
                    "00-" + traceId + "-" + spanId + "-" + spanContext.getTraceFlags().asHex());
            // Alias conveniente para búsqueda en logs
            response.setHeader("X-Trace-Id", traceId);

            long start = System.currentTimeMillis();
            log.debug("--> {} {}", request.getMethod(), request.getRequestURI());

            filterChain.doFilter(request, response);

            log.debug("<-- {} {} | status={} | {}ms",
                    request.getMethod(), request.getRequestURI(),
                    response.getStatus(), System.currentTimeMillis() - start);

        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(StatusCode.ERROR, e.getMessage());
            log.error("<-- {} {} | ERROR: {}", request.getMethod(), request.getRequestURI(), e.getMessage());
            throw e;
        } finally {
            span.end();
            MDC.remove("traceId");
            MDC.remove("spanId");
        }
    }
}