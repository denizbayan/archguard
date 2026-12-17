package com.archguard.model;

import java.util.List;

/**
 * Basic structural metadata extracted from a single JVM class file.
 */
public record ClassInfo(
        String name,
        String superName,
        List<String> interfaces,
        List<MethodRef> methods
) {
}
