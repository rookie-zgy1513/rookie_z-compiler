package node;

import ir.IrBuilder;
import ir.IrSymbolTableStack;
import ir.types.CharType;
import ir.types.IntType;
import ir.types.PointerType;
import ir.types.VoidType;
import ir.values.Function;
import symbol.SymbolTable;
import symbol.SymbolTableStack;

import java.util.ArrayList;

/**
 * @Description 编译单元 CompUnit → {Decl} {FuncDef} MainFuncDef
 * @IMPORTANT: 终于写完了，37个类啊😭
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class CompUnitNode extends Node {

    private ArrayList<DeclNode> declNodes;
    private ArrayList<FuncDefNode> funcDefNodes;
    private MainFuncDefNode mainFuncDefNode;

    public CompUnitNode(ArrayList<DeclNode> declNodes,
                        ArrayList<FuncDefNode> funcDefNodes,
                        MainFuncDefNode mainFuncDefNode) {
        super(NodeType.CompUnit);
        this.declNodes = declNodes;
        this.funcDefNodes = funcDefNodes;
        this.mainFuncDefNode = mainFuncDefNode;
    }

    //CompUnit → {Decl} {FuncDef} MainFuncDef
    @Override
    public void print() {
        if (!declNodes.isEmpty()) {
            for (DeclNode declNode : declNodes) {
                declNode.print();
            }
        }
        if (!funcDefNodes.isEmpty()) {
            for (FuncDefNode funcDefNode : funcDefNodes) {
                funcDefNode.print();
            }
        }
        mainFuncDefNode.print();
        printNodeType();
    }

    @Override
    public void visit() {
        SymbolTable root = SymbolTable.getRootSymbolTable();
        SymbolTableStack.stackPush(root);
        if (!declNodes.isEmpty()) {
            for (DeclNode declNode : declNodes) {
                declNode.visit();
            }
        }
        if (!funcDefNodes.isEmpty()) {
            for (FuncDefNode funcDefNode : funcDefNodes) {
                funcDefNode.visit();
            }
        }
        mainFuncDefNode.visit();
        // root.bfsPrintSymbols(root);
    }

    @Override
    public void buildIr() {
        // 初始化全局符号表
        IrSymbolTableStack.init();

        // 在顶部先声明库函数
        Function.getint = IrBuilder.buildFunction("getint", new IntType(32), new ArrayList<>(), true);
        Function.getchar = IrBuilder.buildFunction("getchar", new IntType(32), new ArrayList<>(), true);
        Function.putint = IrBuilder.buildFunction("putint", new VoidType(), new ArrayList<>() {{
            add(new IntType(32));
        }}, true);
        Function.putch = IrBuilder.buildFunction("putch", new VoidType(), new ArrayList<>() {{
            add(new IntType(32));
        }}, true);
        Function.putstr = IrBuilder.buildFunction("putstr", new VoidType(), new ArrayList<>() {{
            add(new PointerType(new CharType(8)));
        }}, true);

        if (!declNodes.isEmpty()) {
            for (DeclNode declNode : declNodes) {
                declNode.buildIr();
            }
        }
        if (!funcDefNodes.isEmpty()) {
            for (FuncDefNode funcDefNode : funcDefNodes) {
                funcDefNode.buildIr();
            }
        }
        mainFuncDefNode.buildIr();

    }
}
