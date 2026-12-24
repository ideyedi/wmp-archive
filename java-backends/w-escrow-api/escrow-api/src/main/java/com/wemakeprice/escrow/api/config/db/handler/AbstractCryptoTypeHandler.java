package com.wemakeprice.escrow.api.config.db.handler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;

public abstract class AbstractCryptoTypeHandler<T> implements TypeHandler<T> {

    @Override
    public void setParameter(PreparedStatement ps, int i, T parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, encryptParameter(parameter));
    }

    @Override
    public T getResult(ResultSet rs, String columnName) throws SQLException {
        String result = rs.getString(columnName);
        return decryptResult(result);
    }

    @Override
    public T getResult(ResultSet rs, int columnIndex) throws SQLException {
        String result = rs.getString(columnIndex);
        return decryptResult(result);
    }

    @Override
    public T getResult(CallableStatement cs, int columnIndex) throws SQLException {
        String result = cs.getString(columnIndex);
        return decryptResult(result);
    }

    protected abstract String encryptParameter(T parameter);

    protected abstract T decryptResult(String result);
}
