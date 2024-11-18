package ir.values.instructions;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.operands.MipsOperand;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description <result> = mul <ty> <op1>, <op2>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Mul extends ArithmeticInstruction {

    public Mul(String name, BasicBlock parent, Value op1, Value op2) {
        super(name, parent, op1, op2);
    }

    @Override
    public String toString() {
        return getArithmeticString("mul");
    }

    /**
     * 将乘常数分解成多个 (+-shift) 的项
     */
    @Override
    public void buildMips() {
        MipsBuilder.buildComment(this.toString(), getParent());
        MipsOperand dst = MipsBuilder.buildOperand(this, false, MipsFactory.curIrFunction, getParent());
        Value op1 = getOp(1);
        Value op2 = getOp(2);
        MipsBuilder.buildOptMul(dst, op1, op2, MipsFactory.curIrFunction, getParent());
    }

}
