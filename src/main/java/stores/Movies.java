
package stores;

import java.time.LocalDate;

import interfaces.IMovies;
import structures.*;


public class Movies implements IMovies{
    private Stores stores;
    private HashMap<Integer, MovieRecord> hashedMovies;  
    private AVLTree<LocalDate> moviesByDate;
    private HashMap<LocalDate, IList<Integer>> dateToMovies;
    private HashMap<Integer, MovieCollection> collectionByID;  
    
    /**
     * The constructor for the Movies data store. This is where you should
     * initialise your data structures.
     * @param stores An object storing all the different key stores,
     *               including itself
     */
    public Movies(Stores stores) {
        this.stores = stores;
        this.hashedMovies = new HashMap<>();
        this.moviesByDate = new AVLTree<>();
        this.dateToMovies = new HashMap<>();
        this.collectionByID = new HashMap<>();
    }

    /**
     * Adds data about a film to the data structure
     * 
     * @param id               The unique ID for the film
     * @param title            The English title of the film
     * @param originalTitle    The original language title of the film
     * @param overview         An overview of the film
     * @param tagline          The tagline for the film (empty string if there is no
     *                         tagline)
     * @param status           Current status of the film
     * @param genres           An array of Genre objects related to the film
     * @param release          The release date for the film
     * @param budget           The budget of the film in US Dollars
     * @param revenue          The revenue of the film in US Dollars
     * @param languages        An array of ISO 639 language codes for the film
     * @param originalLanguage An ISO 639 language code for the original language of
     *                         the film
     * @param runtime          The runtime of the film in minutes
     * @param homepage         The URL to the homepage of the film
     * @param adult            Whether the film is an adult film
     * @param video            Whether the film is a "direct-to-video" film
     * @param poster           The unique part of the URL of the poster (empty if
     *                         the URL is not known)
     * @return TRUE if the data able to be added, FALSE otherwise
     */
    @Override
    public boolean add(int id, String title, String originalTitle, String overview, String tagline, String status, Genre[] genres, LocalDate release, long budget, long revenue, String[] languages, String originalLanguage, double runtime, String homepage, boolean adult, boolean video, String poster) {
        // add to hash map, return false if duplicate
        if(hashedMovies.get(id) != null){
            return false;
        }

        MovieRecord insertionRecord = new MovieRecord(id,title, originalTitle, overview, tagline, status, genres, release, budget, revenue, languages, originalLanguage, runtime, homepage, adult, video, poster);
        hashedMovies.add(id, insertionRecord);

        //only add to AVL tree and date maps if there is a release data
        if (release != null) {
            // add to AVL tree
            moviesByDate.add(release);
            // add to map of data to movies - create new list or add to list
            if (dateToMovies.get(release) == null) {
                dateToMovies.add(release, new LinkedList<Integer>()); 
            }
            dateToMovies.get(release).add(id);
        }

        return true;
    }

    /**
     * Removes a film from the data structure, and any data
     * added through this class related to the film
     * 
     * @param id The film ID
     * @return TRUE if the film has been removed successfully, FALSE otherwise
     */
    @Override
    public boolean remove(int id) {
        // if no value to remove return false
        if(hashedMovies.get(id) == null){
            return false;
        }
        MovieRecord temp = hashedMovies.get(id);
        hashedMovies.remove(id);
        
        // to remove from movies to date requireies no other movies have the same date
        LocalDate releaseDate = temp.getRelease();
        //ensure valid release data for movies
        if (releaseDate != null && dateToMovies.get(releaseDate) != null) {
            dateToMovies.get(releaseDate).remove(id);
            if (dateToMovies.get(releaseDate).isEmpty()) {
                moviesByDate.remove(releaseDate);
                dateToMovies.remove(releaseDate);
            }
        }

        return true;
    }

    /**
     * Gets all the IDs for all films
     * 
     * @return An array of all film IDs stored
     */
    @Override
    public int[] getAllIDs() {
        return (hashedMovies.getAllIDs());
    }

