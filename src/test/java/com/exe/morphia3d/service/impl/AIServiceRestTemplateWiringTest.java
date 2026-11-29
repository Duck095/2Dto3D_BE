package com.exe.morphia3d.service.impl;

import com.exe.morphia3d.config.AIImageTo3DConfig;
import com.exe.morphia3d.config.AIImageTo3DProperties;
import com.exe.morphia3d.config.AITextTo3DConfig;
import com.exe.morphia3d.config.AITextTo3DProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

@SpringJUnitConfig(AIServiceRestTemplateWiringTest.TestConfiguration.class)
@TestPropertySource(properties = {
        "ai.image-to-3d.api-url=http://image-provider.invalid",
        "ai.image-to-3d.api-key=dummy-image-key",
        "ai.text-to-3d.api-url=http://text-provider.invalid",
        "ai.text-to-3d.api-key=dummy-text-key"
})
class AIServiceRestTemplateWiringTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void bothServicesReceiveTheirDistinctQualifiedRestTemplates() {
        RestTemplate imageRestTemplate = applicationContext.getBean(
                "aiImageTo3DRestTemplate", RestTemplate.class);
        RestTemplate textRestTemplate = applicationContext.getBean(
                "aiTextTo3DRestTemplate", RestTemplate.class);
        AIImageTo3DServiceImpl imageService = applicationContext.getBean(AIImageTo3DServiceImpl.class);
        AITextTo3DServiceImpl textService = applicationContext.getBean(AITextTo3DServiceImpl.class);

        assertNotSame(imageRestTemplate, textRestTemplate);
        assertSame(imageRestTemplate, ReflectionTestUtils.getField(imageService, "restTemplate"));
        assertSame(textRestTemplate, ReflectionTestUtils.getField(textService, "restTemplate"));
    }

    @Configuration(proxyBeanMethods = false)
    @Import({
            AIImageTo3DConfig.class,
            AITextTo3DConfig.class,
            AIImageTo3DProperties.class,
            AITextTo3DProperties.class,
            AIImageTo3DServiceImpl.class,
            AITextTo3DServiceImpl.class
    })
    static class TestConfiguration {
    }
}
