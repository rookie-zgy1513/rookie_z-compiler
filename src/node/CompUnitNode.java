package node;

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
}
