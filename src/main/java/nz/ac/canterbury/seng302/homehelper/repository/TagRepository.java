package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.TagKey;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 * Tag Repository accessor; extends CrudRepository
 */
public interface TagRepository extends CrudRepository<Tag, TagKey> {

    /**
     * Find tags that match the supplied renovation ID
     * @param id        ID of renovation
     * @return          List of matching tags
     */
    @Query("SELECT t FROM Tag t WHERE t.renovation.id = :id")
    List<Tag> findByRenovation(long id);

    /**
     * Find renovations that match the supplied tag text
     * @param tag       Tag text string
     * @return          List of matching renovations
     */
    @Query("SELECT t FROM Tag t WHERE t.tag = :tag")
    List<Tag> findByTag(String tag);


    /**
     * Find a list of tag strings that match or partially match the search term string
     * @param searchTerm        User inputted search string
     * @return                  List of matching tag names as strings
     */
    @Query("SELECT DISTINCT t.tag from Tag t WHERE LOWER(t.tag) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND " +
            "(t.renovation.isPublic = TRUE OR t.renovation.user.id = :userId)")
    List<String> getDistinctTagsBySearchTerm(String searchTerm, long userId);
}
