package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.IrUtil;
import ir.types.IntType;
import ir.values.Value;
import ir.values.constants.ConstArray;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.constants.Constant;
import token.Token;
import token.TokenType;

import java.util.ArrayList;

/**
 * @Description 变量初值 InitVal → Exp | '{' [ Exp { ',' Exp } ] '}' | StringConst
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class InitValNode extends Node {

    private ExpNode expNode;
    private Token lBrace;
    private ArrayList<ExpNode> expNodes;
    private ArrayList<Token> commas;
    private Token rBrace;
    private Token stringConstToken;
    private BTypeNode valueType;
    private int len;

    public InitValNode(ExpNode expNode, Token lBrace, ArrayList<ExpNode> expNodes, ArrayList<Token> commas, Token rBrace, Token stringConstToken) {
        super(NodeType.InitVal);
        this.expNode = expNode;
        this.lBrace = lBrace;
        this.expNodes = expNodes;
        this.commas = commas;
        this.rBrace = rBrace;
        this.stringConstToken = stringConstToken;
    }

    public void setValueType(BTypeNode bTypeNode) {
        this.valueType = bTypeNode;
    }

    public void setLen(int len) {
        this.len = len;
    }

    // InitVal → Exp | '{' [ Exp { ',' Exp } ] '}' | StringConst
    @Override
    public void print() {
        if (expNode != null) {
            expNode.print();
        } else if (stringConstToken != null) {
            stringConstToken.print();
        } else {
            if (lBrace != null) {
                lBrace.print();
                if (!expNodes.isEmpty()) {
                    expNodes.get(0).print();
                    if (!commas.isEmpty()) {
                        for (int i = 0; i < commas.size(); i++) {
                            commas.get(i).print();
                            expNodes.get(i + 1).print();
                        }
                    }
                }
                rBrace.print();
            }
        }
        printNodeType();
    }

    //  变量初值 InitVal → Exp | '{' [ Exp { ',' Exp } ] '}' | StringConst
    @Override
    public void visit() {
        if (lBrace != null) {
            if (!expNodes.isEmpty()) {
                for (ExpNode expNode : expNodes) {
                    expNode.visit();
                }
            }
        } else if (expNode != null) {
            expNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (expNode != null) {
            expNode.buildIr();
            if (IrFactory.isBuildingConstExp) {
                if (valueType.getBTypeToken().type == TokenType.CHARTK) {
                    int tmpInt = IrFactory.synInt & 0xff;
                    IrFactory.synValue = new ConstChar(8, tmpInt);
                } else {
                    IrFactory.synValue = new ConstInt(32, IrFactory.synInt);
                }
            }
        } else if (stringConstToken != null) {
            ArrayList<Constant> constantInitArray = new ArrayList<>();
            ArrayList<Value> flattenValueArray = new ArrayList<>();
            String content = stringConstToken.content;
            int length = content.length();
            int escapeNum = 0;

            for (int i = 1; i < length - 1; i++) {
                ConstChar ch;
                if (content.charAt(i) != '\\') {
                    ch = new ConstChar(8, content.charAt(i));
                } else {
                    if (i + 1 < length && IrUtil.isEscapeChar(content.charAt(i + 1))) {
                        ch = new ConstChar(8, IrUtil.getEscapeValue(content.charAt(i + 1)));
                        i++;
                        escapeNum++;
                    } else {
                        ch = new ConstChar(8, content.charAt(i));
                    }
                }
                constantInitArray.add(ch);
                flattenValueArray.add(ch);
            }
            for (int i = 0; i < len - (length - 2) + escapeNum; i++) {
                constantInitArray.add(ConstChar.ZERO());
                flattenValueArray.add(ConstChar.ZERO());
            }
            IrFactory.synValue = new ConstArray(constantInitArray);
            IrFactory.synValueArray = flattenValueArray;
        } else {
            if (IrSymbolTableStack.isBuildingGlobalSymbolTable()) {
                ArrayList<Constant> constantInitArray = new ArrayList<>();
                for (ExpNode expNode1 : expNodes) {
                    expNode1.buildIr();
                    if (valueType.getBTypeToken().type == TokenType.CHARTK && IrFactory.synValue.getType() instanceof IntType) {
                        int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                        IrFactory.synValue = new ConstChar(8, tmpInt);
                        constantInitArray.add((ConstChar) IrFactory.synValue);
                    } else {
                        constantInitArray.add((ConstInt) IrFactory.synValue);
                    }
                }
                for (int i = 0; i < len - expNodes.size(); i++) {
                    if (valueType.getBTypeToken().type == TokenType.CHARTK) {
                        constantInitArray.add(ConstChar.ZERO());
                    } else {
                        constantInitArray.add(ConstInt.ZERO());
                    }
                }
                IrFactory.synValue = new ConstArray(constantInitArray);
            } else {
                ArrayList<Value> flattenValueArray = new ArrayList<>();

                for (ExpNode expNode : expNodes) {
                    expNode.buildIr();
                    if (valueType.getBTypeToken().type == TokenType.CHARTK && IrFactory.synValue.getType() instanceof IntType) {
                        if (IrFactory.synValue instanceof ConstInt) {
                            int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                            IrFactory.synValue = new ConstChar(8, tmpInt);
                        } else {
                            IrFactory.synValue = IrBuilder.buildTruncInstruction(IrFactory.synValue, IrFactory.curBlock);
                        }
                        flattenValueArray.add(IrFactory.synValue);
                    } else {
                        flattenValueArray.add(IrFactory.synValue);
                    }
                }
                /*
                for (int i = 0; i < len - expNodes.size(); i++) {
                    if (valueType.getBTypeToken().type == TokenType.CHARTK) {
                        flattenValueArray.add(ConstChar.ZERO());
                    } else {
                        flattenValueArray.add(ConstInt.ZERO());
                    }
                }
                 */
                IrFactory.synValueArray = flattenValueArray;
            }
        }
    }
}
