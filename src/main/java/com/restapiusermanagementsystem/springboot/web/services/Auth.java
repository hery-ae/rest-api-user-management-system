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

import java.util.ArrayList;
import java.util.List;

import java.util.HashMap;
import java.util.Map;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;

/**
 * @author <a href="mailto:psilva@redhat.com">Pedro Igor</a>
 */
public class Auth {

    private String url;

    private String client;

    private MakeRequest request = new MakeRequest();

    public Auth(String authUrl, String authClient) {
        url = authUrl;
        client = authClient;
    }

    public void authorize(String username, String password) {
        List<NameValuePair> params = new ArrayList();

        params.add(new BasicNameValuePair("grant_type", "password"));
        params.add(new BasicNameValuePair("client_id", client));
        params.add(new BasicNameValuePair("username", username));
        params.add(new BasicNameValuePair("password", password));

        try {
            UrlEncodedFormEntity form = new UrlEncodedFormEntity(params);

            request.post(url, new HashMap(), form);

        } catch(Exception e) {
            e.printStackTrace();
        }

    }

    public String data() {
        return request.responseData;
    }

    public int status() {
        return request.statusCode;
    }

}
