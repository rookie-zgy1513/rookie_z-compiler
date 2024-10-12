package node;

import error.ErrorUtil;
import symbol.CharSymbol;
import symbol.NumSymbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;
import token.TokenType;

/**
 * @Description 常量定义 ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ConstDefNode extends Node {

    private BTypeNode bTypeNode;
    private Token identToken;
    private Token lBrack;
    private ConstExpNode constExpNode;
    private Token rBrack;
    private Token assignToken;
    private ConstInitValNode constInitValNode;

    public ConstDefNode(BTypeNode bTypeNode, Token identToken,
                        Token lBrack, ConstExpNode constExpNode, Token rBrack,
                        Token assignToken, ConstInitValNode constInitValNode) {
        super(NodeType.ConstDef);
        this.bTypeNode = bTypeNode; // Ident's BTypr
        this.identToken = identToken;
        this.lBrack = lBrack;
        this.constExpNode = constExpNode;
        this.rBrack = rBrack;
        this.assignToken = assignToken;
        this.constInitValNode = constInitValNode;
    }

    //ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal
    @Override
    public void print() {
        identToken.print();
        if (lBrack != null) {
            lBrack.print();
            constExpNode.print();
            rBrack.print();
        }
        assignToken.print();
        constInitValNode.print();
        printNodeType();
    }

    //  常量定义 ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal // b k
    @Override
    public void visit() {
        // 先检查是否存在重复定义
        if (ErrorUtil.checkDuplicateError(identToken)) {
            int dim = (constExpNode != null) ? 1 : 0;
            if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                NumSymbol numSymbol = new NumSymbol(identToken.content, SymbolType.ConstInt, identToken.lineNum, this, dim);
                SymbolTableStack.addSymbolToPeek(numSymbol);
            } else {
                CharSymbol charSymbol = new CharSymbol(identToken.content, SymbolType.ConstChar, identToken.lineNum, this, dim);
                SymbolTableStack.addSymbolToPeek(charSymbol);
            }
            if (constExpNode != null) {
                constExpNode.visit();
            }
            if (constInitValNode != null) {
                constInitValNode.visit();
            }
        }
    }
}
