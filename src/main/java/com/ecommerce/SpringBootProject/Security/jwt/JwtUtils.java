package com.ecommerce.SpringBootProject.Security.jwt;

import com.ecommerce.SpringBootProject.Security.Services.UserDetailsIMpl;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    @Value("${spring.app.jwtExpirationInMs}")
    private int jwtExpirationInMs;

    @Value("${spring.app.jwtsecret}")
    private  String jwtsecret;

    @Value("${spring.app.jwtCookieName}")
    private String jwtCookie;

    //logger just to debug
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    //get jwt from header
//    public String getJwtFromHeader(HttpServletRequest request){
//        String bearer = request.getHeader("Authorization"); //
//        logger.debug("Authorization token {}",bearer);
//        if(bearer!=null && bearer.startsWith("Bearer ")){
//            return bearer.substring(7);
//        }
//        return null;
//    }

    public String getJwtFromCookies(HttpServletRequest request){
        Cookie cookie = WebUtils.getCookie(request,jwtCookie);
        if(cookie!=null){
            return cookie.getValue();
        }else{
            return null;
        }
    }

    public ResponseCookie genrateJwtCookie(UserDetailsIMpl userPrincipal){
        String jwt = generateTokenFromUsername(userPrincipal.getUsername());
        ResponseCookie cookie = ResponseCookie.from(jwtCookie,jwt)
                .path("/api")
                .maxAge(24*60*60)
                .httpOnly(false).build();
        return cookie;
    }

    public ResponseCookie getCleanJwtCookie(){
        ResponseCookie cookie = ResponseCookie.from(jwtCookie,null)
                .path("/api").build();
        return cookie;
    }

    //generate token from username
    public String  generateTokenFromUsername(String username){
        return Jwts.builder().subject(username).issuedAt(new Date())
                .expiration(new Date(new Date().getTime()+jwtExpirationInMs)).signWith(key()).compact();
    }

    //getting username from jwt token
    public String getUsernameFromToken(String token){
        return Jwts.parser().verifyWith((SecretKey) key()).build().parseSignedClaims(token).getPayload().getSubject();
    }

//    generate signing key
        public Key key(){
            return Keys.hmacShaKeyFor(
                    Decoders.BASE64.decode(jwtsecret)
            );
        }

        //validate the jwt token
    public boolean validateJwtToken(String authToken){
        try {
            System.out.println("validate");
            Jwts.parser().verifyWith((SecretKey) key()).build().parseSignedClaims(authToken);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("INvalidJwttoken: {}",e.getMessage());
        }catch (ExpiredJwtException e) {
            logger.error("TOKEN WAS EXPIRED AND TRY TO LOGIN AGAIN: {}",e.getMessage());
        }catch (UnsupportedJwtException e) {
            logger.error("TOKEN WAS UNSUPPORTED: {}",e.getMessage());
        }catch (IllegalArgumentException e) {
            logger.error("NULL OR EMPTY TOKEN: {}",e.getMessage());
        } catch (JwtException e) {
            logger.error("JWT TOKEN ERROR: {}",e.getMessage());
        }
        return false;
    }


}
