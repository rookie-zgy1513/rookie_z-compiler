package node;

import error.ErrorUtil;
import symbol.CharSymbol;
import symbol.FuncSymbol;
import symbol.NumSymbol;
import symbol.Symbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;

/**
 * @Description 左值表达式 LVal → Ident ['[' Exp ']']
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class LValNode extends Node {

    private Token identToken;
    private Token lBrack;
    private ExpNode expNode;
    private Token rBrack;

    public LValNode(Token identToken, Token lBrack, ExpNode expNode, Token rbrack) {
        super(NodeType.LVal);
        this.identToken = identToken;
        this.lBrack = lBrack;
        this.expNode = expNode;
        this.rBrack = rbrack;
    }

    public Token getIdentToken() {
        return identToken;
    }

    public int getDim() {
        Symbol symbol = SymbolTableStack.getSymbol(identToken.content, null);
        if (symbol == null || (symbol instanceof FuncSymbol)) {
            return -2;
        }
        int dim;
        if (symbol instanceof NumSymbol) {
            NumSymbol numSymbol = (NumSymbol) symbol;
            dim = (expNode != null) ? numSymbol.getDim() - 1 : numSymbol.getDim();
        } else {
            CharSymbol charSymbol = (CharSymbol) symbol;
            dim = (expNode != null) ? charSymbol.getDim() - 1 : charSymbol.getDim();
        }
        return Math.max(-1, dim);
    }

    public SymbolType getType() {
        Symbol symbol = SymbolTableStack.getSymbol(identToken.content, null);
        if (symbol == null) {
            return null;
        } else if (symbol instanceof FuncSymbol) {
            return ((FuncSymbol) symbol).transReturnType2Type();
        } else {
            return symbol.type;
        }
    }

    @Override
    public void print() {
        identToken.print();
        if (lBrack != null) {
            lBrack.print();
            expNode.print();
            rBrack.print();
        }
        printNodeType();
    }

    //  左值表达式 LVal → Ident ['[' Exp ']'] // c k
    @Override
    public void visit() {
        ErrorUtil.checkUndefinedError(identToken);
        if (expNode != null) {
            expNode.visit();
        }
    }

}
