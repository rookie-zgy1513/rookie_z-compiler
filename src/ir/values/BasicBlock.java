package ir.values;

import ir.types.LabelType;
import ir.values.instructions.Instruction;

import java.util.LinkedList;

/**
 * @Description 基本块
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class BasicBlock extends Value {

    /**
     * 指令序列
     */
    private final LinkedList<Instruction> instructions = new LinkedList<>();

    /**
     * 构造函数
     *
     * @param name   基本块名称
     * @param parent 所属的Function
     */
    public BasicBlock(String name, Value parent) {
        super("%b" + name, new LabelType(), parent);
    }

    /**
     * 返回该基本块所属的函数
     */
    public Function getParentFunction(){
        return (Function) super.getParent();
    }

    /**
     * 在指令序列末尾添加一条指令
     *
     * @param instruction 要添加的指令
     */
    public void addInstruction(Instruction instruction) {
        instructions.add(instruction);
    }

    /**
     * 在指令序列头部添加一条指令
     * @param instruction   要添加的指令
     */
    public void addInstructionAtHead(Instruction instruction){
        instructions.addFirst(instruction);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(getName().substring(1)).append(":\n");
        for (Instruction instruction : instructions) {
            stringBuilder.append("\t").append(instruction).append("\n");
        }
        return stringBuilder.toString();
    }
}
