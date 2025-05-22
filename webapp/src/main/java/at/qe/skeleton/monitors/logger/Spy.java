package at.qe.skeleton.monitors.logger;

import org.aspectj.lang.JoinPoint;

/**
 * Utility class for extracting method invocation details from a JoinPoint.
 * <p>
 * Provides functionality to generate a formatted string representing the
 * method name and its arguments at a given join point.
 * </p>
 */
public class Spy {

    /**
     * Generates a descriptive string of the method invocation at the given join point.
     *
     * @param joinpoint the JoinPoint representing a method invocation
     * @return a formatted string containing the method name and its non-null arguments
     */
    public static String invokeMethod(JoinPoint joinpoint) {
        String methodName = joinpoint.getSignature().getName();
        Object[] args = joinpoint.getArgs();

        StringBuilder message = new StringBuilder();

        message.append(String.format("Called Method: %s(", methodName));

        int n = 1;
        for (Object arg : args) {
            if (args.length == n) {
                n = 0;
            }
            if (arg == null) {
                continue;
            }
            if (arg instanceof Loggable loggableArg) {
                message.append(loggableArg).append(", ".repeat((int)Math.signum(n)));
            } else {
                message.append("(%s)".formatted(arg.getClass().getSimpleName().split("\\$")[0])).append(arg).append(", ".repeat(n));
            }
        }
        message.append(")");
        return message.toString();
    }
}