    /**
     * Finds the film IDs of all films released within a given range. If a film is
     * released either on the start or end dates, then that film should not be
     * included
     * 
     * @param start The start point of the range of dates
     * @param end   The end point of the range of dates
     * @return An array of film IDs that were released between start and end
     */
    @Override
    public int[] getAllIDsReleasedInRange(LocalDate start, LocalDate end) {
        /**
         * This methd gets all IDS in range by utilising an AVL tree for O(log n) search and then a hash map O(1) to efficiently retrieve values in range
         * 
         * All dates in range are retrieved via the AVL tree, this doesn contain repeat dates and doesnt map dates to IDS
         * The hashmap takes a date and produces all matching IDS, which are then added to a temporary linked list
         * The lists content is then transferred to an array before returning
         */
        IList<LocalDate> dates = new LinkedList<>();
        moviesByDate.getRange(start, end,dates);
        IList<Integer> tempIdList = new LinkedList<>();

        //iterate through all dates
        for (int i = 0; i < dates.size(); i++) {
            // get all IDS for each date - if duplicates
            LocalDate date = dates.get(i);
            IList<Integer> idsForDate = dateToMovies.get(date);
            
            if (idsForDate != null) {
                for (int j = 0; j < idsForDate.size(); j++) {
                    // add to a temporary array
                    tempIdList.add(idsForDate.get(j));
                }
            }
        }
        // convert to array to return
        int[] finalArray = new int[tempIdList.size()];
        for (int i = 0; i < tempIdList.size(); i++) {
            finalArray[i] = tempIdList.get(i);
        }

        return finalArray;
    }

