package com.dsg.nexusmod.renda.domain;

import java.util.Map;

public interface Validator<T> {
    Map<String, String> validate(T object);
}