package com.wemakeprice.review.api.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;
import org.junit.Assert;
import org.junit.Test;

public class SystemEnvironmentTest {

    @Test
    public void testGetHostname() {
        String hostname = getHostnameByInetAddress();
        Assert.assertNotNull(hostname);
    }

    /**
     * {@link InetAddress} 를 통해 hostname 을 구함.
     *
     * @return
     */
    private String getHostnameByInetAddress() {
        String hostname = null;
        try {
            InetAddress host = InetAddress.getLocalHost();
            String hostAddress = host.getHostAddress();
            System.out.println("host address: " + hostAddress);
            hostname = host.getHostName();

            InetAddress hostByAddress = InetAddress.getByName(hostAddress);
            hostname = hostByAddress.getHostName();
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }

        System.out.println("hostname: " + hostname);

        return hostname;
    }

}
