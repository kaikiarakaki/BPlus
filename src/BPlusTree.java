    import java.util.ArrayList;
import java.util.List;

public class BPlusTree {

    private static final int ORDER = 4;
    private static final int MAX_KEYS = ORDER - 1;   // 3

    private Node root;

    abstract static class Node {
        List<Integer> keys = new ArrayList<>();
        boolean isLeaf;
    }

    static class InternalNode extends Node {
        List<Node> children = new ArrayList<>();

        InternalNode() {
            this.isLeaf = false;
        }
    }

    static class LeafNode extends Node {
        LeafNode next;

        LeafNode() {
            this.isLeaf = true;
            this.next = null;
        }
    }

    public BPlusTree() {
        root = new LeafNode();
    }

    public void insert(int key) {
        root = insertRecursive(root, key);
    }

    private Node insertRecursive(Node node, int key) {
        if (node.isLeaf) {
            LeafNode leaf = (LeafNode) node;
            insertIntoLeaf(leaf, key);
            return splitIfNeeded(leaf);
        } else {
            InternalNode internal = (InternalNode) node;
            int i = findIndex(internal.keys, key);
            
            if (internal.children.isEmpty()) {
                internal.children.add(new LeafNode());
            }
            if (i >= internal.children.size()) {
                i = internal.children.size() - 1;
            }

            Node newChild = insertRecursive(internal.children.get(i), key);

            if (newChild != internal.children.get(i)) {
                int splitKey = newChild.keys.get(0);
                internal.keys.add(i, splitKey);
                internal.children.add(i + 1, newChild);
            }
            return splitIfNeeded(internal);
        }
    }

    private void insertIntoLeaf(LeafNode leaf, int key) {
        int i = findIndex(leaf.keys, key);
        if (i < leaf.keys.size() && leaf.keys.get(i) == key) return;
        leaf.keys.add(i, key);
    }

    private int findIndex(List<Integer> keys, int key) {
        int i = 0;
        while (i < keys.size() && key > keys.get(i)) i++;
        return i;
    }

    private Node splitIfNeeded(Node node) {
        if (node.keys.size() <= MAX_KEYS) return node;

        if (node.isLeaf) {
            LeafNode leaf = (LeafNode) node;
            LeafNode newLeaf = new LeafNode();

            int mid = (leaf.keys.size() + 1) / 2;
            newLeaf.keys.addAll(leaf.keys.subList(mid, leaf.keys.size()));
            leaf.keys = new ArrayList<>(leaf.keys.subList(0, mid));

            newLeaf.next = leaf.next;
            leaf.next = newLeaf;

            return newLeaf;
        } else {
            InternalNode internal = (InternalNode) node;
            InternalNode newInternal = new InternalNode();

            int mid = internal.keys.size() / 2;
            int upKey = internal.keys.get(mid);

            newInternal.keys.addAll(internal.keys.subList(mid + 1, internal.keys.size()));
            newInternal.children.addAll(internal.children.subList(mid + 1, internal.children.size()));

            internal.keys = new ArrayList<>(internal.keys.subList(0, mid));
            internal.children = new ArrayList<>(internal.children.subList(0, mid + 1));

            if (root == internal) {
                InternalNode newRoot = new InternalNode();
                newRoot.keys.add(upKey);
                newRoot.children.add(internal);
                newRoot.children.add(newInternal);
                root = newRoot;
                return root;
            }
            return newInternal;
        }
    }

    public List<Integer> rangeQuery(int start, int end) {
        List<Integer> result = new ArrayList<>();
        LeafNode leaf = findFirstLeaf(start);

        while (leaf != null) {
            for (int k : leaf.keys) {
                if (k > end) return result;
                if (k >= start) result.add(k);
            }
            leaf = leaf.next;
        }
        return result;
    }

    private LeafNode findFirstLeaf(int key) {
        Node current = root;
        while (!current.isLeaf) {
            InternalNode internal = (InternalNode) current;
            int i = findIndex(internal.keys, key);
            if (i >= internal.children.size()) i = internal.children.size() - 1;
            current = internal.children.get(i);
        }
        return (LeafNode) current;
    }

    public void delete(int key) {
        deleteRecursive(root, key);
    }

    private void deleteRecursive(Node node, int key) {
        if (node.isLeaf) {
            LeafNode leaf = (LeafNode) node;
            leaf.keys.remove(Integer.valueOf(key));
        } else {
            InternalNode internal = (InternalNode) node;
            int i = findIndex(internal.keys, key);
            if (i >= internal.children.size()) i = internal.children.size() - 1;
            deleteRecursive(internal.children.get(i), key);
        }
    }

    public void printLeaves() {
        System.out.println("\n=== ENCADEAMENTO DAS FOLHAS ===");
        LeafNode leaf = findFirstLeaf(Integer.MIN_VALUE);
        while (leaf != null) {
            System.out.printf("Folha: %-15s -> next: %s%n", 
                leaf.keys, 
                leaf.next != null ? leaf.next.keys : "null");
            leaf = leaf.next;
        }
    }

    public static void main(String[] args) {
        BPlusTree tree = new BPlusTree();

        System.out.println("Inserindo valores de 1 a 30...");
        for (int i = 1; i <= 30; i++) {
            tree.insert(i);
        }

        System.out.println("\nRange Query (1-30):");
        System.out.println(tree.rangeQuery(1, 30));

        System.out.println("\nRemovendo 5, 10, 15, 20, 25...");
        tree.delete(5);
        tree.delete(10);
        tree.delete(15);
        tree.delete(20);
        tree.delete(25);

        System.out.println("\nRange Query apos remocoes:");
        System.out.println(tree.rangeQuery(1, 30));

        tree.printLeaves();
        System.out.println("\nExecucao finalizada com sucesso!");
    }
}
