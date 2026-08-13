package stores;

import java.time.LocalDateTime;

import interfaces.IRatings;
import structures.*;

public class Ratings implements IRatings {
    Stores stores;
    // hash map stores a hash map
    // first hash on userid to get a hash map that maps filmid to the users reviews on that specific film
    // there is also a hash map that takes movieid first then userid next, to speed up implementation
    private HashMap<Integer, HashMap<Integer, RatingRecord>> ratingsByUser;
    private HashMap<Integer, HashMap<Integer, RatingRecord>> ratingsByMovie;
    private int totalRatings;

    /**
     * The constructor for the Ratings data store. This is where you should
     * initialise your data structures.
     * @param stores An object storing all the different key stores,
     *               including itself
     */
    public Ratings(Stores stores) {
        this.stores = stores;
        this.ratingsByUser = new HashMap<>();
        this.ratingsByMovie = new HashMap<>();
        this.totalRatings = 0;
    }

    /**
     * Adds a rating to the data structure. The rating is made unique by its user ID
     * and its movie ID
     * 
     * @param userID    The user ID
     * @param movieID   The movie ID
     * @param rating    The rating gave to the film by this user (between 0 and 5
     *                  inclusive)
     * @param timestamp The time at which the rating was made
     * @return TRUE if the data able to be added, FALSE otherwise
     */
    @Override
    public boolean add(int userid, int movieid, float rating, LocalDateTime timestamp) {
        // add to hash map, return false if already stored
        HashMap<Integer, RatingRecord> userRatings = ratingsByUser.get(userid);
        HashMap<Integer, RatingRecord> movieRatings = ratingsByMovie.get(movieid);
        
        // if already exists return false
        if (userRatings != null && userRatings.get(movieid) != null) {
            return false; 
        }

        if(userRatings == null){
            //if the user has not rated before map there id to a hash map of film id's to ratings about the films
            userRatings = new HashMap<>(11); //small size to reduce memory
            ratingsByUser.add(userid,userRatings);
        }
        if (movieRatings == null) {
            // if the movie has no ratings create a hash map
            movieRatings = new HashMap<>(11); //small size to reduce memory
            ratingsByMovie.add(movieid, movieRatings);
        }
        // maps film ID to the rating
        RatingRecord insertionRecord = new RatingRecord(userid,movieid,rating,timestamp);
        // They are both storing the same value so memory is not doubled
        // This is because they both contain matching pointers
        userRatings.add(movieid, insertionRecord);
        movieRatings.add(userid, insertionRecord);

        totalRatings ++;
        return true;
    }

    /**
     * Removes a given rating, using the user ID and the movie ID as the unique
     * identifier
     * 
     * @param userID  The user ID
     * @param movieID The movie ID
     * @return TRUE if the data was removed successfully, FALSE otherwise
     */
    @Override
    public boolean remove(int userid, int movieid) {
        
        HashMap<Integer, RatingRecord> userRatings = ratingsByUser.get(userid);
        HashMap<Integer, RatingRecord> movieRatings = ratingsByMovie.get(movieid);
        
        if(userRatings == null){
            // user has not rated any movies
            return false;
        }
        if (userRatings.get(movieid) == null) {
            // user hasnt rated the movie
            return false;
        }
        if (movieRatings == null || movieRatings.get(userid) == null) {
            return false;
        }

        // removes rating
        userRatings.remove(movieid);
        movieRatings.remove(userid);
        totalRatings --;

        // remove from hash maps as well

        if (userRatings.getSize() == 0) {
            ratingsByUser.remove(userid);
        }
        if (movieRatings.getSize() == 0) {
            ratingsByMovie.remove(movieid);
        }

        return true;
    }

    /**
     * Sets a rating for a given user ID and movie ID. Therefore, should the given
     * user have already rated the given movie, the new data should overwrite the
     * existing rating. However, if the given user has not already rated the given
     * movie, then this rating should be added to the data structure
     * 
     * @param userID    The user ID
     * @param movieID   The movie ID
     * @param rating    The new rating to be given to the film by this user (between
     *                  0 and 5 inclusive)
     * @param timestamp The time at which the new rating was made
     * @return TRUE if the data able to be added/updated, FALSE otherwise
     */
    @Override
    public boolean set(int userid, int movieid, float rating, LocalDateTime timestamp) {
        // Add no matter what, but return if successful
        // ensure their doesn't exist a current record by removing
        HashMap<Integer, RatingRecord> userRatings = ratingsByUser.get(userid);
        HashMap<Integer, RatingRecord> movieRatings = ratingsByMovie.get(movieid);
        
        if(userRatings == null || userRatings.get(movieid) == null){
            // only increment number of ratings if no items are deleted
            totalRatings ++;
        }

        if(userRatings == null){
            // if the user has not rated before map there id to a hash map of film id's to ratings about the films
            userRatings = new HashMap<>();
            ratingsByUser.add(userid,userRatings);
        }
        // If the movie has not been rated before create hash map
        if(movieRatings == null){
            movieRatings = new HashMap<>();
            ratingsByMovie.add(movieid, movieRatings);
        }
        // maps film ID to the rating
        // Hash map ADT automatitically overwrites values
        RatingRecord insertionRecord = new RatingRecord(userid,movieid,rating,timestamp);

        userRatings.add(movieid,insertionRecord);
        movieRatings.add(userid, insertionRecord);

        return true;
    }

