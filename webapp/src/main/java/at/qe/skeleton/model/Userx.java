package at.qe.skeleton.model;

import at.qe.skeleton.logger.Loggable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.springframework.data.domain.Persistable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Entity representing users.
 *
 * This class is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
@Getter
@Setter
@Entity
public class Userx implements Persistable<Long>, Serializable, Comparable<Userx>, UserDetails, Loggable {

  private static final long serialVersionUID = 1L;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private Userx createUser;

  @Column(nullable = false)
  @CreationTimestamp
  private LocalDateTime createDate;

  @ManyToOne(optional = true)
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private Userx updateUser;
  @UpdateTimestamp
  private LocalDateTime updateDate;

  @OneToMany(mappedBy = "createdBy", fetch = FetchType.LAZY)
  private Set<Playlist> createdPlaylists = new HashSet<>();

  @Column(unique = true, nullable = false, length = 100)
  private String username;
  private String password;
  
  private String firstName;
  private String lastName;
  private String email;
  private String phone;
  
  @ElementCollection(targetClass = UserxRole.class, fetch = FetchType.EAGER)
  @CollectionTable(name = "Userx_UserxRole")
  @Enumerated(EnumType.STRING)
  private Set<UserxRole> roles = new HashSet<>();

  @ManyToMany(mappedBy = "users", fetch = FetchType.LAZY)
  private Set<Network> networks = new HashSet<>();

  @ManyToMany(mappedBy = "favorizedByUsers", fetch = FetchType.LAZY)
  private Set<Playlist> favorizedPlaylists = new HashSet<>();

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
          name = "userx_saved_playlists",
          joinColumns = @JoinColumn(name = "userx_id"),
          inverseJoinColumns = @JoinColumn(name = "playlist_id")
  )
  private Set<Playlist> savedPlaylists = new HashSet<>();

  boolean enabled;
  
  @Override
  public boolean isAccountNonExpired() {
    return UserDetails.super.isAccountNonExpired();
  }

  @Override
  public boolean isAccountNonLocked() {
    return UserDetails.super.isAccountNonLocked();
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return UserDetails.super.isCredentialsNonExpired();
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return getRoles();
  }

  @Override
  public boolean isEnabled() {
    return enabled;
  }

  @Override
  public int hashCode() {
    int hash = 7;
    hash = 59 * hash + Objects.hashCode(this.getId());
    return hash;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == null) {
      return false;
    }
    if (!(obj instanceof Userx)) {
      return false;
    }
    final Userx other = (Userx) obj;
    return Objects.equals(this.getId(), other.getId());
  }

  @Override
  public String toString() {
    return "Userx{" +
            "id=" + id +
            ", username='" + username + '\'' +
            '}';
  }

  @Override
  public boolean isNew() {
    return (null == id);
  }

  @Override
  public int compareTo(Userx o) {
    return this.id.compareTo(o.getId());
  }

}