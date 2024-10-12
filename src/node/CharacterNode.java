package node;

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
}
