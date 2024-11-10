package ir.values.instructions;

import ir.IrUtil;
import ir.types.IntType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description 具有<result> = <arithmetic type> <ty> <op1>, <op2>形式的指令 即四则运算
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class ArithmeticInstruction extends Instruction {

    public ArithmeticInstruction(String name, BasicBlock parent, Value op1, Value op2) {
        super(name, new IntType(32), parent, op1, op2);
    }

    public String getArithmeticString(String arithmeticTypeName) {
        return getName() + " = " + arithmeticTypeName + " " +
                IrUtil.typeNameStr(getOperands().get(0)) + ", " +
                getOperands().get(1).getName();
    }

}
