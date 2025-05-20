package at.qe.skeleton.dtos;

/**
 * Data Transfer Object (DTO) representing a login request.
 * <p>
 * This DTO contains the user's credentials required for authentication.
 * It is typically used in login API endpoints to submit user input.
 *
 * @param username The username of the user attempting to log in.
 * @param password The plaintext password of the user.
 */
public record LoginRequestDTO(
        String username,
        String password
) {}