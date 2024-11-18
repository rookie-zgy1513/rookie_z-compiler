package backend.instructions;

import backend.operands.MipsOperand;

/**
 * @Description 位移指令
 * @Author RooKie_Z
 * @Date 2024/11/17
 */
public class MipsShift extends MipsInstruction {

    public enum ShiftType {
        // 算数右移
        SRA,
        // 逻辑左移
        SLL,
        // 逻辑右移
        SRL
    }

    private ShiftType shiftType;
    private int shift;

    public MipsShift(ShiftType shiftType, MipsOperand dst, MipsOperand src, int shift) {
        super(dst, src);
        this.shiftType = shiftType;
        this.shift = shift;
    }

    @Override
    public String toString() {
        String instr = "sll";
        if (shiftType.equals(ShiftType.SRA)) {
            instr = "sra";
        } else if (shiftType.equals(ShiftType.SRL)) {
            instr = "srl";
        }
        return instr + "\t" + getDst() + ",\t" + getSrc(1) + ",\t" + shift + "\n";
    }

}
