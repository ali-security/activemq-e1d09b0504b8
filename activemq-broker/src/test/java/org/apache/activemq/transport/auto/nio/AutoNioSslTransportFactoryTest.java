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
package org.apache.activemq.transport.auto.nio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.net.Socket;
import java.net.URI;

import javax.net.ssl.SSLContext;

import org.apache.activemq.openwire.OpenWireFormat;
import org.apache.activemq.transport.Transport;
import org.apache.activemq.transport.TransportFactorySupport;
import org.apache.activemq.transport.TransportServer;
import org.apache.activemq.transport.nio.BrokerNIOSSLTransport;
import org.apache.activemq.transport.nio.NIOSSLTransport;
import org.apache.activemq.transport.nio.NIOSSLTransportFactory;
import org.apache.activemq.transport.tcp.TcpTransportFactory;
import org.junit.Test;

/**
 * Verifies the OpenWire connections an auto+nio+ssl transport server detects are handed to
 * {@link BrokerNIOSSLTransport}s, the transports processing the handshake updates (TLSv1.3
 * KeyUpdates and TLSv1.2 renegotiation) a client triggers.
 */
public class AutoNioSslTransportFactoryTest {

    @Test
    public void testDetectedOpenWireUsesBrokerTransport() throws Exception {
        TransportServer server = TransportFactorySupport.bind(null, new URI("auto+nio+ssl://localhost:0"));
        try {
            assertTrue(server instanceof AutoNIOSSLTransportServer);
            AutoNIOSSLTransportServer autoServer = (AutoNIOSSLTransportServer) server;
            autoServer.setNeedClientAuth(true);

            // the transport factory the server detects for OpenWire connections
            TcpTransportFactory detectedFactory = (TcpTransportFactory) autoServer.findTransportFactory("", null);
            assertEquals(NIOSSLTransportFactory.class, detectedFactory.getClass());

            Transport transport = autoServer.createTransport(new Socket(), new OpenWireFormat(),
                    SSLContext.getDefault().createSSLEngine(), null, null, detectedFactory);
            assertEquals(BrokerNIOSSLTransport.class, transport.getClass());
            assertTrue(((NIOSSLTransport) transport).isNeedClientAuth());
        } finally {
            server.stop();
        }
    }
}
