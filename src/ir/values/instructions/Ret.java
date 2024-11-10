package ir.values.instructions;

import ir.IrUtil;
import ir.types.VoidType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description ret <type> <value> | ret void
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Ret extends Instruction {

    /**
     * 无返回值 ret void
     */
    public Ret(BasicBlock parent) {
        super("", new VoidType(), parent);
    }

    /**
     * 带返回值 ret <type> <value>
     *
     * @param returnValue 返回值
     */
    public Ret(BasicBlock parent, Value returnValue) {
        super("", returnValue.getType(), parent, returnValue);
    }

    // ret i32 %2
    // ret i8 %24
    // ret void
    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("ret ");  // "ret "
        if (getType() instanceof VoidType) {
            stringBuilder.append("void");         // "void"
        } else {
            stringBuilder.append(IrUtil.typeNameStr(getOperands().get(0)));          // "i32 %24"
        }

        return stringBuilder.toString();
    }

}
