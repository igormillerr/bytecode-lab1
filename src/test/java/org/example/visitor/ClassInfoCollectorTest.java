package org.example.visitor;

import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.objectweb.asm.Opcodes.*;

class ClassInfoCollectorTest {

    @Test
    void getClassInfo() {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES);

        writer.visit(
                V17, ACC_PUBLIC | ACC_SUPER,
                "Example", null, "java/lang/Object", null
        );

        MethodVisitor constructor = writer.visitMethod(
                ACC_PUBLIC, "<init>", "()V", null, null
        );
        constructor.visitCode();
        constructor.visitVarInsn(ALOAD, 0);
        constructor.visitMethodInsn(
                INVOKESPECIAL,
                "java/lang/Object",
                "<init>",
                "()V",
                false
        );
        constructor.visitInsn(RETURN);
        constructor.visitMaxs(0, 0);
        constructor.visitEnd();

        MethodVisitor initializer = writer.visitMethod(
                ACC_STATIC, "<clinit>", "()V", null, null
        );
        initializer.visitCode();
        initializer.visitInsn(ICONST_0);
        initializer.visitVarInsn(ISTORE, 0);
        initializer.visitInsn(RETURN);
        initializer.visitMaxs(0, 0);
        initializer.visitEnd();

        MethodVisitor method = writer.visitMethod(
                ACC_PUBLIC | ACC_STATIC,
                "check", "(I)I", null, null
        );
        Label otherwise = new Label();
        method.visitCode();
        method.visitVarInsn(ILOAD, 0);
        method.visitJumpInsn(IFLE, otherwise);
        method.visitInsn(ICONST_1);
        method.visitInsn(IRETURN);
        method.visitLabel(otherwise);
        method.visitInsn(ICONST_0);
        method.visitInsn(IRETURN);
        method.visitMaxs(0, 0);
        method.visitEnd();

        writer.visitEnd();

        ClassInfoCollector collector = new ClassInfoCollector();
        new ClassReader(writer.toByteArray()).accept(collector, 0);

        ClassInfo result = collector.getClassInfo();

        assertEquals("Example", result.name());
        assertEquals(3, result.methods().size());
        assertEquals(new AbcMetrics(1, 1, 1), result.abc());
        assertEquals(Math.sqrt(3), result.abc().value(), 0.000001);
    }
}