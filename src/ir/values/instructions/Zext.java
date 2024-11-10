package ir.values.instructions;

import ir.IrUtil;
import ir.types.IntType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description 类型转换 将ty类型的value转换为ty2类型
 * <result> = zext <ty> <value> to <ty2>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Zext extends Instruction {

    public Zext(String name, BasicBlock parent, Value value) {
        super(name, new IntType(32), parent, value);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(getName()).append(" = zext ");
        stringBuilder.append(IrUtil.typeNameStr(getOperands().get(0)));
        stringBuilder.append(" to i32");
        return stringBuilder.toString();
    }

}