    /**
     * Gets the title of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The title of the requested film. If the film cannot be found, then
     *         return null
     */
    @Override
    public String getTitle(int id) {

        
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getTitle());

    }

    /**
     * Gets the original title of a particular film, given the ID number of that
     * film
     * 
     * @param id The movie ID
     * @return The original title of the requested film. If the film cannot be
     *         found, then return null
     */
    @Override
    public String getOriginalTitle(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getOriginalTitle());
    }

    /**
     * Gets the overview of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The overview of the requested film. If the film cannot be found, then
     *         return null
     */
    @Override
    public String getOverview(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getOverview());
    }

    /**
     * Gets the tagline of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The tagline of the requested film. If the film cannot be found, then
     *         return null
     */
    @Override
    public String getTagline(int id) {
        
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getTagline());
    }

    /**
     * Gets the status of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The status of the requested film. If the film cannot be found, then
     *         return null
     */
    @Override
    public String getStatus(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getStatus());
    }

    /**
     * Gets the genres of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The genres of the requested film. If the film cannot be found, then
     *         return null
     */
    @Override
    public Genre[] getGenres(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getGenres());
    }

    /**
     * Gets the release date of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The release date of the requested film. If the film cannot be found,
     *         then return null
     */
    @Override
    public LocalDate getRelease(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getRelease());
    }

    /**
     * Gets the budget of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The budget of the requested film. If the film cannot be found, then
     *         return -1
     */
    @Override
    public long getBudget(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return -1;
        }

        return (retrievedRec.getBudget());
    }

    /**
     * Gets the revenue of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The revenue of the requested film. If the film cannot be found, then
     *         return -1
     */
    @Override
    public long getRevenue(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return -1;
        }

        return (retrievedRec.getRevenue());
    }

    /**
     * Gets the languages of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The languages of the requested film. If the film cannot be found,
     *         then return null
     */
    @Override
    public String[] getLanguages(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getLanguages());
    }

    /**
     * Gets the original language of a particular film, given the ID number of that
     * film
     * 
     * @param id The movie ID
     * @return The original language of the requested film. If the film cannot be
     *         found, then return null
     */
    @Override
    public String getOriginalLanguage(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getOriginalLanguage());
    }

    /**
     * Gets the runtime of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The runtime of the requested film. If the film cannot be found, then
     *         return -1.0d
     */
    @Override
    public double getRuntime(int id) {
       MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return -1.0;
        }

        return (retrievedRec.getRuntime());
    }

    /**
     * Gets the homepage of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The homepage of the requested film. If the film cannot be found, then
     *         return null
     */
    @Override
    public String getHomepage(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getHomepage());
    }

    /**
     * Gets weather a particular film is classed as "adult", given the ID number of
     * that film
     * 
     * @param id The movie ID
     * @return The "adult" status of the requested film. If the film cannot be
     *         found, then return false
     */
    @Override
    public boolean getAdult(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return false;
        }

        return (retrievedRec.isAdult());
    }

    /**
     * Gets weather a particular film is classed as "direct-to-video", given the ID
     * number of that film
     * 
     * @param id The movie ID
     * @return The "direct-to-video" status of the requested film. If the film
     *         cannot be found, then return false
     */
    @Override
    public boolean getVideo(int id) {
       MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return false;
        }

        return (retrievedRec.isVideo());
    }

    /**
     * Gets the poster URL of a particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The poster URL of the requested film. If the film cannot be found,
     *         then return null
     */
    @Override
    public String getPoster(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }

        return (retrievedRec.getPoster());
    }

    /**
     * Sets the average IMDb score and the number of reviews used to generate this
     * score, for a particular film
     * 
     * @param id          The movie ID
     * @param voteAverage The average score on IMDb for the film
     * @param voteCount   The number of reviews on IMDb that were used to generate
     *                    the average score for the film
     * @return TRUE if the data able to be added, FALSE otherwise
     */
    @Override
    public boolean setVote(int id, double voteAverage, int voteCount) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return false; // no stored record for this ID
        }

        retrievedRec.setVoteAverage(voteAverage);
        retrievedRec.setVoteCount(voteCount);

        return true;
    }

    /**
     * Gets the average score for IMDb reviews of a particular film, given the ID
     * number of that film
     * 
     * @param id The movie ID
     * @return The average score for IMDb reviews of the requested film. If the film
     *         cannot be found, then return -1.0d
     */
    @Override
    public double getVoteAverage(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return -1.0;
        }

        return (retrievedRec.getVoteAverage());
    }

    /**
     * Gets the amount of IMDb reviews used to generate the average score of a
     * particular film, given the ID number of that film
     * 
     * @param id The movie ID
     * @return The amount of IMDb reviews used to generate the average score of the
     *         requested film. If the film cannot be found, then return -1
     */
    @Override
    public int getVoteCount(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return -1;
        }

        return (retrievedRec.getVoteCount());
    }

    /**
     * Adds a given film to a collection. The collection is required to have an ID
     * number, a name, and a URL to a poster for the collection
     * 
     * @param filmID                 The movie ID
     * @param collectionID           The collection ID
     * @param collectionName         The name of the collection
     * @param collectionPosterPath   The URL where the poster can
     *                               be found
     * @param collectionBackdropPath The URL where the backdrop can
     *                               be found
     * @return TRUE if the data able to be added, FALSE otherwise
     */
    @Override
    public boolean addToCollection(int filmID, int collectionID, String collectionName, String collectionPosterPath, String collectionBackdropPath) {

        MovieRecord movie = hashedMovies.get(filmID);
        if(movie != null){
            movie.setCollectionID(collectionID);
        }else{
            return false; // if no movie exists we can't add to collection
        }
        
        MovieCollection retrievedRec = collectionByID.get(collectionID);

        if(retrievedRec == null){
            MovieCollection tempRec = new MovieCollection(collectionID, collectionName, collectionPosterPath, collectionBackdropPath);
            tempRec.addFilm(filmID);
            collectionByID.add(collectionID, tempRec);
        }else{
            retrievedRec.addFilm(filmID);
        }

        return true;
        
    }

    /**
     * Get all films that belong to a given collection
     * 
     * @param collectionID The collection ID to be searched for
     * @return An array of film IDs that correspond to the given collection ID. If
     *         there are no films in the collection ID, or if the collection ID is
     *         not valid, return an empty array.
     */
    @Override
    public int[] getFilmsInCollection(int collectionID) {
        
        MovieCollection retrievedRec = collectionByID.get(collectionID);

        if(retrievedRec == null){
            return new int[0];
        }else{
            return (retrievedRec.getFilmIDs());
        }

    }

    /**
     * Gets the name of a given collection
     * 
     * @param collectionID The collection ID
     * @return The name of the collection. If the collection cannot be found, then
     *         return null
     */
    @Override
    public String getCollectionName(int collectionID) {
        MovieCollection retrievedRec = collectionByID.get(collectionID);

        if(retrievedRec == null){
            return null;
        }else{
            return (retrievedRec.getName());
        }
    }

    /**
     * Gets the poster URL for a given collection
     * 
     * @param collectionID The collection ID
     * @return The poster URL of the collection. If the collection cannot be found,
     *         then return null
     */
    @Override
    public String getCollectionPoster(int collectionID) {
        MovieCollection retrievedRec = collectionByID.get(collectionID);

        if(retrievedRec == null){
            return null;
        }else{
            return (retrievedRec.getPosterPath());
        }
    }

    /**
     * Gets the backdrop URL for a given collection
     * 
     * @param collectionID The collection ID
     * @return The backdrop URL of the collection. If the collection cannot be
     *         found, then return null
     */
    @Override
    public String getCollectionBackdrop(int collectionID) {
        MovieCollection retrievedRec = collectionByID.get(collectionID);

        if(retrievedRec == null){
            return null;
        }else{
            return (retrievedRec.getBackdropPath());
        }
    }

    /**
     * Gets the collection ID of a given film
     * 
     * @param filmID The movie ID
     * @return The collection ID for the requested film. If the film cannot be
     *         found, then return -1
     */
    @Override
    public int getCollectionID(int filmID) {
        MovieRecord retrievedRec = hashedMovies.get(filmID);

        if(retrievedRec == null){
            return -1;
        }else{
            return (retrievedRec.getCollectionID());
        }
    }

    /**
     * Sets the IMDb ID for a given film
     * 
     * @param filmID The movie ID
     * @param imdbID The IMDb ID
     * @return TRUE if the data able to be set, FALSE otherwise
     */
    @Override
    public boolean setIMDB(int filmID, String imdbID) {
        MovieRecord retrievedRec = hashedMovies.get(filmID);

        if(retrievedRec == null){
            return false;
        }else{
            retrievedRec.setIMDB(imdbID);
            return true;
        }
    }

    /**
     * Gets the IMDb ID for a given film
     * 
     * @param filmID The movie ID
     * @return The IMDb ID for the requested film. If the film cannot be found,
     *         return null
     */
    @Override
    public String getIMDB(int filmID) {
        MovieRecord retrievedRec = hashedMovies.get(filmID);

        if(retrievedRec == null){
            return null;
        }else{
            return (retrievedRec.getIMDB());
        }
    }

    /**
     * Sets the popularity of a given film. If the popularity for a film already exists, replace it with the new value
     * 
     * @param id         The movie ID
     * @param popularity The popularity of the film
     * @return TRUE if the data able to be set, FALSE otherwise
     */
    @Override
    public boolean setPopularity(int id, double popularity) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return false;
        }else{
            retrievedRec.setPopularity(popularity);
            return true;
        }

    }

    /**
     * Gets the popularity of a given film
     * 
     * @param id The movie ID
     * @return The popularity value of the requested film. If the film cannot be
     *         found, then return -1.0d. If the popularity has not been set, return 0.0
     */
    @Override
    public double getPopularity(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return -1.0d;
        }
        
        return (retrievedRec.getPopularity());
        
    }

    /**
     * Adds a production company to a given film
     * 
     * @param id      The movie ID
     * @param company A Company object that represents the details on a production
     *                company
     * @return TRUE if the data able to be added, FALSE otherwise
     */
    @Override
    public boolean addProductionCompany(int id, Company company) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return false;
        }
        retrievedRec.addProductionCompany(company);
        return true;
        
    }

    /**
     * Adds a production country to a given film
     * 
     * @param id      The movie ID
     * @param country A ISO 3166 string containing the 2-character country code
     * @return TRUE if the data able to be added, FALSE otherwise
     */
    @Override
    public boolean addProductionCountry(int id, String country) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return false;
        }
        retrievedRec.addProductionCountry(country);
        return true;
    }

    /**
     * Gets all the production companies for a given film
     * 
     * @param id The movie ID
     * @return An array of Company objects that represent all the production
     *         companies that worked on the requested film. If the film cannot be
     *         found, then return null
     */
    @Override
    public Company[] getProductionCompanies(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }
        return (retrievedRec.getProductionCompanies());
    }

    /**
     * Gets all the production countries for a given film
     * 
     * @param id The movie ID
     * @return An array of Strings that represent all the production countries (in
     *         ISO 3166 format) that worked on the requested film. If the film
     *         cannot be found, then return null
     */
    @Override
    public String[] getProductionCountries(int id) {
        MovieRecord retrievedRec = hashedMovies.get(id);

        if(retrievedRec == null){
            return null;
        }
        return (retrievedRec.getProductionCountries());
    }

    /**
     * States the number of movies stored in the data structure
     * 
     * @return The number of movies stored in the data structure
     */
    @Override
    public int size() {
        return hashedMovies.getSize();
    }

    /**
     * Produces a list of movie IDs that have the search term in their title,
     * original title or their overview
     * 
     * @param searchTerm The term that needs to be checked
     * @return An array of movie IDs that have the search term in their title,
     *         original title or their overview. If no movies have this search term,
     *         then an empty array should be returned
     */
    @Override
    public int[] findFilms(String searchTerm) {
        // This method iterates through all IDS in the hash table
        // if their title, original title or overview contains the word they are added to a list
        // This list is converted to an array after each id is tested 
        
        if (searchTerm == null){
            return new int[0];
        }

        String searchTLow = searchTerm.toLowerCase();

        IList<Integer> matches = new LinkedList<>();

        int[] allIds = this.getAllIDs();

        for (int i = 0; i < allIds.length; i++){
            int currentId = allIds[i];
            MovieRecord currentRecord = hashedMovies.get(currentId);

            if(currentRecord != null){

                boolean match = false;

                if (currentRecord.getTitle() != null && currentRecord.getTitle().toLowerCase().contains(searchTLow)) {
                    match = true;
                }
                // test original title
                else if (currentRecord.getOriginalTitle() != null && currentRecord.getOriginalTitle().toLowerCase().contains(searchTLow)) {
                    match = true;
                }
                // test overview
                else if (currentRecord.getOverview() != null && currentRecord.getOverview().toLowerCase().contains(searchTLow)) {
                    match = true;
                }

                // If any of the three fields contained the search term, add to list
                if (match) {
                    matches.add(currentId);
                }
            }
        }
        //converts into an array
        int[] finalArray = new int[matches.size()];
        for (int i = 0; i < matches.size(); i++) {
            finalArray[i] = matches.get(i);
        }

        return finalArray;

    }
}
