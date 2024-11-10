package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.types.PointerType;
import ir.values.constants.ConstInt;
import symbol.SymbolType;
import token.Token;

/**
 * @Description 基本表达式 PrimaryExp → '(' Exp ')' | LVal | Number | Character
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class PrimaryExpNode extends Node {
    private Token lParent;
    private ExpNode expNode;
    private Token rParent;
    private LValNode lValNode;
    private NumberNode numberNode;
    private CharacterNode characterNode;

    public PrimaryExpNode(Token lParent, ExpNode expNode, Token rParent, LValNode lValNode, NumberNode numberNode, CharacterNode characterNode) {
        super(NodeType.PrimaryExp);
        this.lParent = lParent;
        this.expNode = expNode;
        this.rParent = rParent;
        this.lValNode = lValNode;
        this.numberNode = numberNode;
        this.characterNode = characterNode;
    }

    public int getDim() {
        if (lParent != null) {
            return expNode.getDim();
        } else if (lValNode != null) {
            return lValNode.getDim();
        } else {
            return 0;
        }
    }

    public SymbolType getType() {
        if (lValNode != null) {
            return lValNode.getType();
        }
        return null;
    }

    @Override
    public void print() {
        if (lParent != null) {
            lParent.print();
            expNode.print();
            rParent.print();
        } else if (lValNode != null) {
            lValNode.print();
        } else if (numberNode != null) {
            numberNode.print();
        } else {
            characterNode.print();
        }
        printNodeType();
    }

    //  基本表达式 PrimaryExp → '(' Exp ')' | LVal | Number | Character// j
    @Override
    public void visit() {
        if (lParent != null) {
            expNode.visit();
        } else if (lValNode != null) {
            lValNode.visit();
        }
    }

    //  基本表达式 PrimaryExp → '(' Exp ')' | LVal | Number | Character
    @Override
    public void buildIr() {
        //常量
        if (IrFactory.isBuildingConstExp) {
            if (lParent != null) {
                expNode.buildIr();
            } else if (lValNode != null) {
                lValNode.buildIr();
            } else if (numberNode != null) {
                numberNode.buildIr();
            } else {
                characterNode.buildIr();
            }
            IrFactory.synValue = new ConstInt(32, IrFactory.synInt);
        } else {
            // LVal
            // 指针只能从左值中得出
            if (lValNode != null) {
                // 正在加载函数参数，且要求指针类型的value，则不进行load
                // 需要消除标记，因为后续还可能再进入primaryExp
                if (IrFactory.isBuildingPointerRParam) {
                    IrFactory.isBuildingPointerRParam = false;
                    lValNode.buildIr();
                }
                // 要求int类型的value，此处应该检查load
                // 如果是指针类型 那么进行加载
                // 指针类型在通常状态下的加载，即在此实现
                else {
                    lValNode.buildIr();
                    if (IrFactory.synValue.getType() instanceof PointerType) {
                        IrFactory.synValue = IrBuilder.buildLoadInstruction(IrFactory.synValue, IrFactory.curBlock);
                    }
                }
            } else if (lParent != null) {
                expNode.buildIr();
            } else if (numberNode != null) {
                numberNode.buildIr();
            } else {
                characterNode.buildIr();
            }
        }
    }

}
