package at.qe.skeleton.dtos;

/**
 * Data Transfer Object (DTO) representing the response after a successful login.
 * <p>
 * This DTO contains the bearer token issued to the authenticated user,
 * which is typically used for authorizing subsequent API requests.
 *
 * @param bearerToken The JWT or bearer token string provided after login.
 */
public record LoginResponseDTO(
        String bearerToken
) {}