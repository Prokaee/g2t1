package at.qe.skeleton.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class to define application-wide Spring Beans.
 */
@Configuration
public class BeanConfig {

    /**
     * Creates and returns a new {@link RestTemplate} bean.
     * This bean can be injected wherever HTTP client functionality is needed.
     *
     * @return a new RestTemplate instance
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
