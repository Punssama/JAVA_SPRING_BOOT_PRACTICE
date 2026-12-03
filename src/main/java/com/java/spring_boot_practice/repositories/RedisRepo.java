package com.java.spring_boot_practice.repositories;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.java.spring_boot_practice.models.RedisToken;

public interface RedisRepo extends CrudRepository<RedisToken, String> {
}
