package node;

import token.Token;

import java.util.ArrayList;

/**
 * @Description 语句 Stmt → LVal '=' Exp ';' // 每种类型的语句都要覆盖
 * | [Exp] ';' //有无Exp两种情况
 * | Block
 * | 'if' '(' Cond ')' Stmt [ 'else' Stmt ] // 1.有else 2.无else
 * | 'for' '(' [ForStmt] ';' [Cond] ';' [ForStmt] ')' Stmt // 1. 无缺省，1种情况 2.
 * ForStmt与Cond中缺省一个，3种情况 3. ForStmt与Cond中缺省两个，3种情况 4. ForStmt与Cond全部
 * 缺省，1种情况
 * | 'break' ';' | 'continue' ';'
 * | 'return' [Exp] ';' // 1.有Exp 2.无Exp
 * | LVal '=' 'getint''('')'';'
 * | LVal '=' 'getchar''('')'';'
 * | 'printf''('StringConst {','Exp}')'';' // 1.有Exp 2.无Exp
 * | 'repeat' Stmt 'until' '(' Cond ')' ';'
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class StmtNode extends Node {

    private StmtType type;
    private ArrayList<Token> tokens;
    private ArrayList<Node> nodes;
    private ArrayList<Boolean> condFlag;    // 首个forstmt，第二个Cond, 第三个forstmt

    public StmtNode(StmtType type, ArrayList<Token> tokens, ArrayList<Node> nodes, ArrayList<Boolean> condFlag) {
        super(NodeType.Stmt);
        this.type = type;
        this.tokens = tokens;
        this.nodes = nodes;
        this.condFlag = condFlag;
    }

    @Override
    public void print() {
        int tokenPos = 0, nodePos = 0;
        switch (type) {
            // 'if' '(' Cond ')' Stmt [ 'else' Stmt ]
            case IF -> {
                // if (
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos++).print();
                // Cond
                nodes.get(nodePos++).print();
                // )
                tokens.get(tokenPos++).print();
                // Stmt
                nodes.get(nodePos++).print();
                // else Stmt
                if (tokens.size() > 3) {
                    tokens.get(tokenPos).print();
                    nodes.get(nodePos).print();
                }
            }
            // 'for' '(' [ForStmt] ';' [Cond] ';' [forStmt] ')' Stmt
            case FOR -> {
                // 'for' '('
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos++).print();
                // [ForStmt]
                if (condFlag.get(0)) {
                    nodes.get(nodePos++).print();
                }
                // ;
                tokens.get(tokenPos++).print();
                // [Cond]
                if (condFlag.get(1)) {
                    nodes.get(nodePos++).print();
                }
                // ;
                tokens.get(tokenPos++).print();
                // [ForStmt]
                if (condFlag.get(2)) {
                    nodes.get(nodePos++).print();
                }
                // )
                tokens.get(tokenPos).print();
                // Stmt
                nodes.get(nodePos).print();
            }
            // 'repeat' Stmt 'until' '(' Cond ')' ';'
            case REPEAT -> {
                //repeat
                tokens.get(tokenPos++).print();
                //stmt
                nodes.get(nodePos++).print();
                // until (
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos++).print();
                // cond
                nodes.get(nodePos).print();
                // ) ;
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos).print();
            }
            case DO -> {
                //do
                tokens.get(tokenPos++).print();
                //stmt
                nodes.get(nodePos++).print();
                // while (
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos++).print();
                // cond
                nodes.get(nodePos).print();
                // ) ;
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos).print();
            }
            // 'break' ';' | 'continue' ';'
            case BREAK, CONTINUE -> {
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos).print();
            }
            // 'return' [Exp] ';'
            case RETURN -> {
                tokens.get(tokenPos++).print();
                if (!nodes.isEmpty()) {
                    nodes.get(nodePos).print();
                }
                tokens.get(tokenPos).print();
            }
            // 'printf''('FormatString{','Exp}')'';'
            case PRINT -> {
                // printf
                tokens.get(tokenPos++).print();
                // (
                tokens.get(tokenPos++).print();
                // FormatString
                tokens.get(tokenPos++).print();
                // {','Exp}
                for (; nodePos < nodes.size(); ) {
                    tokens.get(tokenPos++).print();
                    nodes.get(nodePos++).print();
                }
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos).print();
            }
            // LVal '=' Exp ';'
            case LVALASSIGN -> {
                nodes.get(nodePos++).print();
                tokens.get(tokenPos++).print();
                nodes.get(nodePos).print();
                tokens.get(tokenPos).print();
            }
            //  [Exp] ';'
            case EXP -> {
                if (!nodes.isEmpty()) {
                    nodes.get(nodePos).print();
                }
                tokens.get(tokenPos).print();
            }
            // Block
            case BLOCK -> nodes.get(nodePos).print();

            // LVal '=' 'getint''('')'';'
            case LVALGETINT -> {
                nodes.get(nodePos).print();
                // =
                tokens.get(tokenPos++).print();
                // getint
                tokens.get(tokenPos++).print();
                // (
                tokens.get(tokenPos++).print();
                // )
                tokens.get(tokenPos++).print();
                // ;
                tokens.get(tokenPos).print();
            }

            // LVal '=' 'getchar''('')'';'
            case LVALGETCHR -> {
                nodes.get(nodePos).print();
                // =
                tokens.get(tokenPos++).print();
                // getchar
                tokens.get(tokenPos++).print();
                // (
                tokens.get(tokenPos++).print();
                // )
                tokens.get(tokenPos++).print();
                // ;
                tokens.get(tokenPos).print();
            }
        }
        printNodeType();
    }
}
