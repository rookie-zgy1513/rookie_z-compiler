package ir.values.instructions;

import ir.IrUtil;
import ir.types.VoidType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description 跳转指令
 * 有条件跳转：
 * br i1 <cond>, label <true>, label <false>
 * <p>
 * 无条件跳转：
 * br label <dest>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Br extends Instruction {

    private boolean conditional;

    /**
     * 无条件跳转
     * 类型void
     *
     * @param parent parent一定是BasicBlock
     * @param dest   要跳转到的基本块
     */
    public Br(BasicBlock parent, BasicBlock dest) {
        super("", new VoidType(), parent, dest);
        conditional = false;
    }

    /**
     * 有条件跳转
     *
     * @param parent      parent一定是BasicBlock
     * @param condition   跳转条件
     * @param trueBranch  条件成立时跳转到的基本块
     * @param falseBranch 条件不成立时跳转到的基本块
     */
    public Br(BasicBlock parent, Value condition, BasicBlock trueBranch, BasicBlock falseBranch) {
        super("", new VoidType(), parent, condition, trueBranch, falseBranch);
        conditional = true;
    }

    @Override
    public String toString() {
        if (conditional) {
            return "br "
                    + IrUtil.typeNameStr(getOperands().get(0)) + ", "
                    + IrUtil.typeNameStr(getOperands().get(1)) + ", "
                    + IrUtil.typeNameStr(getOperands().get(2));
        } else {
            return "br " + IrUtil.typeNameStr(getOperands().get(0));
        }
    }

}
