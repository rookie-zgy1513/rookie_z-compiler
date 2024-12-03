package frontend;

import error.ErrorHandler;
import node.CompUnitNode;
import symbol.Symbol;
import symbol.SymbolTableStack;
import utils.Config;
import utils.IO;
import utils.Phases;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

/**
 * @Description 语义分析器
 * @Author RooKie_Z
 * @Date 2024/10/11
 */
public class Visitor implements Phases {

    private CompUnitNode compUnitNode;

    public Visitor(CompUnitNode compUnitNode) {
        this.compUnitNode = compUnitNode;
    }

    public void print() {
        TreeMap<Integer, ArrayList<Symbol>> visitResults = SymbolTableStack.getVisitResults();
        for (Map.Entry<Integer, ArrayList<Symbol>> entry : visitResults.entrySet()) {
            Integer key = entry.getKey();
            ArrayList<Symbol> symbols = entry.getValue();
            for (Symbol symbol : symbols) {
                IO.write(IO.IOType.VISITOR, (key + " " + symbol), true, true);
            }
        }
    }

    @Override
    public void process() {
        compUnitNode.visit();
    }

    @Override
    public void outputResult() {
        if (Config.outputErrors) {
            ErrorHandler.printErrors();
        }
        if (Config.outputVisitor) {
            print();
        }
        //SymbolTableStack.outputResult();
    }
}
