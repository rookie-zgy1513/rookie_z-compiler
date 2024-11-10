package ir;

import ir.values.BasicBlock;
import ir.values.Function;
import ir.values.Value;

import java.util.ArrayList;
import java.util.Stack;

/**
 * @Description 工厂模式，   生成中间代码的递归下降过程中，存储继承属性、综合属性、当前块等全局变量（上下文）的类
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class IrFactory {

    /**
     * 当前所在基本块
     */
    public static BasicBlock curBlock = null;
    /**
     * 当前所在函数
     */
    public static Function curFunction = null;
    /**
     * 当前是否正在计算 无变量常数表达式
     * 如果是，那么综合属性只需要传递synInt，且计算情况有所减少
     */
    public static boolean isBuildingConstExp = false;
    /**
     * 当前是否在进行全局变量的初始化
     */
    public static boolean isBuildingGlobalInit = false;
    /**
     * 当前是否正在构建一个int类型的实参
     * 如果是，但是当前解析到的却是int*类型，那么需要load
     */
    public static boolean isBuildingPointerRParam = false;
    /**
     * 处理多重循环中的continue，
     * 栈顶的loopEndBlock即是当前层Continue跳转的对象
     */
    public static Stack<BasicBlock> loopEndBlockStack = new Stack<>();
    /**
     * 处理多次循环中的break
     * 栈顶的endBlock即是当前层break跳转的对象
     */
    public static Stack<BasicBlock> endBlockStack = new Stack<>();

    //=========================== 综合属性 =================================
    /**
     * Value类型列表的综合属性 up向上传递
     */
    public static ArrayList<Value> synValueArray = null;
    /**
     * Value类型的综合属性 up向上传递
     */
    public static Value synValue = null;
    /**
     * int类型的综合属性 up向上传递
     */
    public static int synInt = -114514;
    //============================= 继承属性 =================================
    /**
     * Value类型的继承属性 down向下传递
     */
    public static Value intValue = null;
    /**
     * int类型的继承属性 down向下传递
     */
    public static int intInt = -114514;

}
