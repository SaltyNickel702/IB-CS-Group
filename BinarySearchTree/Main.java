public class Main {
    public static void main (String args[]) {
        Tree treeTest = new Tree();

        treeTest.load("TreeSource.csv");

        System.out.println(treeTest.get(9219684).name);
    }
}