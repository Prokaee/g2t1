package at.qe.skeleton.tests.AccessControl;

import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.repositories.UserxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SystemAdmin {


    Userx systemAdmin;

    @BeforeEach
    public void beforeEach() {
        systemAdmin = new Userx();
        systemAdmin.setUsername("system_admin");
        systemAdmin.setRoles(Set.of(UserxRole.SYSTEM_ADMIN));
    }

    @Test
    public void buildingLoadSuccess() {
        
    }

}
