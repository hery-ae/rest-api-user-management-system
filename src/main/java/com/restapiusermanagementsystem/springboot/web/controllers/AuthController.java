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
package com.restapiusermanagementsystem.springboot.web.controllers;

import java.util.ArrayList;
import java.util.List;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.entity.StringEntity;

import org.json.JSONObject;
import org.json.JSONArray;

import com.restapiusermanagementsystem.springboot.web.services.MakeRequest;
import com.restapiusermanagementsystem.springboot.web.services.Auth;
import com.restapiusermanagementsystem.springboot.web.User;

/**
 * @author <a href="mailto:psilva@redhat.com">Pedro Igor</a>
 */
@RestController
public class AuthController {

    @Autowired
    private Environment env;

    @RequestMapping(value = "/auth/register", method = RequestMethod.POST)
    public String register(@RequestBody User user) {
        String url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/token";
        Auth auth = new Auth(url, env.getProperty("keycloak.resource"));

        auth.authorize(env.getProperty("admin.username"), env.getProperty("admin.password"));

        JSONObject dataObj = new JSONObject(auth.data());

        MakeRequest request = new MakeRequest();

        url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users";

        Map<String, String> headers = new HashMap();

        headers.put("Authorization", (dataObj.getString("token_type") + " " + dataObj.getString("access_token")));
        headers.put("Content-Type", "application/json");

        try {
            StringEntity data = new StringEntity(
                "{\"username\": \"" + user.username + "\", \"credentials\": [{\"type\": \"password\", \"value\": \"" + user.password + "\"}], \"firstName\": \"" + user.firstName + "\", \"lastName\": \"" + user.lastName + "\", \"email\": \"" + user.email + "\", \"enabled\": true}"
            );

            request.post(url, headers, data);

            if (request.statusCode == 201) {
                url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users";

                Map<String, String> params = new HashMap();

                params.put("username", user.username);
                params.put("exact", "true");

                request.get(url, headers, params);

                JSONArray responseData = new JSONArray(request.responseData);

                url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/roles";

                params = new HashMap();

                params.put("search", "CUSTOMER");

                request.get(url, headers, params);

                url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getJSONObject(0).getString("id") + "/role-mappings/realm";

                data = new StringEntity(request.responseData);

                request.post(url, headers, data);
            }

            return "{\"status\": " + request.statusCode + "}";

        } catch(Exception e) {
            return e.getMessage();
        }

    }

    @RequestMapping(value = "/auth/login", method = RequestMethod.POST)
    public String login(@RequestParam("username") String username, @RequestParam("password") String password) {
        String url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/token";
        Auth auth = new Auth(url, env.getProperty("keycloak.resource"));

        auth.authorize(username, password);

        if (auth.status() == 400) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);

        if (auth.status() == 401) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return auth.data();
    }

    @RequestMapping(value = "/auth/logout", method = RequestMethod.POST)
    public String logout(@RequestHeader("Authorization") String authorization, @RequestParam("refresh_token") String refreshToken) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/logout";

        Map<String, String> headers = new HashMap();

        headers.put("Authorization", authorization);

        List<NameValuePair> params = new ArrayList();

        params.add(new BasicNameValuePair("client_id", env.getProperty("keycloak.resource")));
        params.add(new BasicNameValuePair("refresh_token", refreshToken));

        try {
            UrlEncodedFormEntity form = new UrlEncodedFormEntity(params);

            request.post(url, headers, form);

            return "{\"status\": " + request.statusCode + "}";

        } catch(Exception e) {
            return e.getMessage();
        }

    }

    @RequestMapping(value = "/auth/refresh", method = RequestMethod.POST)
    public String refresh(@RequestHeader("Authorization") String authorization, @RequestParam("refresh_token") String refreshToken) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/token";

        Map<String, String> headers = new HashMap();

        headers.put("Authorization", authorization);

        List<NameValuePair> params = new ArrayList();

        params.add(new BasicNameValuePair("grant_type", "refresh_token"));
        params.add(new BasicNameValuePair("client_id", env.getProperty("keycloak.resource")));
        params.add(new BasicNameValuePair("refresh_token", refreshToken));

        try {
            UrlEncodedFormEntity form = new UrlEncodedFormEntity(params);

            request.post(url, headers, form);

            if (request.statusCode == 200) return request.responseData;

            return "{\"status\": " + request.statusCode + "}";

        } catch(Exception e) {
            return e.getMessage();
        }

    }

}
