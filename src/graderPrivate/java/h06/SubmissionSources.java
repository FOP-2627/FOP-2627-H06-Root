package h06;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.sourcegrade.jagr.api.testing.SourceFile;
import org.sourcegrade.jagr.api.testing.TestCycle;
import org.sourcegrade.jagr.api.testing.extension.TestCycleResolver;
import spoon.Launcher;
import spoon.reflect.CtModel;
import spoon.reflect.code.CtAbstractInvocation;
import spoon.reflect.code.CtCatch;
import spoon.reflect.code.CtExecutableReferenceExpression;
import spoon.reflect.declaration.CtExecutable;
import spoon.reflect.declaration.CtMethod;
import spoon.reflect.declaration.CtType;
import spoon.reflect.reference.CtExecutableReference;
import spoon.reflect.reference.CtTypeReference;
import spoon.reflect.visitor.filter.TypeFilter;
import spoon.support.compiler.VirtualFile;

import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

/**
 * Spoon model of the main source set of the submission (files listed in submission-info.json).
 */
public final class SubmissionSources {

    private static CtModel model;

    private SubmissionSources() {
    }

    public static CtModel model() {
        if (model == null) {
            model = build();
        }
        return model;
    }

    private static CtModel build() {
        TestCycle cycle = TestCycleResolver.getTestCycle();
        if (cycle == null) {
            return fail(contextBuilder().build(), r -> "The source code can only be analysed in a Jagr run");
        }
        Launcher launcher = new Launcher();
        launcher.getEnvironment().setNoClasspath(true);
        launcher.getEnvironment().setComplianceLevel(21);
        launcher.getEnvironment().setCommentEnabled(false);
        launcher.getEnvironment().setAutoImports(false);
        launcher.getEnvironment().setIgnoreSyntaxErrors(true);
        for (String fileName : javaFiles(cycle)) {
            SourceFile sourceFile = cycle.getSubmission().getSourceFile(fileName);
            if (sourceFile != null) {
                launcher.addInputResource(new VirtualFile(sourceFile.getContent(), fileName));
            }
        }
        return launcher.buildModel();
    }

    private static List<String> javaFiles(TestCycle cycle) {
        try (InputStream in = ((ClassLoader) cycle.getClassLoader()).getResourceAsStream("submission-info.json")) {
            if (in == null) {
                return fail(contextBuilder().build(), r -> "submission-info.json was not found");
            }
            JsonNode info = new ObjectMapper().readTree(in);
            List<String> files = new ArrayList<>();
            for (JsonNode sourceSet : info.path("sourceSets")) {
                if (sourceSet.path("name").asText().equals("main")) {
                    sourceSet.path("files").path("java").forEach(f -> files.add(f.asText()));
                }
            }
            return files;
        } catch (java.io.IOException e) {
            return fail(e, contextBuilder().build(), r -> "submission-info.json could not be read");
        }
    }

    /**
     * Returns the source type for the given runtime class or fails.
     */
    public static CtType<?> type(Class<?> type) {
        return model().getAllTypes().stream()
            .filter(t -> t.getQualifiedName().equals(type.getName()))
            .findFirst()
            .orElseGet(() -> fail(contextBuilder().add("class", type.getName()).build(),
                r -> "The source code of " + type.getSimpleName() + " was not found"));
    }

    /**
     * Returns the method of the source type with the given name and parameter type names (simple names) or fails.
     */
    public static CtMethod<?> method(CtType<?> type, String name, String... parameterTypes) {
        return type.getMethods().stream()
            .filter(m -> m.getSimpleName().equals(name))
            .filter(m -> m.getParameters().size() == parameterTypes.length)
            .filter(m -> {
                for (int i = 0; i < parameterTypes.length; i++) {
                    if (!m.getParameters().get(i).getType().getSimpleName().equals(parameterTypes[i])) {
                        return false;
                    }
                }
                return true;
            })
            .findFirst()
            .orElseGet(() -> fail(contextBuilder().add("class", type.getQualifiedName()).build(),
                r -> "The source code of " + name + "(" + String.join(", ", parameterTypes) + ") was not found"));
    }

    /**
     * Returns the given executables and all executables of the submission they call (transitively), including the
     * bodies of lambdas, local and anonymous classes inside them.
     */
    public static List<CtExecutable<?>> reachable(List<? extends CtExecutable<?>> start) {
        Set<CtExecutable<?>> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<CtExecutable<?>> queue = new ArrayDeque<>(start);
        List<CtExecutable<?>> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            CtExecutable<?> executable = queue.poll();
            if (!seen.add(executable)) {
                continue;
            }
            result.add(executable);
            List<CtExecutableReference<?>> references = new ArrayList<>();
            executable.getElements(new TypeFilter<>(CtAbstractInvocation.class))
                .forEach(i -> references.add(((CtAbstractInvocation<?>) i).getExecutable()));
            executable.getElements(new TypeFilter<>(CtExecutableReferenceExpression.class))
                .forEach(e -> references.add(((CtExecutableReferenceExpression<?, ?>) e).getExecutable()));
            for (CtExecutableReference<?> reference : references) {
                CtExecutable<?> declaration = reference == null ? null : reference.getExecutableDeclaration();
                if (declaration != null && declaration.getPosition().isValidPosition() && declaration.getBody() != null) {
                    queue.add(declaration);
                }
            }
        }
        return result;
    }

    /**
     * Describes all catch clauses in the given executables that catch one of the given exception types (simple names).
     */
    public static List<String> catches(List<CtExecutable<?>> executables, Set<String> exceptionTypes) {
        List<String> result = new ArrayList<>();
        for (CtExecutable<?> executable : executables) {
            for (CtCatch catcher : executable.getElements(new TypeFilter<>(CtCatch.class))) {
                List<CtTypeReference<?>> types = new ArrayList<>(catcher.getParameter().getMultiTypes());
                if (types.isEmpty() && catcher.getParameter().getType() != null) {
                    types.add(catcher.getParameter().getType());
                }
                for (CtTypeReference<?> type : types) {
                    if (exceptionTypes.contains(type.getSimpleName())) {
                        result.add(describe(executable) + " catches " + type.getSimpleName()
                            + " (line " + catcher.getPosition().getLine() + ")");
                    }
                }
            }
        }
        return result;
    }

    public static String describe(CtExecutable<?> executable) {
        CtType<?> parent = executable.getParent(CtType.class);
        return (parent == null ? "" : parent.getSimpleName() + ".") + executable.getSignature();
    }
}