    /**
     * Get all the ratings for a given film
     * 
     * @param movieID The movie ID
     * @return An array of ratings. If there are no ratings or the film cannot be
     *         found in Ratings, then return an empty array
     */
    @Override
    public float[] getMovieRatings(int movieid) {
        // checks if the movie has ratings if not return empty array 
        // otherwise iterates through each users rating for the movie and adds to array
        
        HashMap<Integer, RatingRecord> movieRatings = ratingsByMovie.get(movieid);

        if (movieRatings == null){
            return new float[0];
        }
        int ratingIDs[] = movieRatings.getAllIDs();
        float filmRating[] = new float[ratingIDs.length];

        // iterate through each users rating for the film
        for (int i = 0; i < ratingIDs.length; i ++){
            // retrieve the users rating and add to array
            RatingRecord tempRec = movieRatings.get(ratingIDs[i]);

            filmRating[i] = tempRec.getRating();
        }

        return filmRating;


    }

    /**
     * Get all the ratings for a given user
     * 
     * @param userID The user ID
     * @return An array of ratings. If there are no ratings or the user cannot be
     *         found in Ratings, then return an empty array
     */
    @Override
    public float[] getUserRatings(int userid) {
        // checks if the user has ratings if not return false 
        // otherwise iterates through each rating which the user has completed and add to array
        
        HashMap<Integer, RatingRecord> userRating = ratingsByUser.get(userid);

        if (userRating == null){
            return new float[0];
        }
        int filmIDs[] = userRating.getAllIDs();
        float userRatings[] = new float[filmIDs.length];

        // iterate through each users rating for the film
        for (int i = 0; i < filmIDs.length; i ++){
            // retrieve the users rating and add to array
            RatingRecord tempRec = userRating.get(filmIDs[i]);

            userRatings[i] = tempRec.getRating();
        }

        return userRatings;
    }

    /**
     * Get the average rating for a given film
     * 
     * @param movieID The movie ID
     * @return Produces the average rating for a given film. 
     *         If the film cannot be found in Ratings, but does exist in the Movies store, return 0.0f. 
     *         If the film cannot be found in Ratings or Movies stores, return -1.0f.
     */
    @Override
    public float getMovieAverageRating(int movieid) {
        // utilise getMovieRatings method then perform on average on the result.
        // requires more specific error checking to determine the error value.
        float[] allMovieRatings  = getMovieRatings(movieid);

        if (allMovieRatings.length == 0){
            String title = this.stores.getMovies().getTitle(movieid);
            
            if (title != null) {
                return 0.0f; // Movie exists, just no ratings yet
            } else {
                return -1.0f;
            }
               
        }
        // return average rating
        float total = 0.0f;
        for(int i = 0; i < allMovieRatings.length; i++){
            total += allMovieRatings[i];
        }
        return (total/allMovieRatings.length);


    }

    /**
     * Get the average rating for a given user
     * 
     * @param userID The user ID
     * @return Produces the average rating for a given user. If the user cannot be
     *         found in Ratings, or there are no rating, return -1.0f
     */
    @Override
    public float getUserAverageRating(int userid) {
        // utilise getUserRatings method then perform on average on the result.
        // if no ratings by the user -1.0f is returned

        float[] allUserRatings  = getUserRatings(userid);

        if (allUserRatings.length == 0){
            return -1.0f;       
        }
        // return average rating
        float total = 0.0f;
        for(int i = 0; i < allUserRatings.length; i++){
            total += allUserRatings[i];
        }
        return (total/allUserRatings.length);
    }

    /**
     * Some of the methods below require sorting to get the top rated ...
     * I have decided to implement this through a quick sort, due to its average time complexity of O(N LOG N)
     * Combined with its lower space complexity than merge sort
     * 
     * Both numberCount and averageCount implement the sortable interface to support a single quicksort method
     */

    private static class averageCount implements Sortable {
        int movieID;
        float average;

