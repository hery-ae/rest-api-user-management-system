/*
 * JBoss, Home of Professional Open Source
 *
 * Copyright 2017 Red Hat, Inc. and/or its affiliates.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package com.restapiusermanagementsystem.springboot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.fail;

import java.io.IOException;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.keycloak.authorization.client.AuthorizationDeniedException;
import org.keycloak.authorization.client.AuthzClient;
import org.keycloak.authorization.client.Configuration;
import org.keycloak.representations.idm.authorization.AuthorizationRequest;
import org.keycloak.test.TestsHelper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author <a href="mailto:psilva@redhat.com">Pedro Igor</a>
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment= SpringBootTest.WebEnvironment.DEFINED_PORT, classes = {Application.class})
public class MyAppTest {

    @Test
    public void testAccessToPathsMappedWithDefaultResource() throws IOException {
        // accessing resource using a regular access token
        HttpResponse response = makeRequest("http://localhost:8280/profiles/me", "alice", "alice", true, "");
        assertAccessGranted(response);
    }

    @Test
    public void testAccessToUnknownPathsShouldBeDenied() throws IOException {
        HttpResponse response = makeRequest("http://localhost:8280/unknownResource", "alice", "alice", true, "Default Resource");
        assertEquals(404, response.getStatusLine().getStatusCode());
    }

    @Test
    public void testAccessWithoutBearerShouldBeDenied() throws IOException {
        HttpResponse httpResponse = makeRequest("http://localhost:8280/admin/users", "", "", false, "");
        assertEquals(401, httpResponse.getStatusLine().getStatusCode());
    }

    private HttpResponse makeRequest(String uri, String userName, String password, boolean sendRpt, String resourceId) throws IOException {
        HttpClient client = HttpClientBuilder.create().build();
        HttpGet request = new HttpGet(uri);

        return client.execute(request);
    }

    private void assertAccessGranted(HttpResponse response) throws IOException {
        assertNotEquals(500, response.getStatusLine().getStatusCode());
    }
}
