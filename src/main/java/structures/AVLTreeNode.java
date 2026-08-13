package structures;

public class AVLTreeNode<E extends Comparable<? super E>> {

    private E value;
    private AVLTreeNode<E> left;
    private AVLTreeNode<E> right;
    private int height;

    public AVLTreeNode(E value) {
        this.value = value;
        this.left = null;
        this.right = null;
        this.height = 1;
    }

    public E getValue() {
        return value;
    }

    public void setValue(E value) {
        this.value = value;
    }

    public AVLTreeNode<E> getLeft() {
        return left;
    }

    public void setLeft(AVLTreeNode<E> left) {
        this.left = left;
    }

    public AVLTreeNode<E> getRight() {
        return right;
    }

    public void setRight(AVLTreeNode<E> right) {
        this.right = right;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }
}
