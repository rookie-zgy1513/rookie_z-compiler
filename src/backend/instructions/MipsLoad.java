package backend.instructions;

import backend.operands.MipsOperand;

/**
 * @Description lw $v1, 8($s0)
 * @Author RooKie_Z
 * @Date 2024/11/17
 */
public class MipsLoad extends MipsInstruction {

    // byte or word
    boolean isByte;

    /**
     * @param dst    存储在dst内
     * @param base   存储在src1内
     * @param offset 存储在src2内
     */
    public MipsLoad(MipsOperand dst, MipsOperand base, MipsOperand offset, boolean isByte) {
        super(dst, base, offset);
        this.isByte = isByte;
    }

    public boolean isByte() {
        return isByte;
    }

    public MipsOperand getBase() {
        return getSrc(1);
    }

    public MipsOperand getOffset() {
        return getSrc(2);
    }

    @Override
    public String toString() {
        return isByte ? "lbu\t" + getDst() + ",\t" + getOffset() + "(" + getBase() + ")\n" : "lw\t" + getDst() + ",\t" + getOffset() + "(" + getBase() + ")\n";
    }

}
