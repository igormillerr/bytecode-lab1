package org.example.visitor;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.objectweb.asm.Opcodes.*;

class AbcMethodVisitorTest {

    @Test
    void visitVarInsnWithLocalStores() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitVarInsn(ISTORE, 0);
        visitor.visitVarInsn(LSTORE, 1);
        visitor.visitVarInsn(FSTORE, 3);
        visitor.visitVarInsn(DSTORE, 4);
        visitor.visitVarInsn(ASTORE, 6);

        assertEquals(5L, visitor.getMetrics().a());
    }

    @Test
    void visitVarInsnWithLoad() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitVarInsn(ILOAD, 0);

        assertEquals(0L, visitor.getMetrics().a());
    }

    @Test
    void visitIincInsn() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitIincInsn(0, 1);

        assertEquals(0L, visitor.getMetrics().a());
    }

    @Test
    void visitInsn() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitInsn(IASTORE);

        assertEquals(0L, visitor.getMetrics().a());
    }

    @Test
    void visitJumpInsnWithCondition() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitJumpInsn(IF_ICMPGE, new Label());
        visitor.visitJumpInsn(IFNULL, new Label());
        visitor.visitJumpInsn(IFNONNULL, new Label());

        assertEquals(3L, visitor.getMetrics().c());
    }

    @Test
    void visitJumpInsnWithGoto() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitJumpInsn(GOTO, new Label());

        assertEquals(0L, visitor.getMetrics().c());
    }

    @Test
    void visitTableSwitchInsn() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitTableSwitchInsn(0, 2, new Label(), new Label(), new Label(), new Label());

        assertEquals(1L, visitor.getMetrics().c());
    }

    @Test
    void visitLookupSwitchInsn() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitLookupSwitchInsn(new Label(), new int[]{10, 100}, new Label[]{new Label(), new Label()});

        assertEquals(1L, visitor.getMetrics().c());
    }

    @Test
    void visitMethodInsn() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        visitor.visitMethodInsn(
                INVOKEVIRTUAL, "java/lang/String",
                "length", "()I", false
        );
        visitor.visitMethodInsn(
                INVOKESTATIC, "java/lang/Math",
                "abs", "(I)I", false
        );
        visitor.visitMethodInsn(
                INVOKESPECIAL, "java/lang/Object",
                "<init>", "()V", false
        );
        visitor.visitMethodInsn(
                INVOKEINTERFACE, "java/util/List",
                "size", "()I", true
        );

        assertEquals(4L, visitor.getMetrics().b());
    }

    @Test
    void visitInvokeDynamicInsn() {
        AbcMethodVisitor visitor = new AbcMethodVisitor();

        var bootstrap = new org.objectweb.asm.Handle(
                H_INVOKESTATIC,
                "java/lang/invoke/StringConcatFactory",
                "makeConcatWithConstants",
                "(Ljava/lang/invoke/MethodHandles$Lookup;"
                        + "Ljava/lang/String;"
                        + "Ljava/lang/invoke/MethodType;"
                        + "Ljava/lang/String;"
                        + "[Ljava/lang/Object;)"
                        + "Ljava/lang/invoke/CallSite;",
                false
        );

        visitor.visitInvokeDynamicInsn(
                "makeConcatWithConstants",
                "(I)Ljava/lang/String;",
                bootstrap,
                "value=\u0001"
        );

        assertEquals(1L, visitor.getMetrics().b());
    }

}