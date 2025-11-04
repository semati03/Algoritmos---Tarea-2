package node;

public class TrieNode {
    public static final int SIGMA = 27; // 26 letras y '$'
    public static final int ENDIDX = SIGMA - 1;
    public static final long MINPRIO = Long.MIN_VALUE;

    private final TrieNode parent;
    private final TrieNode[] next;
    private String str;
    private long priority;
    private TrieNode bestTerminal;
    private long bestPriority;

    private boolean isTerminal;

    public TrieNode(TrieNode parent) {
        this.parent = parent;
        this.next = new TrieNode[SIGMA];
        this.str = null;
        this.priority = 0L;
        this.bestTerminal = null;
        this.bestPriority = MINPRIO;

        this.isTerminal = false;
    }

    public TrieNode getParent() { return parent; }

    public TrieNode[] getNext() { return next; }
    public TrieNode getChild(int idx) { return next[idx]; }
    public void setChild(int idx, TrieNode child) { next[idx] = child; }

    public String getStr() { return str; }
    public void setStr(String s) { str = s; }

    public long getPriority() { return priority; }
    public void setPriority(long p) { priority = p; }

    public TrieNode getBestTerminal() { return bestTerminal; }
    public void setBestTerminal(TrieNode t) { bestTerminal = t; }

    public long getBestPriority() { return bestPriority; }
    public void setBestPriority(long p) { bestPriority = p; }

    public boolean isTerminal() { return isTerminal; }
    public void setTerminal(boolean v) { isTerminal = v; }
}