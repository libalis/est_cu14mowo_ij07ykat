package e2c.backend.codegen.x64;

import e2c.backend.Backend;
import e2c.middleend.ir.IRProgram;
import e2c.util.io.FileUtil;
import e2c.util.io.SafeWriter;

import java.io.File;

public class BackendX64 extends Backend {
  public void generateCode(final IRProgram program, final File file) {
    AssemblyGenerator assemblyGenerator = new AssemblyGenerator(SafeWriter.openFile(file));
    assemblyGenerator.analyze(program);
  }

  public void runAssembler(final File inputFile, final File outputFile) {
    try {
      FileUtil.exec(new String[]{"as", "-o", outputFile.getCanonicalPath(), inputFile.getCanonicalPath()});
    } catch(Exception e) {
      throw new RuntimeException(e);
    }
  }

  public void runLinker(final File inputFile, final File outputFile) {
    try {
      FileUtil.exec(new String[]{"ld", "-o", outputFile.getCanonicalPath(), inputFile.getCanonicalPath(), (new File("runtime_library/e2lib.a")).getCanonicalPath()});
    } catch(Exception e) {
      throw new RuntimeException(e);
    }
  }
}
