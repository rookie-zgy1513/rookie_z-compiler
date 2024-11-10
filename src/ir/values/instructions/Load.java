package ir.values.instructions;

import ir.IrUtil;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description <result> = load <ty>, <ty>* <pointer>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Load extends Instruction {

    /**
     * ValueType为指针指向的类型
     *
     * @param pointer 操作数，为指针
     */
    public Load(String name, BasicBlock parent, Value pointer) {
        super(name, IrUtil.getPointingTypeOfPointer(pointer), parent, pointer);
    }

    // %2 = load i32, i32* @c
    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(getName()).append(" = load ");  // "%2 = load "
        stringBuilder.append(getType()).append(", ");          // "i32, "
        stringBuilder.append(IrUtil.typeNameStr(getOperands().get(0)));   //"i32* @c"

        return stringBuilder.toString();
    }

}
