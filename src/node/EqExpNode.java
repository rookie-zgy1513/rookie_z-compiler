package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.types.CharType;
import ir.values.Value;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.instructions.Icmp;
import token.Token;
import token.TokenType;

import java.util.Objects;

/**
 * @Description 相等性表达式 EqExp → RelExp | EqExp ('==' | '!=') RelExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class EqExpNode extends Node {

    private EqExpNode eqExpNode;
    private Token judgeToken;
    private RelExpNode relExpNode;

    public EqExpNode(EqExpNode eqExpNode, RelExpNode relExpNode, Token judgeToken) {
        super(NodeType.EqExp);
        this.eqExpNode = eqExpNode;
        this.judgeToken = judgeToken;
        this.relExpNode = relExpNode;
    }

    //EqExp → RelExp | EqExp ('==' | '!=') RelExp
    @Override
    public void print() {
        if (judgeToken == null) {
            relExpNode.print();
        } else {
            eqExpNode.print();
            judgeToken.print();
            relExpNode.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {
        if (judgeToken == null) {
            relExpNode.visit();
        } else {
            eqExpNode.visit();
            relExpNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (judgeToken == null) {
            relExpNode.buildIr();
        } else {
            eqExpNode.buildIr();
            if (Objects.equals(IrFactory.synValue.getName(), "%i165")) {
                System.out.println("Bug here");
            }
            if (IrFactory.synValue.getType() instanceof CharType) {
                if (IrFactory.synValue instanceof ConstChar) {
                    IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                } else {
                    IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                }
            }
            Value op1 = IrFactory.synValue;
            relExpNode.buildIr();
            if (Objects.equals(IrFactory.synValue.getName(), "%i165")) {
                System.out.println("Bug here");
            }
            if (IrFactory.synValue.getType() instanceof CharType) {
                if (IrFactory.synValue instanceof ConstChar) {
                    IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                } else {
                    IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                }
            }
            Value op2 = IrFactory.synValue;

            op1 = IrBuilder.buildZextInstructionIfI1(op1, IrFactory.curBlock);
            op2 = IrBuilder.buildZextInstructionIfI1(op2, IrFactory.curBlock);
            System.out.println(op1 + " " + op2);
            Icmp.CondType condType = judgeToken.type == TokenType.EQL ? Icmp.CondType.EQL : Icmp.CondType.NEQ;

            IrFactory.synValue = IrBuilder.buildIcmpInstruction(op1, op2, condType, IrFactory.curBlock);
        }
    }
}
