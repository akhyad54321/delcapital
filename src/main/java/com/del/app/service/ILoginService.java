package com.del.app.service;

import com.del.app.request.LoginRequest;
import com.del.app.response.LoginResponse;

import javax.servlet.http.HttpServletRequest;

public interface ILoginService {
    LoginResponse login(LoginRequest loginRequest) throws Exception;

    void logout(HttpServletRequest request);
}
