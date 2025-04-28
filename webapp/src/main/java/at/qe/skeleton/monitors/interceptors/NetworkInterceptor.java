package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.exceptions.UnableToSaveException;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.monitors.logger.NetworkLogger;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class NetworkInterceptor implements Interceptor {

    private final NetworkLogger networkLogger;

    @Autowired
    public NetworkInterceptor(NetworkLogger networkLogger) {
        this.networkLogger = networkLogger;
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.NetworkService.saveNetwork(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) {
        Network network = (Network) joinPoint.getArgs()[0];
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            throw new UnableToSaveException(e.getMessage());
        }

        if (network.isNew()) {
            networkLogger.logCreate(joinPoint, network);
        } else {
            networkLogger.logUpdate(joinPoint, network);
        }

        return result;
    }

    @Override
    public void interceptAroundDelete(ProceedingJoinPoint joinPoint) {

    }
}
