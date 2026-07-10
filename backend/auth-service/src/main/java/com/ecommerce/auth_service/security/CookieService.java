package com.ecommerce.auth_service.security;


import jakarta.servlet.http.Cookie;
import org.springframework.stereotype.Service;


@Service
public class CookieService {

    public Cookie createRefreshTokenCookie(
            String refreshToken
    ){

        Cookie cookie =
                new Cookie(
                    "refresh_token",
                    refreshToken
                );


        cookie.setHttpOnly(true);

        // false en desarrollo
        // true cuando exista HTTPS
        cookie.setSecure(false);

        cookie.setPath("/auth");

        cookie.setMaxAge(
                7 * 24 * 60 * 60
        );

        cookie.setAttribute("SameSite", "Strict");

        return cookie;

    }


    public Cookie deleteRefreshTokenCookie(){

        Cookie cookie =
                new Cookie(
                    "refresh_token",
                    ""
                );

        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/auth");
        cookie.setMaxAge(0);


        return cookie;

    }

}