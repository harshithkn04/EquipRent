package com.equiprent.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.net.URI;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {
    private final Map<String,Window> windows=new HashMap<>();
    private final Clock clock;
    private final JsonMapper json;
    private final int limit;
    private final boolean enabled;
    public AuthRateLimitFilter(Clock clock,JsonMapper json,
            @Value("${equiprent.auth.rate-limit.enabled:true}") boolean enabled,
            @Value("${equiprent.auth.rate-limit.per-minute:30}") int limit) {
        this.clock=clock;this.json=json;this.enabled=enabled;this.limit=Math.max(1,limit);
    }
    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        String path=request.getRequestURI().substring(request.getContextPath().length());
        return !enabled || !("POST".equals(request.getMethod()) && path.startsWith("/api/v1/auth/")
                || "PATCH".equals(request.getMethod()) && path.equals("/api/v1/users/me/password"));
    }
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
            throws ServletException,IOException {
        if(allow(req.getRemoteAddr())) { chain.doFilter(req,res); return; }
        ProblemDetail problem=ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS,"Too many requests. Try again later.");
        problem.setType(URI.create("about:blank"));
        problem.setInstance(URI.create(req.getRequestURI()));
        res.setStatus(429);res.setHeader("Retry-After","60");res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        res.getWriter().write(json.writeValueAsString(problem));
    }
    synchronized boolean allow(String ip) {
        long minute=clock.instant().getEpochSecond()/60;
        if(windows.size()>=10_000) windows.entrySet().removeIf(e->e.getValue().minute()!=minute);
        Window old=windows.get(ip);
        if(old==null || old.minute()!=minute) {
            if(old==null && windows.size()>=10_000)return false;
            windows.put(ip,new Window(minute,1));return true;
        }
        if(old.count()>=limit)return false;
        windows.put(ip,new Window(minute,old.count()+1));return true;
    }
    private record Window(long minute,int count) {}
}
