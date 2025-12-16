package com.marketingkit.linkgo.infrastructure.context.spring;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ContainerContext implements ApplicationContextAware {
    private static ApplicationContext context;

    /**
     * Set Spring application context
     * <p>
     * Spring container will automatically call this method during initialization to inject the ApplicationContext instance into this class.
     * </p>
     *
     * @param applicationContext Spring application context instance
     * @throws BeansException if an error occurs during setting ApplicationContext
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;

    }

    /**
     * Get all Beans of specified type
     * <p>
     * This method looks up all Beans of the specified type in the Spring container and returns a Map collection,
     * where the key is the Bean name and the value is the Bean instance.
     * </p>
     *
     * @param <T> Bean type parameter
     * @param type Bean's Class object
     * @return Map containing all Beans of specified type, key is Bean name, value is Bean instance
     * @see ApplicationContext#getBeansOfType(Class)
     */
    public static <T> Map<String, T> getBeansOfType(Class<T> type) {
        return context.getBeansOfType(type);
    }

    /**
     * Get Bean by name and type
     * <p>
     * This method retrieves a Bean instance with the specified name and type from the Spring container.
     * If no matching Bean exists or a type conversion error occurs, an exception will be thrown.
     * </p>
     *
     * @param <T> Bean type parameter
     * @param beanName Bean name
     * @param clazz Bean's Class object
     * @return Bean instance matching the name and type
     * @throws BeansException if Bean is not found or type conversion fails
     * @see ApplicationContext#getBean(String, Class)
     */
    public static <T> T getBean(String beanName, Class<T> clazz) {
        return context.getBean(beanName, clazz);
    }
}