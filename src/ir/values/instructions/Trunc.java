package ir.values.instructions;

import ir.IrUtil;
import ir.types.CharType;
import ir.types.IntType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description <result> = trunc <ty> <value> to <ty2>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Trunc extends Instruction {

    public Trunc(String name, BasicBlock parent, Value value) {
        super(name, new CharType(8), parent, value);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(getName()).append(" = trunc ");
        stringBuilder.append(IrUtil.typeNameStr(getOperands().get(0)));
        stringBuilder.append(" to i8");
        return stringBuilder.toString();
    }

}
