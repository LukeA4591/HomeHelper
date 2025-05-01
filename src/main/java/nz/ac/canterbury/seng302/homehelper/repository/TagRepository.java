package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.TagKey;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends CrudRepository<Tag, TagKey> {

    /**
     * Find tags that match the supplied renovation ID
     * @param id        ID of renovation
     * @return          List of matching tags
     */
    @Query("SELECT t FROM Task t WHERE t.renovation = :id")
    List<Tag> findByRenovation(long id);

}
