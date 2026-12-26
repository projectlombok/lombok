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
package lombok.eclipse;

import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URI;

import org.eclipse.jdt.internal.compiler.CompilationResult;
import org.eclipse.jdt.internal.compiler.ast.CompilationUnitDeclaration;
import org.junit.Test;

/** Resolving a source file (to find its {@code lombok.config}) whilst the eclipse platform classes are not, or not yet, reachable for lombok. */
public class TestEclipseFileLocation {
	private static final String WORKSPACE_PATH = "/project/src/Foo.java";
	
	@Test
	public void workspaceIsUsedOnceThePlatformBecomesReachable() throws Exception {
		// The ecj test targets run this suite too, without the eclipse platform.
		assumeTrue(getClass().getResource("/org/eclipse/core/resources/ResourcesPlugin.class") != null);
		
		LombokLoader loader = new LombokLoader();
		Method getAbsoluteFileLocation = loader.loadClass("lombok.eclipse.EclipseAST").getMethod("getAbsoluteFileLocation", CompilationUnitDeclaration.class);
		
		URI fallback = new File(WORKSPACE_PATH).getAbsoluteFile().toURI();
		assertEquals(fallback, getAbsoluteFileLocation.invoke(null, unit(WORKSPACE_PATH)));
		assertEquals(fallback, getAbsoluteFileLocation.invoke(null, unit(WORKSPACE_PATH)));
		
		loader.platformReachable = true;
		// There is no running workspace in this test; the workspace based resolver answers that with null. The fallback never does.
		assertNull(getAbsoluteFileLocation.invoke(null, unit(WORKSPACE_PATH)));
	}
	
	@Test
	public void existingFileIsUsedAsIsWithoutThePlatform() throws Exception {
		LombokLoader loader = new LombokLoader();
		Method getAbsoluteFileLocation = loader.loadClass("lombok.eclipse.EclipseAST").getMethod("getAbsoluteFileLocation", CompilationUnitDeclaration.class);
		File file = File.createTempFile("Foo", ".java");
		try {
			assertEquals(file.toURI(), getAbsoluteFileLocation.invoke(null, unit(file.getPath())));
			int attempts = loader.platformAttempts;
			assertTrue(attempts > 0);
			assertEquals(file.toURI(), getAbsoluteFileLocation.invoke(null, unit(file.getPath())));
			assertEquals("ecj should not look for the eclipse platform for every file", attempts, loader.platformAttempts);
		} finally {
			file.delete();
		}
	}
	
	private static CompilationUnitDeclaration unit(String fileName) {
		return new CompilationUnitDeclaration(null, new CompilationResult(fileName.toCharArray(), 0, 1, 100), 0);
	}
	
	/** Has its own copy of lombok, and hides the eclipse platform from it until told otherwise; like lombok's own loader before jdt.core's is prepended to it. */
	private static class LombokLoader extends ClassLoader {
		volatile boolean platformReachable = false;
		volatile int platformAttempts = 0;
		
		LombokLoader() {
			super(TestEclipseFileLocation.class.getClassLoader());
		}
		
		@Override protected synchronized Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
			if (name.startsWith("org.eclipse.core.") && !platformReachable) {
				platformAttempts++;
				throw new ClassNotFoundException(name);
			}
			if (!name.startsWith("lombok.")) return super.loadClass(name, resolve);
			Class<?> c = findLoadedClass(name);
			return c != null ? c : findClass(name);
		}
		
		@Override protected Class<?> findClass(String name) throws ClassNotFoundException {
			InputStream in = getResourceAsStream(name.replace('.', '/') + ".class");
			if (in == null) throw new ClassNotFoundException(name);
			try {
				ByteArrayOutputStream out = new ByteArrayOutputStream();
				byte[] b = new byte[8192];
				for (int r = in.read(b); r != -1; r = in.read(b)) out.write(b, 0, r);
				in.close();
				return defineClass(name, out.toByteArray(), 0, out.size());
			} catch (IOException e) {
				throw new ClassNotFoundException(name, e);
			}
		}
	}
}
