package com.java.spring_boot_practice.testpipeline;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class pipeline {
    private String name;

    public pipeline(String name) {
        this.name = name;
    }
}
