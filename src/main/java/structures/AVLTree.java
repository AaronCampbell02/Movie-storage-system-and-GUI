package structures;


public class AVLTree<E extends Comparable<? super E>> {
    private AVLTreeNode<E> root;
    private int size;

    public AVLTree() {
        this.root = null;
        this.size = 0;
    }

    public AVLTreeNode<E> getRoot() {
        return root;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void add(E value) {
        // Inserts node into the AVL tree via calling recursive insert method
        root = insert(this.getRoot(), value);        
    }

    private AVLTreeNode<E> insert(AVLTreeNode<E> node, E value) {
        
        if(node == null){
            size ++;
            return (new AVLTreeNode<>(value));
        }

        // add in traditional binary search tree fashion
        // if currentNode > value insert left 
        // otherwise insert to the right
        int comparison = value.compareTo(node.getValue());

        if (comparison > 0){
            node.setRight(insert(node.getRight(), value));
        }else if (comparison < 0){
            node.setLeft(insert(node.getLeft(), value));
        }else{
            return node; // if equal just ignore duplicate add
        }

        //

        updateHeight(node);
        return rebalance(node);
    }
    
    public boolean remove(E value){

        if(contains(value)){
            root = removeNode(root,value);
            size --;
            return true;
        }
        return false;
    }
    
    private AVLTreeNode<E> removeNode(AVLTreeNode<E> node, E value){
        if (node == null){
            return null;
        }

        int comparison = value.compareTo(node.getValue());
        // recurssively search for the node to be deleted
        if (comparison > 0){
            node.setRight(removeNode(node.getRight(), value));
        }else if (comparison < 0){
            node.setLeft(removeNode(node.getLeft(), value));
        }else{
            // at the node to be deleted so it must be removed
            
            //covers case of 0/1 child
            // if no children node.getRight() returns null
            if (node.getLeft() == null) {
                return node.getRight();
            } else if (node.getRight() == null) {
                return node.getLeft();
            }

            // node has two children
            // gets the smallest value on the right tree 
            // so goes right side then left until next node is null
            AVLTreeNode<E> replaceNode = getMinValueNode(node.getRight());

            //replace the current node with the similar value
            node.setValue(replaceNode.getValue());
            // deletes replacement node - this works as it is a leaf node
            // updates the right subtree to remove replacement value then reataches to the node
            node.setRight(removeNode(node.getRight(), replaceNode.getValue()));
        }

        updateHeight(node);
        return rebalance(node);

    }
    
    private AVLTreeNode<E> getMinValueNode(AVLTreeNode<E> node) {
        AVLTreeNode<E> current = node;
        //Loop down to find the leftmost leaf
        while (current.getLeft() != null) {
            current = current.getLeft();
        }
        return current;
    }

    private void updateHeight(AVLTreeNode<E> node) {
        // height of node is set to the maximum height of iether the left or right parent + 1
        int leftHeight = height(node.getLeft());
        int rightHeight = height(node.getRight());
        int newHeight = Math.max(leftHeight, rightHeight) + 1;
        node.setHeight(newHeight);

    }

    private AVLTreeNode<E> rebalance(AVLTreeNode<E> node) {
    /*
    Rebalancing a tree only occurs if the node added has a |Balance| >= 2, there are four different cases

    Left-Left - node is left heavy child node left heavy
    Left-Right - node is left heavy child node is right heavy

    Right-Right - node is right heavy child node is right heavy
    Right-Left - node is right heavy child node is left heavy

    The Matching imbalances require a single opposite rotation

    The non matching pairs require the opposite rotation respectively on each node
    starting from the child node
    */

    // determine imabalance
    int leftHeight = height(node.getLeft());
    int rightHeight = height(node.getRight());
    int balance = leftHeight - rightHeight;

    if (balance > 1) {
        //Balance of child node
        AVLTreeNode<E> leftNode = node.getLeft();
        int leftChildBalance = height(leftNode.getLeft()) - height(leftNode.getRight());

        if (leftChildBalance >= 0) {
            //Left left
            return rotateRight(node);
        } else {
            //Left-Right
            node.setLeft(rotateLeft(leftNode));
            return rotateRight(node);
        }
    }else if (balance < -1) {
        //Balance of child node
        AVLTreeNode<E> rightNode = node.getRight();
        int rightChildBalance = height(rightNode.getLeft()) - height(rightNode.getRight());

        if (rightChildBalance <= 0) {
            // Right-Right
            return rotateLeft(node);
        } else {
            // Right-Left
            node.setRight(rotateRight(rightNode));
            return rotateLeft(node);
        }
    }

    return node;
}


    public boolean contains(E value) {
        // Non recurssive method other programs call
        return contains(root,value);
    }

    private boolean contains(AVLTreeNode<E> node, E value) {
        // recurssive method to determine a value is contained in a tree

        if(node == null){
            return false;
        }

        // search in traditional binary search tree fashion
        // if currentNode > value visit left 
        // otherwise visit to the right
        int comparison = value.compareTo(node.getValue());

        if (comparison > 0){
            return (contains(node.getRight(),value));
        }else if (comparison < 0){
            return (contains(node.getLeft(),value));
        }else{
            return true; // if equal just return true
        }    
    }

    public E get(E value) {
        // Non recurssive method other programs call
        return get(root,value);
    }

    private E get(AVLTreeNode<E> node, E value) {
        // recurssive method to return the stored value in a tree for a specific node

        if(node == null){
            return null;
        }

        // search in traditional binary search tree fashion
        // if currentNode > value visit left 
        // otherwise visit to the right
        int comparison = value.compareTo(node.getValue());

        if (comparison > 0){
            return (get(node.getRight(),value));
        }else if (comparison < 0){
            return (get(node.getLeft(),value));
        }else{
            return node.getValue(); // if equal just return true
        }
    }

    private int height(AVLTreeNode<E> node) {
            if (node == null) {
        return 0;
    }
    return node.getHeight();
    }

    private AVLTreeNode<E> rotateLeft(AVLTreeNode<E> node) {
       /*
       Right child becomes parent, old parent becomes left childs right child
       */

       AVLTreeNode<E> rChild = node.getRight();

       // take rChilds left node and set to nodes right child
       AVLTreeNode<E> rlChild = rChild.getLeft();
       node.setRight(rlChild);

       rChild.setLeft(node);

       updateHeight(node);
       updateHeight(rChild);

       return rChild;
    }

    private AVLTreeNode<E> rotateRight(AVLTreeNode<E> node) {
        /*
        Left child becomes parent and old parent becomes right childs left child
        */
        
        AVLTreeNode<E> lChild = node.getLeft();

       // take lChild left node and set to nodes right child
       AVLTreeNode<E> lrChild = lChild.getRight();
       node.setLeft(lrChild);

       lChild.setRight(node);

       updateHeight(node);
       updateHeight(lChild);

       return lChild;
    }

    public void getRange(E start, E end, IList<E> results){
        // non recurssive method call to start search 
        // IList is used instead of linked list for flexibility
        getRange(root, start, end, results);
    }
    
    private void getRange(AVLTreeNode<E> node, E start, E end, IList<E> results) {
        // gets nodes in a specificed range recurssively starting from the root
        if(node == null){
            return; // empty tree
        }

        // Visit left subtree if it might has values >= start
        // if smaller then no more values will be in range from that subtree
        if (node.getLeft() != null && greaterThan(node.getValue(), start)) {
            getRange(node.getLeft(), start, end, results);
        }

        // determines if node is in range, if so append to list
        if (greaterThan(node.getValue(), start) && lessThan(node.getValue(), end)) {
            results.add(node.getValue());
        }

        //Visit right subtree if it has values <= end
        // If value is greater than end subtree exploration can stop
        if (node.getRight() != null && lessThan(node.getValue(), end)) {
            getRange(node.getRight(), start, end, results);
        }    
    
    }

    private boolean greaterThan(E a, E b) {
        return a.compareTo(b) > 0;
    }
    private boolean lessThan(E a, E b) {
        return a.compareTo(b) < 0;
    }

    public void clear() {
        this.root = null;
        this.size = 0;
    }
}
