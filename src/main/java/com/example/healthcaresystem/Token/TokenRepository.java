package com.example.healthcaresystem.Token;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository

public interface TokenRepository extends JpaRepository<Token,Long> {


    Optional<Token> findByToken(String token);

    //FIRST METHOD IS to get all the tokens for to this user and this way we can access
    //only the not expired and no revoked ones
    //Revoked but not expired →
    // happens when the token still has time left but the user logged out or an admin killed the session.
    // We check them to make sure they can’t be reused.

    //Expired but not revoked →
    // happens when the token naturally timed out but wasn’t explicitly marked revoked.
    // We fetch them so we can clean up the DB and ensure nobody tries to use them.
    @Query("select t from  Token t inner join User u ON t.user.id=u.id WHERE u.id=:id and (t.expired=false or t.revoked=false )")
    public List<Token> findAllValidTokenByUser(Long id);

}