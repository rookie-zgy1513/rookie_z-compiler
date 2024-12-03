package ir.values.instructions;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.components.MipsFunction;
import backend.instructions.MipsBinary;
import backend.operands.MipsOperand;
import backend.operands.MipsRealReg;
import ir.types.PointerType;
import ir.types.ValueType;
import ir.values.BasicBlock;
import ir.values.User;
import ir.values.constants.ConstArray;

/**
 * @Description 内存申请指令  该指令对应的Value应当是指针类型
 * <result> = alloca <type>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Alloca extends Instruction {

    /**
     * 处理局部常量数组的场合
     */
    private ConstArray initArray = null;
    private ValueType allocatedType = null;

    /**
     * alloca 指令没有操作数
     *
     * @param name         指令Value的名称
     * @param pointingType 要指向的类型
     * @param parent       parent一定是BasicBlock
     */
    public Alloca(String name, ValueType pointingType, BasicBlock parent) {
        super(name, new PointerType(pointingType), parent);
        allocatedType = pointingType;
    }

    /**
     * 用于处理带初值的数组常量
     * 该常量的内容被写入了alloca的地址
     * 因此该初值也由alloca对象来保存
     *
     * @param initArray 常量初值
     */
    public Alloca(String name, ValueType pointingType, BasicBlock parent, ConstArray initArray) {
        super(name, new PointerType(pointingType), parent);
        this.initArray = initArray;
        allocatedType = pointingType;
    }

    public ConstArray getInitValue() {
        return initArray;
    }

    public ValueType getAllocatedType() {
        return allocatedType;
    }

    /**
     * 只要是没有使用 gep 的，都可以在 mem2reg 中被提升
     */
    public boolean canPromotable() {
        if (getUsers().isEmpty()) {
            return true;
        }
        for (User user : getUsers()) {
            if (user instanceof GetElementPtr getElementPtr) {
                if (getElementPtr.getOp(1) == this) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return getName() + " = alloca " + allocatedType;
    }

    @Override
    public void buildMips() {
        MipsBuilder.buildComment(this.toString(), getParent());
        MipsFunction curFunction = MipsFactory.irFunction2MipsFunction(MipsFactory.curIrFunction);
        // 在栈上已经分配出的空间
        int allocatedSize = curFunction.getAllocaSize();
        MipsOperand allocatedSizeOperand = MipsBuilder.buildImmOperand(allocatedSize, true, MipsFactory.curIrFunction, getParent());
        // 记录 分配出指向类型那么多的空间
        int newSize = allocatedType.getSize();
        if (newSize % 4 != 0) {
            newSize = (newSize / 4 + 1) * 4;
        }
        curFunction.addAllocaSize(newSize);

        // 向当前Alloca指令对应的Mips对象内，存入分配好的空间的首地址，即一开始的allocaedSize
        // 栈在一开始就已经分配好了空间，这里只需要向上生长即可
        MipsOperand dst = MipsBuilder.buildOperand(this, true, MipsFactory.curIrFunction, getParent());
        MipsBuilder.buildBinary(MipsBinary.BinaryType.ADDU, dst, MipsRealReg.SP, allocatedSizeOperand, getParent());
    }

}
