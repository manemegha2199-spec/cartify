package com.smartecart.repository;

import org.springframework.data.repository.CrudRepository;

import com.smartecart.entity.RedisCart;

public interface RedisCartRepository
        extends CrudRepository<RedisCart,String>{

}