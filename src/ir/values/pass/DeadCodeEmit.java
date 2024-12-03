package ir.values.pass;

import ir.values.BasicBlock;
import ir.values.Function;
import ir.values.Module;
import ir.values.instructions.Br;
import ir.values.instructions.Instruction;
import ir.values.instructions.Ret;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * @Description
 * @Author RooKie_Z
 * @Date 2024/12/1
 */
public class DeadCodeEmit {

    public static void pass() {
        ArrayList<Function> functions = Module.getFunctions();
        for (Function function : functions) {
            if (!function.isLibFunc()) {
                for (BasicBlock block : function.getBasicBlocks()) {
                    deadCodeEmit(block);
                }
            }
        }
    }

    public static void deadCodeEmit(BasicBlock block) {
        LinkedList<Instruction> instructions = new LinkedList<>(block.getInstructions());
        boolean flag = false;
        for (Instruction instruction : instructions) {
            if (flag) {
                instruction.dropAllOperands();
                instruction.eraseFromParent();
            } else if (instruction instanceof Ret || instruction instanceof Br) {
                flag = true;
            }
        }
    }

}
