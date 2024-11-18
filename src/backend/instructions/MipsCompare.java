package backend.instructions;

import backend.operands.MipsOperand;

/**
 * @Description slt这种比较指令
 * @Author RooKie_Z
 * @Date 2024/11/17
 */
public class MipsCompare extends MipsInstruction {

    /**
     * 比较的类型
     */
    private MipsCondType type;

    public MipsCompare(MipsCondType type, MipsOperand dst, MipsOperand src1, MipsOperand src2) {
        super(dst, src1, src2);
        this.type = type;
    }

    @Override
    public String toString() {
        return "s" + type + "\t" + dst + ",\t" + getSrc(1) + ",\t" + getSrc(2) + "\n";
    }

}
