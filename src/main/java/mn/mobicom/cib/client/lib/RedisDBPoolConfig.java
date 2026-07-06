/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.client.lib;

import redis.clients.jedis.JedisPoolConfig;


/**
 *
 * @author LMO-PC
 */
public class RedisDBPoolConfig extends JedisPoolConfig {

    private String ip;
    private Integer port;
    private Integer timeout;
    private String pass;

    public RedisDBPoolConfig(String ip, Integer port, Integer timeout) {
        this.ip = ip;
        this.port = port;
        this.timeout = timeout;
    }

    public RedisDBPoolConfig(String ip, Integer port, Integer timeout, String pass) {
        this.ip = ip;
        this.port = port;
        this.timeout = timeout;
        this.pass = pass;
    }

    @ConfigName(required = true)
    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    @ConfigName(required = true)
    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    @ConfigName(required = true)
    public Integer getTimeout() {
        return timeout;
    }

    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

}
