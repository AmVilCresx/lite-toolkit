package com.toolkit.app.controller.tool;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JavaRunnerController {

    @FXML private CodeArea inputArea;
    @FXML private TextArea outputArea;

    private static final Pattern KEYWORD_PATTERN = Pattern.compile(
        "\\b(abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|final|finally|float|for|goto|if|implements|import|instanceof|int|interface|long|native|new|package|private|protected|public|return|short|static|strictfp|super|switch|synchronized|this|throw|throws|transient|try|void|volatile|while|var|yield|record|sealed|permits|non-sealed)\\b"
    );
    private static final Pattern STRING_PATTERN = Pattern.compile("\"([^\"\\\\]|\\\\.)*\"");
    private static final Pattern COMMENT_PATTERN = Pattern.compile("//[^\n]*|/\\*[\\s\\S]*?\\*/");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\b\\d+[LlFfDd]?\\b");
    private static final Pattern ANNOTATION_PATTERN = Pattern.compile("@\\w+");

    @FXML
    public void initialize() {
        inputArea.setParagraphGraphicFactory(LineNumberFactory.get(inputArea));

        inputArea.multiPlainChanges()
            .successionEnds(java.time.Duration.ofMillis(300))
            .subscribe(change -> {
                int caret = inputArea.getCaretPosition();
                inputArea.setStyleSpans(0, computeHighlighting(inputArea.getText()));
                inputArea.moveTo(caret);
            });

        inputArea.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 14px;");

        inputArea.replaceText(
            "public class Main {\n" +
            "    public static void main(String[] args) {\n" +
            "        System.out.println(\"Hello, Java!\");\n" +
            "    }\n" +
            "}"
        );
    }

    private StyleSpans<Collection<String>> computeHighlighting(String text) {
        StyleSpansBuilder<Collection<String>> builder = new StyleSpansBuilder<>();
        builder.add(Collections.emptyList(), 0);

        Matcher keywordMatcher = KEYWORD_PATTERN.matcher(text);
        Matcher stringMatcher = STRING_PATTERN.matcher(text);
        Matcher commentMatcher = COMMENT_PATTERN.matcher(text);
        Matcher numberMatcher = NUMBER_PATTERN.matcher(text);
        Matcher annotationMatcher = ANNOTATION_PATTERN.matcher(text);

        int lastEnd = 0;

        while (commentMatcher.find()) {
            addSpan(builder, text, lastEnd, commentMatcher.start(), "comment");
            addSpan(builder, text, commentMatcher.start(), commentMatcher.end(), "comment");
            lastEnd = commentMatcher.end();
        }

        while (stringMatcher.find()) {
            if (stringMatcher.start() >= lastEnd) {
                addSpan(builder, text, lastEnd, stringMatcher.start(), "");
                addSpan(builder, text, stringMatcher.start(), stringMatcher.end(), "string");
                lastEnd = stringMatcher.end();
            }
        }

        while (keywordMatcher.find()) {
            if (keywordMatcher.start() >= lastEnd) {
                addSpan(builder, text, lastEnd, keywordMatcher.start(), "");
                addSpan(builder, text, keywordMatcher.start(), keywordMatcher.end(), "keyword");
                lastEnd = keywordMatcher.end();
            }
        }

        while (numberMatcher.find()) {
            if (numberMatcher.start() >= lastEnd) {
                addSpan(builder, text, lastEnd, numberMatcher.start(), "");
                addSpan(builder, text, numberMatcher.start(), numberMatcher.end(), "number");
                lastEnd = numberMatcher.end();
            }
        }

        while (annotationMatcher.find()) {
            if (annotationMatcher.start() >= lastEnd) {
                addSpan(builder, text, lastEnd, annotationMatcher.start(), "");
                addSpan(builder, text, annotationMatcher.start(), annotationMatcher.end(), "annotation");
                lastEnd = annotationMatcher.end();
            }
        }

        addSpan(builder, text, lastEnd, text.length(), "");
        return builder.create();
    }

    private void addSpan(StyleSpansBuilder<Collection<String>> builder, String text, int from, int to, String style) {
        if (from < to) {
            if (style.isEmpty()) {
                builder.add(Collections.emptyList(), to - from);
            } else {
                builder.add(Collections.singleton(style), to - from);
            }
        }
    }

    @FXML
    public void onRun() {
        String code = inputArea.getText();
        if (code == null || code.trim().isEmpty()) {
            outputArea.setText("请输入 Java 代码");
            return;
        }

        outputArea.setText("编译中...");
        new Thread(() -> {
            try {
                String result = compileAndRun(code);
                Platform.runLater(() -> outputArea.setText(result));
            } catch (Exception e) {
                Platform.runLater(() -> outputArea.setText("执行失败:\n" + e.getMessage()));
            }
        }).start();
    }

    private String compileAndRun(String code) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            return "错误: 未找到 Java 编译器，请确保使用 JDK 而非 JRE 运行";
        }

        Path tempDir = Files.createTempDirectory("lite-toolkit-java-runner");
        try {
            String className = extractClassName(code);
            if (className == null) {
                return "错误: 未找到 public class，请确保代码中包含 public class 声明";
            }

            Path sourceFile = tempDir.resolve(className + ".java");
            Files.writeString(sourceFile, code, StandardCharsets.UTF_8);

            ByteArrayOutputStream errStream = new ByteArrayOutputStream();
            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8);

            JavaCompiler.CompilationTask task = compiler.getTask(
                new PrintWriter(errStream), fileManager, null,
                List.of("-encoding", "UTF-8", "-d", tempDir.toString()),
                null,
                fileManager.getJavaFileObjects(sourceFile.toFile())
            );

            boolean success = task.call();
            if (!success) {
                return errStream.toString(StandardCharsets.UTF_8);
            }

            ByteArrayOutputStream sysOut = new ByteArrayOutputStream();
            ByteArrayOutputStream sysErr = new ByteArrayOutputStream();

            PrintStream originalOut = System.out;
            PrintStream originalErr = System.err;

            try {
                System.setOut(new PrintStream(sysOut, true, StandardCharsets.UTF_8));
                System.setErr(new PrintStream(sysErr, true, StandardCharsets.UTF_8));

                URLClassLoader classLoader = new URLClassLoader(
                    new URL[]{tempDir.toUri().toURL()}, ClassLoader.getSystemClassLoader()
                );
                Class<?> clazz = classLoader.loadClass(className);
                clazz.getMethod("main", String[].class).invoke(null, (Object) new String[0]);
            } catch (Exception e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                return cause.getClass().getSimpleName() + ": " + cause.getMessage();
            } finally {
                System.setOut(originalOut);
                System.setErr(originalErr);
            }

            String stdout = sysOut.toString(StandardCharsets.UTF_8);
            String stderr = sysErr.toString(StandardCharsets.UTF_8);

            if (!stdout.isEmpty()) return stdout;
            if (!stderr.isEmpty()) return stderr;
            return "";
        } finally {
            deleteDirectory(tempDir);
        }
    }

    private String extractClassName(String code) {
        String[] patterns = {"public class ", "public final class ", "public abstract class "};
        for (String pattern : patterns) {
            int idx = code.indexOf(pattern);
            if (idx >= 0) {
                String after = code.substring(idx + pattern.length()).trim();
                int end = 0;
                while (end < after.length() && Character.isLetterOrDigit(after.charAt(end))) {
                    end++;
                }
                if (end > 0) return after.substring(0, end);
            }
        }
        return null;
    }

    private void deleteDirectory(Path dir) {
        try {
            Files.walk(dir)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(path -> {
                    try { Files.deleteIfExists(path); } catch (IOException ignored) {}
                });
        } catch (IOException ignored) {}
    }

    @FXML
    public void onClear() {
        inputArea.clear();
        outputArea.clear();
    }

    @FXML
    public void onCopy() {
        String text = outputArea.getText();
        if (text != null && !text.isEmpty()) {
            ClipboardContent content = new ClipboardContent();
            content.putString(text);
            Clipboard.getSystemClipboard().setContent(content);
        }
    }
}
