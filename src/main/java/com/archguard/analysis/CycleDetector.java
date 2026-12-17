package com.archguard.analysis;

import com.archguard.model.CallGraph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Detects circular dependencies between scanned classes using Tarjan's Strongly Connected Components algorithm.
 */
public class CycleDetector {

    public List<List<String>> findCircularDependencies(CallGraph graph) {
        Set<String> internalClasses = graph.getClasses().keySet();
        Map<String, Set<String>> deps = graph.getClassDependencies();

        Map<String, Integer> indices = new HashMap<>();
        Map<String, Integer> lowLink = new HashMap<>();
        Set<String> onStack = new HashSet<>();
        Deque<String> stack = new ArrayDeque<>();
        List<List<String>> cycles = new ArrayList<>();
        int[] indexCounter = {0};

        List<String> sortedNodes = new ArrayList<>(internalClasses);
        Collections.sort(sortedNodes);

        for (String node : sortedNodes) {
            if (!indices.containsKey(node)) {
                strongConnect(node, internalClasses, deps, indices, lowLink, onStack, stack, cycles, indexCounter);
            }
        }

        return cycles;
    }

    private void strongConnect(
            String v,
            Set<String> internalClasses,
            Map<String, Set<String>> deps,
            Map<String, Integer> indices,
            Map<String, Integer> lowLink,
            Set<String> onStack,
            Deque<String> stack,
            List<List<String>> cycles,
            int[] indexCounter
    ) {
        indices.put(v, indexCounter[0]);
        lowLink.put(v, indexCounter[0]);
        indexCounter[0]++;
        stack.push(v);
        onStack.add(v);

        for (String w : deps.getOrDefault(v, Set.of())) {
            if (!internalClasses.contains(w)) {
                continue;
            }
            if (!indices.containsKey(w)) {
                strongConnect(w, internalClasses, deps, indices, lowLink, onStack, stack, cycles, indexCounter);
                lowLink.put(v, Math.min(lowLink.get(v), lowLink.get(w)));
            } else if (onStack.contains(w)) {
                lowLink.put(v, Math.min(lowLink.get(v), indices.get(w)));
            }
        }

        if (lowLink.get(v).equals(indices.get(v))) {
            List<String> component = new ArrayList<>();
            String w;
            do {
                w = stack.pop();
                onStack.remove(w);
                component.add(w.replace('/', '.'));
            } while (!w.equals(v));

            if (component.size() > 1) {
                Collections.sort(component);
                cycles.add(component);
            }
        }
    }
}
