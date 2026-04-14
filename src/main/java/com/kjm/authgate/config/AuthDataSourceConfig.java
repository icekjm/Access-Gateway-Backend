package com.kjm.authgate.config;

import com.kjm.authgate.app.util.conn.DataSourceUtil;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
        basePackages = "com.kjm.authgate.auth.repository",
        entityManagerFactoryRef = "authEntityManagerFactory",
        transactionManagerRef = "authTransactionManager"
)
public class AuthDataSourceConfig {

    @Value("${spring.datasource.authsys.poolname}")
    private String poolname;

    @Value("${spring.datasource.authsys.jdbc}")
    private String jdbc;

    @Value("${spring.datasource.authsys.url}")
    private String url;

    @Value("${spring.datasource.authsys.username}")
    private String username;

    @Value("${spring.datasource.authsys.password}")
    private String password;

    @Bean
    public DataSource dataSourceAuthsys() {
        return DataSourceUtil.createDataSource(poolname, jdbc, url, username, password);
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean authEntityManagerFactory(
            @Qualifier("dataSourceAuthsys") DataSource dataSourceAuthsys
    ) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSourceAuthsys);
        em.setPackagesToScan("com.kjm.authgate.auth.entity");
        em.setPersistenceUnitName("auth");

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

    @Bean
    public PlatformTransactionManager authTransactionManager(
            @Qualifier("authEntityManagerFactory") EntityManagerFactory authEntityManagerFactory
    ) {
        return new JpaTransactionManager(authEntityManagerFactory);
    }
}
