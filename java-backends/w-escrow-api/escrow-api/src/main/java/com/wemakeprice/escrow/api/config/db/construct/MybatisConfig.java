package com.wemakeprice.escrow.api.config.db.construct;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterMqConnection;
import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterSubConnection;
import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.api.config.db.handler.EmailCryptoTypeHandler;
import com.wemakeprice.escrow.api.config.db.handler.EtcCryptoTypeHandler;
import com.wemakeprice.escrow.api.config.db.handler.MobileCryptoTypeHandler;
import com.wemakeprice.escrow.api.config.db.handler.NameCryptoTypeHandler;
import com.wemakeprice.green.crypto.CryptoService;
import javax.sql.DataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.type.TypeHandler;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

public abstract class MybatisConfig {

    public static final String BASE_PACKAGE = "com.wemakeprice";
    public static final String CONFIG_LOCATION_PATH = "classpath:/mybatis-config.xml";
    public static final String MAPPER_LOCATIONS_PATH = "classpath:/com/wemakeprice/escrow/api/mapper/**/*.xml";
    public static final String TYPE_ALIASES_PACKAGE = "com.wemakeprice.escrow.api.mapper";

    protected void configureSqlSessionFactory(SqlSessionFactoryBean sessionFactoryBean, DataSource dataSource, CryptoService cryptoService) throws Exception {
        PathMatchingResourcePatternResolver pathResolver = new PathMatchingResourcePatternResolver();
        sessionFactoryBean.setDataSource(dataSource);
        sessionFactoryBean.setTypeAliasesPackage(TYPE_ALIASES_PACKAGE);
        sessionFactoryBean.setConfigLocation(pathResolver.getResource(CONFIG_LOCATION_PATH));
        sessionFactoryBean.setMapperLocations(pathResolver.getResources(MAPPER_LOCATIONS_PATH));
        sessionFactoryBean.setTypeAliasesPackage("com.wemakeprice.escrow.api.config.db.handler");
        sessionFactoryBean.setTypeHandlers(new TypeHandler[] {
            new MobileCryptoTypeHandler(cryptoService),
            new EmailCryptoTypeHandler(cryptoService),
            new NameCryptoTypeHandler(cryptoService),
            new EtcCryptoTypeHandler(cryptoService)
        });
    }
}

/**
 * MY-SQL Escrow Master DB
 */
@Configuration
@MapperScan(basePackages = MybatisConfig.BASE_PACKAGE, annotationClass = EscrowMasterConnection.class, sqlSessionFactoryRef = "escrowMasterSqlSessionFactory")
class EscrowMasterMybatisConfig extends MybatisConfig {

    @Primary
    @Bean(name = "escrowMasterSqlSessionFactory")
    public SqlSessionFactory escrowMasterSqlSessionFactory(@Qualifier("escrowMasterDataSource") DataSource escrowMasterDataSource, CryptoService cryptoService) throws Exception {
        SqlSessionFactoryBean sessionFactoryBean = new SqlSessionFactoryBean();
        configureSqlSessionFactory(sessionFactoryBean, escrowMasterDataSource, cryptoService);
        return sessionFactoryBean.getObject();
    }
}

/**
 * MY-SQL Escrow Slave DB
 */
@Configuration
@MapperScan(basePackages = MybatisConfig.BASE_PACKAGE, annotationClass = EscrowSlaveConnection.class, sqlSessionFactoryRef = "escrowSlaveSqlSessionFactory")
class EscrowSlaveMybatisConfig extends MybatisConfig {

    @Bean(name = "escrowSlaveSqlSessionFactory")
    public SqlSessionFactory escrowSlaveSqlSessionFactory(@Qualifier("escrowSlaveDataSource") DataSource escrowSlaveDataSource, CryptoService cryptoService) throws Exception {
        SqlSessionFactoryBean sessionFactoryBean = new SqlSessionFactoryBean();
        configureSqlSessionFactory(sessionFactoryBean, escrowSlaveDataSource, cryptoService);
        return sessionFactoryBean.getObject();
    }
}

/**
 * MY-SQL Escrow Master MQ DB
 */
@Configuration
@MapperScan(basePackages = MybatisConfig.BASE_PACKAGE, annotationClass = EscrowMasterMqConnection.class, sqlSessionFactoryRef = "escrowMasterMqSqlSessionFactory")
class EscrowMasterMqMybatisConfig extends MybatisConfig {

    @Bean(name = "escrowMasterMqSqlSessionFactory")
    public SqlSessionFactory escrowMasterMqSqlSessionFactory(@Qualifier("escrowMasterMqDataSource") DataSource escrowMasterMqDataSource, CryptoService cryptoService) throws Exception {
        SqlSessionFactoryBean sessionFactoryBean = new SqlSessionFactoryBean();
        configureSqlSessionFactory(sessionFactoryBean, escrowMasterMqDataSource, cryptoService);
        return sessionFactoryBean.getObject();
    }
}

/**
 * MY-SQL Escrow Master Sub DB
 */
@Configuration
@MapperScan(basePackages = MybatisConfig.BASE_PACKAGE, annotationClass = EscrowMasterSubConnection.class, sqlSessionFactoryRef = "escrowMasterSubSqlSessionFactory")
class EscrowMasterSubMybatisConfig extends MybatisConfig {

    @Primary
    @Bean(name = "escrowMasterSubSqlSessionFactory")
    public SqlSessionFactory escrowMasterSubSqlSessionFactory(@Qualifier("escrowMasterSubDataSource") DataSource escrowMasterSubDataSource, CryptoService cryptoService) throws Exception {
        SqlSessionFactoryBean sessionFactoryBean = new SqlSessionFactoryBean();
        configureSqlSessionFactory(sessionFactoryBean, escrowMasterSubDataSource, cryptoService);
        return sessionFactoryBean.getObject();
    }
}
