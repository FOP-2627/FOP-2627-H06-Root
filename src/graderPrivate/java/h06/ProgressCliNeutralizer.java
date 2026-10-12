package h06;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.sourcegrade.jagr.api.testing.ClassTransformer;

/**
 * Replaces every method body of {@code h06.ProgressCLI} (and its nested classes) before Jagr verifies the submission.
 * ProgressCLI is given template code that uses reflection, which Jagr rejects as an illegal instruction. Without this
 * transformer Jagr drops all compiled classes of the submission and every test fails.
 */
public class ProgressCliNeutralizer implements ClassTransformer {

    private static final String PROGRESS_CLI = "h06/ProgressCLI";

    @Override
    public String getName() {
        return "h06-progress-cli-neutralizer";
    }

    @Override
    public int getWriterFlags() {
        return ClassWriter.COMPUTE_MAXS;
    }

    @Override
    public void transform(ClassReader reader, ClassWriter writer) {
        String className = reader.getClassName();
        if (!className.equals(PROGRESS_CLI) && !className.startsWith(PROGRESS_CLI + "$")) {
            reader.accept(writer, 0);
            return;
        }
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature,
                                             String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                if ((access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0) {
                    return mv;
                }
                mv.visitCode();
                if (name.equals("<clinit>")) {
                    mv.visitInsn(Opcodes.RETURN);
                } else {
                    mv.visitTypeInsn(Opcodes.NEW, "java/lang/UnsupportedOperationException");
                    mv.visitInsn(Opcodes.DUP);
                    mv.visitLdcInsn("ProgressCLI is disabled while grading");
                    mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/UnsupportedOperationException", "<init>",
                        "(Ljava/lang/String;)V", false);
                    mv.visitInsn(Opcodes.ATHROW);
                }
                mv.visitMaxs(0, 0);
                mv.visitEnd();
                return null;
            }
        }, ClassReader.SKIP_FRAMES);
    }
}
