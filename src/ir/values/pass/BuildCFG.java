package ir.values.pass;

import ir.values.BasicBlock;
import ir.values.Function;
import ir.values.Module;
import ir.values.instructions.Br;
import ir.values.instructions.Instruction;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * @Description 控制流图分析
 * 控制流的产生源于块之间的跳转关系，即末尾的Br指令
 * 透过Br指令中带有的跳转参数，即可构筑各个块之间的跳转关系
 * @Author RooKie_Z
 * @Date 2024/12/1
 */
public class BuildCFG {

    public static void pass() {
        ArrayList<Function> functions = Module.getFunctions();
        for (Function function : functions) {
            if (!function.isLibFunc()) {
                buildBlockPreSuc(function);
            }
        }
    }

    /**
     * 构建指定函数的控制流
     */
    public static void buildBlockPreSuc(Function function) {
        // 从首个块开始dfs，因为该dfs一定可以到达所有的控制块（仅考虑连通性）
        BasicBlock entryBlock = function.getHeadBlock();
        dfsBlock(entryBlock);
        // 删除无用的基本块
        clearUnreachableBlock(function, entryBlock);
    }

    private static final HashSet<BasicBlock> visited = new HashSet<>();

    /**
     * DFS
     * 构建指定块的控制流
     */
    private static void dfsBlock(BasicBlock curBlock) {
        visited.add(curBlock);
        Instruction instruction = curBlock.getInstructions().getLast();
        if (instruction instanceof Br br) {
            if (br.hasCondition()) {
                BasicBlock trueBlock = (BasicBlock) br.getOp(2);
                addEdge(curBlock, trueBlock);
                BasicBlock falseBlock = (BasicBlock) br.getOp(3);
                addEdge(curBlock, falseBlock);
            } else {
                BasicBlock nextBlock = (BasicBlock) br.getOp(1);
                addEdge(curBlock, nextBlock);
            }
        }
    }

    /**
     * 确立前驱和后继的关系，并尝试访问后继
     */
    private static void addEdge(BasicBlock preBlock, BasicBlock sucBlock) {
        preBlock.addSucBlock(sucBlock);
        sucBlock.addPreBlock(preBlock);
        if (!visited.contains(sucBlock)) {
            dfsBlock(sucBlock);
        }
    }

    private static void clear(Function func) {
        for (BasicBlock block : func.getBasicBlocks()) {
            block.getSucBlocks().clear();
            block.getPreBlocks().clear();
        }
    }

    /**
     * 注意这里的是并不严谨的，只是删除了前驱为 0 的节点，并且更新了其后继的前驱节点
     * 但是如果更新后的后继也成了前驱为 0 的节点，那么就无能为力了，可以考虑用一个不动点去优化
     * 但是我懒了。
     *
     * @param function 当前函数
     */
    private static void clearUnreachableBlock(Function function, BasicBlock entryBlock) {
        ArrayList<BasicBlock> newBlocks = new ArrayList<>();

        for (BasicBlock block : function.getBasicBlocks()) {
            // 找到了没有前驱且不是入口的基本块
            if (block.getPreBlocks().isEmpty() && block != entryBlock) {
                // 删除其后继结点与自己的关系
                for (BasicBlock sucBlock : block.getSucBlocks()) {
                    sucBlock.getPreBlocks().remove(block);
                }
                for (Instruction instruction : block.getInstructions()) {
                    instruction.dropAllOperands();
                }
                block.delAllInstruction();
            } else {
                newBlocks.add(block);
            }
        }
        function.setBasicBlocks(newBlocks);
    }

}
