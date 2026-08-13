package structures;


// linked list interface adapted from lab into doubly linked list


public class LinkedList<E> implements IList<E> {
    
    private ListElement<E> head;
    private ListElement<E> tail;
    private int size;
    
    public LinkedList() {
        this.head = null;
        this.tail = null;
        size = 0;
    }

    public E get(int index) {
        /*
        Retrieves items from index in the list, makes use of doubly linked list to cut search time in half
        Iterates from either the start or end to get to the index
        */
        if (isEmpty() || index >= size()) {
            return null;
        }
        // Gets the element at index in the list
        ListElement<E> ptr;

        if (index < size / 2) {
            // Start from the head and move forwards
            ptr = head;
            for (int i = 0; i < index; i++){
                ptr = ptr.getNext();
            }
        } else {
            // Start from the tail and move backwards!
            ptr = tail;
            for (int i = size - 1; i > index; i--){
                ptr = ptr.getPrev();
            }
        }
        return ptr.getValue();
    }

    public int indexOf(E element) {
        // Gets the index of element in the list, via iteration
        ListElement<E> ptr = head;
        int i = 0;
        while (ptr != null) {
            if (element.equals(ptr.getValue())) {
                return i;
            }
            i++;
            ptr = ptr.getNext();
        }
        return -1;
    }

    public E set(int index, E element) {
        /**
         * Sets index to a specified value, via iterating from either the front or end of the list.
         * This reduces time in half
         */
        if (index < 0 || index >= size) {
            return null;
        }

        ListElement<E> ptr;

        // alters traversal method based on index
        if (index < size / 2) {
            // traverses forwards
            ptr = head;
            for (int i = 0; i < index; i++){
                ptr = ptr.getNext();
            }
        } else {
            // traverses backwards
            ptr = tail;
            for (int i = size - 1; i > index; i--){
                ptr = ptr.getPrev();
            }
        }
        
        // Save the old value to return it and update value
        E oldVal = ptr.getValue();
        ptr.setValue(element);
        return oldVal;
    }


    public boolean add(E element) {
        /**
         * Adds element to the end of the list, and sets to head if the list is empty
         */

       ListElement<E> temp = new ListElement<>(element);
        
        // if the list is empty, head and tail is the element added
        if (isEmpty()) {
            head = temp;
            tail = temp;
        }else{
            // Item is added to the end of the list and pointers are updated

            tail.setNext(temp);
            temp.setPrev(tail);
            tail = temp;
        }

        size ++;
        return true;
    }

    public boolean contains(E element) {
        return indexOf(element) != -1;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean remove(E element) {
        /**
         * Removes item in a list and updates pointers so the item is bypassed and can be deleted by javas garbage collectors
         * 
         * Iterates up to the element then adjusts pointers when at the element
         */

        ListElement<E> ptr = head;

        while (ptr != null) {
            if(ptr.getValue().equals(element)){
                if(ptr.getPrev() == null){
                    head = ptr.getNext(); // removed value in the head so the next value is set to head
                }else{
                    ptr.getPrev().setNext(ptr.getNext()); // sets previous pointer to bypass removed value
                }

                if(ptr.getNext() == null){
                    tail = ptr.getPrev(); // removed value at tail, previous value is now tail
                }else{
                    ptr.getNext().setPrev(ptr.getPrev()); // pointer bypass removed value backwords
                }
                size --;
                return true;
            }
            ptr = ptr.getNext();   
        }

        return false; //item not found
    }

    public int size() {
        return size;
    }
    
    
    public String toString() { // implementation from lab
        if (isEmpty()) {
            return "[]";
        }

        String ret = "";
        ListElement<E> ptr = head;

        while (ptr.getNext() != null) {
            ret += ptr.getValue()+", ";
            ptr = ptr.getNext();
        }

        ret += ptr.getValue();
        ret = "[" + ret + "]";
        return ret;
    }
    public ListElement<E> getHead() {
        return head;
    }

    public void clear() {
        // java automatically frees memory if values are not pointed to
        head = null;
        tail = null;
        size = 0;
    }
}