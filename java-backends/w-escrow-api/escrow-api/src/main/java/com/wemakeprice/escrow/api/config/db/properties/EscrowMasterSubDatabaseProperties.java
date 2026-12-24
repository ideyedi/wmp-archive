package com.wemakeprice.escrow.api.config.db.properties;

import com.zaxxer.hikari.HikariConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "spring.datasource.escrowMasterSub")
public class EscrowMasterSubDatabaseProperties extends HikariConfig {
}
