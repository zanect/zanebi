package io.dataease.config;

import net.sf.ehcache.CacheManager;
import org.springframework.boot.autoconfigure.cache.CacheProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.ehcache.EhCacheCacheManager;
import org.springframework.cache.ehcache.EhCacheManagerUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
@EnableConfigurationProperties(CacheProperties.class)
@ConditionalOnProperty(name = "spring.cache.type", havingValue = "ehcache", matchIfMissing = true)
public class CacheCompatibilityConfig {

    /**
     * Spring Boot 2.7 prefers JCache when EasyExcel brings EhCache 3 and the cache type is unset.
     * DataEase expects the EhCache 2 manager backed by ehcache.xml unless spring.cache.type=redis.
     */
    @Bean
    @ConditionalOnMissingBean(CacheManager.class)
    public CacheManager ehCacheCacheManager(CacheProperties cacheProperties) {
        Resource configLocation = cacheProperties.resolveConfigLocation(cacheProperties.getEhcache().getConfig());
        if (configLocation != null) {
            return EhCacheManagerUtils.buildCacheManager(configLocation);
        }
        return EhCacheManagerUtils.buildCacheManager();
    }

    @Bean
    @ConditionalOnMissingBean(org.springframework.cache.CacheManager.class)
    public EhCacheCacheManager cacheManager(CacheManager ehCacheCacheManager) {
        return new EhCacheCacheManager(ehCacheCacheManager);
    }
}
