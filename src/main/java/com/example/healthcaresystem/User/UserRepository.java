package com.example.healthcaresystem.User;

import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Roles.Role;
import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User,Long> {


    public Optional<User> findByEmail(String email);
    //so when someone log in we can authenticate by the email.

    public Optional<User> findByRoleIdAndRole(Long RoleId, Role role);

    boolean existsByRole(Role role);
    //so when someone logs in with id we fetch him by his role and his id;

    @Query("SELECT u FROM User u WHERE u.role = :role AND u.email = :email")
    Optional<User> findByEmailAndRole(String email, Role role);


}