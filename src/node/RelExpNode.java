package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.types.CharType;
import ir.values.Value;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.instructions.Icmp;
import token.Token;

/**
 * @Description 关系表达式 RelExp → AddExp | RelExp ('<' | '>' | '<=' | '>=') AddExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class RelExpNode extends Node {

    private RelExpNode relExpNode;
    private Token relToken;
    private AddExpNode addExpNode;

    public RelExpNode(RelExpNode relExpNode, Token relToken, AddExpNode addExpNode) {
        super(NodeType.RelExp);
        this.relExpNode = relExpNode;
        this.relToken = relToken;
        this.addExpNode = addExpNode;
    }

    //RelExp → AddExp | RelExp ('<' | '>' | '<=' | '>=') AddExp
    @Override
    public void print() {
        if (relExpNode == null) {
            addExpNode.print();
        } else {
            relExpNode.print();
            relToken.print();
            addExpNode.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {
        if (relToken == null) {
            addExpNode.visit();
        } else {
            relExpNode.visit();
            addExpNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (relToken == null) {
            addExpNode.buildIr();
        } else {
            relExpNode.buildIr();
            if (IrFactory.synValue.getType() instanceof CharType) {
                if (IrFactory.synValue instanceof ConstChar) {
                    IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                } else {
                    IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                }
            }
            Value op1 = IrFactory.synValue;
            addExpNode.buildIr();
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

            Icmp.CondType condType;
            switch (relToken.type) {
                case LSS -> condType = Icmp.CondType.LSS;    // <
                case LEQ -> condType = Icmp.CondType.LEQ;    // <=
                case GRE -> condType = Icmp.CondType.GRE;    // >
                default -> condType = Icmp.CondType.GEQ;    // >=
            }
            IrFactory.synValue = IrBuilder.buildIcmpInstruction(op1, op2, condType, IrFactory.curBlock);

        }
    }
}
