package com.example.healthcaresystem.JWT;

import io.jsonwebtoken.io.Decoders;
import org.springframework.stereotype.Service;

import java.security.Key;

@Service
public class JwtService {

    //all these attributes have default values i specified them in properties

    private String secretKey;
    //this key is used to sign and validate jwts

    private long jwtExpiration;
    //how long we are accessing te normal token

    private long refreshExpiration;
    //when we refresh how long for?




    private Key getSignInKey(){
        byte[] keyBytes= Decoders.BASE64.decode(this.secretKey);
    }







}
