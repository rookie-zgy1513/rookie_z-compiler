package node;

import error.ErrorUtil;
import symbol.Symbol;
import symbol.SymbolTableStack;
import token.Token;

/**
 * @Description 函数形参 FuncFParam → BType Ident ['[' ']']
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class FuncFParamNode extends Node {

    private BTypeNode bTypeNode;
    private Token identToken;
    private Token lBrack;
    private Token rBrack;

    public FuncFParamNode(BTypeNode bTypeNode, Token identToken, Token lBrack, Token rBrack) {
        super(NodeType.FuncFParam);
        this.bTypeNode = bTypeNode;
        this.identToken = identToken;
        this.lBrack = lBrack;
        this.rBrack = rBrack;
    }

    public BTypeNode getBTypeNode() {
        return bTypeNode;
    }

    public Token getIdentToken() {
        return identToken;
    }

    public int getParamDim() {
        return (lBrack == null) ? 0 : 1;
    }

    //FuncFParam → BType Ident ['[' ']']
    @Override
    public void print() {
        bTypeNode.print();
        identToken.print();
        if (lBrack != null) {
            lBrack.print();
            rBrack.print();
        }
        printNodeType();
    }

    //  函数形参 FuncFParam → BType Ident ['[' ']'] // b k
    @Override
    public void visit() {
        if (ErrorUtil.checkDuplicateError(identToken)) {
            Symbol symbol = ErrorUtil.transFuncFParam2Symbol(this);
            SymbolTableStack.addSymbolToPeek(symbol);
        }
    }
}
