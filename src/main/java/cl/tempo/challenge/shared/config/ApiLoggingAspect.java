package cl.tempo.challenge.shared.config;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.*;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;


@Aspect
@Component
@RequiredArgsConstructor
public class ApiLoggingAspect {

    private final ObjectMapper objectMapper;
    private final SaveHistoryUseCase historyService;
    private static final String SUCCESS = "SUCCESS";
    private static final String ERROR = "ERROR";

    @Around("execution(* cl.tempo.challenge..infrastructure..inbound.rest..*(..))")
    public Object logApiCall(ProceedingJoinPoint joinPoint) throws Throwable {

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest requestAttribute = attributes.getRequest();

        String endpoint = requestAttribute.getRequestURL().toString();
        String request = Arrays.toString(joinPoint.getArgs());

        try {
            Object result = joinPoint.proceed();

            historyService.saveAsync(new ApiCallHistoryDetail(
                    null,
                    LocalDateTime.now(),
                    endpoint,
                    request,
                    objectMapper.writeValueAsString(result),
                    SUCCESS

            ));

            return result;

        } catch (Exception ex) {

            historyService.saveAsync(new ApiCallHistoryDetail(
                    null,
                    LocalDateTime.now(),
                    endpoint,
                    request,
                    ex.getLocalizedMessage(),
                    ERROR
            ));

            throw ex;
        }
    }
}
