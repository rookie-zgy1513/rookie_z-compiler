package node;

import error.ErrorUtil;
import symbol.FuncSymbol;
import symbol.Symbol;
import symbol.SymbolTableStack;
import token.Token;

import java.util.ArrayList;

/**
 * @Description 函数定义 FuncDef → FuncType Ident '(' [FuncFParams] ')' Block
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class FuncDefNode extends Node {

    private FuncTypeNode funcTypeNode;
    private Token identToken;
    private Token lParen;
    private FuncFParamsNode funcFParamsNode;
    private Token rParent;
    private BlockNode blockNode;

    public FuncDefNode(FuncTypeNode funcTypeNode, Token identToken,
                       Token lParen, FuncFParamsNode funcFParamsNode, Token rParent,
                       BlockNode blockNode) {
        super(NodeType.FuncDef);
        this.funcTypeNode = funcTypeNode;
        this.identToken = identToken;
        this.lParen = lParen;
        this.funcFParamsNode = funcFParamsNode;
        this.rParent = rParent;
        this.blockNode = blockNode;
    }

    //FuncDef → FuncType Ident '(' [FuncFParams] ')' Block
    @Override
    public void print() {
        funcTypeNode.print();
        identToken.print();
        lParen.print();
        if (funcFParamsNode != null) {
            funcFParamsNode.print();
        }
        rParent.print();
        blockNode.print();
        printNodeType();
    }

    //  函数定义 FuncDef → FuncType Ident '(' [FuncFParams] ')' Block // b g j
    @Override
    public void visit() {
        FuncSymbol.ReturnType returnType = funcTypeNode.getReturnType();
        if (ErrorUtil.checkDuplicateError(identToken)) {
            ArrayList<Symbol> params = new ArrayList<>();
            if (funcFParamsNode != null) {
                for (FuncFParamNode funcFParamNode : funcFParamsNode.getFuncFParamNodes()) {
                    params.add(ErrorUtil.transFuncFParam2Symbol(funcFParamNode));
                }
            }
            FuncSymbol funcSymbol = new FuncSymbol(identToken.content, identToken.lineNum, this, returnType, params);
            SymbolTableStack.addSymbolToPeek(funcSymbol);
        }
        if (returnType != FuncSymbol.ReturnType.Void) {
            ErrorUtil.handleNoReturnError(blockNode);
        } else {
            SymbolTableStack.setIfReturn(true);
        }

        SymbolTableStack.nodePush(this);

        if (funcFParamsNode != null) {
            funcFParamsNode.visit();
        }

        blockNode.visit();

        SymbolTableStack.setIfReturn(false);
        SymbolTableStack.pop();

    }
}
