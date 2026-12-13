/**
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.activemq.transport.nio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.net.Socket;
import java.net.URI;

import javax.net.ssl.SSLContext;

import org.apache.activemq.openwire.OpenWireFormat;
import org.apache.activemq.proxy.ProxyConnector;
import org.apache.activemq.transport.Transport;
import org.apache.activemq.transport.TransportFactorySupport;
import org.apache.activemq.transport.TransportServer;
import org.junit.Test;

/**
 * Verifies the nio+ssl transport servers of the broker accept {@link BrokerNIOSSLTransport}s,
 * the transports processing the handshake updates (TLSv1.3 KeyUpdates and TLSv1.2
 * renegotiation) a client triggers.
 */
public class BrokerNIOSSLTransportFactoryTest {

    @Test
    public void testBrokerBindAcceptsBrokerTransports() throws Exception {
        TransportServer server = TransportFactorySupport.bind(null, new URI("nio+ssl://localhost:0"));
        try {
            assertAcceptsBrokerTransports(server);
        } finally {
            server.stop();
        }
    }

    @Test
    public void testProxyConnectorAcceptsBrokerTransports() throws Exception {
        ProxyConnector proxy = new ProxyConnector();
        proxy.setBind(new URI("nio+ssl://localhost:0"));
        TransportServer server = proxy.getServer();
        try {
            assertAcceptsBrokerTransports(server);
        } finally {
            server.stop();
        }
    }

    @Test
    public void testFactoryCreatesBrokerTransports() throws Exception {
        Transport transport = new BrokerNIOSSLTransportFactory().createTransport(new OpenWireFormat(), new Socket(),
                SSLContext.getDefault().createSSLEngine(), null, null);
        assertEquals(BrokerNIOSSLTransport.class, transport.getClass());
    }

    private static void assertAcceptsBrokerTransports(TransportServer server) throws Exception {
        assertTrue(server.isSslServer());
        assertTrue(server instanceof NIOSSLTransportServer);

        NIOSSLTransportServer sslServer = (NIOSSLTransportServer) server;
        sslServer.setNeedClientAuth(true);
        Transport transport = sslServer.createTransport(new Socket(), new OpenWireFormat());
        assertEquals(BrokerNIOSSLTransport.class, transport.getClass());
        assertTrue(((NIOSSLTransport) transport).isNeedClientAuth());
    }
}
