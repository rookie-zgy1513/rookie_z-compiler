package error;

import node.*;
import symbol.*;
import token.Token;
import token.TokenType;

import java.util.ArrayList;

/**
 * @Description 错误处理和符号表检查的工具
 * @Author RooKie_Z
 * @Date 2024/10/12
 */
public class ErrorUtil {

    public static Symbol transFuncFParam2Symbol(FuncFParamNode funcFParamNode) {
        Token identToken = funcFParamNode.getIdentToken();
        int dim = funcFParamNode.getParamDim();
        BTypeNode bTypeNode = funcFParamNode.getBTypeNode();
        if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
            return new NumSymbol(identToken.content, SymbolType.Int, identToken.lineNum, funcFParamNode, dim);
        } else {
            return new CharSymbol(identToken.content, SymbolType.Char, identToken.lineNum, funcFParamNode, dim);
        }
    }

    public static boolean endWithReturn(BlockNode blockNode) {
        ArrayList<BlockItemNode> blockItemNodes = blockNode.getBlockItemNodes();
        if (!blockItemNodes.isEmpty()) {
            BlockItemNode lastBlockItem = blockItemNodes.get(blockItemNodes.size() - 1);
            StmtNode lastStmt = lastBlockItem.getStmtNode();
            if (lastStmt != null) {
                return lastStmt.getType() == StmtType.RETURN;
            }
        }
        return false;
    }

    //  ================= 错误检查 =================

    /**
     * @param token 当前终结符
     * @return noDuplicateError
     */
    //  重定义
    public static boolean checkDuplicateError(Token token) {
        boolean noDuplicateError = true;
        if (SymbolTableStack.peekHasSymbol(token.content)) {
            ErrorHandler.addError(new Error(ErrorType.b, token.lineNum));
            noDuplicateError = false;
        }
        return noDuplicateError;
    }

    //  未定义
    public static boolean checkUndefinedError(Token token) {
        boolean noUndefinedError = true;
        if (!SymbolTableStack.stackHasSymbol(token.content)) {
            ErrorHandler.addError(new Error(ErrorType.c, token.lineNum));
            noUndefinedError = false;
        }
        return noUndefinedError;
    }

    //  ================= 错误处理 =================

    //  无返回
    public static void handleNoReturnError(BlockNode blockNode) {
        if (!endWithReturn(blockNode)) {
            int lineNum = blockNode.getRbraceToken().lineNum;
            ErrorHandler.addError(new Error(ErrorType.g, lineNum));
        }
    }

    //  常量赋值
    public static void handleConstAssignError(Token token) {
        if (SymbolTableStack.stackHasSymbolSameType(token.content, SymbolType.Const)) {
            ErrorHandler.addError(new Error(ErrorType.h, token.lineNum));
        }
    }

    //  break continue 乱用
    public static void handleBreakContinueOutOfLoopError(Token token) {
        if (!SymbolTableStack.inLoop()) {
            ErrorHandler.addError(new Error(ErrorType.m, token.lineNum));
        }
    }

    //  Void Return
    public static void handleVoidReturnError(Token token) {
        if (SymbolTableStack.ifNoReturn()) {
            ErrorHandler.addError(new Error(ErrorType.f, token.lineNum));
        }
    }
}
