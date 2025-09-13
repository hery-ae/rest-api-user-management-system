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
package com.restapiusermanagementsystem.springboot.web.services;

import java.io.IOException;

import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.ContentType;

/**
 * @author <a href="mailto:psilva@redhat.com">Pedro Igor</a>
 */
public class MakeRequest {

    public int statusCode;

    public String responseData;

    ResponseHandler<String> responseHandler = new ResponseHandler<String>() {
        @Override
        public String handleResponse(final HttpResponse response) throws ClientProtocolException, IOException {
            statusCode = response.getStatusLine().getStatusCode();

            if ((statusCode >= 200) && (statusCode < 300)) {
                HttpEntity entity = response.getEntity();

                return EntityUtils.toString(entity);

            } else {
                throw new ClientProtocolException(String.valueOf(statusCode));
            }
        }
    };

    public void get(String url, Map<String, String> headers, Map<String, String> params) {
        CloseableHttpClient httpClient = HttpClients.createDefault();

        try {
            URIBuilder uriBuilder = new URIBuilder(url);

            params.forEach(
                (key, value) -> {
                    uriBuilder.addParameter(key, value);
                }
            );

            HttpGet request = new HttpGet(uriBuilder.build());

            headers.forEach(
                (key, value) -> {
                    request.setHeader(key, value);
                }
            );

            responseData = httpClient.execute(request, responseHandler);

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            try {
                httpClient.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void post(String url, Map<String, String> headers, HttpEntity requestData) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost request = new HttpPost(url);

        headers.forEach(
            (key, value) -> {
                request.setHeader(key, value);
            }
        );

        try {
            request.setEntity(requestData);

            responseData = httpClient.execute(request, responseHandler);

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            try {
                httpClient.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void put(String url, Map<String, String> headers, HttpEntity requestData) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPut request = new HttpPut(url);

        headers.forEach(
            (key, value) -> {
                request.setHeader(key, value);
            }
        );

        try {
            request.setEntity(requestData);

            responseData = httpClient.execute(request, responseHandler);

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            try {
                httpClient.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void delete(String url, Map<String, String> headers) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpDelete request = new HttpDelete(url);

        headers.forEach(
            (key, value) -> {
                request.setHeader(key, value);
            }
        );

        try {
            responseData = httpClient.execute(request, responseHandler);

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            try {
                httpClient.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

}
