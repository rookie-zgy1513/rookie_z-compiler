package ir.values;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.components.MipsBlock;
import backend.components.MipsFunction;
import ir.IrSymbolTable;
import ir.IrUtil;
import ir.types.ValueType;

import java.util.ArrayList;

/**
 * @Description
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Function extends Value {

    //------------------库函数-----------------
    /*
    declare i32 @getint()          ; 读取一个整数
    declare i32 @getchar()     ; 读取一个字符
    declare void @putint(i32)      ; 输出一个整数
    declare void @putch(i32)       ; 输出一个字符
    declare void @putstr(i8*)      ; 输出字符串
     */
    public static Function putstr = null;   // declare void @putstr(i8*)
    public static Function putint = null;   // declare void @putint(i32)
    public static Function putch = null;   // declare void @putch(i32)
    public static Function getint = null;   // declare i32 @getint()
    public static Function getchar = null;  // declare void @putch(i32)

    /**
     * 是否是链接来的库函数
     */
    private boolean isLibFunc = false;

    public boolean isLibFunc() {
        return isLibFunc;
    }

    /**
     * 形参列表
     */
    private final ArrayList<Value> argValues = new ArrayList<>();
    /**
     * 下属基本块
     */
    private final ArrayList<BasicBlock> basicBlocks = new ArrayList<>();
    /**
     * 函数返回类型
     */
    private final ValueType returnType;

    /**
     * 下属符号表
     */
    private IrSymbolTable symbolTable;

    /**
     * @param name       函数名
     * @param returnType 函数返回类型
     * @param argTypes   函数参数的类型
     */
    public Function(String name, ValueType returnType, ArrayList<ValueType> argTypes, Boolean isLibFunc) {
        // 全局符号前+@
        super("@" + name, returnType, Module.getInstance());
        this.returnType = returnType;
        this.isLibFunc = isLibFunc;
        for (int i = 0; i < argTypes.size(); i++) {
            addArgByValueType(argTypes.get(i), i);
        }
    }

    public ArrayList<Value> getArgValues() {
        return argValues;
    }

    public ArrayList<BasicBlock> getBasicBlocks() {
        return basicBlocks;
    }

    public void setBasicBlocks(ArrayList<BasicBlock> newBlocks) {
        basicBlocks.clear();
        basicBlocks.addAll(newBlocks);
    }

    public ValueType getReturnType() {
        return returnType;
    }

    public void setSymbolTable(IrSymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    /**
     * 给函数添加新参数
     * 会将新参数加入符号表 构建对应Value并加入参数表
     *
     * @param valueType 参数的类型
     */
    public void addArgByValueType(ValueType valueType, int argNumber) {
        Value arg = new Value("%arg" + argValues.size(), valueType, this, argNumber);
        argValues.add(arg);
    }

    /**
     * 向基本块列表的尾部添加基本块
     */
    public void addBlock(BasicBlock block) {
        basicBlocks.add(block);
    }

    /**
     * 获取函数头部的第一个基本块(入口块)
     */
    public BasicBlock getHeadBlock() {
        return basicBlocks.get(0);
    }

    // define dso_local i32 @a2(i32 %0, i32* %1) {
    //    %3 = alloca i32*
    //    ret i32 %9
    //}
    // declare void @putint(i32)
    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        // 头部
        if (!isLibFunc) {
            stringBuilder.append("define dso_local ");
        } else {
            stringBuilder.append("declare ");
        }
        stringBuilder.append(getReturnType())
                .append(" ")
                .append(getName());

        // 非库函数：完整的函数参数列表以及函数主体
        if (!isLibFunc) {
            // 参数列表
            stringBuilder.append("(");
            IrUtil.appendParamList(stringBuilder, argValues);
            stringBuilder.append(")");
            // 函数主体
            stringBuilder.append(" {\n");
            for (BasicBlock block : basicBlocks) {
                stringBuilder.append(block);
            }
            stringBuilder.append("}");
        }
        // 库函数：仅有带类型的参数列表
        else {
            stringBuilder.append("(");
            for (Value arg : argValues) {
                stringBuilder.append(arg.getType()).append(", ");
            }
            IrUtil.cutTailComma(stringBuilder);
            stringBuilder.append(")");
        }
        stringBuilder.append("\n");
        return stringBuilder.toString();
    }

    @Override
    public void buildMips() {
        // 非内建函数才需要解析
        if (!isLibFunc) {
            MipsFactory.curIrFunction = this;
            // 解析块
            for (BasicBlock basicBlock : basicBlocks) {
                basicBlock.buildMips();
            }
            // 将块加入函数，并完善跳转关系
            MipsFunction mipsFunction = MipsFactory.irFunction2MipsFunction(this);
            MipsBlock firstMipsBlock = MipsFactory.irBlock2MipsBlock(getHeadBlock());
            mipsFunction.blockSerialize(firstMipsBlock);
        }
    }

}
