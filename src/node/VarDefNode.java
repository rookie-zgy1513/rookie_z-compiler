package node;

import error.ErrorUtil;
import symbol.CharSymbol;
import symbol.NumSymbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;
import token.TokenType;

/**
 * @Description 变量定义 VarDef → Ident [ '[' ConstExp ']' ] | Ident [ '[' ConstExp ']' ] '=' InitVal
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class VarDefNode extends Node {

    private BTypeNode bTypeNode;
    private Token identToken;
    private Token lBracketToken;
    private ConstExpNode constExpNode;
    private Token rBracketToken;
    private Token assignToken;
    private InitValNode initValNode;

    public VarDefNode(BTypeNode bTypeNode, Token identToken,
                      Token lBracketToken, ConstExpNode constExpNode, Token rBracketToken,
                      Token assignToken, InitValNode initValNode) {
        super(NodeType.VarDef);
        this.bTypeNode = bTypeNode;
        this.identToken = identToken;
        this.lBracketToken = lBracketToken;
        this.constExpNode = constExpNode;
        this.rBracketToken = rBracketToken;
        this.assignToken = assignToken;
        this.initValNode = initValNode;
    }

    //VarDef → Ident [ '[' ConstExp ']' ] | Ident [ '[' ConstExp ']' ] '=' InitVal
    @Override
    public void print() {
        identToken.print();
        if (lBracketToken != null) {
            lBracketToken.print();
            constExpNode.print();
            rBracketToken.print();
        }
        if (assignToken != null) {
            assignToken.print();
            initValNode.print();
        }
        printNodeType();
    }

    //  变量定义 VarDef → Ident [ '[' ConstExp ']' ] |
    //  Ident [ '[' ConstExp ']' ] '=' InitVal // b k
    @Override
    public void visit() {
        // 先检查是否存在重复定义
        if (ErrorUtil.checkDuplicateError(identToken)) {
            int dim = (constExpNode != null) ? 1 : 0;
            if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                NumSymbol numSymbol = new NumSymbol(identToken.content, SymbolType.Int, identToken.lineNum, this, dim);
                SymbolTableStack.addSymbolToPeek(numSymbol);
            } else {
                CharSymbol charSymbol = new CharSymbol(identToken.content, SymbolType.Char, identToken.lineNum, this, dim);
                SymbolTableStack.addSymbolToPeek(charSymbol);
            }
            if (constExpNode != null) {
                constExpNode.visit();
            }
            if (initValNode != null) {
                initValNode.visit();
            }
        }
    }
}
