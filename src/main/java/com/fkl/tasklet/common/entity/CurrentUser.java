package com.fkl.tasklet.common.entity;

import cn.dev33.satoken.stp.StpUtil;

public class CurrentUser {
    public final static String USERNAME = "username";
    public final static String ORG_ID = "orgId";
    public final static String ROLE = "role";
    public final static String ORG_CODE = "orgCode";

    public static Long getUserId() {
        try {
            return StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            return null;
        }
    }

    public static String getUserName() {
        try {
            return (String) StpUtil.getSession().get(USERNAME);
        } catch (Exception e) {
            return null;
        }
    }

    public static Long getOrganizationId() {
        try {
            return Long.parseLong(String.valueOf(StpUtil.getSession().get(ORG_ID)));
        } catch (Exception e) {
            return null;
        }
    }

    public static String getOrganizationCode() {
        try {
            return String.valueOf(StpUtil.getSession().get(ORG_CODE));
        } catch (Exception e) {
            return null;
        }
    }

    public static String getUserRole() {
        try {
            return (String) StpUtil.getSession().get(ROLE);
        } catch (Exception e) {
            return null;
        }
    }
}
