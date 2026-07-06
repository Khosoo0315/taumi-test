/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.client.lib;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;
import mn.mobicom.cib.config.ConfigController;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

/**
 *
 * @author munkhochir <munkhochir@mobicom.mn>
 */
public class RedisDB {
    
    protected final Logger logger;
    protected JedisPool pool;
    public String name;
    
    ConfigController cfg;
    
    public RedisDB(String ip, Integer port, Integer timeout, String pass, String name) throws Exception {
        
        this.name = name;
        RedisDBPoolConfig config = new RedisDBPoolConfig(ip, port, timeout, pass);
        logger = LogManager.getLogger("REDIS." + name);
        if (pass == null) {
            pool = new JedisPool(config, ip, port, timeout);
        } else {
            pool = new JedisPool(config, ip, port, timeout, pass);
            logger.debug("cinf : " + config.getPass());
        }
    }
    
    public byte[] get(String key) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                return jedis.get(key.getBytes("UTF-8"));
            } finally {
                jedis.close();
            }
        }
        return null;
    }
    
    public Boolean checkLimit(String key, Integer limit, Integer durationMs) throws Exception {
        if (limit == null) {
            return true;
        }
        if (limit == 0) {
            return false;
        }
        if (durationMs == null || durationMs == 0) {
            return true;
        }
        if (this.exists(key)) {
            try {
                Integer current = Integer.parseInt(new String(this.get(key)));
                if (current >= limit) {
                    return false;
                }
            } catch (Exception ex) {
                this.set(key, "1".getBytes());
                this.pexpire(key, durationMs);
                return true;
            }
            Long newVal = this.incr(key);
            if (newVal == 1) {
                this.pexpire(key, durationMs);
            }
            return true;
        } else {
            this.set(key, "1".getBytes());
            this.pexpire(key, durationMs);
            return true;
        }
    }
    
    public Long incr(String key) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                return jedis.incr(key.getBytes("UTF-8"));
            } finally {
                jedis.close();
            }
        }
        return null;
    }
    
    public Long pttl(String key) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                return jedis.pttl(key);
            } finally {
                jedis.close();
            }
        }
        return null;
    }
    
    public Long lpush(String key, String value) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                return jedis.lpush(key, value);
            } finally {
                jedis.close();
            }
        }
        return null;
    }
    
    public String rpop(String key) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                return jedis.rpop(key);
            } finally {
                jedis.close();
            }
        }
        return null;
    }
    
    public String lindex(String key, long index) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                return jedis.lindex(key, index);
            } finally {
                jedis.close();
            }
        }
        return null;
    }
    
    public Long lrem(String key, long count, String value) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                return jedis.lrem(key, count, value);
            } finally {
                jedis.close();
            }
        }
        return null;
        
    }
    
    public List<String> lrange(String key, long start, long end) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                return jedis.lrange(key, start, end);
            } finally {
                jedis.close();
            }
        }
        return null;
    }
    
    public String set(String key, byte[] value) throws Exception {
        Jedis jedis = pool.getResource();
        try {
            //logger.debug("set " + key);
            return jedis.set(key.getBytes("UTF-8"), value);
        } finally {
            jedis.close();
        }
    }
    
    public Long del(String key) throws Exception {
        Jedis jedis = pool.getResource();
        try {
            //logger.debug("del " + key);
            return jedis.del(key);
        } finally {
            jedis.close();
        }
    }
    
    public Long pexpire(String key, int ms) throws Exception {
        Jedis jedis = pool.getResource();
        try {
            //logger.debug("pexpire " + key + " " + ms);
            return jedis.pexpire(key, ms);
        } finally {
            jedis.close();
        }
    }
    
    public boolean exists(String key) throws Exception {
        if (key != null) {
            Jedis jedis = pool.getResource();
            try {
                //logger.debug("exists " + key);
                return jedis.exists(key);
            } finally {
                jedis.close();
            }
        }
        return false;
    }
    
    public void disconnect() {
        try {
            pool.destroy();
        } catch (Exception ex) {
            logger.error("Disconnecting", ex);
        }
    }
    
    public void setObject(String key, Object o) {
        try {
            if (o == null) {
                return;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(o);
            this.set(key, baos.toByteArray());
        } catch (Exception ex) {
            logger.error("set object error ", ex);
        }
    }
    
    public Object getObject(String key) {
        try {
            byte[] bytes = this.get(key);
            if (bytes == null) {
                return null;
            }
            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            ObjectInputStream ois = new ObjectInputStream(bais);
            return ois.readObject();
        } catch (Exception ex) {
        }
        return null;
    }
}
