package ir.values.instructions;

import ir.types.ValueType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description Phi
 * <result> = phi [fast-math-flags] <ty> [<val0>, <label0>], [<val1>, <label1>],...
 * 根据控制流来源 来选择不同的值
 * @Author RooKie_Z
 * @Date 2024/12/1
 */
public class Phi extends Instruction {

    private int predecessorNum;

    public int getPredecessorNum() {
        return predecessorNum;
    }

    public Phi(String name, ValueType type, BasicBlock parent, int predecessorNum) {
        super(name, type, parent, true, new Value[predecessorNum * 2]);
        this.predecessorNum = predecessorNum;
    }

    public void addIncoming(Value value, BasicBlock block) {
        int i = 0;
        while (i < predecessorNum && getOp(i + 1) != null) {
            i++;
        }
        if (i < predecessorNum) {
            setUsedValue(i, value);
            setUsedValue(i + predecessorNum, block);
        } else {
            getOperands().add(predecessorNum, value);
            predecessorNum++;
            addOperands(block);
        }
        value.addUser(this);
        block.addUser(this);
    }

    /**
     * 寻找指定preBlock在该phi里对应的value
     */
    public Value getInputValForBlock(BasicBlock block) {
        for (int i = 1; i <= predecessorNum; i++) {
            if (getOp(i + predecessorNum) == block) {
                return getOp(i);
            }
        }
        System.out.println("block not found for phi!");
        return null;
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder(getName() + " = phi ").append(getType());
        for (int i = 0; i < predecessorNum; i++) {
            if (getOp(i + 1) == null) break;
            s.append(" [ ").append(getOp(i + 1).getName()).append(", ")
                    .append(getOp(i + predecessorNum + 1).getName()).append(" ], ");
        }
        s.delete(s.length() - 2, s.length());
        return s.toString();
    }

    @Override
    public void buildMips() {
    }

}
