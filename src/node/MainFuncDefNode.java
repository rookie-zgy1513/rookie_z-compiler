package node;

import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.types.IntType;
import ir.values.constants.ConstInt;
import symbol.FuncSymbol;
import symbol.Symbol;
import symbol.SymbolTableStack;
import token.Token;

import java.util.ArrayList;

/**
 * @Description 主函数定义 MainFuncDef → 'int' 'main' '(' ')' Block
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class MainFuncDefNode extends Node {

    private Token intToken;
    private Token mainToken;
    private Token lParent;
    private Token rParent;
    private BlockNode blockNode;

    public MainFuncDefNode(Token intToken, Token mainToken,
                           Token lParent, Token rParent,
                           BlockNode blockNode) {
        super(NodeType.MainFuncDef);
        this.intToken = intToken;
        this.mainToken = mainToken;
        this.lParent = lParent;
        this.rParent = rParent;
        this.blockNode = blockNode;
    }

    //MainFuncDef → 'int' 'main' '(' ')' Block
    @Override
    public void print() {
        intToken.print();
        mainToken.print();
        lParent.print();
        rParent.print();
        blockNode.print();
        printNodeType();
    }

    //  主函数定义 MainFuncDef → 'int' 'main' '(' ')' Block // g j
    @Override
    public void visit() {
        if (ErrorUtil.checkDuplicateError(mainToken)) {
            ArrayList<Symbol> params = new ArrayList<>();
            FuncSymbol funcSymbol = new FuncSymbol(mainToken.content, mainToken.lineNum, this, FuncSymbol.ReturnType.Int, params);
        }
        ErrorUtil.handleNoReturnError(blockNode);
        SymbolTableStack.nodePush(this);

        // 进入函数
        blockNode.visit();

        // 离开函数
        // 弹栈
        SymbolTableStack.pop();
    }

    @Override
    public void buildIr() {
        // 建立函数
        IrFactory.curFunction = IrBuilder.buildFunction(mainToken.content, new IntType(32), new ArrayList<>(), false);

        // 创建第一基本块
        IrFactory.curBlock = IrBuilder.buildBasicBlock(IrFactory.curFunction);

        // 新建该函数的符号表，入栈
        IrFactory.curFunction.setSymbolTable(IrSymbolTableStack.push());

        blockNode.buildIr();

        if (!ErrorUtil.endWithReturn(blockNode)) {
            IrBuilder.buildRetInstruction(IrFactory.curBlock, ConstInt.ZERO());
        }

        IrSymbolTableStack.pop();
    }
}
