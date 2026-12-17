package com.archguard.model;

import java.util.List;

/**
 * Top-level report produced by a static analysis run.
 */
public record AnalysisReport(
        String target,
        int classCount,
        int methodCount,
        int callEdgeCount,
        List<List<String>> circularDependencies,
        List<String> potentialDeadMethods
) {
}
