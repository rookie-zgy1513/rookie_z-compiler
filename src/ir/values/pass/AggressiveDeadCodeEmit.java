package ir.values.pass;

import ir.values.BasicBlock;
import ir.values.Function;
import ir.values.Module;
import ir.values.Value;
import ir.values.instructions.Br;
import ir.values.instructions.Call;
import ir.values.instructions.Instruction;
import ir.values.instructions.Ret;
import ir.values.instructions.Store;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;

/**
 * @Description 激进的死代码删除
 * @Author RooKie_Z
 * @Date 2024/12/1
 */
public class AggressiveDeadCodeEmit {

    /**
     * 有用指令的闭包，有用的评判标准是是不是访存指令或者与其他类似的感觉
     * 被这些指令需要的指令，这些指令的指令...就构成了有用指令的闭包
     */
    private final HashSet<Instruction> usefulInstrClosure = new HashSet<>();
    private static final Module irModule = Module.getInstance();

    public void pass() {
        ArrayList<Function> functions = irModule.getFunctions();
        for (Function function : functions) {
            if (!function.isLibFunc()) {
                deleteDeadInstructions(function);
            }
        }
    }

    /**
     * 一共有 4 种
     * 跳转：Br,Ret
     * 内存写 store
     * 有副作用的 call
     *
     * @param instruction 指令
     * @return 有用则为 true
     */
    public boolean isUseful(Instruction instruction) {
        return instruction instanceof Br ||
                instruction instanceof Ret ||
                instruction instanceof Store ||
                (instruction instanceof Call &&
                        ((Call) instruction).getFunction().hasSideEffect());
    }

    /**
     * DFS求解闭包
     */
    private void findUsefulClosure(Instruction instruction) {
        if (!usefulInstrClosure.contains(instruction)) {
            // 记录所有用到的指令
            usefulInstrClosure.add(instruction);
            for (Value operand : instruction.getOperands()) {
                if (operand instanceof Instruction) {
                    findUsefulClosure((Instruction) operand);
                }
            }
        }
    }

    private void deleteDeadInstructions(Function curFunction) {
        usefulInstrClosure.clear();
        for (BasicBlock basicBlock : curFunction.getBasicBlocks()) {
            for (Instruction instruction : basicBlock.getInstructions()) {
                if (isUseful(instruction)) {
                    findUsefulClosure(instruction);
                }
            }
        }

        // 删除不在闭包内的指令
        for (BasicBlock basicBlock : curFunction.getBasicBlocks()) {
            LinkedList<Instruction> newInstructions = new LinkedList<>();
            for (Instruction instruction : basicBlock.getInstructions()) {
                boolean delete = false;
                if (!usefulInstrClosure.contains(instruction)) {
                    instruction.dropAllOperands();
                    delete = true;
                    //instruction.eraseFromParent();
                }
                if (!delete) {
                    newInstructions.add(instruction);
                }
            }
            basicBlock.setInstructions(newInstructions);
        }
    }

}
