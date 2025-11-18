package com.example;

import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.GlobalOpenTelemetry;

public class HelloFunction {

    static {
        TelemetryConfig.init();
    }

    @FunctionName("HelloFunction")
    public HttpResponseMessage run(
        @HttpTrigger(name = "req", methods = {HttpMethod.GET}, authLevel = AuthorizationLevel.ANONYMOUS)
        HttpRequestMessage<String> request,
        final ExecutionContext context) {
//test
        Span span = GlobalOpenTelemetry.getTracer("azure-func-demo")
                .spanBuilder("HelloFunction.run")
                .startSpan();
        try {
            String name = request.getQueryParameters().getOrDefault("name", "world");
            context.getLogger().info("Processing request for: " + name);
            return request.createResponseBuilder(HttpStatus.OK)
                    .body("Hello, " + name + "!")
                    .build();
        } finally {
            span.end();
        }
    }
}
