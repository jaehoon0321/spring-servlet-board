package com.ssg.springservletboard.util;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration;
import org.modelmapper.convention.MatchingStrategies;

public enum MapperUtil {

    INSTANCE;///싱글턴 패턴

    private final ModelMapper modelMapper;

    MapperUtil() {
        this.modelMapper = new ModelMapper();
       this.modelMapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE)
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setSkipNullEnabled(true);
    }

    public ModelMapper get() {
        return modelMapper;
    }
}