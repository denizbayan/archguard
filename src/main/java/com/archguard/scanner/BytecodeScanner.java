package com.archguard.scanner;

import com.archguard.model.CallGraph;
import com.archguard.model.ClassInfo;
import com.archguard.model.MethodRef;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Scans compiled .class files or .jar archives with ASM and builds a basic static CallGraph.
 */
public class BytecodeScanner {

    private final String internalPackagePrefix;

    public BytecodeScanner() {
        this(null);
    }

    public BytecodeScanner(String packageFilter) {
        if (packageFilter == null || packageFilter.isBlank()) {
            this.internalPackagePrefix = null;
        } else {
            this.internalPackagePrefix = packageFilter.replace('.', '/');
        }
    }

    public CallGraph scan(Path target) throws IOException {
        if (!Files.exists(target)) {
            throw new IOException("Target path does not exist: " + target);
        }

        CallGraph graph = new CallGraph();

        if (Files.isDirectory(target)) {
            try (Stream<Path> paths = Files.walk(target)) {
                List<Path> classFiles = paths
                        .filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".class"))
                        .toList();

                for (Path classFile : classFiles) {
                    try (InputStream in = Files.newInputStream(classFile)) {
                        processClass(in, graph);
                    }
                }
            }
        } else if (target.toString().endsWith(".jar")) {
            try (JarFile jarFile = new JarFile(target.toFile())) {
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    if (!entry.isDirectory() && entry.getName().endsWith(".class")) {
                        try (InputStream in = jarFile.getInputStream(entry)) {
                            processClass(in, graph);
                        }
                    }
                }
            }
        } else if (target.toString().endsWith(".class")) {
            try (InputStream in = Files.newInputStream(target)) {
                processClass(in, graph);
            }
        } else {
            throw new IllegalArgumentException("Unsupported target type (expected directory, .jar, or .class): " + target);
        }

        return graph;
    }

    private void processClass(InputStream in, CallGraph graph) throws IOException {
        ClassReader reader = new ClassReader(in);
        ClassNode classNode = new ClassNode();
        reader.accept(classNode, ClassReader.SKIP_FRAMES);

        if (internalPackagePrefix != null && !classNode.name.startsWith(internalPackagePrefix)) {
            return;
        }

        List<MethodRef> declaredMethods = new ArrayList<>();
        for (MethodNode method : classNode.methods) {
            MethodRef caller = new MethodRef(classNode.name, method.name, method.desc);
            declaredMethods.add(caller);

            for (AbstractInsnNode insn : method.instructions) {
                if (insn instanceof MethodInsnNode call) {
                    MethodRef callee = new MethodRef(call.owner, call.name, call.desc);
                    graph.addMethodCall(caller, callee);
                }
            }
        }

        ClassInfo info = new ClassInfo(
                classNode.name,
                classNode.superName,
                classNode.interfaces != null ? List.copyOf(classNode.interfaces) : List.of(),
                List.copyOf(declaredMethods)
        );
        graph.addClass(info);
    }
}
