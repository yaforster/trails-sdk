package io.github.yaforster.trails.adapter.api.rest;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;

/** Preserves original SDK path scope through servlet error dispatch without altering other transports. */
public final class TrailsRestErrorDispatchFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        Object original = httpRequest.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        if (original instanceof String originalPath && isSdkPath(httpRequest, originalPath)) {
            Object statusValue = httpRequest.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
            HttpStatus status = statusValue instanceof Integer code ? HttpStatus.resolve(code) : null;
            RestProblems.writeFailure((HttpServletResponse) response,
                    status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status);
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean isSdkPath(HttpServletRequest request, String originalPath) {
        String context = request.getContextPath();
        if (!originalPath.startsWith(context)) {
            return false;
        }
        String path = originalPath.substring(context.length());
        return path.startsWith("/api/") || path.startsWith("/user/");
    }
}
