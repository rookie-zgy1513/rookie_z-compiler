package node;

import utils.IO;

/**
 * @Description 结点接口
 * @Author RooKie_Z
 * @Date 2024/9/25
 */
public abstract class Node {
    public NodeType type;

    public Node(NodeType type) {
        this.type = type;
    }

    /*
     * 输出递归输出node子树的信息<NodeType>
     */
    public abstract void print();

    /**
     * 递归下降地进行语义分析 并进行错误处理
     */
    public abstract void visit();

    public void printNodeType(){
        IO.write(IO.IOType.PARSER, type.printType(), true, true);
    }
}
