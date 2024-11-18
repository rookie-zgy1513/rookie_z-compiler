package backend.instructions;

import backend.operands.MipsOperand;

/**
 * @Description sw rt, offset(base) | sb rt, offset(base)
 * @Author RooKie_Z
 * @Date 2024/11/17
 */
public class MipsStore extends MipsInstruction {

    //byte or word
    boolean isByte;

    /**
     * store的三个操作数均为use而非def
     */
    public MipsStore(MipsOperand src, MipsOperand addr, MipsOperand offset, boolean isByte) {
        super(src, addr, offset, true);
        this.isByte = isByte;
    }

    public boolean isByte() {
        return isByte;
    }

    public MipsOperand getSrc() {
        return getSrc(1);
    }

    public MipsOperand getBase() {
        return getSrc(2);
    }

    public MipsOperand getOffset() {
        return getSrc(3);
    }

    @Override
    public String toString() {
        return isByte ? "sb\t" + getSrc() + ",\t" + getOffset() + "(" + getBase() + ")\n" : "sw\t" + getSrc() + ",\t" + getOffset() + "(" + getBase() + ")\n";
    }

}
