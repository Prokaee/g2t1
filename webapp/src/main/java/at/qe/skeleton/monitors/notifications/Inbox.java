package at.qe.skeleton.monitors.notifications;

/**
 * Enum representing different categories of inbox notifications.
 * <p>
 * Used to classify notifications into various inbox types such as:
 * </p>
 * <ul>
 *   <li>{@link #ALL} - All notifications</li>
 *   <li>{@link #NETWORK} - Network-related notifications</li>
 *   <li>{@link #NETWORK_ADMINISTRATION} - Network administration notifications</li>
 *   <li>{@link #PERSONAL} - Personal notifications</li>
 * </ul>
 */
public enum Inbox {
    ALL,
    NETWORK,
    NETWORK_ADMINISTRATION,
    PERSONAL
}
