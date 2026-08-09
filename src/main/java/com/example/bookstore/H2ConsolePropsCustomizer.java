package com.example.bookstore;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.stereotype.Component;

/**
 * Points H2 Console at a project-local `.h2.server.properties` (in the JVM's working
 * directory) instead of the shared global one in $HOME — so this project's saved-URL
 * dropdown is isolated from unrelated H2 apps.
 *
 * H2 reads this via the `-properties` CLI arg, exposed as a servlet init parameter
 * named "properties"; Spring Boot's auto-config doesn't surface it, so we splice it
 * into the registration bean right after autowiring.
 */
@Component
class H2ConsolePropsCustomizer implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if ("h2Console".equals(beanName) && bean instanceof ServletRegistrationBean<?> reg) {
            reg.addInitParameter("properties", System.getProperty("user.dir"));
        }
        return bean;
    }
}
