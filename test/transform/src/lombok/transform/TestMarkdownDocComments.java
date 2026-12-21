/*
 * Copyright (C) 2026 The Project Lombok Authors.
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package lombok.transform;

import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaCompiler.CompilationTask;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

import lombok.javac.Javac;
import lombok.javac.apt.LombokProcessor;

import org.junit.Before;
import org.junit.Test;

import com.sun.source.util.JavacTask;

/**
 * Checks that doc comments that lombok copies or rewrites stay Markdown comments ({@code ///}, JEP 467) or traditional comments, whichever they were.
 * 
 * Delombok's output does not show which kind lombok gives a generated member, so this runs javac with doclint, which parses each kind with its own syntax.
 */
public class TestMarkdownDocComments {
	private static final String VALID_MARKDOWN = "/// Accepts `List<String>`.\n";
	private static final String BROKEN_MARKDOWN_REFERENCE = "/// See [NoSuchType].\n";
	
	@Before
	public void requireMarkdownSupport() {
		LombokProcessor.addOpensForLombok();
		assumeTrue("Markdown doc comments exist since JDK23", Javac.getJavaCompilerVersion() >= 23);
	}
	
	@Test
	public void getter() throws IOException {
		assertMarkdownIsKept("@lombok.Getter class A {\n%sprivate String a;\n}\n", 2);
	}
	
	@Test
	public void setter() throws IOException {
		assertMarkdownIsKept("@lombok.Setter class A {\n%sprivate String a;\n}\n", 2);
	}
	
	@Test
	public void with() throws IOException {
		assertMarkdownIsKept("class A {\n%s@lombok.With private final String a;\nA(String a) { this.a = a; }\n}\n", 2);
	}
	
	@Test
	public void withBy() throws IOException {
		assertMarkdownIsKept("class A {\n%s@lombok.experimental.WithBy private final String a;\nA(String a) { this.a = a; }\n}\n", 2);
	}
	
	@Test
	public void constructor() throws IOException {
		assertMarkdownIsKept("@lombok.AllArgsConstructor class A {\n%sprivate String a;\n}\n", 2);
	}
	
	@Test
	public void constructorWithBothKinds() throws IOException {
		assertMarkdownIsKept("@lombok.AllArgsConstructor class A {\n/** Traditional. */\nprivate String b;\n%sprivate String a;\n/** Traditional. */\nprivate String c;\n}\n", 2);
	}
	
	@Test
	public void builder() throws IOException {
		// The field, the builder's setter, and the all-args constructor.
		assertMarkdownIsKept("@lombok.Builder class A {\n%sprivate String a;\n}\n", 3);
	}
	
	@Test
	public void superBuilder() throws IOException {
		assertMarkdownIsKept("@lombok.experimental.SuperBuilder class A {\n%sprivate String a;\n}\n", 2);
	}
	
	@Test
	public void builderOnMethod() throws IOException {
		assertEquals(Collections.emptyList(), doclint("class A {\n/// Makes one.\n/// @param a accepts `List<String>`\n@lombok.Builder static A of(String a) { return null; }\n}\n"));
	}
	
	@Test
	public void traditionalCommentStaysTraditional() throws IOException {
		assertEquals(Collections.emptyList(), doclint("@lombok.Data @lombok.AllArgsConstructor class A {\n/** See [NoSuchType]. */\nprivate String a;\n}\n"));
	}
	
	/** @param brokenReferences On how many members (the field and what lombok generated from it) the broken reference is expected to be reported. */
	private static void assertMarkdownIsKept(String template, int brokenReferences) throws IOException {
		assertEquals(Collections.emptyList(), doclint(String.format(template, VALID_MARKDOWN)));
		assertEquals(Collections.nCopies(brokenReferences, "reference not found"), doclint(String.format(template, BROKEN_MARKDOWN_REFERENCE)));
	}
	
	private static List<String> doclint(final String source) throws IOException {
		JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
		DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<JavaFileObject>();
		JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///A.java"), JavaFileObject.Kind.SOURCE) {
			@Override public CharSequence getCharContent(boolean ignoreEncodingErrors) throws IOException {
				return source;
			}
		};
		List<String> options = Arrays.asList("-Xdoclint:all,-missing");
		CompilationTask task = compiler.getTask(null, null, diagnostics, options, null, Collections.singleton(file));
		task.setProcessors(Collections.singleton(new LombokProcessor()));
		// Doclint runs during analysis; there is no need to write class files.
		((JavacTask) task).analyze();
		List<String> out = new ArrayList<String>();
		for (Diagnostic<?> d : diagnostics.getDiagnostics()) {
			if (d.getKind() == Diagnostic.Kind.ERROR) out.add(d.getMessage(Locale.ENGLISH));
		}
		return out;
	}
}
