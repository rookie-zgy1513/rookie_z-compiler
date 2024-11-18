package ir.values.instructions;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.operands.MipsOperand;
import backend.operands.MipsRealReg;
import ir.IrUtil;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description <result> = srem <ty> <op1>, <op2>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Srem extends ArithmeticInstruction {

    public Srem(String name, BasicBlock parent, Value op1, Value op2) {
        super(name, parent, op1, op2);
    }

    @Override
    public String toString() {
        return getArithmeticString("srem");
    }

    /**
     * 能进入后端的取余运算只有一种：x % 1，其结果为0，直接进行move即可
     */
    @Override
    public void buildMips() {
        MipsBuilder.buildComment(this.toString(), getParent());
        if (IrUtil.getValueOfConstInt(getOp(2)) != 1) {
            System.out.println("[Srem.buildMips] 取余时y不等于1，计算错误");
        }
        MipsOperand dst = MipsBuilder.buildOperand(this, false, MipsFactory.curIrFunction, getParent());
        MipsBuilder.buildMove(dst, MipsRealReg.ZERO, getParent());
    }

}
