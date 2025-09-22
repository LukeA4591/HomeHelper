package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.user.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestController
public class BrickAIPermissionsRestController {

    private final RenovationService renovationService;
    private final UserService userService;

    @Autowired
    public BrickAIPermissionsRestController(RenovationService renovationService, UserService userService) {
        this.renovationService = renovationService;
        this.userService = userService;
    }

    @PostMapping("/renovation/{renovationId}/allowBrickAI")
    public ResponseEntity<Void> setBrickAIPermissions(@PathVariable(name = "renovationId") long renovationId,
                                                      HttpServletRequest request) throws NoResourceFoundException {
        try {
            User user = UserUtil.getUserFromHttpServletRequest(userService, request);
            Renovation renovation = renovationService.getRenovation(renovationId)
                    .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));

            if (!renovation.getOwner().equals(user)) {
                throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
            }

            renovationService.toggleAllowBrickAI(renovation);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
