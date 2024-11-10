package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.values.BasicBlock;
import token.Token;

/**
 * @Description 逻辑或表达式 LOrExp → LAndExp | LOrExp '||' LAndExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class LOrExpNode extends Node {

    private LOrExpNode lOrExpNode;
    private Token orToken;
    private LAndExpNode lAndExpNode;

    private BasicBlock trueBranch;
    private BasicBlock falseBranch;

    public LOrExpNode(LOrExpNode lOrExpNode, LAndExpNode lAndExpNode, Token orToken) {
        super(NodeType.LOrExp);
        this.lOrExpNode = lOrExpNode;
        this.lAndExpNode = lAndExpNode;
        this.orToken = orToken;
    }

    public void setTrueBranch(BasicBlock trueBranch) {
        this.trueBranch = trueBranch;
    }

    public void setFalseBranch(BasicBlock falseBranch) {
        this.falseBranch = falseBranch;
    }

    //LOrExp → LAndExp | LOrExp '||' LAndExp
    @Override
    public void print() {
        if (orToken == null) {
            lAndExpNode.print();
        } else {
            lOrExpNode.print();
            orToken.print();
            lAndExpNode.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {
        if (orToken == null) {
            lAndExpNode.visit();
        } else {
            lOrExpNode.visit();
            lAndExpNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (orToken == null) {
            handleSingleLAndExp();
        } else {
            BasicBlock conBranch = IrBuilder.buildBasicBlock(IrFactory.curFunction);
            lOrExpNode.setTrueBranch(trueBranch);
            lOrExpNode.setFalseBranch(conBranch);
            lOrExpNode.buildIr();

            IrFactory.curBlock = conBranch;
            handleSingleLAndExp();
        }
    }

    private void handleSingleLAndExp() {
        lAndExpNode.setTrueBranch(trueBranch);
        lAndExpNode.setFalseBranch(falseBranch);
        lAndExpNode.buildIr();
    }
}
