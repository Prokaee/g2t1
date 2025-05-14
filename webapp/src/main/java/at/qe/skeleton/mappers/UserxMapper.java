package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.UserxDTO;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.LoadType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;

/**
 * Mapping between Userx and UserxDTOs.
 * This class is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
@Service
public class UserxMapper implements DTOMapper<Userx, UserxDTO>{
    
    private final CommonService commonService;

    @Autowired
    public UserxMapper(CommonService commonService) {
        this.commonService = commonService;
    }
    
   @Override
    public UserxDTO mapTo(Userx user) {
        if (user == null) {
            return null;
        }
        return new UserxDTO(
                user.getId(), 
                user.getCreateUser() != null
                        ? user.getCreateUser().getId()
                        : null,
                user.getCreateDate(), 
                user.getUpdateUser() != null
                        ? user.getUpdateUser().getId()
                        : null,
                user.getUpdateDate(),
                user.getUsername(), 
                user.getFirstName(), 
                user.getLastName(), 
                user.getEmail(), 
                user.getPhone(), 
                user.isEnabled(), 
                user.getRoles()
        );
    }

    @Override
    public Userx mapFrom(UserxDTO userxDto) {
        if (null == userxDto) {
            throw new IllegalArgumentException("UserxDTO cannot be null");
        }
        if (userxDto.id() == null) {
            throw new IllegalArgumentException("UserxDTO.id cannot be null");
        }

        Function<Long, Userx> userLoader = commonService::loadUser;
        Userx user = (Userx) commonService.loadSafe(userLoader, userxDto.id(), LoadType.STRICT, Userx.class);

        user.setFirstName(userxDto.firstName());
        user.setLastName(userxDto.lastName());
        user.setEmail(userxDto.email());
        user.setPhone(userxDto.phone());
        user.setEnabled(userxDto.enabled());
        user.setRoles(userxDto.roles());

        return user;
    }
}