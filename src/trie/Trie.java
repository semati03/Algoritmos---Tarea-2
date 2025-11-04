package trie;

import node.TrieNode;

public class Trie {
    public enum Mode { FRECUENCIA, RECIENTE }

    private final TrieNode root;
    private final Mode mode;

    private long nodeCount;
    private long accessCount;

    public Trie(Mode mode) {
        this.root = new TrieNode(null);
        this.mode = mode;
        this.nodeCount = 1L;
        this.accessCount = 0L;
    }

    public TrieNode insert(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'A' && c <= 'Z') c = (char)(c - 'A' + 'a');
            if (c >= 'a' && c <= 'z') sb.append(c);
        }
        if (sb.isEmpty()) return null;

        TrieNode v = root;
        for (int i = 0; i < sb.length(); i++) {
            int idx = sb.charAt(i) - 'a';
            TrieNode child = v.getChild(idx);
            if (child == null) {
                child = new TrieNode(v);
                v.setChild(idx, child);
                nodeCount++;
            }
            v = child;
        }

        TrieNode t = v.getChild(TrieNode.ENDIDX);
        if (t == null) {
            t = new TrieNode(v);
            v.setChild(TrieNode.ENDIDX, t);
            nodeCount++;
        }
        if (!t.isTerminal()) {
            t.setTerminal(true);
            if (t.getStr() == null) t.setStr(sb.toString());
        }

        updateBest(t);
        return t;
    }

    public TrieNode descend(TrieNode node, char c) {
        int idx;
        if (c == '$') {
            idx = TrieNode.ENDIDX;
        } else {
            if (c >= 'A' && c <= 'Z') c = (char)(c - 'A' + 'a');
            if (c < 'a' || c > 'z') return null;
            idx = c - 'a';
        }
        return node.getChild(idx);
    }

    public TrieNode autocomplete(TrieNode node) {
        return node.getBestTerminal();
    }

    public void updatePriority(TrieNode node) {
        if (node == null || !node.isTerminal()) return;

        if (mode == Mode.FRECUENCIA) {
            node.setPriority(node.getPriority() + 1L);
        } else {
            accessCount += 1L;
            node.setPriority(accessCount);
        }

        updateBest(node);
    }


    private void updateBest(TrieNode start) {
        TrieNode cur = start;
        while (cur != null) {
            long newBestPrio = TrieNode.MINPRIO;
            TrieNode newBestTerm = null;

            if (cur.isTerminal()) {
                newBestPrio = cur.getPriority();
                newBestTerm = cur;
            }
            TrieNode[] children = cur.getNext();
            for (int i = 0; i < TrieNode.SIGMA; i++) {
                TrieNode ch = children[i];
                if (ch == null) continue;
                long cp = ch.getBestPriority();
                if (cp > newBestPrio) {
                    newBestPrio = cp;
                    newBestTerm = ch.getBestTerminal();
                } else if (cp == newBestPrio && cp != TrieNode.MINPRIO) {
                    TrieNode a = newBestTerm, b = ch.getBestTerminal();
                    if (a != null && b != null && a.getStr() != null && b.getStr() != null) {
                        if (b.getStr().compareTo(a.getStr()) < 0) newBestTerm = b;
                    }
                }
            }

            boolean changed = (newBestPrio != cur.getBestPriority()) || (newBestTerm != cur.getBestTerminal());
            cur.setBestPriority(newBestPrio);
            cur.setBestTerminal(newBestTerm);
            if (!changed) break;
            cur = cur.getParent();
        }
    }

    public TrieNode getRoot() { return root; }
    public Mode getMode() { return mode; }
    public long getNodeCount() { return nodeCount; }
    public long getAccessCount() { return accessCount; }
}
