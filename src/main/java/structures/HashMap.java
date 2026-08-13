package structures;

// interface taken from the hash map lab

@SuppressWarnings("unchecked") 
public class HashMap<K extends Comparable<? super K>, V> implements IMap<K,V> {

    protected KeyValuePair<K,V>[] table;
    protected int size = 0;
    protected int prime = 499;
    
    public HashMap() {
        /* for very simple hashing, primes reduce collisions */
        this(2003);
    }
    
    public HashMap(int size) {
        table = new KeyValuePair[size];

        this.prime = getNewTableSize(size / 4); // getNewTableSize doubles, therefore 1/4 should be used
        
        // If number produced is too large decrement so not greater than size
        if (this.prime >= size) {
            this.prime = size - 1;
            while (!isPrime(this.prime)) {
                this.prime--;
            }
        }
    }  
   
    // hashes below are used for double hashing
    protected int hash1(K key) {
        int code = Math.abs(key.hashCode() % table.length);
        return code;    
    }
    protected int hash2(K key) {
        int code = prime - (Math.abs(key.hashCode()) % prime);
        return code;
    }

    public void add(K key, V value) {
        /*
        This method utilises double hashing to add values into the hash table
        The probing is repeated until the location is empty or contains a DEFUNCT or the key is already stored and the value can be overwitten

        After the value is added this is incremented and it is checked if the hash table requires resizing
        */
        // Calculates starting location, and the increment size
        int location = hash1(key);
        int step = hash2(key);

        // iterate until slot is not empty and not a DEFUNCT
        while (table[location] != null && !table[location].isDeleted()){

            if(table[location].getKey().equals(key)){
                table[location].setValue(value); //updating value
                return;
            }

            location = (location + step) % table.length; 
        }
        
        size += 1;
        
        // assigns array index to a new key value pair
        table[location] = new KeyValuePair<>(key, value);
        // checks if table needs resizing
        this.resize();
    }

    public V get(K key) {
        /*
        This method utilises double hashing to add values into the hash table
        The probing is repeated until the location is empty or the value has been retrieved

        If the value is deleted it is not returned
        */
        // Calculates startig location, and the increment size
        int location = hash1(key);
        int step = hash2(key);

        // iterate until slot is null
        while (table[location] != null){

            // if keys match the value is returned and not a DEFUNCT
            if(table[location].getKey().equals(key) && !table[location].isDeleted()){
                return table[location].getValue();
                
            }

            location = (location + step) % table.length; 
        }
        
        return null;
    }
    public void remove (K key){
        /*
        This method utilises double hashing to add values into the hash table
        
        It sets the value to the sentinal value of DEFUNCT if the keys match and exits the function
        */
        // Calculates startig location, and the increment size
        int location = hash1(key);
        int step = hash2(key);

        // iterate until slot is null
        while (table[location] != null){

            // if keys match and not the value is not a DEFUNCT the value is removed 
            if(table[location].getKey().equals(key) && !table[location].isDeleted()){
                table[location].setDeleted(true);
                size --;
                return;
                
            }

            location = (location + step) % table.length; 
        }
        
    }

    public void resize (){
        /*
        When the load factor (size / table length) is >= to a half the size of the table is approximately doubled to improve performance

        A new hash table is created, with all values rehashed and copied into the new table in new indexes based on the table size
        */

        if ((double) size / table.length >= 0.5){ // cast to double - resize when load factor = 0.5

            // store old table to copy items over
            KeyValuePair<K,V>[] oldTable = table;

            // get new tableSize and update prime to improve efficiency
            prime = oldTable.length ;
            int newSize = getNewTableSize(oldTable.length);

            size = 0;

            table = new KeyValuePair[newSize];

            for (int i = 0; i < oldTable.length; i++) {
                
                // If the slot contains data
                if (oldTable[i] != null && !oldTable[i].isDeleted()) {
                    
                    // take the key and value then insert into new table
                    K keyToMove = oldTable[i].getKey();
                    V valueToMove = oldTable[i].getValue();
                    this.add(keyToMove, valueToMove);
                }
            }           

        }

    }

    public int getNewTableSize(int size){

        // the new size should be approximately double and also prime to improve performance
        // primes must be odd so ensure are doubled value is odd and increment by 2 each check

        int currentVal = size * 2;

        if (currentVal % 2 == 0){
            currentVal ++;
        }

        while (!isPrime(currentVal)){
            currentVal += 2;
        }

        return currentVal;

    }

    public boolean isPrime(int n){
        // handling base conditions
        if (n <= 1){
            return false;
        }else if ( n <= 3){
            return true;
        }

        // skips even number and multiples of 3
        if (n % 2 == 0 || n % 3 == 0){
            return false;
        } 

        for (int i = 5; i*i <= n; i += 6){
            if (n % i == 0 || n % (i+2) == 0){
                return false;
            }
        }

        return true;
    }

    public int[] getAllIDs() {
        int[] ids = new int[this.size];
        int counter = 0;
        
        // Iterate through the hash table array
        for (int i = 0; i < table.length; i++) {
            // Check if the slot has data and is not marked as DEFUNCT
            if (table[i] != null && !table[i].isDeleted()) {
                ids[counter] = (Integer) table[i].getKey();
                counter++;
            }
        }
        return ids;
    }
    public int getSize() {
        return this.size;
    }

}

