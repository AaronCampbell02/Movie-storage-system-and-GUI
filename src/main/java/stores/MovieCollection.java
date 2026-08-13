package stores;

import structures.*;
/**
 * Class which stores a collection of movies
 * Each collection has
 * collectiom ID, name, poster path, backdrop path an a list of all film IDs in the collection
 */
public class MovieCollection{

    private int id;
    private String name;
    private String posterPath;
    private String backdropPath;
    private IList<Integer> filmIDs;

    public MovieCollection(int id, String name, String posterPath, String backdropPath){
        this.id = id;
        this.name = name;
        this.posterPath = posterPath;
        this.backdropPath = backdropPath;
        this.filmIDs = new LinkedList<>();
    }

    public int getId(){
        return id;
    }
    public String getName(){
        return name;
    }
    public String getPosterPath(){
        return posterPath;
    }
    public String getBackdropPath(){
        return backdropPath;
    }
    public void addFilm(int filmID) {
        this.filmIDs.add(filmID);
    }
    
    public int[] getFilmIDs() {
        //return list of IDS as array
        int[] arr = new int[filmIDs.size()];
        for (int i = 0; i < filmIDs.size(); i++) {
            arr[i] = filmIDs.get(i);
        }
        return arr;
    }

}