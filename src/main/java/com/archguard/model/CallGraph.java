package com.archguard.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * In-memory representation of scanned classes, method call edges, and class-level dependencies.
 */
public class CallGraph {

    private final Map<String, ClassInfo> classes = new HashMap<>();
    private final Map<MethodRef, Set<MethodRef>> methodCalls = new HashMap<>();
    private final Map<String, Set<String>> classDependencies = new HashMap<>();

    public void addClass(ClassInfo classInfo) {
        classes.put(classInfo.name(), classInfo);
        classDependencies.computeIfAbsent(classInfo.name(), k -> new HashSet<>());
    }

    public void addMethodCall(MethodRef caller, MethodRef callee) {
        methodCalls.computeIfAbsent(caller, k -> new HashSet<>()).add(callee);
        if (!caller.owner().equals(callee.owner())) {
            classDependencies.computeIfAbsent(caller.owner(), k -> new HashSet<>()).add(callee.owner());
        }
    }

    public Map<String, ClassInfo> getClasses() {
        return Collections.unmodifiableMap(classes);
    }

    public Map<MethodRef, Set<MethodRef>> getMethodCalls() {
        return Collections.unmodifiableMap(methodCalls);
    }

    public Map<String, Set<String>> getClassDependencies() {
        return Collections.unmodifiableMap(classDependencies);
    }

    public int getMethodCount() {
        return classes.values().stream()
                .mapToInt(c -> c.methods().size())
                .sum();
    }

    public int getCallEdgeCount() {
        return methodCalls.values().stream()
                .mapToInt(Set::size)
                .sum();
    }
}
