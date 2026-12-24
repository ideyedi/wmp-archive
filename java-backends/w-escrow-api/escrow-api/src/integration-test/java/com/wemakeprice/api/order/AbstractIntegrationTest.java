package com.wemakeprice.api.order;

import com.wemakeprice.escrow.api.EscrowApiApplication;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = EscrowApiApplication.class)
@Import(TestConfiguration.class)
@ActiveProfiles(profiles = {"local"})
@Transactional(value = "testTransactionManager")
public class AbstractIntegrationTest {
}
