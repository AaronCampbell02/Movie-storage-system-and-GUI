package structures;

public class KeyValuePair<K extends Comparable<? super K>, V> implements Comparable<KeyValuePair<K,V>> {

    protected K key;
    protected V value;
    protected boolean isDeleted;
    
    public KeyValuePair(K k, V v) {
        key = k;
        value = v;
        isDeleted = false;
    }
    
    public K getKey() {
        return key;
    }
    
    public V getValue() {
        return value;
    }

    public void setValue(V value){
        this.value = value;
    }

    public boolean isDeleted(){
        return isDeleted;
    }

    public void setDeleted(boolean deleted){
        this.isDeleted = deleted;
    }

    public int compareTo(KeyValuePair<K,V> o) {
        return o.getKey().compareTo(this.getKey());
    }
}
