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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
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
public class AdminController {

    @Autowired
    private Environment env;

    @RequestMapping(value = "/admin/users", method = RequestMethod.GET)
    public String users(@RequestHeader("Authorization") String authorization) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users";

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

    @RequestMapping(value = "/admin/users/{id}", method = RequestMethod.GET)
    public String users(@PathVariable("id") String userId, @RequestHeader("Authorization") String authorization) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + userId;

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

    @RequestMapping(value = "/admin/users/{id}", method = RequestMethod.PUT)
    public String updateUser(@PathVariable("id") String userId, @RequestHeader("Authorization") String authorization, @RequestBody User user) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + userId;

        Map<String, String> headers = new HashMap();
        Map<String, String> params = new HashMap();

        headers.put("Authorization", authorization);

        try {
            request.get(url, headers, params);

            if (request.statusCode == 200) {
                JSONObject responseData = new JSONObject(request.responseData);

                user.username = user.username == null ? responseData.getString("username") : user.username;
                user.firstName = user.firstName == null ? responseData.getString("firstName") : user.firstName;
                user.lastName = user.lastName == null ? responseData.getString("lastName") : user.lastName;
                user.email = user.email == null ? responseData.getString("email") : user.email;

                StringEntity data = new StringEntity(
                    "{\"username\": \"" + user.username + "\", \"firstName\": \"" + user.firstName + "\", \"lastName\": \"" + user.lastName + "\", \"email\": \"" + user.email + "\"}"
                );

                url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getString("id");

                headers.put("Content-Type", "application/json");

                request.put(url, headers, data);

                if (request.statusCode == 204) {
                    if (user.password != null) {
                        url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getString("id") + "/reset-password";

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
                            url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getString("id") + "/role-mappings/realm";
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

    @RequestMapping(value = "/admin/users/{id}/status", method = RequestMethod.PUT)
    public String updateUser(@PathVariable("id") String userId, @RequestHeader("Authorization") String authorization, @RequestParam("status") Status status) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + userId;

        Map<String, String> headers = new HashMap();
        Map<String, String> params = new HashMap();

        headers.put("Authorization", authorization);

        try {
            request.get(url, headers, params);

            if (request.statusCode == 200) {
                JSONObject responseData = new JSONObject(request.responseData);

                String enabled;

                if (status.name() == "ACTIVE") {
                    enabled = "true";

                } else {
                    enabled = "false";
                }

                StringEntity data = new StringEntity(
                    "{\"enabled\": " + enabled + "}"
                );

                url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + responseData.getString("id");

                headers.put("Content-Type", "application/json");

                request.put(url, headers, data);
            }

            return "{\"status\": " + request.statusCode + "}";

        } catch(Exception e) {
            return e.getMessage();
        }

    }

    @RequestMapping(value = "/admin/users/{id}", method = RequestMethod.DELETE)
    public String deleteUser(@PathVariable("id") String userId, @RequestHeader("Authorization") String authorization) {
        MakeRequest request = new MakeRequest();

        String url = env.getProperty("keycloak.auth-server-url") + "/admin/realms/" + env.getProperty("keycloak.realm") + "/users/" + userId;

        Map<String, String> headers = new HashMap();

        headers.put("Authorization", authorization);

        try {
            request.delete(url, headers);

            return "{\"status\": " + request.statusCode + "}";

        } catch(Exception e) {
            return e.getMessage();
        }

    }

}

enum Status {
    ACTIVE,
    INACTIVE
}
