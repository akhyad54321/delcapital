package com.del.app.security;


import com.del.app.entity.AccessToken;
import com.del.app.exception.UnAuthorizedException;
import com.del.app.properties.JwtProperties;
import com.del.app.repository.AccessTokenRepository;
import com.del.app.request.TokenRequest;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.impl.DefaultClaims;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.del.app.constants.SecurityMsgConstants.*;


@Slf4j
@Component
@EnableConfigurationProperties(JwtProperties.class)
@AllArgsConstructor
public class JwtUtils extends UserServiceUtils {

    private final JwtProperties jwtProperties;

    @Autowired
    private AccessTokenRepository accessTokenRepository;

    public Claims getAllClaimsFromToken(String token) {
        Claims claims = Jwts.parser().setSigningKey(jwtProperties.getSecretKey()).parseClaimsJws(token).getBody();
        return claims;
    }

    public String getClaimFromToken(String token, String key) {
        Claims claims = Jwts.parser().setSigningKey(jwtProperties.getSecretKey()).parseClaimsJws(token).getBody();
        if (claims.containsKey(key))
            return claims.get(key).toString();
        return null;
    }

    public Map<String, Object> getMapFromIoJsonWebTokenClaims(DefaultClaims claims) {
        Map<String, Object> expectedMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : claims.entrySet()) {
            expectedMap.put(entry.getKey(), entry.getValue());
        }
        return expectedMap;
    }

    public Boolean validateToken(String token) {

        try {
            Optional<AccessToken> optionalAccessToken = accessTokenRepository.findByTokenAndIsValid(token,Boolean.FALSE);
            if (optionalAccessToken.isEmpty()) {
                Jwts.parser().setSigningKey(jwtProperties.getSecretKey()).parseClaimsJws(token);

                isUserValid(Long.valueOf(getClaimFromToken(token, CLAIM_USERID)));
                return true;
            }

            throw new UnAuthorizedException();
        } catch (Exception ex) {
            AccessToken accessToken = new AccessToken(token,Boolean.FALSE);
            accessTokenRepository.save(accessToken);
            throw ex;
        }
    }

    public String generateToken(TokenRequest tokenRequest) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_USERID, tokenRequest.getUserId());
        claims.put(CLAIM_USER_ROLE_ID, tokenRequest.getUserRoleId());
        claims.put(CLAIM_EMAIL, tokenRequest.getEmail());
        claims.put(CLAIM_FULLNAME, tokenRequest.getName());
        claims.put(CLAIM_USERNAME, tokenRequest.getUsername());
        claims.put(CLAIM_AUTHORITIES, tokenRequest.getAuthority());
        claims.put(CLAIM_ROLE_ID, tokenRequest.getRoleId());


        return BEARER + Jwts.builder().setClaims(claims).setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getExpiryTime()))
                .signWith(SignatureAlgorithm.HS512, jwtProperties.getSecretKey()).compact();
    }

    public String doGenerateRefreshToken(Map<String, Object> claims) {
        return BEARER + Jwts.builder().setClaims(claims).setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getRefreshExpiryTime()))
                .signWith(SignatureAlgorithm.HS512, jwtProperties.getSecretKey()).compact();
    }

    public Boolean validateRefreshToken(String token) {
        String jwtToken = token.substring(7);
        try {
            return validateToken(jwtToken);
        } catch (ExpiredJwtException ex) {
            return false;
        }
    }



}
