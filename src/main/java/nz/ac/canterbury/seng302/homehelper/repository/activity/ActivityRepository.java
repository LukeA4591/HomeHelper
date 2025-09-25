package nz.ac.canterbury.seng302.homehelper.repository.activity;

import nz.ac.canterbury.seng302.homehelper.entity.activity.LiveUpdate;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


/**
 * Repository for interacting with stored LiveActivity data.
 */
@Repository
public interface ActivityRepository extends CrudRepository<LiveUpdate, Long> {

}
