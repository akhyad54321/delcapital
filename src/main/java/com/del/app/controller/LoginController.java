package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.exception.TokenNotExpiredException;
import com.del.app.request.LoginRequest;
import com.del.app.response.LoginResponse;
import com.del.app.security.JwtUtils;
import com.del.app.service.ILoginService;
import com.del.app.utils.ResponseEntityUtils;
import io.jsonwebtoken.impl.DefaultClaims;
import io.swagger.annotations.ApiImplicitParam;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

import static com.del.app.constants.SecurityMsgConstants.*;

@RestController
@RequestMapping("/v1/auth")
public class LoginController {

    private static final Logger logger = LogManager.getLogger(LoginController.class);

    @Autowired
    private ILoginService loginService;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest loginRequest) throws Exception {
        logger.info("LoginController - Inside login method");
        return loginService.login(loginRequest);
    }

    @GetMapping("/token/refresh")
    @ApiImplicitParam(name = "isRefreshToken", value = "Boolean", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class, example = "true")
    public LoginResponse refreshToken(HttpServletRequest request) {
        logger.info("LoginController - Inside refreshToken method");
        if (Boolean.FALSE.equals(jwtUtils.validateRefreshToken(request.getHeader(AUTHORIZATION)))) {
            DefaultClaims claims = (io.jsonwebtoken.impl.DefaultClaims) request.getAttribute(CLAIMS);
            Map<String, Object> expectedMap = jwtUtils.getMapFromIoJsonWebTokenClaims(claims);
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(jwtUtils.doGenerateRefreshToken(expectedMap));
            return loginResponse;
        } else throw new TokenNotExpiredException();
    }

    @PostMapping("/logout")
    public ResponseEntity<ResponseDTO> logout(HttpServletRequest request) {
        logger.info("LogoutController - Inside logout method");
        loginService.logout(request);
        return ResponseEntityUtils.get(null, LOGOUT_SUCCESSFULLY);
    }
}