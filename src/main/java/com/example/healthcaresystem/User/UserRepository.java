package com.example.healthcaresystem.User;

import com.example.healthcaresystem.Roles.Role;
import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {


    public Optional<User> findByEmail(String email);
    //so when someone log in we can authenticate by the email.

    public Optional<User> findByRoleIdAndRole(Long RoleId, Role role);
    //so when someone logsin with id we fetch him by his role and his id;

}