package com.kjm.authgate;

import com.kjm.authgate.config.MultiDataSourceConfig;
import com.kjm.authgate.config.WebConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;


@SpringBootTest
@ContextConfiguration(classes = {WebApplication.class, WebConfig.class, MultiDataSourceConfig.class })
class WebApplicationTests {



}
