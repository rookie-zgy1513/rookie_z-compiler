package ir.values;

import backend.components.MipsGlobalVariable;
import backend.components.MipsModule;
import ir.types.IntType;
import ir.types.PointerType;
import ir.values.constants.ConstArray;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.constants.ConstString;
import ir.values.constants.Constant;
import ir.values.constants.ZeroInitializer;

import java.util.ArrayList;

/**
 * @Description 全局变量
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class GlobalVariable extends User {

    private final boolean isConst;

    private Constant initValue = null;

    /**
     * 常量声明一定带有初始化
     * 全局变量本身以指针形式存在
     * 全局变量以@开头
     */
    // @a = dso_local global [6 x i32] [i32 1, i32 2, i32 3, i32 4, i32 5, i32 6]
    public GlobalVariable(String name, boolean isConst, Constant initValue) {
        super("@" + name,
                new PointerType(initValue.getType()),
                Module.getInstance(),
                new ArrayList<>() {{
                    add(initValue);
                }});
        this.isConst = isConst;
        this.initValue = initValue;
    }

    public Constant getInitValue() {
        return initValue;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        // 头部
        stringBuilder.append(getName())
                .append(" = dso_local ");
        // 常量或变量
        if (isConst) {
            stringBuilder.append("constant ");
        } else {
            stringBuilder.append("global ");
        }
        // 变量类型应当为指针指向的类型
        stringBuilder.append(getOperands().get(0).getType())
                .append(" ")
                .append(getOperands().get(0))
                .append("\n");
        return stringBuilder.toString();
    }

    @Override
    public void buildMips() {
        MipsGlobalVariable mipsGlobalVariable = null;
        // 无初始值错误
        if (initValue == null) {
            System.out.println("[buildMips] GlobalVariable：initValue == null");
        }
        // 未初始化的全局数组
        else if (initValue instanceof ZeroInitializer) {
            mipsGlobalVariable = new MipsGlobalVariable(getName(), initValue.getType().getSize());
        }
        // 常量字符串
        else if (initValue instanceof ConstString) {
            mipsGlobalVariable = new MipsGlobalVariable(getName(), ((ConstString) initValue).getContent());
        }
        // int变量
        else if (initValue instanceof ConstInt) {
            mipsGlobalVariable = new MipsGlobalVariable(getName(), new ArrayList<>() {{
                add(((ConstInt) initValue).getValue());
            }}, MipsGlobalVariable.GVType.Int);
        } else if (initValue instanceof ConstChar) {
            mipsGlobalVariable = new MipsGlobalVariable(getName(), new ArrayList<>() {{
                add(((ConstChar) initValue).getValue());
            }}, MipsGlobalVariable.GVType.Char);
        }
        // int | Char数组
        else if (initValue instanceof ConstArray) {
            ArrayList<Integer> inits = new ArrayList<>();
            if (((ConstArray) initValue).getElements().get(0).getType() instanceof IntType) {
                for (Constant element : ((ConstArray) initValue).getElements()) {
                    inits.add(((ConstInt) element).getValue());
                }
                mipsGlobalVariable = new MipsGlobalVariable(getName(), inits, MipsGlobalVariable.GVType.Int);
            } else {
                for (Constant element : ((ConstArray) initValue).getElements()) {
                    inits.add(((ConstChar) element).getValue());
                }
                mipsGlobalVariable = new MipsGlobalVariable(getName(), inits, MipsGlobalVariable.GVType.Char);
            }
        }
        MipsModule.addGlobalVariable(mipsGlobalVariable);
    }

}
