package node;

import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrUtil;
import ir.types.CharType;
import ir.types.IntType;
import ir.values.Value;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import token.Token;

/**
 * @Description 语句 ForStmt → LVal '=' Exp
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ForStmtNode extends Node {

    private LValNode lValNode;
    private Token assignToken;
    private ExpNode expNode;

    public ForStmtNode(LValNode lValNode, Token assignToken, ExpNode expNode) {
        super(NodeType.ForStmt);
        this.lValNode = lValNode;
        this.assignToken = assignToken;
        this.expNode = expNode;
    }

    //ForStmt → LVal '=' Exp
    @Override
    public void print() {
        lValNode.print();
        assignToken.print();
        expNode.print();
        printNodeType();
    }

    //  语句 ForStmt → LVal '=' Exp // h
    @Override
    public void visit() {
        ErrorUtil.handleConstAssignError(lValNode.getIdentToken());
        lValNode.visit();
        expNode.visit();
    }

    @Override
    public void buildIr() {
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
    }
}
