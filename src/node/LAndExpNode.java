package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.types.IntType;
import ir.values.BasicBlock;
import ir.values.Value;
import ir.values.constants.ConstInt;
import ir.values.instructions.Icmp;
import token.Token;

/**
 * @Description 逻辑与表达式 LAndExp → EqExp | LAndExp '&&' EqExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class LAndExpNode extends Node {

    private LAndExpNode lAndExpNode;
    private Token andToken;
    private EqExpNode eqExpNode;

    private BasicBlock trueBranch;
    private BasicBlock falseBranch;

    public LAndExpNode(LAndExpNode lAndExpNode, Token andToken, EqExpNode eqExpNode) {
        super(NodeType.LAndExp);
        this.lAndExpNode = lAndExpNode;
        this.andToken = andToken;
        this.eqExpNode = eqExpNode;
    }

    public void setTrueBranch(BasicBlock trueBranch) {
        this.trueBranch = trueBranch;
    }

    public void setFalseBranch(BasicBlock falseBranch) {
        this.falseBranch = falseBranch;
    }

    //LAndExp → EqExp | LAndExp '&&' EqExp
    @Override
    public void print() {
        if (lAndExpNode == null) {
            eqExpNode.print();
        } else {
            lAndExpNode.print();
            andToken.print();
            eqExpNode.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {
        if (andToken == null) {
            eqExpNode.visit();
        } else {
            lAndExpNode.visit();
            eqExpNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (andToken == null) {
            handleSingleEqExp();
        } else {
            BasicBlock conBranch = IrBuilder.buildBasicBlock(IrFactory.curFunction);
            lAndExpNode.setTrueBranch(conBranch);
            lAndExpNode.setFalseBranch(falseBranch);
            lAndExpNode.buildIr();

            IrFactory.curBlock = conBranch;
            handleSingleEqExp();
        }
    }

    public void handleSingleEqExp() {
        eqExpNode.buildIr();
        // Br指令要求condition的类型为i1
        // 而下层可以直接到达AddExp，其结果可能是i32
        // 对于i32，判断其是否非0，以转化为i1
        IntType valueType = (IntType) IrFactory.synValue.getType();
        Value condition = IrFactory.synValue;
        if (!valueType.isI1()) {
            condition = IrBuilder.buildIcmpInstruction(condition, new ConstInt(valueType.getBits(), 0), Icmp.CondType.NEQ, IrFactory.curBlock);
        }
        IrBuilder.buildBrInstruction(condition, trueBranch, falseBranch, IrFactory.curBlock);
    }

}
