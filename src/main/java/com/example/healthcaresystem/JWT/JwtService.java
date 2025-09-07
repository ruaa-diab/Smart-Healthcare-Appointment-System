package com.example.healthcaresystem.JWT;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    //all these attributes have default values i specified them in properties

    private String secretKey;
    //this key is used to sign and validate jwts

    private long jwtExpiration;
    //how long we are accessing te normal token

    private long refreshExpiration;
    //when we refresh how long for?




    //this method give us a key both signs and validates JWTs.
    private Key getSignInKey(){

        byte[] keyBytes= Decoders.BASE64.decode(this.secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private String buildToken(Map<String,Object> extraClaims, UserDetails userDetails,long expiration){
        return Jwts.builder()
                .setClaims(extraClaims)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+expiration))
                .signWith(this.getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    //now after we build it and included extra claims just in case we can go and generate it either with extra claims or not



    public String generateToken(Map<String,Object> extraClaims,UserDetails userDetails){
        return this.buildToken(extraClaims,userDetails,this.jwtExpiration);
    }

    //here we used the method before or we can use the build method and just pass the jwt expiration.
    public String generateToken(UserDetails userDetails){
        return this.generateToken(new HashMap<>(),userDetails);
    }
    public String generateRefreshToken(UserDetails userDetails){
        return this.buildToken(new HashMap<>(),userDetails,this.refreshExpiration);


    }

    // the system will make new tokens and use the extract and validate the coming ones .
    private Claims extractClaims(String token){
        return Jwts
                .parserBuilder()
                .setSigningKey(this.getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }



    //so this method to get specific thing i want like for example username
    public <T> T extractClaim(String token, Function<Claims,T> claimsResolver){
        final Claims claims =this.extractClaims(token);
        return claimsResolver.apply(claims);
    }



    public String extractUserName(String token){
        return this.extractClaim(token,Claims::getSubject);

    }
    //now a method to extract expiration date
    private Date extractExpiration(String token){
        return this.extractClaim(token,Claims::getExpiration);
    }

    //now two methods left
    //one to check if the token recivied is expired

    private boolean isTokenExpired(String token ){
        return this.extractExpiration(token).before(new Date());
        //the new date here is by default the time right befor the method is called and done

    }



    //and the second method is to check if it is valid
    //and we put in it the first one
    public  boolean isTokenValid(String token,UserDetails userDetails){
        final String username=this.extractUserName(token);
        return (username.equals(userDetails.getUsername()))&&!isTokenExpired(token );

    }









}
