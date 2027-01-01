package com.sio.starter.security;

import java.util.List;
import java.util.Optional;

import jakarta.data.repository.BasicRepository;
import jakarta.data.repository.Param;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

@Repository
public interface UserRepository extends BasicRepository<User, Long> {

    @Query("select u from User u where lower(u.username) = lower(:username)")
    Optional<User> findByUsername(@Param("username") String username);

    @Query("select u from User u order by u.username")
    List<User> listAll();

    @Query("select u from User u join u.roles r where r.id = :roleId")
    List<User> findByRole(@Param("roleId") Long roleId);
}
