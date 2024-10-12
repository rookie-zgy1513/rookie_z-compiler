package node;

import error.Error;
import error.ErrorHandler;
import error.ErrorType;
import error.ErrorUtil;
import symbol.FuncSymbol;
import symbol.Symbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;

import java.util.ArrayList;

import static symbol.SymbolType.*;

/**
 * @Description 一元表达式 UnaryExp → PrimaryExp | Ident '(' [FuncRParams] ')' | UnaryOp UnaryExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class UnaryExpNode extends Node {

    private PrimaryExpNode primaryExpNode;
    private Token identToken;
    private Token lParent;
    private FuncRParamsNode funcRParamsNode;
    private Token rParent;
    private UnaryOpNode unaryOpNode;
    private UnaryExpNode unaryExpNode;

    public UnaryExpNode(PrimaryExpNode primaryExpNode, Token identToken,
                        Token lParent, FuncRParamsNode funcRParamsNode, Token rParent,
                        UnaryOpNode unaryOpNode, UnaryExpNode unaryExpNode) {
        super(NodeType.UnaryExp);
        this.primaryExpNode = primaryExpNode;
        this.identToken = identToken;
        this.lParent = lParent;
        this.funcRParamsNode = funcRParamsNode;
        this.rParent = rParent;
        this.unaryOpNode = unaryOpNode;
        this.unaryExpNode = unaryExpNode;
    }

    public int getDim() {
        if (primaryExpNode != null) {
            return primaryExpNode.getDim();
        } else if (identToken != null) {
            FuncSymbol symbol = (FuncSymbol) SymbolTableStack.getSymbol(identToken.content, SymbolType.Func);
            if (symbol == null) {
                return -2;
            } else if (symbol.getReturnType() == FuncSymbol.ReturnType.Void) {
                return -1;
            } else {
                return 0;
            }
        } else {
            return unaryExpNode.getDim();
        }
    }

    public SymbolType getType() {
        if (primaryExpNode != null) {
            return primaryExpNode.getType();
        }
        return null;
    }

    public int getParaSize() {
        if (funcRParamsNode != null) {
            return funcRParamsNode.getExpNodes().size();
        } else {
            return 0;
        }
    }

    public boolean checkSameType(SymbolType typeP, SymbolType typeR) {
        if (typeP == Int || typeP == ConstInt) {
            return (typeR == Int || typeR == ConstInt);
        } else if (typeP == Char || typeP == ConstChar) {
            return (typeR == Char || typeR == ConstChar);
        } else {
            return false;
        }
    }

    public boolean checkParamsIllegal(FuncSymbol funcSymbol) {
        if (funcRParamsNode == null) {
            return funcSymbol.getParams().isEmpty();
        } else {
            ArrayList<Symbol> fParams = funcSymbol.getParams();
            ArrayList<ExpNode> expNodes = funcRParamsNode.getExpNodes();
            if (fParams.size() != expNodes.size()) {
                ErrorHandler.addError(new Error(ErrorType.d, identToken.lineNum));
                return false;
            }
            Symbol fParam;
            ExpNode rParam;
            int rParamDim, fParamDim;
            System.out.println(fParams.size());
            for (int i = 0; i < fParams.size(); i++) {
                fParam = fParams.get(i);
                rParam = expNodes.get(i);
                rParamDim = rParam.getDim();
                fParamDim = fParam.getSymbolDim();
                System.out.println(rParam.getType() + " " + rParamDim + " " + fParam.type + " " + fParamDim);
                if (rParamDim != -2 && fParamDim != rParamDim) {
                    return false;
                } else if (rParamDim == 1 && fParamDim == 1) {
                    SymbolType typeR = rParam.getType();
                    System.out.println(typeR + " " + fParam.type);
                    if (!checkSameType(fParam.type, typeR)) {
                        return false;
                    }
                }
            }
            return true;
        }
    }

    @Override
    public void print() {
        if (primaryExpNode != null) {
            primaryExpNode.print();
        } else if (identToken != null) {
            identToken.print();
            lParent.print();
            if (funcRParamsNode != null) {
                funcRParamsNode.print();
            }
            rParent.print();
        } else {
            unaryOpNode.print();
            unaryExpNode.print();
        }
        printNodeType();
    }

    //  错误大户
    //  一元表达式 UnaryExp → PrimaryExp | Ident '(' [FuncRParams] ')' | UnaryOp UnaryExp
    //// c d e j
    @Override
    public void visit() {
        if (primaryExpNode != null) {
            primaryExpNode.visit();
        }
        //  c d e j
        //  Ident '(' [FuncRParams] ')'
        else if (identToken != null) {
            if (ErrorUtil.checkUndefinedError(identToken)) {
                FuncSymbol symbol = (FuncSymbol) SymbolTableStack.getSymbol(identToken.content, SymbolType.Func);
                if (symbol == null) {
                    ErrorHandler.addError(new Error(ErrorType.d, identToken.lineNum));
                } else if (symbol.getParams().size() != getParaSize()) {
                    ErrorHandler.addError(new Error(ErrorType.d, identToken.lineNum));
                } else if (!checkParamsIllegal(symbol)) {
                    ErrorHandler.addError(new Error(ErrorType.e, identToken.lineNum));
                }
            }
            if (funcRParamsNode != null) {
                funcRParamsNode.visit();
            }
        } else {
            unaryExpNode.visit();
        }
    }

}
