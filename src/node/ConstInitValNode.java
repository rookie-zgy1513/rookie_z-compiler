package node;

import ir.IrFactory;
import ir.IrUtil;
import ir.values.Value;
import ir.values.constants.ConstArray;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.constants.Constant;
import token.Token;
import token.TokenType;

import java.util.ArrayList;

/**
 * @Description 常量初值 ConstInitVal → ConstExp | '{' [ ConstExp { ',' ConstExp } ] '}' | StringConst
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ConstInitValNode extends Node {

    private ConstExpNode constExpNode;
    private Token lBrace;
    private ArrayList<ConstExpNode> constExpNodes;
    private ArrayList<Token> commas;
    private Token rBrace;
    private Token stringConstToken;
    private BTypeNode valueType;
    private int len;

    public ConstInitValNode(ConstExpNode constExpNode,
                            Token lBrace, ArrayList<ConstExpNode> constExpNodes, ArrayList<Token> commas, Token rBrace,
                            Token stringConstToken) {
        super(NodeType.ConstInitVal);
        this.constExpNode = constExpNode;
        this.lBrace = lBrace;
        this.constExpNodes = constExpNodes;
        this.commas = commas;
        this.rBrace = rBrace;
        this.stringConstToken = stringConstToken;
    }

    public void setValueType(BTypeNode valueType) {
        this.valueType = valueType;
    }

    public void setLen(int len) {
        this.len = len;
    }

    //ConstInitVal → ConstExp | '{' [ ConstExp { ',' ConstExp } ] '}' | StringConst
    @Override
    public void print() {
        if (constExpNode != null) {
            constExpNode.print();
        } else if (stringConstToken != null) {
            stringConstToken.print();
        } else {
            if (lBrace != null) {
                lBrace.print();
                if (!constExpNodes.isEmpty()) {
                    constExpNodes.get(0).print();
                    if (!commas.isEmpty()) {
                        for (int i = 0; i < commas.size(); i++) {
                            commas.get(i).print();
                            constExpNodes.get(i + 1).print();
                        }
                    }
                }
                rBrace.print();
            }
        }
        printNodeType();
    }

    //  常量初值 ConstInitVal → ConstExp | '{' [ ConstExp { ',' ConstExp } ] '}' |
    //StringConst
    @Override
    public void visit() {
        if (lBrace != null) {
            if (!constExpNodes.isEmpty()) {
                for (ConstExpNode constExpNode : constExpNodes) {
                    constExpNode.visit();
                }
            }
        } else if (constExpNode != null) {
            constExpNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (constExpNode != null) {
            constExpNode.buildIr();
            if (valueType.getBTypeToken().type == TokenType.CHARTK) {
                int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                IrFactory.synValue = new ConstChar(8, tmpInt);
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
            ArrayList<Constant> constantInitArray = new ArrayList<>();
            ArrayList<Value> flattenValueArray = new ArrayList<>();
            for (ConstExpNode constExpNode : constExpNodes) {
                constExpNode.buildIr();
                if (valueType.getBTypeToken().type == TokenType.CHARTK) {
                    int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                    IrFactory.synValue = new ConstChar(8, tmpInt);
                    constantInitArray.add((ConstChar) IrFactory.synValue);
                    flattenValueArray.add(IrFactory.synValue);
                } else {
                    constantInitArray.add((ConstInt) IrFactory.synValue);
                    flattenValueArray.add(IrFactory.synValue);
                }
            }
            for (int i = 0; i < len - constExpNodes.size(); i++) {
                if (valueType.getBTypeToken().type == TokenType.CHARTK) {
                    constantInitArray.add(ConstChar.ZERO());
                    flattenValueArray.add(ConstChar.ZERO());
                } else {
                    constantInitArray.add(ConstInt.ZERO());
                    flattenValueArray.add(ConstInt.ZERO());
                }
            }
            IrFactory.synValue = new ConstArray(constantInitArray);
            IrFactory.synValueArray = flattenValueArray;
        }
    }
}
