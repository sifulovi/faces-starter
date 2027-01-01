package com.sio.starter.security;

import java.util.List;
import java.util.Optional;

import jakarta.data.repository.BasicRepository;
import jakarta.data.repository.Param;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

@Repository
public interface RoleRepository extends BasicRepository<Role, Long> {

    @Query("select r from Role r order by r.name")
    List<Role> listAll();

    @Query("select r from Role r where lower(r.name) = lower(:name)")
    Optional<Role> findByName(@Param("name") String name);
}
