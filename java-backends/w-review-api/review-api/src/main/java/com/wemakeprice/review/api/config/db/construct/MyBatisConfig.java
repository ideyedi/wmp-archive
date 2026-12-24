package com.wemakeprice.review.api.config.db.construct;

import com.wemakeprice.review.api.config.db.annotation.MasterConnection;
import com.wemakeprice.review.api.config.db.annotation.SlaveConnection;
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.stream.Stream;

/**
 * Created by we on 2016. 8. 1..
 */
public abstract class MyBatisConfig {

    public static final String BASE_PACKAGE = "com.wemakeprice";
    public static final String CONFIG_LOCATION_PATH = "classpath:/mybatis-config.xml";
    public static final String MAPPER_LOCATIONS_PATH1 = "classpath:/com/wemakeprice/review/api/mapper/*.xml";
    public static final String MAPPER_LOCATIONS_PATH2 = "classpath:/com/wemakeprice/review/dao/wmp_review/mapper/*.xml";
    public static final String TYPE_ALIASES_PACKAGE = "com.wemakeprice.review.dto";

    protected void configureSqlSessionFactory(SqlSessionFactoryBean sessionFactoryBean, DataSource dataSource) throws IOException {
        PathMatchingResourcePatternResolver pathResolver = new PathMatchingResourcePatternResolver();
        sessionFactoryBean.setDataSource(dataSource);
        sessionFactoryBean.setTypeAliasesPackage(TYPE_ALIASES_PACKAGE);
        sessionFactoryBean.setConfigLocation(pathResolver.getResource(CONFIG_LOCATION_PATH));

        Resource[] mapperLocation
                = Stream.of(pathResolver.getResources(MAPPER_LOCATIONS_PATH1),
                        pathResolver.getResources(MAPPER_LOCATIONS_PATH2))
                .flatMap(Stream::of).toArray(Resource[]::new);

        sessionFactoryBean.setMapperLocations(mapperLocation);
    }
}

@Configuration
@MapperScan(basePackages = MyBatisConfig.BASE_PACKAGE, annotationClass = MasterConnection.class, sqlSessionFactoryRef = "masterSqlSessionFactory")
class MasterMyBatisConfig extends MyBatisConfig {

    @Bean(name = "masterSqlSessionFactory")
    public SqlSessionFactory masterSqlSessionFactory(@Qualifier(WmpReviewDbConfiguration.MASTER_DATA_SOURCE) DataSource masterDataSource) throws Exception {
        SqlSessionFactoryBean sessionFactoryBean = new SqlSessionFactoryBean();
        configureSqlSessionFactory(sessionFactoryBean, masterDataSource);
        return sessionFactoryBean.getObject();
    }
}


@Configuration
@MapperScan(basePackages = MyBatisConfig.BASE_PACKAGE, annotationClass = SlaveConnection.class, sqlSessionFactoryRef = "slaveSqlSessionFactory")
class SlaveMyBatisConfig extends MyBatisConfig {

    @Bean(name = "slaveSqlSessionFactory")
    public SqlSessionFactory slaveSqlSessionFactory(@Qualifier(WmpReviewDbConfiguration.REPLICA_DATA_SOURCE) DataSource slaveDataSource) throws Exception {
        SqlSessionFactoryBean sessionFactoryBean = new SqlSessionFactoryBean();
        configureSqlSessionFactory(sessionFactoryBean, slaveDataSource);
        return sessionFactoryBean.getObject();
    }
}
