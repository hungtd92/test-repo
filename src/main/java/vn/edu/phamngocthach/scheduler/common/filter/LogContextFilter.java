package vn.edu.phamngocthach.scheduler.common.filter;

import vn.edu.phamngocthach.scheduler.common.context.LogContext;
import io.opentelemetry.api.trace.Span;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
public class LogContextFilter implements Filter {

    public static final String HEADER_REQUEST_ID = "x-request-id";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Lấy requestId từ header hoặc sinh mới
        String requestId = Optional.ofNullable(httpRequest.getHeader(HEADER_REQUEST_ID))
                .orElse(UUID.randomUUID().toString());

        // Lấy traceId từ OpenTelemetry
        String traceId = Span.current().getSpanContext().getTraceId();

        // Gán vào LogContext
        LogContext.set(requestId, traceId);

        try {
            chain.doFilter(request, response);
        } finally {
            LogContext.clear(); // tránh leak ThreadLocal
        }
    }
}

