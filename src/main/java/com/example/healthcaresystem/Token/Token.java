package com.example.healthcaresystem.Token;


import com.example.healthcaresystem.User.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Token {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true,length =2000)
    private String token;
    //the token has to be unique because it has payload/signature/header
    private boolean revoked;
    //so i cancheck if the user is donr with this token or logged out or basically done using it
    private boolean expired;


    @ManyToOne(fetch = FetchType.LAZY)
    //so here i am basically saying u dont have to bring the username of the ser everytime just when we need it.
   @JoinColumn(name = "user_id")
    private User user;



}
