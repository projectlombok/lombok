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
package lombok;

import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.jdt.core.compiler.CategorizedProblem;
import org.eclipse.jdt.core.compiler.CharOperation;
import org.eclipse.jdt.internal.compiler.CompilationResult;
import org.eclipse.jdt.internal.compiler.Compiler;
import org.eclipse.jdt.internal.compiler.ICompilerRequestor;
import org.eclipse.jdt.internal.compiler.IErrorHandlingPolicy;
import org.eclipse.jdt.internal.compiler.batch.FileSystem;
import org.eclipse.jdt.internal.compiler.env.ICompilationUnit;
import org.eclipse.jdt.internal.compiler.impl.CompilerOptions;
import org.eclipse.jdt.internal.compiler.problem.DefaultProblemFactory;
import org.junit.Test;

/**
 * Regression for <a href="https://github.com/projectlombok/lombok/issues/4123">#4123</a>:
 * ECJ crashes when a compilation unit that merely references a {@code static final} field
 * initialized with an anonymous class is compiled before the unit that declares that field.
 */
public class NonNullEcj4123CompileOrderTest {
	private static final String SOURCE_A =
			"package issue4123;\n" +
			"import lombok.NonNull;\n" +
			"public class A {\n" +
			"  public interface M { String map(String s); }\n" +
			"  public static final M MAPPER = new M() {\n" +
			"    @Override public String map(@NonNull String s) { return s.trim(); }\n" +
			"  };\n" +
			"}\n";
	
	private static final String SOURCE_B =
			"package issue4123;\n" +
			"public class B { Object f() { return A.MAPPER; } }\n";
	
	@Test
	public void compilesWhenReferencingUnitIsCompiledFirst() throws Exception {
		File root = createTempDir();
		File pkg = new File(root, "issue4123");
		if (!pkg.mkdirs()) fail("Could not create temp package dir");
		File fileA = new File(pkg, "A.java");
		File fileB = new File(pkg, "B.java");
		write(fileA, SOURCE_A);
		write(fileB, SOURCE_B);
		
		String bootRuntimePath = System.getProperty("delombok.bootclasspath");
		if (bootRuntimePath == null || bootRuntimePath.isEmpty()) {
			fail("System property delombok.bootclasspath is not set");
		}
		
		List<String> classpath = new ArrayList<String>();
		if (new File("bin/main").exists()) classpath.add("bin/main");
		classpath.add("dist/lombok.jar");
		classpath.add("build/teststubs");
		classpath.add(bootRuntimePath);
		File testLib = new File("lib/test");
		if (testLib.exists()) {
			for (File f : testLib.listFiles()) {
				String fn = f.getName();
				if (fn.length() < 4) continue;
				if (!fn.substring(fn.length() - 4).toLowerCase().equals(".jar")) continue;
				classpath.add("lib/test/" + fn);
			}
		}
		for (Iterator<String> i = classpath.iterator(); i.hasNext();) {
			if (FileSystem.getClasspath(i.next(), "UTF-8", null) == null) {
				i.remove();
			}
		}
		
		String pathB = fileB.getAbsolutePath();
		String pathA = fileA.getAbsolutePath();
		FileSystem fileSystem = new FileSystem(classpath.toArray(new String[0]), new String[] {pathB, pathA}, "UTF-8");
		final AtomicReference<CompilationResult> compilationResult = new AtomicReference<CompilationResult>();
		ICompilerRequestor requestor = new ICompilerRequestor() {
			@Override public void acceptResult(CompilationResult result) {
				compilationResult.set(result);
			}
		};
		
		CompilerOptions options = new CompilerOptions();
		long level = (17L + 44) << 16;
		options.complianceLevel = level;
		options.sourceLevel = level;
		options.targetJDK = level;
		options.generateClassFiles = false;
		
		Compiler compiler = new Compiler(fileSystem, ecjErrorHandlingPolicy(), options, requestor, new DefaultProblemFactory(Locale.ENGLISH));
		// B before A reproduces the original crash without the fix.
		compiler.compile(new ICompilationUnit[] {
				new TestCompilationUnit(pathB, SOURCE_B),
				new TestCompilationUnit(pathA, SOURCE_A),
		});
		
		CompilationResult result = compilationResult.get();
		if (result == null) fail("No compilation result");
		CategorizedProblem[] problems = result.getAllProblems();
		if (problems != null) {
			for (CategorizedProblem p : problems) {
				if (p.isError()) fail(p.getMessage());
			}
		}
	}
	
	private static IErrorHandlingPolicy ecjErrorHandlingPolicy() {
		return new IErrorHandlingPolicy() {
			@Override public boolean stopOnFirstError() {
				return false;
			}
			@Override public boolean proceedOnErrors() {
				return false;
			}
			@SuppressWarnings("all")
			@Override public boolean ignoreAllErrors() {
				return false;
			}
		};
	}
	
	private static File createTempDir() {
		File root = new File(System.getProperty("java.io.tmpdir"), "lombok-ecj4123-" + System.nanoTime());
		if (!root.mkdirs()) fail("Could not create temp dir: " + root);
		return root;
	}
	
	private static void write(File file, String content) throws Exception {
		Writer w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
		try {
			w.write(content);
		} finally {
			w.close();
		}
	}
	
	private static final class TestCompilationUnit implements ICompilationUnit {
		private final char[] fileName, source, mainTypeName;
		
		TestCompilationUnit(String fileName, String source) {
			this.source = source.toCharArray();
			this.fileName = fileName.toCharArray();
			
			char[] fileNameCharArray = getFileName();
			int start = CharOperation.lastIndexOf(File.separatorChar, fileNameCharArray) + 1;
			int end = CharOperation.lastIndexOf('.', fileNameCharArray);
			if (end == -1) {
				end = fileNameCharArray.length;
			}
			mainTypeName = CharOperation.subarray(fileNameCharArray, start, end);
		}
		
		@Override public char[] getFileName() {
			return fileName;
		}
		
		@Override public char[] getContents() {
			return source;
		}
		
		@Override public char[] getMainTypeName() {
			return mainTypeName;
		}
		
		@Override public char[][] getPackageName() {
			return null;
		}
		
		@Override public boolean ignoreOptionalProblems() {
			return false;
		}
	}
}