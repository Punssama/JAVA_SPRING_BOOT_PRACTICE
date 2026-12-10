package com.java.spring_boot_practice.testpipeline;

import lombok.Getter;
import lombok.Setter;
import java.util.logging;
import java.util.concurrent;
import java.util.function;

public class pipeline2 {
    private String name;

    public pipeline2(String name, int integer) {
        this.name = name + integer;
    }

    public pipeline2(String name, double percent) {
        this.name = name + percent;
    }

    public Long caculate(Long price) {
        return price + 500;

    }

    public Long cal(Long price) {
        return price * 7;
    }
}
