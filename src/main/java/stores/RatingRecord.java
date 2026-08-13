package stores;

import java.time.LocalDateTime;

public class RatingRecord{

    private int userid;
    private int movieid;
    private float rating;
    private LocalDateTime timestamp;

    public RatingRecord(int userid, int movieid, float rating, LocalDateTime timestamp){
        this.userid = userid;
        this.movieid = movieid;
        this.rating = rating;
        this.timestamp = timestamp;
    }
    public int getUserID(){
        return userid;
    }

    public int getMovieID(){
        return movieid;
    }

    public float getRating(){
        return rating;
    }

    public LocalDateTime getTimeStamp(){
        return timestamp;
    }

}
