package ir.values.instructions;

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

}
