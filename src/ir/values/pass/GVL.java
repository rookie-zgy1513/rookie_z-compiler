package ir.values.pass;

import ir.IrBuilder;
import ir.types.CharType;
import ir.types.IntType;
import ir.types.PointerType;
import ir.types.ValueType;
import ir.values.BasicBlock;
import ir.values.Function;
import ir.values.GlobalVariable;
import ir.values.Module;
import ir.values.User;
import ir.values.instructions.Alloca;
import ir.values.instructions.Call;
import ir.values.instructions.Instruction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

/**
 * @Description Global Variable localize
 * @Author RooKie_Z
 * @Date 2024/11/30
 */
public class GVL {

    /**
     * 记录的是全局变量和调用它的函数列表
     */
    private final HashMap<GlobalVariable, HashSet<Function>> functionUsers = new HashMap<>();
    private final Module irModule = Module.getInstance();
    /**
     * 函数和它调用的函数
     */
    private final HashMap<Function, ArrayList<Function>> callers = new HashMap<>();
    /**
     * 函数和调用它的函数
     */
    private final HashMap<Function, ArrayList<Function>> callees = new HashMap<>();


    private void analyzeGlobalUse() {
        for (GlobalVariable globalVariable : irModule.getGlobalVariables()) {
            for (User user : globalVariable.getUsers()) {
                if (user instanceof Instruction userInstruction) {
                    Function userFunc = userInstruction.getParent().getParent();
                    if (!functionUsers.containsKey(globalVariable)) {
                        functionUsers.put(globalVariable, new HashSet<>());
                    }

                    if (!userFunc.equals(Function.LOOP_DEAD)) {
                        functionUsers.get(globalVariable).add(userFunc);
                    }
                }
            }
        }
    }

    /**
     * 通过遍历 irModule，获得所有的调用和被调用关系
     */
    private void buildCallGraph() {
        callers.clear();
        callees.clear();

        for (Function curFunc : Module.getFunctions()) {
            if (!curFunc.isLibFunc()) {
                if (!callers.containsKey(curFunc)) {
                    ArrayList<Function> arrayList = new ArrayList<>();
                    callers.put(curFunc, arrayList);
                }

                // Calculate all the call instruction in this function
                for (BasicBlock curBB : curFunc.getBasicBlocks()) {
                    for (Instruction curInstruction : curBB.getInstructions()) {
                        if (curInstruction instanceof Call) {
                            Call curCall = (Call) curInstruction;
                            // 被调用的函数
                            Function callee = curCall.getFunction();
                            // 如果被调用的函数不是内建函数
                            if (!callee.isLibFunc()) {
                                // 新建数组
                                if (!callees.containsKey(callee)) {
                                    ArrayList<Function> arrayList = new ArrayList<>();
                                    callees.put(callee, arrayList);
                                }
                                if (!callers.get(curFunc).contains(callee)) {
                                    callers.get(curFunc).add(callee);
                                }
                                if (!callees.get(callee).contains(curFunc)) {
                                    callees.get(callee).add(curFunc);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void localize()
    {
        Iterator<GlobalVariable> iterator = irModule.getGlobalVariables().iterator();
        while (iterator.hasNext()) {
            GlobalVariable curGlobal = iterator.next();

            // 如果没有任何一个函数使用这个全局变量
            if (!functionUsers.containsKey(curGlobal) || functionUsers.get(curGlobal).isEmpty()) {
                //curGlobal.removeSelf();
                iterator.remove();
                continue;
            }

            // Only used by one function
            if (functionUsers.containsKey(curGlobal) && functionUsers.get(curGlobal).size() == 1) {
                // 获得这个函数
                Function targetFunc = functionUsers.get(curGlobal).iterator().next();
                // 插入头块
                BasicBlock entryBlock = targetFunc.getHeadBlock();

                // 如果目标函数调用了其他函数，也不行
                if (callees.containsKey(targetFunc) || !callees.getOrDefault(targetFunc, new ArrayList<>()).isEmpty()) {
                    continue;
                }

                ValueType globalType = ((PointerType) curGlobal.getType()).getPointingType();
                if (globalType instanceof IntType || globalType instanceof CharType) {
                    // 建立一个 alloca
                    Alloca alloca = IrBuilder.buildAllocaInstruction(globalType, entryBlock);
                    for (Instruction beforeInst : entryBlock.getInstructions()) {
                        // 建立一个 store
                        if (!(beforeInst instanceof Alloca)) {
                            IrBuilder.buildStoreBeforeInstr(entryBlock, curGlobal.getInitValue(), alloca, beforeInst);
                            break;
                        }
                    }
                    // 用 alloca 代替
                    curGlobal.replaceAllUsesWith(alloca);
                    //curGlobal.removeSelf();
                    iterator.remove();
                }
            }
        }

    }

    public void pass() {
        analyzeGlobalUse();
        buildCallGraph();
        localize();
    }

}
