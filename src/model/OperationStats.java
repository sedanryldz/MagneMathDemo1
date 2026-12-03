
package model;


public class OperationStats {
    private int addCount;
    private int subCount;
    private int mulCount;
    private int divCount;

    public void increment(char op) {
        switch (op) {
            case '+': addCount++; break;
            case '-': subCount++; break;
            case '*': mulCount++; break;
            case '/': divCount++; break;
        }
    }

    public int getAddCount() { return addCount; }
    public int getSubCount() { return subCount; }
    public int getMulCount() { return mulCount; }
    public int getDivCount() { return divCount; }
}
