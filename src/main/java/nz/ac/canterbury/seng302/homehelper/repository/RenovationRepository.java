package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

/**
 * Renovation repository accessor using Spring's @link{CrudRepository}.
 */
public interface RenovationRepository extends PagingAndSortingRepository<Renovation, Long>, CrudRepository<Renovation, Long> {
    List<Renovation> findAll();

    /**
     * Finds a renovation by its exact name (case-insensitive).
     *
     * @param name The name of the renovation.
     * @return An Optional containing the renovation if found, otherwise empty.
     */
    @Query("SELECT r FROM Renovation r WHERE LOWER(r.name) = LOWER(:name)")
    Optional<Renovation> findByName(String name);


    /**
     * Finds renovations whose names contain the given string (case-insensitive) .
     *
     * @param search The partial keywords to search for.
     * @param user The user that the renovations belong to
     * @return A list of renovations that match the search criteria.
     */
    @Query("""
        SELECT r FROM Renovation r WHERE r.user = :user AND (
        LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))
        OR LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%'))
        )""")
    Page<Renovation> findBySearchKeywordsIgnoreCase(String search, User user, Pageable pageable);

    /**
     * Finds a renovation by its id
     *
     * @param id the id of the renovation
     * @return an optional of the renovation
     */
    @Query("SELECT r from Renovation  r WHERE r.id = :id")
    Optional<Renovation> findById(long id);

    /**
     * Finds a task by its id
     *
     * @param id the id of the task
     * @return An optional containing the task if found, otherwise empty.
     */
    @Query("SELECT t from Task  t WHERE t.id = :id")
    Optional<Task> findTaskById(long id);

    /**
     * Finds all renovations that match a user
     *
     * @param user the user
     * @return a list of renovations that belong to the given user
     */
    @Query("SELECT r from Renovation r where r.user = :user")
    Page<Renovation> findByUserId(User user, Pageable pageable);

    /**
     * Finds renovation by id and the user
     *
     * @param user         the user
     * @param renovationId the renovations id
     * @return a renovation or null
     */
    @Query("SELECT r from Renovation r where r.id = :renovationId and r.user = :user")
    List<Renovation> findByRenovationIdAndUser(long renovationId, User user);

    /**
     * Finds the renovation by name and the user
     *
     * @param name name of the renovation
     * @param user the user who owns the renovation
     * @return an optional of renovations which have the requested name and user
     */
    @Query("SELECT r FROM Renovation r WHERE LOWER(r.name) = LOWER(:name) and r.user = :user")
    List<Renovation> findByNameandUser(String name, User user);

    /**
     * Finds renovation that are marked as public.
     *
     * @return a list of renovations marked as public.
     */
    @Query("SELECT r FROM Renovation r WHERE r.isPublic = true ORDER BY r.createdTimestamp DESC")
    Page<Renovation> findPublic(Pageable pageable);

    /**
     * Finds renovations whose names contain the given string (case-insensitive) .
     *
     * @param search The partial keywords to search for.
     * @param pageable to allow the renovations to be returned in a pageable form
     * @return A list of renovations that match the search criteria.
     */
    @Query("""
        SELECT r FROM Renovation r WHERE r.isPublic = true AND (
        LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))
        OR LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%'))
        ) ORDER BY r.createdTimestamp DESC""")
    Page<Renovation> findPublicBySearchKeywordsIgnoreCase(String search, Pageable pageable);

    /**
     * Finds a public renovation by its id.
     *
     * @param id the id of the renovation.
     * @return an optional of a renovation.
     */
    @Query("SELECT r from Renovation r WHERE r.id = :id AND r.isPublic = true ")
    Optional<Renovation> findPublicById(long id);

    /**
     * Retrieves a paginated list of public Renovation entities that match the given search criteria.
     * If the query is empty, all public renovations are considered.
     * If tags are provided, only renovations that contain all the specified tags are returned.
     *
     * @param query    the search string to match against the renovation's name or description.
     *                 If empty, this filter is ignored.
     * @param tags     a list of tag names to filter renovations by. If empty, this filter is ignored.
     * @param pageable the pagination and sorting information.
     * @return a Page of public Renovation entities matching the criteria, sorted by creation timestamp descending.
     */
    @Query("""
        SELECT r
        FROM Renovation r
        WHERE r.isPublic = true
          AND (
              :query = '' OR
              LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR
              LOWER(r.description) LIKE LOWER(CONCAT('%', :query, '%'))
          )
          AND (
              :#{#tags.isEmpty()} = true OR
              (SELECT COUNT(DISTINCT t.tag)
               FROM Tag t
               WHERE t.renovation = r AND LOWER(t.tag) IN :tags) = :#{#tags.size()}
          )
        ORDER BY r.createdTimestamp DESC
    """)
    Page<Renovation> findPublic(
            String query,
            List<String> tags,
            Pageable pageable
    );

    /**
     * Retrieves a paginated list of public Renovation entities that are created by a specific user and match
     * the given search criteria.
     * If the query is empty, all public renovations are considered.
     * If tags are provided, only renovations that contain all the specified tags are returned.
     *
     * @param user     the User who owns the renovations.
     * @param query    the search string to match against the renovation's name or description.
     *                 If empty, this filter is ignored.
     * @param tags     a list of tag names to filter renovations by. If empty, this filter is ignored.
     * @param pageable the pagination and sorting information.
     * @return a Page of Renovation entities owned by the user and matching the criteria, sorted by creation
     *         timestamp descending.
     */
    @Query("""
        SELECT r
        FROM Renovation r
        LEFT JOIN r.tags t
        WHERE r.user = :user
            AND (
                :query = '' OR
                LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR
                LOWER(r.description) LIKE LOWER(CONCAT('%', :query, '%'))
            )
            AND (
                :#{#tags.isEmpty()} = true OR
                (SELECT COUNT(DISTINCT t.tag)
                FROM Tag t
                WHERE t.renovation = r AND LOWER(t.tag) IN :tags) = :#{#tags.size()}
            )
        ORDER BY r.createdTimestamp DESC
    """)
    Page<Renovation> findByUser(User user, String query, List<String> tags, Pageable pageable);
}
