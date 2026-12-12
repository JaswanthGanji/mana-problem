package com.manaproblem.backend.service;

import org.springframework.beans.BeanUtils;

public abstract class BaseService {

    protected void copyProperties(
            Object source,
            Object target,
            String... ignoreProperties) {

        BeanUtils.copyProperties(
            source,
            target,
            ignoreProperties
        );
    }
}