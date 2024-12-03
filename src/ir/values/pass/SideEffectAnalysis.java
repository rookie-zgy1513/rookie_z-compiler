package ir.values.pass;

import ir.values.BasicBlock;
import ir.values.Function;
import ir.values.Module;
import ir.values.instructions.Call;
import ir.values.instructions.Instruction;
import ir.values.instructions.Store;

import java.util.HashMap;

/**
 * @Description 副作用分析
 * @Author RooKie_Z
 * @Date 2024/12/1
 */
public class SideEffectAnalysis {
    /**
     * 这个表示需要被处理的 func
     */
    private static final HashMap<Function, Boolean> func2process = new HashMap<>();
    /**
     * 应该就是一个简单的函数遍历记录
     */
    private static final HashMap<Function, Boolean> func2visit = new HashMap<>();

    private static final Module irModule = Module.getInstance();

    public void pass() {
        buildCallGraph();
        Function main = Module.getInstance().getFunction("@main");
        process(main);
        main.setHasSideEffect(true);
    }

    /**
     * 初始化一个调用关系图
     */
    private void buildCallGraph() {
        // 遍历所有的函数
        for (Function function : irModule.getFunctions()) {
            function.clearCallees();
            function.setHasSideEffect(false);
            func2visit.put(function, false);

            // 如果一个函数是内建函数，那么就是有副作用的
            if (function.isLibFunc()) {
                function.setHasSideEffect(true);
                func2process.put(function, true);
                continue;
            }

            // processed 可能是另一种形式的 visited
            func2process.put(function, false);

            for (BasicBlock block : function.getBasicBlocks()) {
                for (Instruction instruction : block.getInstructions()) {
                    // 遍历 call 指令
                    if (instruction instanceof Call) {
                        Function calledFunction = ((Call) instruction).getFunction();
                        // 如果不是内联函数，就加入 callee
                        if (!calledFunction.isLibFunc()) {
                            function.addCallee(calledFunction);
                        }
                        // 认为调用内联函数是有影响的
                        else {
                            function.setHasSideEffect(true);
                            func2process.put(function, true);
                        }
                    }

                    // 如果是 store 那么就是有影响的
                    if (instruction instanceof Store) {
                        function.setHasSideEffect(true);
                        func2process.put(function, true);
                    }
                }
            }
        }
    }

    private boolean process(Function function) {
        boolean hasSideEffect = false;
        func2visit.put(function, true);

        if (func2process.get(function)) {
            hasSideEffect = function.hasSideEffect();
            for (Function callee : function.getCallees()) {
                if (!func2process.get(callee) && !func2visit.get(callee)) {
                    process(callee);
                }
            }
        } else {
            for (Function callee : function.getCallees()) {
                if (callee.hasSideEffect() ||
                        (!func2process.get(callee) && !func2visit.get(callee) && process(callee))) {
                    hasSideEffect = true;
                }
            }
        }

        func2visit.put(function, false);
        function.setHasSideEffect(hasSideEffect);
        func2process.put(function, true);
        return hasSideEffect;
    }

}
