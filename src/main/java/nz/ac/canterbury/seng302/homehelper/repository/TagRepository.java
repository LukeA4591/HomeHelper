package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.TagKey;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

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
     * Find all distinct tag‐texts that contain the given substring (case‐insensitive).
     * @param searchTerm serach string
     */
    @Query("SELECT DISTINCT t.tag FROM Tag t WHERE LOWER(t.tag) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<String> findDistinctTagNamesContaining( String searchTerm);

    /**
     * Find renovations that match a list of tags and only return them if they are public, and match all the tags
     * @param tags the tags to match
     * @param tagCount the amount of tags being handed in
     * @return a list of public renovations that match all tags passed in
     */
    @Query("SELECT t.renovation FROM Tag t WHERE t.tag IN :tags AND t.renovation.isPublic = true GROUP BY t.renovation HAVING COUNT(DISTINCT t.tag) = :tagCount")
    List<Renovation> findPublicRenovationByTags(List<String> tags, Integer tagCount);

}
