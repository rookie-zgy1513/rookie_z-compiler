package ir.values.instructions;

import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description Add指令
 * <result> = add <ty> <op1>, <op2>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Add extends ArithmeticInstruction {

    /**
     * @param name   指令Value的名称
     * @param parent parent一定是BasicBlock
     * @param op1    所属操作数1
     * @param op2    所属操作数2
     */
    public Add(String name, BasicBlock parent, Value op1, Value op2) {
        super(name, parent, op1, op2);
    }

    @Override
    public String toString() {
        return getArithmeticString("add");
    }

}
