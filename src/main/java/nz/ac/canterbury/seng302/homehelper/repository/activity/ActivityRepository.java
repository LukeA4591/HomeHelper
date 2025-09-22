package nz.ac.canterbury.seng302.homehelper.repository.activity;

import nz.ac.canterbury.seng302.homehelper.entity.activity.LiveUpdate;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityRepository extends CrudRepository<LiveUpdate, Long> {



}
