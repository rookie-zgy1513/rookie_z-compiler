package ir.values.pass;

import ir.values.BasicBlock;
import ir.values.Function;
import ir.values.Module;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Stack;

/**
 * @Description 循环分析
 * @Author RooKie_Z
 * @Date 2024/12/1
 */
public class LoopInfo {

    private static ArrayList<Loop> allLoops;
    private static ArrayList<Loop> loopsAtTop;

    public static void pass(){
        for(Function function : Module.getFunctions()){
            if(!function.isLibFunc()){
                allLoops = new ArrayList<>();
                loopsAtTop = new ArrayList<>();
                function.setLoops(allLoops);
                function.setLoopsAtTop(loopsAtTop);

                passLoopInFunction(function);
            }
        }
    }

    /**
     * @param function 待分析函数
     */
    private static void passLoopInFunction(Function function) {
        // 与当前块存在循环关系的块
        ArrayList<BasicBlock> latchBlocks = new ArrayList<>();
        // 按后序遍历支配树的方式，获得从内循环到外循环的基本块列表
        ArrayList<BasicBlock> blocks = DomInfo.passDominanceTreePostOrder(function);

        // 遍历所有块
        // 判断当前块是不是循环头块
        for (BasicBlock block : blocks) {
            // 遍历前驱节点, 如果支配前驱结点则存在循环
            for (BasicBlock predecessor : block.getPreBlocks()) {
                if (block.isDominating(predecessor)) {
                    latchBlocks.add(predecessor);
                }
            }
            // latchBlock 不为空，则存在循环
            if (!latchBlocks.isEmpty()) {
                // 制作出一个新的 loop
                // 从这里可以看出，此时的 block 就是入口块的意思
                Loop loop = new Loop(block, latchBlocks);
                completeLoop(latchBlocks, loop);
                // 为下一次计算做准备
                latchBlocks.clear();
            }
        }
        // 建立循环与子循环的关系
        addLoopSons(function.getHeadBlock());
    }

    /**
     * 将循环体的块加入循环中
     * 采用的是反转 CFG 图的方式
     *
     * @param latchBlocks 栓块集合
     * @param loop        当前循环
     */
    private static void completeLoop(ArrayList<BasicBlock> latchBlocks, Loop loop) {
        // bfs，将所有的闩块加入队列
        ArrayList<BasicBlock> queue = new ArrayList<>(latchBlocks);

        while (!queue.isEmpty()) {
            BasicBlock block = queue.remove(0);
            // subLoop 是当前块所在的循环，最终是目的是 subLoop 是最外层循环
            Loop subLoop = block.getLoop();
            // 当前没有子循环
            if (subLoop == null) {
                // 设置为传入循环
                block.setLoop(loop);
                if (block == loop.getEntryBlock()) {
                    continue;
                }
                // 这里加入了所有前驱，应该是循环体，除了头块以外，其他的循环体的前驱也是循环体
                queue.addAll(block.getPreBlocks());
            }
            // 当前有子循环
            else {
                // parent 是 subLoop 的外循环
                Loop parent = subLoop.getParentLoop();
                // 一直让 subLoop 为最外层循环
                while (parent != null) {
                    subLoop = parent;
                    parent = parent.getParentLoop();
                }
                // loop 是最外层
                if (subLoop == loop) {
                    continue;
                }
                subLoop.setParentLoop(loop);
                // 遍历内循环的头块的前驱，有一部分是在子循环的循环体中的（闩），其他的在外层循环体中
                for (BasicBlock predecessor : subLoop.getEntryBlock().getPreBlocks()) {
                    // 不是闩
                    if (predecessor.getLoop() != subLoop) {
                        queue.add(predecessor);
                    }
                }
            }
        }
    }

    /**
     * 建立外循环对内循环的关系
     * 登记所有的循环
     * 登记循环深度
     *
     * @param root 入口块
     */
    private static void addLoopSons(BasicBlock root) {
        Stack<BasicBlock> stack = new Stack<>();
        HashSet<BasicBlock> visited = new HashSet<>();
        stack.push(root);

        while (!stack.isEmpty()) {
            BasicBlock currentBlock = stack.pop();
            visited.add(currentBlock);
            // 是 Header
            Loop subLoop = currentBlock.getLoop();

            // currentBlock 是循环头块
            if (subLoop != null && currentBlock == subLoop.getEntryBlock()) {
                Loop parentLoop = subLoop.getParentLoop();
                // subLoop 是内层的
                if (parentLoop != null) {
                    parentLoop.addSubLoop(subLoop);
                    allLoops.add(subLoop);
                }
                // 如果没有父循环，说明是顶端循环
                else {
                    loopsAtTop.add(subLoop);
                    allLoops.add(subLoop);
                }

                // 登记循环深度
                int depth = 1;
                Loop tmp = subLoop.getParentLoop();
                while (tmp != null) {
                    tmp = tmp.getParentLoop();
                    depth++;
                }
                subLoop.setLoopDepth(depth);
            }

            while (subLoop != null) {
                subLoop.addBlock(currentBlock);
                subLoop = subLoop.getParentLoop();
            }

            for (BasicBlock successor : currentBlock.getSucBlocks()) {
                if (!visited.contains(successor)) {
                    stack.push(successor);
                }
            }
        }
    }

}
