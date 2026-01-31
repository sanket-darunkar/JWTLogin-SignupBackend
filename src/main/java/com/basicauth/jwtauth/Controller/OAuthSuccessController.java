package com.basicauth.jwtauth.Controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class OAuthSuccessController {

    @GetMapping("/oauth2/success")
    public void oauthSuccess(HttpServletResponse response) throws IOException {
        response.sendRedirect("http://localhost:3000/oauth-success");
    }
}