        public averageCount(int movieID, float average) {
            this.movieID = movieID;
            this.average = average;
        }
        @Override
        public float getSortValue(){
            return average; 
        }
        @Override
        public int getID(){
            return movieID; 
         }
    }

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
     * Gets the top N movies with the most ratings, in order from most to least
     * 
     * @param num The number of movies that should be returned
     * @return A sorted array of movie IDs with the most ratings. The array should be
     *         no larger than num. If there are less than num movies in the store,
     *         then the array should be the same length as the number of movies in Ratings
     */
    @Override
    public int[] getMostRatedMovies(int num) {
        // get all movieIDs with ratings made
        int allMovieRatings[] = ratingsByMovie.getAllIDs();

        if(allMovieRatings.length == 0){
            return new int[0];
        }
        
        numberCount unSortedRating[] = new numberCount[allMovieRatings.length];
        
        //iterate through each movie and get the number of ratings from each user
        int counter;
        for(int i = 0; i < allMovieRatings.length; i++){

            HashMap<Integer, RatingRecord> movieRatings = ratingsByMovie.get(allMovieRatings[i]);
            counter = movieRatings.getSize();

            unSortedRating[i] = (new numberCount(allMovieRatings[i], counter));
        }
        quickSort(unSortedRating, 0, allMovieRatings.length-1);

        //gets size of final array
        int returnSize = num;
        if (num > unSortedRating.length) {
            returnSize = unSortedRating.length;
        }

        // produces integer list of specified length
        int[] finalTopMovies = new int[returnSize];
        for (int i = 0; i < returnSize; i++) {
            finalTopMovies[i] = unSortedRating[i].getID(); 
        }

        return finalTopMovies;


    }

    /**
     * Gets the top N users with the most ratings, in order from most to least
     * 
     * @param num The number of users that should be returned
     * @return A sorted array of user IDs with the most ratings. The array should be
     *         no larger than num. If there are less than num users in the store,
     *         then the array should be the same length as the number of users in Ratings
     */
    @Override
    public int[] getMostRatedUsers(int num) {
        // get all userIDs with ratings made
        int allUserRatings[] = ratingsByUser.getAllIDs();

        if(allUserRatings.length == 0){
            return new int[0];
        }
        
        numberCount unSortedRating[] = new numberCount[allUserRatings.length];
        
        //iterate through each user and get the number of ratings from each user
        int counter;
        for(int i = 0; i < allUserRatings.length; i++){

            HashMap<Integer, RatingRecord> userRatings = ratingsByUser.get(allUserRatings[i]);
            counter = userRatings.getSize();

            unSortedRating[i] = (new numberCount(allUserRatings[i], counter));
        }
        quickSort(unSortedRating, 0, allUserRatings.length-1);

        //gets size of final array
        int returnSize = num;
        if (num > unSortedRating.length) {
            returnSize = unSortedRating.length;
        }

        // produces integer list of specified length
        int[] topRatingUsers = new int[returnSize];
        for (int i = 0; i < returnSize; i++) {
            topRatingUsers[i] = unSortedRating[i].getID(); 
        }

        return topRatingUsers;
    }

    /**
     * Get the number of ratings that a movie has
     * 
     * @param movieid The movie id to be found
     * @return The number of ratings the specified movie has. 
     *         If the movie exists in the Movies store, but there are no ratings for it, then return 0. 
     *         If the movie does not exist in the Ratings or Movies store, then return -1.
     */
    @Override
    public int getNumRatings(int movieid) {
        
        HashMap<Integer, RatingRecord> movieRating = ratingsByMovie.get(movieid);

        if(movieRating == null){
            String title = this.stores.getMovies().getTitle(movieid);
            
            if (title != null) {
                return 0; // Movie exists, just no ratings yet
            } else {
                return -1;
            }
        }

        return movieRating.getSize();
    }

    /**
     * Get the highest average rated film IDs, in order of there average rating
     * (hightst first).
     * 
     * @param numResults The maximum number of results to be returned
     * @return An array of the film IDs with the highest average ratings, highest
     *         first. If there are less than num movies in the store,
     *         then the array should be the same length as the number of movies in Ratings
     */
    @Override
    public int[] getTopAverageRatedMovies(int numResults) {
        /**
         * Gets all movie IDS with ratings
         * Then calculates the average rating for each movie with ratings and sorts them
         */
        int allMovieRatings[] = ratingsByMovie.getAllIDs();

        if(allMovieRatings.length == 0){
            return new int[0];
        }
        
        averageCount unSortedRating[] = new averageCount[allMovieRatings.length];
        
        //iterate through each movie and calculate average rating
        float total;
        for(int i = 0; i < allMovieRatings.length; i++){

            total = getMovieAverageRating(allMovieRatings[i]);

            unSortedRating[i] = (new averageCount(allMovieRatings[i], total));
        }
        quickSort(unSortedRating, 0, allMovieRatings.length-1);

        //gets size of final array
        int returnSize = numResults;
        if (numResults > unSortedRating.length) {
            returnSize = unSortedRating.length;
        }

        // produces integer list of specified length
        int[] finalTopMovies = new int[returnSize];
        for (int i = 0; i < returnSize; i++) {
            finalTopMovies[i] = unSortedRating[i].getID(); 
        }

        return finalTopMovies;
    }

    /**
     * Gets the number of ratings in the data structure
     * 
     * @return The number of ratings in the data structure
     */
    @Override
    public int size() {
        return totalRatings;
    }
}
