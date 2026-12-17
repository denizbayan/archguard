package com.archguard.model;

/**
 * Uniquely identifies a JVM method by owner internal name, method name, and JVM descriptor.
 */
public record MethodRef(String owner, String name, String descriptor) {

    public String toSignature() {
        return owner.replace('/', '.') + "#" + name + descriptor;
    }
}
