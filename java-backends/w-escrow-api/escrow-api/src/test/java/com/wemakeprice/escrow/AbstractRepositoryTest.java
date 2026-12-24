package com.wemakeprice.escrow;

import org.junit.runner.RunWith;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.IfProfileValue;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

/**
 * local env = Add vm option -Dspirng.profiles.active=local
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = RepositoryTestConfiguration.class)
@EnableConfigurationProperties
@ActiveProfiles("dev")
@IfProfileValue(name = "spring.profiles.active", values = {"dev", "local", "test"})
@Transactional(value = "testTransactionManager")
public abstract class AbstractRepositoryTest {


}