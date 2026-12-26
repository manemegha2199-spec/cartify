package com.smartecart.entity;

import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import lombok.Data;

@Data
@RedisHash("cart")
public class RedisCart {

    @Id
    private String userId;

    private Map<Long,Integer> products;
}
