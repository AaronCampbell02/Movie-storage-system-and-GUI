package stores;

import java.time.LocalDate;
import structures.*;

public class MovieRecord{

    private int id;
    private String title;
    private String originalTitle;
    private String overview;
    private String tagline;
    private String status;
    private Genre[] genres;
    private LocalDate release;
    private long budget;
    private long revenue;
    private String[] languages;
    private String originalLanguage;
    private double runtime;
    private String homepage;
    private boolean adult;
    private boolean video;
    private String poster;
    private double voteAverage = 0.0;
    private int voteCount = 0;
    private String imdbID = null;
    private double popularity = 0.0;
    private int collectionID = -1;
    private IList<Company> productionCompanies = new LinkedList<>(); 
    private IList<String> productionCountries = new LinkedList<>();

    public MovieRecord(int id, String title, String originalTitle, String overview, String tagline, String status, Genre[] genres, LocalDate release, long budget, long revenue, String[] languages, String originalLanguage, double runtime, String homepage, boolean adult, boolean video, String poster) {
        
        this.id = id;
        this.title = title;
        this.originalTitle = originalTitle;
        this.overview = overview;
        this.tagline = tagline;
        this.status = status;
        this.genres = genres;
        this.release = release;
        this.budget = budget;
        this.revenue = revenue;
        this.languages = languages;
        this.originalLanguage = originalLanguage;
        this.runtime = runtime;
        this.homepage = homepage;
        this.adult = adult;
        this.video = video;
        this.poster = poster;

    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public String getOverview() {
        return overview;
    }

    public String getTagline() {
        return tagline;
    }

    public String getStatus() {
        return status;
    }

    public Genre[] getGenres() {
        return genres;
    }

    public LocalDate getRelease() {
        return release;
    }

    public long getBudget() {
        return budget;
    }

    public long getRevenue() {
        return revenue;
    }

    public String[] getLanguages() {
        return languages;
    }

    public String getOriginalLanguage() {
        return originalLanguage;
    }

    public double getRuntime() {
        return runtime;
    }

    public String getHomepage() {
        return homepage;
    }

    public boolean isAdult() {
        return adult;
    }

    public boolean isVideo() {
        return video;
    }

    public String getPoster() {
        return poster;
    }

    /*
    Below setters and getters are included for values not provided originally
    */

    public void setVoteAverage(double voteAverage) {
        this.voteAverage = voteAverage;
    }

    public double getVoteAverage() {
        return voteAverage;
    }

    public void setVoteCount(int voteCount) {
        this.voteCount = voteCount;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public void setIMDB(String imdbID) {
        this.imdbID = imdbID;
    }

    public String getIMDB() {
        return imdbID;
    }

    public void setPopularity(double popularity) {
        this.popularity = popularity;
    }

    public double getPopularity() {
        return popularity;
    }

    public void setCollectionID(int collectionID) {
        this.collectionID = collectionID;
    }
    
    public int getCollectionID(){
        return collectionID;
    }

    public Company[] getProductionCompanies() {
        Company[] companies = new Company[productionCompanies.size()];
        for (int i = 0; i < productionCompanies.size(); i++) {
            companies[i] = productionCompanies.get(i);
        }
        return companies;
    }

    public void addProductionCompany(Company company) {
        productionCompanies.add(company);
    }

    public String[] getProductionCountries() {
        String[] countries = new String[productionCountries.size()];
        for (int i = 0; i < productionCountries.size(); i++) {
            countries[i] = productionCountries.get(i);
        }
        return countries;
    }

    public void addProductionCountry(String country) {
        productionCountries.add(country);
    }
    
}
