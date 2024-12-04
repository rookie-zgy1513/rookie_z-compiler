package node;

import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.IrUtil;
import ir.types.CharType;
import ir.types.IntType;
import ir.values.Value;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.instructions.Alloca;
import symbol.CharSymbol;
import symbol.NumSymbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;
import token.TokenType;

/**
 * @Description 语句 ForStmt → LVal '=' Exp
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ForStmtNode extends Node {

    private LValNode lValNode;
    private Token assignToken;
    private ExpNode expNode;
    private BTypeNode bTypeNode;
    private Token identToken;
    private Token identAssignToken;
    private InitValNode initValNode;

    public ForStmtNode(LValNode lValNode, Token assignToken, ExpNode expNode, BTypeNode bTypeNode, Token identToken, Token identAssignToken, InitValNode initValNode) {
        super(NodeType.ForStmt);
        this.lValNode = lValNode;
        this.assignToken = assignToken;
        this.expNode = expNode;
        this.bTypeNode = bTypeNode;
        this.identToken = identToken;
        this.identAssignToken = identAssignToken;
        this.initValNode = initValNode;
    }

    //ForStmt → LVal '=' Exp
    @Override
    public void print() {
        if (lValNode != null) {
            lValNode.print();
            assignToken.print();
            expNode.print();
        } else {
            bTypeNode.print();
            identToken.print();
            identAssignToken.print();
            initValNode.print();
        }
        printNodeType();
    }

    //  语句 ForStmt → LVal '=' Exp // h
    @Override
    public void visit() {
        if (lValNode != null) {
            ErrorUtil.handleConstAssignError(lValNode.getIdentToken());
            lValNode.visit();
            expNode.visit();
        } else {
            ErrorUtil.checkDuplicateError(identToken);
            bTypeNode.visit();
            if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                NumSymbol numSymbol = new NumSymbol(identToken.content, SymbolType.Int, identToken.lineNum, this, 0);
                SymbolTableStack.addSymbolToPeek(numSymbol);
            } else {
                CharSymbol charSymbol = new CharSymbol(identToken.content, SymbolType.Char, identToken.lineNum, this, 0);
                SymbolTableStack.addSymbolToPeek(charSymbol);
            }
            initValNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (lValNode != null) {
            lValNode.buildIr();
            Value lVal = IrFactory.synValue;
            expNode.buildIr();
            Value tmpExp = IrFactory.synValue;
            if (IrUtil.getPointingTypeOfPointer(lVal).getClass() != tmpExp.getType().getClass()) {
                if (IrUtil.getPointingTypeOfPointer(lVal) instanceof CharType) {
                    if (tmpExp instanceof ConstInt) {
                        int tmpInt = ((ConstInt) tmpExp).getValue() & 0xff;
                        tmpExp = new ConstChar(8, tmpInt);
                    } else {
                        tmpExp = IrBuilder.buildTruncInstruction(tmpExp, IrFactory.curBlock);
                    }
                } else if (IrUtil.getPointingTypeOfPointer(lVal) instanceof IntType) {
                    if (tmpExp instanceof ConstChar) {
                        tmpExp = new ConstInt(32, ((ConstChar) tmpExp).getValue());
                    } else {
                        tmpExp = IrBuilder.buildZextInstruction(tmpExp, IrFactory.curBlock);
                    }
                }
            }
            Value exp = tmpExp;
            IrBuilder.buildStoreInstruction(exp, lVal, IrFactory.curBlock);
        } else {
            Alloca alloca;
            if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                alloca = IrBuilder.buildAllocaInstruction(new IntType(32), IrFactory.curBlock);
            } else {
                alloca = IrBuilder.buildAllocaInstruction(new CharType(8), IrFactory.curBlock);
            }
            IrSymbolTableStack.addSymbolToPeek(identToken.content, alloca);

            if (initValNode != null) {
                initValNode.buildIr();
                if (bTypeNode.getBTypeToken().type == TokenType.CHARTK && IrFactory.synValue.getType() instanceof IntType) {
                    if (IrFactory.synValue instanceof ConstInt) {
                        int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                        IrFactory.synValue = new ConstChar(8, tmpInt);
                    } else {
                        IrFactory.synValue = IrBuilder.buildTruncInstruction(IrFactory.synValue, IrFactory.curBlock);
                    }
                }
                IrBuilder.buildStoreInstruction(IrFactory.synValue, alloca, IrFactory.curBlock);
            }
        }
    }
}
