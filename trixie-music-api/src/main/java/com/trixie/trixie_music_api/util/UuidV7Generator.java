package com.trixie.trixie_music_api.util;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.impl.TimeBasedEpochGenerator;
import java.util.UUID;

public class UuidV7Generator {

    private static final TimeBasedEpochGenerator GENERATOR = Generators.timeBasedEpochGenerator();

    private UuidV7Generator() {
    }

    public static UUID generate() {
        return GENERATOR.generate();
    }
}