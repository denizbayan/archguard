package com.archguard;

import com.archguard.analysis.CycleDetector;
import com.archguard.analysis.DeadCodeFinder;
import com.archguard.fixtures.CycleA;
import com.archguard.model.CallGraph;
import com.archguard.scanner.BytecodeScanner;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BytecodeScannerTest {

    @Test
    void detectsCircularDependenciesAndUnusedMethodsInFixtures() throws Exception {
        Path testClassesRoot = Path.of(CycleA.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path fixturesDir = testClassesRoot.resolve("com/archguard/fixtures");

        BytecodeScanner scanner = new BytecodeScanner("com.archguard.fixtures");
        CallGraph graph = scanner.scan(fixturesDir);

        assertEquals(3, graph.getClasses().size(), "Expected 3 fixture classes");

        CycleDetector cycleDetector = new CycleDetector();
        List<List<String>> cycles = cycleDetector.findCircularDependencies(graph);
        assertEquals(1, cycles.size(), "Expected exactly 1 circular dependency");
        assertTrue(cycles.get(0).contains("com.archguard.fixtures.CycleA"));
        assertTrue(cycles.get(0).contains("com.archguard.fixtures.CycleB"));

        DeadCodeFinder deadCodeFinder = new DeadCodeFinder();
        List<String> deadMethods = deadCodeFinder.findPotentialDeadMethods(graph);
        assertTrue(deadMethods.contains("com.archguard.fixtures.UnusedHelper#neverCalled()V"));
    }
}
