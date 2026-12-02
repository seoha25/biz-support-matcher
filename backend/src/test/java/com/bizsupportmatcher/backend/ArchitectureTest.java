package com.bizsupportmatcher.backend;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ArchitectureTest {

    @Test
    void verifiesModuleArchitecture() {
        var modules = ApplicationModules.of(BackendApplication.class);

        System.out.println("Detected application modules:");
        modules.forEach(module -> System.out.println(module.getIdentifier()));

        modules.verify();
    }
}
