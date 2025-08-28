package com.redcollar.redcollarportal.utils;

public class UrlMapping {
    public static final String API = "/api/v1";

    /*
     * ============================ Start Role API
     * ===================================
     */
    public static final String ROLES = API + "/roles";
    public static final String GET_ROLE_BY_ID = "/roles/{roleId}";
    public static final String GET_ROLE_BY_NAME = "/roles/{roleName}";
    public static final String GET_ALL_ROLES = "/all-roles";
    /*
     * ============================ End Role API
     * ===================================
     */
}
