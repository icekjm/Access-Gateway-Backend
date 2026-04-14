package com.kjm.authgate.config;

import com.kjm.authgate.app.util.conn.DataSourceUtil;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = {
                "com.kjm.authgate.frm.repository",
                "com.kjm.authgate.board.repository"
        },
        entityManagerFactoryRef = "cmctEntityManagerFactory",
        transactionManagerRef = "cmctTransactionManager"
)
public class CmctDataSourceConfig {

    @Value("${spring.datasource.cmct.poolname}")
    private String poolname;

    @Value("${spring.datasource.cmct.jdbc}")
    private String jdbc;

    @Value("${spring.datasource.cmct.url}")
    private String url;

    @Value("${spring.datasource.cmct.username}")
    private String username;

    @Value("${spring.datasource.cmct.password}")
    private String password;

    @Primary
    @Bean
    public DataSource dataSourceCmct() {
        return DataSourceUtil.createDataSource(poolname, jdbc, url, username, password);
    }

    @Primary
    @Bean
    public LocalContainerEntityManagerFactoryBean cmctEntityManagerFactory(
            @Qualifier("dataSourceCmct") DataSource dataSourceCmct
    ) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSourceCmct);
        em.setPackagesToScan(
                "com.kjm.authgate.frm.entity",
                "com.kjm.authgate.board.entity"
        );
        em.setPersistenceUnitName("cmct");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setShowSql(true);
        em.setJpaVendorAdapter(vendorAdapter);

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        properties.put("hibernate.format_sql", "true");
        em.setJpaPropertyMap(properties);

        return em;
    }

    @Primary
    @Bean
    public PlatformTransactionManager cmctTransactionManager(
            @Qualifier("cmctEntityManagerFactory") EntityManagerFactory cmctEntityManagerFactory
    ) {
        return new JpaTransactionManager(cmctEntityManagerFactory);
    }
}
