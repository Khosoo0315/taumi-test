package mn.mobicom.cib.db.clone;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.commons.dbcp.BasicDataSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DB {

    static private final Logger logger = LogManager.getLogger(DB.class.getCanonicalName());

    static private final DB instance = new DB();

    private final BasicDataSource connectionPool = new BasicDataSource();
    private final boolean pooling;

    public DB() {
        pooling = Config.is("db.connection.pool");
        try {
            if (pooling) {
                connectionPool.setDriverClassName(Config.getString("db.driver.name"));
                connectionPool.setUrl(Config.getString("db.connection.string"));
                connectionPool.setMaxActive(Config.getInt("db.connection.pool.max.active", 8));
                connectionPool.setMaxIdle(Config.getInt("db.connection.pool.max.idle", 8));
                connectionPool.setMaxWait(Config.getInt("db.connection.pool.max.wait", 10000));
                connectionPool.setTestOnBorrow(Config.is("db.connection.pool.test.on.borrow"));
                connectionPool.setTestOnBorrow(Config.is("db.connection.pool.test.on.return"));
                connectionPool.setTestOnBorrow(Config.is("db.connection.pool.test.while.idle"));
                if (Config.getString("db.connection.pool.validation.query") != null) {
                    connectionPool.setValidationQuery(Config.getString("db.connection.pool.validation.query"));
                }

                logger.debug("Connection pool initialized.");
            } else {
                Class.forName(Config.getString("db.driver.name"));

                logger.debug("Database driver loaded.");
            }
        } catch (ClassNotFoundException e) {
            logger.error("Database initialization failed", e);
        }
    }

    static public DB getInstance() {
        return instance;
    }

    public Connection getConnection() {
        Connection result = null;
        logger.debug("connection : " + Config.is("db.connection.pool"));
        try {
            if (pooling) {
                result = connectionPool.getConnection();
            } else {
                result = DriverManager.getConnection(Config.getString("db.connection.string"));
            }
        } catch (SQLException e) {
            logger.error("DB connection failed", e);
        }
        return result;
    }

    public void close(Connection connection) {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            logger.error(e);
        }
    }

    public void close(PreparedStatement ps) {
        try {
            ps.close();
        } catch (SQLException e) {
            logger.error(e);
        }
    }

    public void close(CallableStatement cs) {
        try {
            cs.close();
        } catch (SQLException e) {
            logger.error(e);
        }
    }

    public void close(ResultSet rs) {
        try {
            rs.close();
        } catch (SQLException e) {
            logger.error(e);
        }
    }

    public void close(ResultSet rs, PreparedStatement ps) {
        close(rs);
        close(ps);
    }

    public void close(PreparedStatement ps, Connection connection) {
        close(ps);
        close(connection);
    }

    public void close(CallableStatement cs, Connection connection) {
        close(cs);
        close(connection);
    }

    public void close(ResultSet rs, PreparedStatement ps, Connection connection) {
        close(rs);
        close(ps);
        close(connection);
    }

}
