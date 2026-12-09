package com.example.reno.filter;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// CHAIN OF RESPONSIBILITY: o veriga din lantul de filtre; logheaza, paseaza mai departe cu chain.doFilter
// si, la intoarcere, logheaza statusul si durata. @Component il inregistreaza automat in Spring Boot.
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        log.info("--> {} {}", method, uri);
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            log.info("<-- {} {} {} ({} ms)", method, uri, response.getStatus(), System.currentTimeMillis() - start);
        }
    }
}
