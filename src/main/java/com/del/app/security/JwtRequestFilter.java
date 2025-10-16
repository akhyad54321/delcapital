package com.del.app.security;


import com.del.app.exception.UnAuthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.*;

@Component
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private SpringSecurityUserUtils springSecurityUserUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        if (skipAuth(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        final String requestTokenHeader = request.getHeader(AUTHORIZATION);

        if (Objects.isNull(requestTokenHeader))
            throw new UnAuthorizedException();

        String email = null;
        String jwtToken;

        if (requestTokenHeader != null && requestTokenHeader.startsWith(BEARER)) {
            jwtToken = requestTokenHeader.substring(7);
            try {
                Claims claims = jwtUtils.getAllClaimsFromToken(jwtToken);
                email = claims.get(EMAIL).toString();
            } catch (IllegalArgumentException e) {
                log.error(ERROR_UNABLE_TO_GET_TOKEN);
            } catch (ExpiredJwtException e) {
                String isRefreshToken = request.getHeader(HEADER_IS_REFRESH_TOKEN);
                String requestURL = request.getRequestURL().toString();
                if (isRefreshToken != null && isRefreshToken.equals(TRUE) && requestURL.contains(URL_REFRESH_TOKEN))
                    allowForRefreshToken(e, request);
                else request.setAttribute(EXCEPTION, e);
                log.error(ERROR_TOKEN_HAS_EXPIRED);
            } catch (Exception e) {
                throw new UnAuthorizedException();
            }
        } else throw new UnAuthorizedException();

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = springSecurityUserUtils.loadUserByUsername(jwtToken);
            if (jwtUtils.validateToken(jwtToken)) {
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            } else throw new UnAuthorizedException();
        }

        filterChain.doFilter(request, response);
    }

    private void allowForRefreshToken(ExpiredJwtException ex, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(null, null, null);
        SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
        request.setAttribute(CLAIMS, ex.getClaims());
    }

    private Boolean skipAuth(String requestUri) {
        if (requestUri.contains(FILTER_LOGIN_URL) || requestUri.contains(FILTER_SWAGGER_URL) || requestUri.contains(FILTER_SWAGGER_API_DOCS_URL)
                || requestUri.contains(FILTER_VALIDATE_OTP)||requestUri.contains(FILTER_URL_VALIDATE_OTP_FOR_SUPERADMIN) || requestUri.contains(FILTER_FORGOT_PASSWORD_URL) || requestUri.contains(FILTER_FORGOT_PASSWORD_SUPERADMIN_URL) ||requestUri.contains(FILTER_VALIDATE_SMS_OTP)||requestUri.contains(FILTER_RESEND_SMS_OTP))
            return Boolean.TRUE;
        return Boolean.FALSE;
    }
}
