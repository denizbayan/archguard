package com.archguard.analysis;

import com.archguard.model.CallGraph;
import com.archguard.model.ClassInfo;
import com.archguard.model.MethodRef;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Identifies project-internal methods with zero incoming direct calls.
 * Note: This basic implementation does not yet account for polymorphism, reflection, or framework entry points.
 */
public class DeadCodeFinder {

    public List<String> findPotentialDeadMethods(CallGraph graph) {
        Set<MethodRef> calledMethods = new HashSet<>();
        for (Set<MethodRef> callees : graph.getMethodCalls().values()) {
            calledMethods.addAll(callees);
        }

        return graph.getClasses().values().stream()
                .flatMap(classInfo -> classInfo.methods().stream())
                .filter(method -> !isEntryPointOrConstructor(method))
                .filter(method -> !calledMethods.contains(method))
                .map(MethodRef::toSignature)
                .sorted()
                .toList();
    }

    private boolean isEntryPointOrConstructor(MethodRef method) {
        return "<init>".equals(method.name())
                || "<clinit>".equals(method.name())
                || ("main".equals(method.name()) && "([Ljava/lang/String;)V".equals(method.descriptor()));
    }
}
