package at.qe.skeleton.logger;

import org.aspectj.lang.JoinPoint;

public class Spy {
    static String invokeMethod(JoinPoint joinpoint) {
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
            }
            else {
                message.append("(Not Loggable)").append(arg.toString()).append(", ".repeat(n));
            }
        }
        message.append(")");
        return message.toString();
    }
}
