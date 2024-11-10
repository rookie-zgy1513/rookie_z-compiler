package node;

import ir.IrFactory;
import ir.IrUtil;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import token.Token;

/**
 * @Description 字符 Character → CharConst
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class CharacterNode extends Node {

    private Token charConstToken;

    public CharacterNode(Token charConstToken) {
        super(NodeType.Character);
        this.charConstToken = charConstToken;
    }

    public Token getCharConstToken() {
        return charConstToken;
    }

    @Override
    public void print() {
        charConstToken.print();
        printNodeType();
    }

    @Override
    public void visit() {

    }

    @Override
    public void buildIr() {
        String ch = charConstToken.content;
        int length = ch.length();
        int charValue = ch.charAt(length - 2);
        if (ch.charAt(1) == '\\' && length == 4 && IrUtil.isEscapeChar(ch.charAt(length - 2))) {
            charValue = IrUtil.getEscapeValue(ch.charAt(length - 2));
        }
        if (IrFactory.isBuildingConstExp) {
            IrFactory.synInt = charValue;
        }
        IrFactory.synValue = new ConstInt(32, charValue);
    }
}
