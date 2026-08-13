package structures;

import stores.*;

public class CreditsRecord {
    private int movieID;
    private CastCredit[] cast;
    private CrewCredit[] crew;

    public CreditsRecord(int movieID, CastCredit[] cast, CrewCredit[] crew) {
        this.movieID = movieID;
        this.cast = cast;
        this.crew = crew;
    }

    public int getID(){
        return movieID;
    }
    
    public CastCredit[] getCast(){
        return cast;
    }

    public CrewCredit[] getCrew(){
        return crew;
    }

}
