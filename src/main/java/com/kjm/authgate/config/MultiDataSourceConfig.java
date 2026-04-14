/*
package com.kjm.authgate.config;

import com.kjm.authgate.app.util.conn.DataSourceUtil;
import com.kjm.authgate.app.util.conn.RoutingDataSource;
import jakarta.persistence.EntityManagerFactory;
import net.sf.log4jdbc.Log4jdbcProxyDataSource;
import net.sf.log4jdbc.tools.Log4JdbcCustomFormatter;
import net.sf.log4jdbc.tools.LoggingType;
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
        basePackages = "com.kjm.authgate.frm.repository",
        entityManagerFactoryRef = "entityManagerFactory",
        transactionManagerRef = "jpaTransactionManager"
)
public class MultiDataSourceConfig {

    @Value("${spring.datasource.cmct.poolname}")
    private String cmctPoolname;

    @Value("${spring.datasource.cmct.jdbc}")
    private String cmctJdbc;

    @Value("${spring.datasource.cmct.url}")
    private String cmctUrl;

    @Value("${spring.datasource.cmct.username}")
    private String cmctUsername;

    @Value("${spring.datasource.cmct.password}")
    private String cmctPassword;

    @Value("${spring.datasource.authsys.poolname}")
    private String authsysPoolname;

    @Value("${spring.datasource.authsys.jdbc}")
    private String authsysJdbc;

    @Value("${spring.datasource.authsys.url}")
    private String authsysUrl;

    @Value("${spring.datasource.authsys.username}")
    private String authsysUsername;

    @Value("${spring.datasource.authsys.password}")
    private String authsysPassword;

    @Bean
    public DataSource dataSourceCmct() {
        return DataSourceUtil.createDataSource(cmctPoolname, cmctJdbc, cmctUrl, cmctUsername, cmctPassword);
    }

    @Bean
    public DataSource dataSourceAuthsys() {
        return DataSourceUtil.createDataSource(authsysPoolname, authsysJdbc, authsysUrl, authsysUsername, authsysPassword);
    }


    @Bean
    public DataSource routingDataSource(
            DataSource dataSourceCmct
            , DataSource dataSourceAuthsys
    ) {
        RoutingDataSource routingDataSource = new RoutingDataSource();
        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put("cmct", dataSourceCmct);
        targetDataSources.put("authsys", dataSourceAuthsys);
        routingDataSource.setTargetDataSources(targetDataSources);
        routingDataSource.setDefaultTargetDataSource(dataSourceCmct); // Default datasource
        return routingDataSource;
    }


    @Bean
    public DataSource dataSource(DataSource routingDataSource) {
        Log4jdbcProxyDataSource log4jdbcProxyDataSource = new Log4jdbcProxyDataSource(routingDataSource);
        Log4JdbcCustomFormatter formatter = new Log4JdbcCustomFormatter();
        formatter.setLoggingType(LoggingType.MULTI_LINE);
        formatter.setSqlPrefix("SQL:::\n\t\t");
        log4jdbcProxyDataSource.setLogFormatter(formatter);
        return log4jdbcProxyDataSource;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("com.kjm.authgate.frm.entity");
        em.setPersistenceUnitName("default");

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
    public PlatformTransactionManager jpaTransactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }


}
*/
