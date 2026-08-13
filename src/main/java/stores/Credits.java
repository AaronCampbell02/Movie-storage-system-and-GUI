package stores;

import structures.*;

import interfaces.ICredits;

public class Credits implements ICredits{
    Stores stores;
    private HashMap<Integer, CreditsRecord> movieCredits;
    private HashMap<Integer, Person> uniqueCast;
    private HashMap<Integer, Person> uniqueCrew;
    private HashMap<Integer, IList<Integer>> castToMovies;
    private HashMap<Integer, IList<Integer>> crewToMovies;
    private int totalFilms;

    /**
     * The constructor for the Credits data store. This is where you should
     * initialise your data structures.
     * 
     * @param stores An object storing all the different key stores, 
     *               including itself
     */
    public Credits (Stores stores) {
        this.stores = stores;
        this.movieCredits = new HashMap<>();
        this.uniqueCast = new HashMap<>();
        this.uniqueCrew = new HashMap<>();
        this.castToMovies = new HashMap<>();
        this.crewToMovies = new HashMap<>();
        this.totalFilms = 0;
    }

    /**
     * Quick sort below is required to ensure the cast and crew are returned in order, a sort for cast and crew as they are different types
     */

    private void quickSort(CastCredit[] arr, int start, int end){
        if(start < end){
            int splitNum = splitSort(arr,start,end);
            quickSort(arr,start,splitNum-1);
            quickSort(arr,splitNum+1,end);
            
        }
    }

