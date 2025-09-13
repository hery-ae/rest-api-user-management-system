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

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import org.apache.http.entity.StringEntity;

import org.json.JSONObject;

import com.restapiusermanagementsystem.springboot.web.services.MakeRequest;
import com.restapiusermanagementsystem.springboot.web.services.Auth;
import com.restapiusermanagementsystem.springboot.web.User;

/**
 * @author <a href="mailto:psilva@redhat.com">Pedro Igor</a>
 */
@RestController
public class ProfileController {

    @Autowired
    private Environment env;

    @RequestMapping(value = "/profiles/me", method = RequestMethod.GET)
    public String get(@RequestHeader("Authorization") String authorization) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/userinfo";

        Map<String, String> headers = new HashMap();
        Map<String, String> params = new HashMap();

        headers.put("Authorization", authorization);

        try {
            request.get(url, headers, params);

            if (request.statusCode == 200) return request.responseData;

            return "{\"status\": " + request.statusCode + "}";

        } catch(Exception e) {
            return e.getMessage();
        }

    }

    @RequestMapping(value = "/profiles/me", method = RequestMethod.PUT)
    public String put(@RequestHeader("Authorization") String authorization, @RequestBody User user) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/userinfo";

        Map<String, String> headers = new HashMap();
        Map<String, String> params = new HashMap();

        headers.put("Authorization", authorization);

        try {
            request.get(url, headers, params);

            if (request.statusCode == 200) {
                JSONObject responseData = new JSONObject(request.responseData);

                user.username = user.username == null ? responseData.getString("preferred_username") : user.username;
                user.firstName = user.firstName == null ? responseData.getString("given_name") : user.firstName;
                user.lastName = user.lastName == null ? responseData.getString("family_name") : user.lastName;
                user.email = user.email == null ? responseData.getString("email") : user.email;

                StringEntity data = new StringEntity(
                    "{\"username\": \"" + user.username + "\", \"firstName\": \"" + user.firstName + "\", \"lastName\": \"" + user.lastName + "\", \"email\": \"" + user.email + "\"}"
                );

                url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/token";

                Auth auth = new Auth(url, env.getProperty("keycloak.resource"));

                auth.authorize(env.getProperty("admin.username"), env.getProperty("admin.password"));

                JSONObject dataObj = new JSONObject(auth.data());

                url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getString("sub");
                headers = new HashMap();

                headers.put("Authorization", dataObj.getString("token_type") + " " + dataObj.getString("access_token"));
                headers.put("Content-Type", "application/json");

                request.put(url, headers, data);

                if (request.statusCode == 204) {
                    if (user.password != null) {
                        url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getString("sub") + "/reset-password";

                        data = new StringEntity(
                            "{\"type\": \"password\", \"value\": \"" + user.password + "\"}"
                        );

                        request.put(url, headers, data);
                    }

                    if (user.role != null) {
                        url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/roles";

                        params = new HashMap();

                        params.put("search", user.role);

                        request.get(url, headers, params);

                        if (request.responseData != "[]") {
                            url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getString("sub") + "/role-mappings/realm";
                            data = new StringEntity(request.responseData);

                            request.post(url, headers, data);
                        }
                    }

                }
            }

            return "{\"status\": " + request.statusCode + "}";

        } catch(Exception e) {
            return e.getMessage();
        }

    }

    @RequestMapping(value = "/profiles/me", method = RequestMethod.DELETE)
    public String del(@RequestHeader("Authorization") String authorization) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/userinfo";

        Map<String, String> headers = new HashMap();
        Map<String, String> params = new HashMap();

        headers.put("Authorization", authorization);

        try {
            request.get(url, headers, params);

            if (request.statusCode == 200) {
                JSONObject responseData = new JSONObject(request.responseData);

                url = env.getProperty("keycloak.auth-server-url") + "/realms/" + env.getProperty("keycloak.realm") + "/protocol/openid-connect/token";

                Auth auth = new Auth(url, env.getProperty("keycloak.resource"));

                auth.authorize(env.getProperty("admin.username"), env.getProperty("admin.password"));

                JSONObject dataObj = new JSONObject(auth.data());

                url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getString("sub");
                headers = new HashMap();

                headers.put("Authorization", dataObj.getString("token_type") + " " + dataObj.getString("access_token"));

                request.delete(url, headers);
            }

            return "{\"status\": " + request.statusCode + "}";

        } catch(Exception e) {
            return e.getMessage();
        }

    }

}
