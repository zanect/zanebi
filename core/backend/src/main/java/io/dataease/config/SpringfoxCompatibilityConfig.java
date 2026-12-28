package io.dataease.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.mvc.method.RequestMappingInfoHandlerMapping;
import springfox.documentation.RequestHandler;
import springfox.documentation.builders.BuilderDefaults;
import springfox.documentation.spi.service.RequestHandlerProvider;
import springfox.documentation.spi.service.contexts.Orderings;
import springfox.documentation.spring.web.WebMvcRequestHandler;
import springfox.documentation.spring.web.readers.operation.HandlerMethodResolver;

import javax.servlet.ServletContext;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Configuration
public class SpringfoxCompatibilityConfig {

    private static final String SPRINGFOX_PROVIDER_BEAN = "webMvcRequestHandlerProvider";

    /**
     * Spring Boot 2.7 actuator mappings use PathPatternsRequestCondition without a legacy
     * PatternsRequestCondition, which makes Springfox 3.0.0 fail during documentation bootstrap.
     * Swap its provider bean so mappings lacking a PatternsRequestCondition are skipped.
     */
    @Bean
    public static BeanDefinitionRegistryPostProcessor springfoxPathPatternCompatibilityPostProcessor() {
        return new BeanDefinitionRegistryPostProcessor() {
            @Override
            public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) {
                if (registry.containsBeanDefinition(SPRINGFOX_PROVIDER_BEAN)) {
                    BeanDefinition definition = registry.getBeanDefinition(SPRINGFOX_PROVIDER_BEAN);
                    definition.setBeanClassName(PathPatternAwareRequestHandlerProvider.class.getName());
                }
            }

            @Override
            public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
            }
        };
    }

    public static class PathPatternAwareRequestHandlerProvider implements RequestHandlerProvider {

        private final List<RequestMappingInfoHandlerMapping> handlerMappings;
        private final HandlerMethodResolver methodResolver;
        private final String contextPath;

        public PathPatternAwareRequestHandlerProvider(Optional<ServletContext> servletContext,
                                                      HandlerMethodResolver methodResolver,
                                                      List<RequestMappingInfoHandlerMapping> handlerMappings) {
            this.handlerMappings = handlerMappings;
            this.methodResolver = methodResolver;
            this.contextPath = servletContext.map(ServletContext::getContextPath).orElse("/");
        }

        @Override
        public List<RequestHandler> requestHandlers() {
            return BuilderDefaults.nullToEmptyList(handlerMappings).stream()
                    .filter(mapping -> !"org.springframework.integration.http.inbound.IntegrationRequestMappingHandlerMapping"
                            .equals(mapping.getClass().getName()))
                    .flatMap(mapping -> mapping.getHandlerMethods().entrySet().stream())
                    .filter(entry -> entry.getKey().getPatternsCondition() != null)
                    .map(entry -> (RequestHandler) new WebMvcRequestHandler(contextPath, methodResolver,
                            entry.getKey(), entry.getValue()))
                    .sorted(Orderings.byPatternsCondition())
                    .collect(Collectors.toList());
        }
    }
}
