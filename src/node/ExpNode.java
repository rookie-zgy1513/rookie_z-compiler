package node;

import symbol.SymbolType;
import token.TokenType;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * @Description 表达式 Exp → AddExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class ExpNode extends Node {

    private AddExpNode addExpNode;

    private static final ArrayList<TokenType> expFirstSetList = new ArrayList<>(Arrays.asList(TokenType.IDENFR, TokenType.PLUS, TokenType.MINU, TokenType.NOT, TokenType.LPARENT, TokenType.INTCON, TokenType.CHRCON));

    public ExpNode(AddExpNode addExpNode) {
        super(NodeType.Exp);
        this.addExpNode = addExpNode;
    }

    public static boolean judgeExpFirstSet(TokenType tokenToJudge){
        return expFirstSetList.contains(tokenToJudge);
    }

    public int getDim() {
        return addExpNode.getDim();
    }

    public SymbolType getType() {
        return addExpNode.getType();
    }

    //Exp → AddExp
    @Override
    public void print() {
        addExpNode.print();
        printNodeType();
    }

    @Override
    public void visit() {
        addExpNode.visit();
    }

    @Override
    public void buildIr() {
        addExpNode.buildIr();
    }
}
