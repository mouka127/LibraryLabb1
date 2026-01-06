package ahmedmax.labb4.librarylabb1.model;

/**
 * Represents a book genre in the system.
 */
public class Genre {
    private int genreId;
    private String name;

    /** @return the genre's unique ID */
    public int getGenreId() {
        return genreId;
    }

    /** @param genreId sets the genre's ID */
    public void setGenreId(int genreId) {
        this.genreId = genreId;
    }

    /** @return the genre's name */
    public String getName() {
        return name;
    }

    /** @param name sets the genre's name */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return string
     */
    @Override
    public String toString() {
        return name;
    }
}