    private int splitSort(CastCredit[] arr, int start, int end){
        /**
         * By using the median of three we cut down the chance of getting a worst case search as we can't get either the largest or smallest value as our pivot
         * This means our performance is improve reducing our average time complexity in comparison to taking a random index
         */
        int middle = start+(end-start)/2; // automatically truncated
        int startVal = arr[start].getOrder();
        int midVal = arr[middle].getOrder();
        int endVal = arr[end].getOrder();

        // determine median value
        int median;
        if ((startVal >= midVal && startVal <= endVal) || (startVal <= midVal && startVal >= endVal)) {
            median = start;
        } else if ((midVal >= startVal && midVal <= endVal) || (midVal <= startVal && midVal >= endVal)) {
            median = middle;
        } else {
            median = end;
        }

        // swap median value into the end
        CastCredit medianTemp = arr[median];
        arr[median] = arr[end];
        arr[end] = medianTemp;
        
        //Sets the median of start,front and end to pivot
        int pivot = arr[end].getOrder();
        int i = start-1;

        //sorting into ascending order
        // spits into greater and less than pivot
        for(int j = start; j < end; j++){
            if(arr[j].getOrder() <= pivot){
                i ++;
                // switch values
                CastCredit temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        // swap [i+1] and pivot
        CastCredit temp = arr[i + 1];
        arr[i + 1] = arr[end];
        arr[end] = temp;

        return i + 1;
    }

    private void quickSort(CrewCredit[] arr, int start, int end){
        if(start < end){
            int splitNum = splitSort(arr,start,end);
            quickSort(arr,start,splitNum-1);
            quickSort(arr,splitNum+1,end);
            
        }
    }

    private int splitSort(CrewCredit[] arr, int start, int end){
        /**
         * By using the median of three we cut down the chance of getting a worst case search as we can't get either the largest or smallest value as our pivot
         * This means our performance is improve reducing our average time complexity in comparison to taking a random index
         */
        int middle = start+(end-start)/2; // automatically truncated
        int startVal = arr[start].getID();
        int midVal = arr[middle].getID();
        int endVal = arr[end].getID();

        // determine median value
        int median;
        if ((startVal >= midVal && startVal <= endVal) || (startVal <= midVal && startVal >= endVal)) {
            median = start;
        } else if ((midVal >= startVal && midVal <= endVal) || (midVal <= startVal && midVal >= endVal)) {
            median = middle;
        } else {
            median = end;
        }

        // swap median value into the end
        CrewCredit medianTemp = arr[median];
        arr[median] = arr[end];
        arr[end] = medianTemp;
        
        //Sets the median of start,front and end to pivot
        int pivot = arr[end].getID();
        int i = start-1;

        //sorting into ascending order
        // spits into greater and less than pivot
        for(int j = start; j < end; j++){
            if(arr[j].getID() <= pivot){
                i ++;
                // switch values
                CrewCredit temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        // swap [i+1] and pivot
        CrewCredit temp = arr[i + 1];
        arr[i + 1] = arr[end];
        arr[end] = temp;

        return i + 1;
    }



    /**
    * Adds data about the people who worked on a given film. The movie ID should be
    * unique
    *
    * @param cast An array of all cast members that starred in the given film
    * @param crew An array of all crew members that worked on a given film
    * @param id The (unique) movie ID
    * @return TRUE if the data able to be added, FALSE otherwise
    */
    @Override
    public boolean add(CastCredit[] cast, CrewCredit[] crew, int id) {
        /**
         * Adds to smaller hashmaps and sorts copies of arrays to prevent modifying original arrays and producing anomolous results
         * Once sorting is completed added to the main hash map which requires sorting
         */
        if(movieCredits.get(id) != null){
            // must be empty
            return false;
        }

        // Add to smaller hashmaps before sorting - which don't require sorting
        if(cast != null){
            for(int i = 0; i < cast.length; i++){
                int personID = cast[i].getID();
                if(uniqueCast.get(personID) == null){
                    uniqueCast.add(personID, new Person(personID, cast[i].getName(), cast[i].getProfilePath()));
                }
                if(castToMovies.get(personID) == null){
                    castToMovies.add(personID, new LinkedList<Integer>());
                }
                castToMovies.get(personID).add(id);
            }
        }

        if(crew != null){
            for(int i = 0; i < crew.length; i++){
                int personID = crew[i].getID();
                if(uniqueCrew.get(personID) == null){
                    uniqueCrew.add(personID, new Person(personID, crew[i].getName(), crew[i].getProfilePath()));
                }
                if(crewToMovies.get(personID) == null){
                    crewToMovies.add(personID, new LinkedList<Integer>());
                }
                crewToMovies.get(personID).add(id);
            }
        }

        // Create copies of arrays to avoid harming original form provided i.e from tests
        CastCredit[] castCopy = null;
        if (cast != null) {
            castCopy = new CastCredit[cast.length];
            for (int i = 0; i < cast.length; i++) {
                castCopy[i] = cast[i];
            }
            // Sort the copy
            quickSort(castCopy, 0, castCopy.length - 1);
        }

        CrewCredit[] crewCopy = null;
        if (crew != null) {
            crewCopy = new CrewCredit[crew.length];
            for (int i = 0; i < crew.length; i++) {
                crewCopy[i] = crew[i];
            }
            // Sort the copy
            quickSort(crewCopy, 0, crewCopy.length - 1);
        }

        // Store sorted copies
        CreditsRecord insertionRecord = new CreditsRecord(id, castCopy, crewCopy);
        movieCredits.add(id, insertionRecord);

        totalFilms++;
        return true;
    }

    /**
     * Remove a given films data from the data structure
     * 
     * @param id The movie ID
     * @return TRUE if the data was removed, FALSE otherwise
     */
    @Override
    public boolean remove(int id){

        CreditsRecord removeRec = movieCredits.get(id);

        // if no entry remove can't be completed
        if(removeRec == null){
            return false;
        }

        CastCredit[] cast = removeRec.getCast();
        CrewCredit[] crew = removeRec.getCrew();

        if(cast != null){
            for (int i = 0; i < cast.length; i++){
                int pID = cast[i].getID();

                IList<Integer> castMovies = castToMovies.get(pID);

                if(castMovies != null){
                    // remove movieID from the list and check if cast member still has features

                    for (int j = castMovies.size() - 1; j >= 0; j--) {
                            if (castMovies.get(j) == id) {
                                castMovies.remove(j);
                                // remove movie from list of features
                            }
                    
                    }
                    // remove from unique features if no movies left
                    if (castMovies.size() == 0) {
                        castToMovies.remove(pID);
                        uniqueCast.remove(pID);
                    }

                }


            }
        }

        if(crew != null){
            for (int i = 0; i < crew.length; i++){
                int pID = crew[i].getID();

                IList<Integer> crewMovies = crewToMovies.get(pID);

                if(crewMovies != null){
                    // remove movieID from the list and check if crew member still has features

                    for (int j = crewMovies.size() - 1; j >= 0; j--) {
                            if (crewMovies.get(j) == id) {
                                crewMovies.remove(j);
                                // remove movie from list of features
                            }
                    
                    }
                    // remove from unique features if no movies left
                    if (crewMovies.size() == 0) {
                        crewToMovies.remove(pID);
                        uniqueCrew.remove(pID);
                    }

                }
                
            }
        }

        //remove from movie has map
        movieCredits.remove(id);

        totalFilms--;
        return true;


    }

    /**
     * Gets all the cast members for a given film
     * 
     * @param filmID The movie ID
     * @return An array of CastCredit objects, one for each member of cast that is 
     *         in the given film. The cast members should be in "order" order. If
     *         there is no cast members attached to a film, or the film cannot be 
     *         found in Credits, then return an empty array
     */
    @Override
    public CastCredit[] getFilmCast(int filmID) {
        /**
         * All cast members are already pre ordered, therefore it is just simple retrieval
         */
        
        CreditsRecord returnRecord = movieCredits.get(filmID);

        if(returnRecord == null){
            return(new CastCredit[0]);
        }

        CastCredit[] cast = returnRecord.getCast();
        
        // handle case of empty cast
        if (cast == null) {
            return new CastCredit[0];
        }

        return cast;
    }

    /**
     * Gets all the crew members for a given film
     * 
     * @param filmID The movie ID
     * @return An array of CrewCredit objects, one for each member of crew that is
     *         in the given film. The crew members should be in "id" order (not "elementID"). If there 
     *         is no crew members attached to a film, or the film cannot be found in Credits, 
     *         then return an empty array
     */
    @Override
    public CrewCredit[] getFilmCrew(int filmID) {
        /**
         * All crew members are already pre ordered, therefore it is just simple retrieval
         */
        
        CreditsRecord returnRecord = movieCredits.get(filmID);

        if(returnRecord == null){
            return (new CrewCredit[0]);
        }

        CrewCredit[] crew = returnRecord.getCrew();
        
        // handle case of empty crew
        if (crew == null) {
            return (new CrewCredit[0]);
        }

        return crew;
    }

    /**
     * Gets the number of cast that worked on a given film
     * 
     * @param filmID The movie ID
     * @return The number of cast member that worked on a given film. If the film
     *         cannot be found in Credits, then return -1
     */
    @Override
    public int sizeOfCast(int filmID) {
        
        CreditsRecord returnRecord = movieCredits.get(filmID);
        
        // Film not found
        if (returnRecord == null) {
            return -1;
        }

        CastCredit[] cast = returnRecord.getCast();

        if(cast == null){
            return 0;
        }
        

        return cast.length;
    }

    /**
     * Gets the number of crew that worked on a given film
     * 
     * @param filmID The movie ID
     * @return The number of crew member that worked on a given film. If the film
     *         cannot be found in Credits, then return -1
     */
    @Override
    public int sizeOfCrew(int filmID) {
        CreditsRecord returnRecord = movieCredits.get(filmID);
        
        // Film not found
        if (returnRecord == null) {
            return -1;
        }

        CrewCredit[] crew = returnRecord.getCrew();

        if(crew == null){
            return 0;
        }
        

        return crew.length;
    }

    /**
     * Gets a list of all unique cast members present in the data structure
     * 
     * @return An array of all unique cast members as Person objects. If there are 
     *         no cast members, then return an empty array
     */
    @Override
    public Person[] getUniqueCast() {
        int[] allIDs = uniqueCast.getAllIDs();

        if(allIDs.length == 0){
            return (new Person[0]);
        }

        //create list of all unique persons
        Person[] uPersons = new Person[allIDs.length];

        for(int i = 0; i < allIDs.length; i ++){

            uPersons[i] = uniqueCast.get(allIDs[i]);

        }

        return uPersons;

    }

    /**
     * Gets a list of all unique crew members present in the data structure
     * 
     * @return An array of all unique crew members as Person objects. If there are
     *         no crew members, then return an empty array
     */
    @Override
    public Person[] getUniqueCrew() {
        int[] allIDs = uniqueCrew.getAllIDs();

        // If the array is empty return an empty Person array
        if(allIDs.length == 0){
            return new Person[0];
        }

        // create list of all unique persons
        Person[] uPersons = new Person[allIDs.length];

        for(int i = 0; i < allIDs.length; i ++){
            uPersons[i] = uniqueCrew.get(allIDs[i]);
        }

        return uPersons;
    }

    /**
     * Get all the cast members that have the given string within their name
     * 
     * @param cast The string that needs to be found
     * @return An array of unique Person objects of all cast members that have the 
     *         requested string in their name. If there are no matches, return an 
     *         empty array
     */
    @Override
    public Person[] findCast(String cast) {
        /**
         * Iterates through allIDs stored in uniqueCast
         * Then determines the number of names for those IDs where the string is contained
         * 
         * Adds each person with a name containing the string to the UPersons array and returns
         * 
         */
        if (cast == null) {
            return new Person[0];
        }

        int[] allIDs = uniqueCast.getAllIDs();

        if (allIDs.length == 0) {
            return new Person[0];
        }

        String search = cast.trim().toLowerCase();

        int count = 0;
        for(int i = 0; i < allIDs.length; i ++){

            Person tempP = uniqueCast.get(allIDs[i]);
            String name = tempP.getName();
            // determine if the name contains the string
            // convert to both to lowercase to check for matches
            if(name.toLowerCase().contains(search)){
                count++;
            }

        }
        Person[] uPersons = new Person[count];
        int currentIndex = 0;
        
        for (int i = 0; i < allIDs.length; i++) {
            Person tempP = uniqueCast.get(allIDs[i]);
            String name = tempP.getName();
            if (name.toLowerCase().contains(search)) {
                uPersons[currentIndex] = tempP;
                currentIndex++;
            }
        }

        return uPersons;
    }

    /**
     * Get all the crew members that have the given string within their name
     * 
     * @param crew The string that needs to be found
     * @return An array of unique Person objects of all crew members that have the 
     *         requested string in their name. If there are no matches, return an 
     *         empty array
     */
    @Override
    public Person[] findCrew(String crew) {
        /**
         * Iterates through allIDs stored in uniqueCrew
         * Then determines the number of names for those IDs where the string is contained
         * 
         * Adds each person with a name containing the string to the UPersons array and returns
         * 
         */
        if (crew == null) {
            return new Person[0];
        }

        int[] allIDs = uniqueCrew.getAllIDs();

        if (allIDs.length == 0) {
            return new Person[0];
        }

        String search = crew.trim().toLowerCase();

        int count = 0;
        for (int i = 0; i < allIDs.length; i++) {
            Person tempP = uniqueCrew.get(allIDs[i]);
            String name = tempP.getName();
            
            // determine if the name contains the string
            if (name.toLowerCase().contains(search)) {
                count++;
            }
        }

        Person[] uPersons = new Person[count];
        int currentIndex = 0;
        
        for (int i = 0; i < allIDs.length; i++) {
            Person tempP = uniqueCrew.get(allIDs[i]);
            String name = tempP.getName();
            
            if (name.toLowerCase().contains(search)) {
                uPersons[currentIndex] = tempP;
                currentIndex++;
            }
        }

        return uPersons;
    }

    /**
     * Gets the Person object corresponding to the cast ID
     * 
     * @param castID The cast ID of the person to be found
     * @return The Person object corresponding to the cast ID provided. 
     *         If a person cannot be found, then return null
     */
    @Override
    public Person getCast(int castID) {
        return uniqueCast.get(castID);
    }

    /**
     * Gets the Person object corresponding to the crew ID
     * 
     * @param crewID The crew ID of the person to be found
     * @return The Person object corresponding to the crew ID provided. 
     *         If a person cannot be found, then return null
     */
    @Override
    public Person getCrew(int crewID){
        return uniqueCrew.get(crewID);
    }

    
    /**
     * Get an array of film IDs where the cast member has starred in
     * 
     * @param castID The cast ID of the person
     * @return An array of all the films the member of cast has starred
     *         in. If there are no films attached to the cast member, 
     *         then return an empty array
     */
    @Override
    public int[] getCastFilms(int castID){
        IList<Integer> castMovies = castToMovies.get(castID);

        // Check is castMember exists and has features
        if (castMovies == null) {
            return new int[0];
        }

        int size = castMovies.size();
        if(size == 0){
            return new int[0];
        }


        int[] films = new int[size];

        // produce array from linked list of all features
        for (int i = 0; i < size; i++) {
            films[i] = castMovies.get(i);
        }

        return films;
    }

    /**
     * Get an array of film IDs where the crew member has starred in
     * 
     * @param crewID The crew ID of the person
     * @return An array of all the films the member of crew has starred
     *         in. If there are no films attached to the crew member, 
     *         then return an empty array
     */
    @Override
    public int[] getCrewFilms(int crewID) {
        IList<Integer> crewMovies = crewToMovies.get(crewID);

        // Check is castMember exists and has features
        if (crewMovies == null) {
            return new int[0];
        }

        int size = crewMovies.size();
        if(size == 0){
            return new int[0];
        }


        int[] films = new int[size];

        // produce array from linked list of all features
        for (int i = 0; i < size; i++) {
            films[i] = crewMovies.get(i);
        }

        return films;
    }

    /**
     * Get the films that this cast member stars in (in the top 3 cast
     * members/top 3 billing). This is determined by the order field in
     * the CastCredit class
     * 
     * @param castID The cast ID of the cast member to be searched for
     * @return An array of film IDs where the the cast member stars in.
     *         If there are no films where the cast member has starred in,
     *         or the cast member does not exist, return an empty array
     */
    @Override
    public int[] getCastStarsInFilms(int castID){
        
        int[] starredFilms = getCastFilms(castID);
        if(starredFilms.length == 0){
            return (new int[0]);
        }

        int count = 0;
        for(int i = 0; i < starredFilms.length; i ++){
            CreditsRecord tempRec = movieCredits.get(starredFilms[i]);
            CastCredit[] cast = tempRec.getCast();

            if(cast != null){

                int limit = Math.min(3,cast.length); // prevents error if cast length is less than 3
                for(int j = 0; j < limit; j ++){
                    if(cast[j].getID() == castID){
                        count ++;
                        break; // prevent double counts
                    }
                }
            }
        }
        // if not in top 3 return empty
        if (count == 0) {
            return new int[0];
        }

        int index = 0;
        int[] topFeatures = new int[count];

        for(int i = 0; i < starredFilms.length; i ++){
            CreditsRecord tempRec = movieCredits.get(starredFilms[i]);
            CastCredit[] cast = tempRec.getCast();

            if(cast != null){

                int limit = Math.min(3,cast.length); // prevents error if cast length is less than 3
                for(int j = 0; j < limit; j ++){
                    if(cast[j].getID() == castID){
                        topFeatures[index] = starredFilms[i];
                        index ++;
                        break; // prevent double counts
                    }
                }
            }
        }

        return topFeatures;


    }
    /**
     * Quick sort for sortable interface included below, to take top n elements
     * With sortable interface implemented in wrapper class numberCount
     */


    private static class numberCount implements Sortable {
        int userID;
        int count;

        public numberCount(int userID, int count) {
            this.userID = userID;
            this.count = count;
        }

        @Override
        public float getSortValue() { return (float) count; }
        
        @Override
        public int getID() { return userID; }
    }

    
    private void quickSort(Sortable[] arr, int start, int end){
        if(start < end){
            int splitNum = splitSort(arr,start,end);
            quickSort(arr,start,splitNum-1);
            quickSort(arr,splitNum+1,end);
            
        }
    }

    private int splitSort(Sortable[] arr, int start, int end){
        /**
         * By using the median of three we cut down the chance of getting a worst case search as we can't get either the largest or smallest value as our pivot
         * This means our performance is improve reducing our average time complexity in comparison to taking a random index
         */
        int middle = start+(end-start)/2; // automatically truncated
        float startVal = arr[start].getSortValue();
        float midVal = arr[middle].getSortValue();
        float endVal = arr[end].getSortValue();

        // determine median value
        int median;
        if ((startVal >= midVal && startVal <= endVal) || (startVal <= midVal && startVal >= endVal)) {
            median = start;
        } else if ((midVal >= startVal && midVal <= endVal) || (midVal <= startVal && midVal >= endVal)) {
            median = middle;
        } else {
            median = end;
        }

        // swap median value into the end
        Sortable medianTemp = arr[median];
        arr[median] = arr[end];
        arr[end] = medianTemp;
        
        //Sets the median of start,front and end to pivot
        float pivot = arr[end].getSortValue();
        int i = start-1;

        //sorting into descending order
        // spits into greater and less than pivot
        for(int j = start; j < end; j++){
            if(arr[j].getSortValue() >= pivot){
                i ++;
                // switch values
                Sortable temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        // swap [i+1] and pivot
        Sortable temp = arr[i + 1];
        arr[i + 1] = arr[end];
        arr[end] = temp;

        return i + 1;
    }

    /**
     * Get Person objects for cast members who have appeared in the most
     * films. If the cast member has multiple roles within the film, then
     * they would get a credit per role played. For example, if a cast
     * member performed as 2 roles in the same film, then this would count
     * as 2 credits. The list should be ordered by the highest to lowest number of credits.
     * 
     * @param numResults The maximum number of elements that should be returned
     * @return An array of Person objects corresponding to the cast members
     *         with the most credits, ordered by the highest number of credits.
     *         If there are less cast members that the number required, then the
     *         list should be the same number of cast members found.
     */
    @Override
    public Person[] getMostCastCredits(int numResults) {
        //iterate through each ID, stored via hash map
        int[] allIDs = uniqueCast.getAllIDs();

        if (allIDs.length == 0) {
            return new Person[0];
        }

        int castSize = allIDs.length;

        numberCount[] castCounts = new numberCount[castSize];

        // get number of cast credits for each cast member

        for(int i = 0; i < castSize; i++){
            int castID = allIDs[i];
            numberCount tempCount = new numberCount(castID, getNumCastCredits(castID));
            castCounts[i] = tempCount;
        }
        //sort in descending order to get top N

        quickSort(castCounts, 0,castSize-1);

        // find length of array then produce final array

        int limit = Math.min(numResults, castSize);

        Person[] topCredits = new Person[limit];

        for(int j = 0; j < limit; j ++){

            int castID = castCounts[j].getID();
            Person tempCast = uniqueCast.get(castID);
            topCredits[j] = tempCast;

        }

        return topCredits;


    }

    /**
     * Get the number of credits for a given cast member. If the cast member has
     * multiple roles within the film, then they would get a credit per role
     * played. For example, if a cast member performed as 2 roles in the same film,
     * then this would count as 2 credits.
     * 
     * @param castID A cast ID representing the cast member to be found
     * @return The number of credits the given cast member has. If the cast member
     *         cannot be found, return -1
     */
    @Override
    public int getNumCastCredits(int castID) {
        // no entry for that castID
        if(uniqueCast.get(castID) == null){
            return -1;
        }

        IList<Integer> castMovies = castToMovies.get(castID);

        // if they exist but have no features
        if(castMovies == null){
            return 0;
        }


        // due to the implementation of add castMovies.size() accurately reflects all features
        // including double features in a move
        return castMovies.size();
        

    }

    /**
     * Gets the number of films stored in this data structure
     * 
     * @return The number of films in the data structure
     */
    @Override
    public int size() {
        // just return pre calculated value of total number of films
        return totalFilms;
    }
}
