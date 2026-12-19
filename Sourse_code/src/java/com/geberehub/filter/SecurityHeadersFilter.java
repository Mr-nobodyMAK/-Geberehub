package com.geberehub.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Enforces UTF-8 character encoding and baseline HTTP security headers.
 */
public class SecurityHeadersFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");

        if (res instanceof HttpServletResponse) {
            HttpServletResponse httpRes = (HttpServletResponse) res;
            httpRes.setHeader("X-Content-Type-Options", "nosniff");
            httpRes.setHeader("X-Frame-Options", "SAMEORIGIN");
            httpRes.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        }

        if (req instanceof HttpServletRequest) {
            HttpServletRequest httpReq = (HttpServletRequest) req;
            String uri = httpReq.getRequestURI();
            if (uri != null && (uri.contains("/admin/") || uri.contains("/farmer/") || uri.contains("/buyer/"))) {
                HttpServletResponse httpRes = (HttpServletResponse) res;
                httpRes.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
                httpRes.setHeader("Pragma", "no-cache");
                httpRes.setDateHeader("Expires", 0);
            }
        }

        chain.doFilter(req, res);
    }
}
