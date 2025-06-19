package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.ErrorException;
import at.qe.skeleton.exceptions.UsernameDuplicateException;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.NetworkRepository;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.UserxRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Service for accessing and manipulating user data.
 *
 * This class is part of the skeleton project provided for students of the course "Software
 * Engineering" offered by Innsbruck University.console.log("new user", asdf);
 */
@Service
public class UserxService implements UserDetailsService {

  private final UserxRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  private final CommonService commonService;

  private final PlaylistService playlistService;

  private final PlaylistRepository playlistRepository;

  private final NetworkRepository networkRepository;

  @Autowired
  public UserxService(UserxRepository userRepository, PasswordEncoder passwordEncoder, CommonService commonService, PlaylistService playlistService, PlaylistRepository playlistRepository, NetworkRepository networkRepository) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.commonService = commonService;
      this.playlistService = playlistService;
      this.playlistRepository = playlistRepository;
      this.networkRepository = networkRepository;
  }

  /**
   * Returns a collection of all users.
   *
   * @return the userx collection
   */
  @PreAuthorize("hasAnyAuthority({'SYSTEM_ADMIN', 'NET_ADMIN'})")
  public Collection<Userx> getAllUsers() {
    return userRepository.findAll();
  }

  /**
   * Loads a single user identified by its id.
   *
   * @param id the id to search for
   * @return the user with the id
   */
  @PreAuthorize("hasAnyAuthority({'SYSTEM_ADMIN', 'NET_ADMIN'})")
  public Optional<Userx> loadUser(Long id) {
    return userRepository.findById(id);
  }

  /**
   * Saves the user. This method will also set {@link Userx#createDate} for new entities or
   * {@link Userx#updateDate} for updated entities. The user requesting this operation will also be
   * stored as {@link Userx#createDate} or {@link Userx#updateUser} respectively.
   *
   * @param user the user to saveRoom
   * @return the updated user
   */
  @PreAuthorize("hasAnyAuthority({'SYSTEM_ADMIN', 'NET_ADMIN'})")
  public Userx saveUser(Userx user) {
    if (user == null) {
      throw new IllegalArgumentException("Userx cannot be null");
    }
    if (user.isNew()) {
      if (userRepository.existsByUsername(user.getUsername())) {
        throw new UsernameDuplicateException("Username " + user.getUsername() + " not available");
      }
      user.setPassword(passwordEncoder.encode(user.getPassword()));
      user.setCreateUser(commonService.getAuthenticatedUser());
      user.setLastCheckedNotifications(LocalDateTime.now());
    } else {
      user.setUpdateUser(commonService.getAuthenticatedUser());
    }
    return userRepository.save(user);
  }

  /**
   * Deletes the user.
   *
   * @param user the user to delete
   */
  @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
  public void deleteUser(Userx user) {
    Optional<Userx> userOpt = userRepository.findById(user.getId());
    Userx workingUser = commonService.getAuthenticatedUser();
    userOpt.ifPresent(userx -> {
      if(workingUser.equals(userx)) {
        throw new SecurityException("You cannot delete yourself!");
      }
      userx.getCreatedPlaylists().forEach(playlistService::deletePlaylist);
      userx.getNetworks().forEach(network -> {
        network.getUsers().remove(userx);
        networkRepository.save(network);
      });
      userx.getFavorizedPlaylists().forEach(playlist ->  {
        playlist.getFavorizedByUsers().remove(userx);
        playlistRepository.save(playlist);
      });
      userRepository.delete(userx);
    });
  }

  /**
   * Retrieves a user by username.
   *
   * @param username the username to search for
   * @return the {@link Userx} if found, otherwise null
   */
  public Userx getUserByUsername(String username) {
    return userRepository.findFirstByUsername(username).orElse(null);
  }

  /**
   * Loads a user by its username. Required for JWT authentication.
   *
   * @param username the username identifying the user whose data is required.
   * @return the user with the given username and their details.
   * @throws UsernameNotFoundException
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return userRepository.findFirstByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
  }

  /**
   * Returns the currently authenticated user.
   *
   * @return the authenticated user or null
   */
  public Userx getAuthenticatedUser() {
    return commonService.getAuthenticatedUser();
  }

  /**
   * Retrieves all users associated with a specific network.
   *
   * @param id the network ID
   * @return a set of users in the specified network, or empty if ID is null
   */
  @PreAuthorize("hasAnyAuthority({'SYSTEM_ADMIN', 'NET_ADMIN'})")
  public Set<Userx> getAllUsersByNetwork(Long id) {
    if (id == null) {
      return new HashSet<>();
    }
    Set<Userx> users = Set.copyOf(getAllUsers());
    Set<Userx> filteredUsers = new HashSet<>();

    Network network = commonService.loadNetwork(id);

    for (Userx user : users) {
      if (user.getNetworks().contains(network)) {
        filteredUsers.add(user);
      }
    }
    return filteredUsers;
  }


  @PreAuthorize("hasAnyAuthority({'SYSTEM_ADMIN', 'NET_ADMIN'})")
  public Userx changePassword(Long id, String newPassword) {
    if (id == null) {
      throw new IllegalArgumentException("Userx id cannot be null");
    }
    if (newPassword == null || newPassword.isEmpty()) {
      throw new IllegalArgumentException("Password cannot be null or empty");
    }
    Userx user = commonService.loadUser(id);
    user.setPassword(passwordEncoder.encode(newPassword));
    return userRepository.save(user);
  }
}