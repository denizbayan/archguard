package com.archguard.cli;

import com.archguard.analysis.CycleDetector;
import com.archguard.analysis.DeadCodeFinder;
import com.archguard.model.AnalysisReport;
import com.archguard.model.CallGraph;
import com.archguard.scanner.BytecodeScanner;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

@Command(
        name = "archguard",
        mixinStandardHelpOptions = true,
        version = "archguard 0.1.0",
        description = "Static bytecode analyzer and architectural rule checker."
)
public class Main implements Callable<Integer> {

    @Parameters(index = "0", description = "Path to a compiled classes directory, .jar file, or .class file.")
    private Path target;

    @Option(names = {"-p", "--package"}, description = "Optional package prefix filter (e.g. com.example).")
    private String packageFilter;

    @Option(names = {"-j", "--json"}, description = "Print the analysis report in JSON format.")
    private boolean jsonOutput;

    @Override
    public Integer call() throws Exception {
        BytecodeScanner scanner = new BytecodeScanner(packageFilter);
        CallGraph graph = scanner.scan(target);

        CycleDetector cycleDetector = new CycleDetector();
        DeadCodeFinder deadCodeFinder = new DeadCodeFinder();

        List<List<String>> cycles = cycleDetector.findCircularDependencies(graph);
        List<String> deadMethods = deadCodeFinder.findPotentialDeadMethods(graph);

        AnalysisReport report = new AnalysisReport(
                target.toString(),
                graph.getClasses().size(),
                graph.getMethodCount(),
                graph.getCallEdgeCount(),
                cycles,
                deadMethods
        );

        if (jsonOutput) {
            ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
            System.out.println(mapper.writeValueAsString(report));
        } else {
            printTextReport(report);
        }

        return 0;
    }

    private void printTextReport(AnalysisReport report) {
        System.out.println("=== ArchGuard Analysis Report ===");
        System.out.println("Target        : " + report.target());
        System.out.println("Classes       : " + report.classCount());
        System.out.println("Methods       : " + report.methodCount());
        System.out.println("Call Edges    : " + report.callEdgeCount());
        System.out.println();

        System.out.println("Circular Dependencies (" + report.circularDependencies().size() + "):");
        if (report.circularDependencies().isEmpty()) {
            System.out.println("  None detected.");
        } else {
            for (List<String> cycle : report.circularDependencies()) {
                System.out.println("  - " + String.join(" <-> ", cycle));
            }
        }
        System.out.println();

        System.out.println("Potential Dead Methods (" + report.potentialDeadMethods().size() + "):");
        if (report.potentialDeadMethods().isEmpty()) {
            System.out.println("  None detected.");
        } else {
            for (String method : report.potentialDeadMethods()) {
                System.out.println("  - " + method);
            }
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }
}
